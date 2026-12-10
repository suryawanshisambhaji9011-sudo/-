package com.example.ui.auth

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class AuthSessionUser(
  val uid: String,
  val displayName: String,
  val email: String,
)

sealed interface AuthSessionState {
  data object SignedOut : AuthSessionState
  data class SignedIn(val user: AuthSessionUser) : AuthSessionState
}

object GoogleSignInHelper {

  @SuppressLint("DiscouragedApi")
  internal fun resolveWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier(
      "default_web_client_id",
      "string",
      context.packageName,
    )
    if (resId == 0) return null
    return try {
      context.getString(resId).trim().takeIf { it.isNotEmpty() }
    } catch (_: Exception) {
      null
    }
  }

  fun currentAuthSessionUser(): AuthSessionUser? {
    val user = try {
      Firebase.auth.currentUser
    } catch (_: Exception) {
      null
    }
    return user?.let {
      AuthSessionUser(
        uid = it.uid,
        displayName = it.displayName.orEmpty(),
        email = it.email.orEmpty(),
      )
    }
  }

  fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
  ) {
    val existing = try {
      Firebase.auth.currentUser
    } catch (_: Exception) {
      null
    }
    if (existing != null) {
      onAuthSuccess()
      return
    }
    val clientId = resolveWebClientId(context)
    if (clientId == null) {
      onUnauthenticated()
      return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
      .setFilterByAuthorizedAccounts(true)
      .setServerClientId(clientId)
      .setAutoSelectEnabled(true)
      .build()
    val request = GetCredentialRequest.Builder()
      .addCredentialOption(googleIdOption)
      .build()
    scope.launch {
      try {
        val cred = credentialManager.getCredential(context, request).credential
        if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
          val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
          Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
          onAuthSuccess()
        } else {
          onUnauthenticated()
        }
      } catch (_: Exception) {
        onUnauthenticated()
      }
    }
  }

  fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
  ) {
    val clientId = resolveWebClientId(context)
    if (clientId == null) {
      onAuthError(context.getString(R.string.auth_config_missing))
      return
    }
    val activity = context as? Activity
    if (activity == null) {
      onAuthError(context.getString(R.string.auth_error_generic))
      return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
      .addCredentialOption(signInOption)
      .build()
    scope.launch {
      try {
        val cred = credentialManager.getCredential(activity, request).credential
        if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
          val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
          Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
          onAuthSuccess()
        } else {
          onAuthError(context.getString(R.string.auth_error_generic))
        }
      } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
        onAuthCancelled()
      } catch (e: Exception) {
        Log.e("Auth", "Google Sign-In failed", e)
        onAuthError(e.localizedMessage ?: context.getString(R.string.auth_error_generic))
      }
    }
  }

  fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {},
  ) {
    scope.launch {
      withContext(NonCancellable) {
        try {
          credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
          Log.w("Auth", "Failed to clear credential state: ${e.message}")
        } finally {
          try {
            Firebase.auth.signOut()
          } catch (e: Exception) {
            Log.w("Auth", "Firebase signOut warning: ${e.message}")
          }
          onSignOutComplete()
        }
      }
    }
  }
}
