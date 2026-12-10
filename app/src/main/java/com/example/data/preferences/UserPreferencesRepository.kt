package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "spardha_live_preferences")

interface UserPreferencesRepository {
  val userPreferencesFlow: Flow<UserPreferences>

  suspend fun updateThemeMode(themeMode: ThemeMode)

  suspend fun updateLanguage(language: AppLanguage)

  suspend fun updateSnoozedVersionCode(versionCode: Int)

  suspend fun updateLastSignedInUid(uid: String) {}
}

class DataStoreUserPreferencesRepository(
  private val context: Context,
) : UserPreferencesRepository {

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val APP_LANGUAGE = stringPreferencesKey("app_language")
    val SNOOZED_UPDATE_VERSION_CODE = intPreferencesKey("snoozed_update_version_code")
    val LAST_SIGNED_IN_UID = stringPreferencesKey("last_signed_in_uid")
  }

  override val userPreferencesFlow: Flow<UserPreferences> =
    context.userPreferencesDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        UserPreferences(
          themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
          language = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE]),
          snoozedUpdateVersionCode = prefs[Keys.SNOOZED_UPDATE_VERSION_CODE] ?: 0,
          lastSignedInUid = prefs[Keys.LAST_SIGNED_IN_UID].orEmpty(),
        )
      }

  override suspend fun updateThemeMode(themeMode: ThemeMode) {
    context.userPreferencesDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = themeMode.storageKey
    }
  }

  override suspend fun updateLanguage(language: AppLanguage) {
    context.userPreferencesDataStore.edit { prefs ->
      prefs[Keys.APP_LANGUAGE] = language.code
    }
  }

  override suspend fun updateSnoozedVersionCode(versionCode: Int) {
    context.userPreferencesDataStore.edit { prefs ->
      prefs[Keys.SNOOZED_UPDATE_VERSION_CODE] = versionCode
    }
  }

  override suspend fun updateLastSignedInUid(uid: String) {
    context.userPreferencesDataStore.edit { prefs ->
      prefs[Keys.LAST_SIGNED_IN_UID] = uid
    }
  }
}
