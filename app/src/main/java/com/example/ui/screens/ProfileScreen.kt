package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.remote.CloudStudentProfile
import com.example.domain.model.UpdateCheckStatus
import com.example.ui.components.SpardhaTopBar
import com.example.ui.components.StudentAvatar
import com.example.utils.AppMetadata

@Composable
fun ProfileScreen(
  preferences: UserPreferences,
  onOpenSettings: () -> Unit,
  onOpenAbout: () -> Unit,
  modifier: Modifier = Modifier,
  studentProfile: CloudStudentProfile? = null,
  fallbackDisplayName: String = "",
  fallbackEmail: String = "",
  onEditProfile: () -> Unit = {},
  onSignOut: () -> Unit = {},
  isCheckingForUpdate: Boolean = false,
  updateCheckStatus: UpdateCheckStatus = UpdateCheckStatus.NONE,
  onCheckForUpdates: () -> Unit = {},
  onClearUpdateStatus: () -> Unit = {},
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val upToDateMessage = stringResource(id = R.string.update_up_to_date, AppMetadata.versionName)
  val checkFailedMessage = stringResource(id = R.string.update_check_failed)
  var showSignOutDialog by remember { mutableStateOf(false) }

  LaunchedEffect(updateCheckStatus) {
    when (updateCheckStatus) {
      UpdateCheckStatus.UP_TO_DATE -> {
        snackbarHostState.showSnackbar(upToDateMessage)
        onClearUpdateStatus()
      }
      UpdateCheckStatus.FAILED -> {
        snackbarHostState.showSnackbar(checkFailedMessage)
        onClearUpdateStatus()
      }
      UpdateCheckStatus.NONE -> Unit
    }
  }

  val currentLanguageLabel = when (preferences.language) {
    AppLanguage.MARATHI -> stringResource(id = R.string.lang_marathi)
    AppLanguage.HINDI -> stringResource(id = R.string.lang_hindi)
    AppLanguage.ENGLISH -> stringResource(id = R.string.lang_english)
  }

  val currentThemeLabel = when (preferences.themeMode) {
    ThemeMode.LIGHT -> stringResource(id = R.string.settings_theme_light)
    ThemeMode.DARK -> stringResource(id = R.string.settings_theme_dark)
    ThemeMode.SYSTEM -> stringResource(id = R.string.settings_theme_system)
  }

  val resolvedName = studentProfile?.fullName?.takeIf { it.isNotBlank() }
    ?: fallbackDisplayName.takeIf { it.isNotBlank() }
    ?: stringResource(id = R.string.student_name_placeholder)
  val resolvedUsername = studentProfile?.username?.takeIf { it.isNotBlank() }
  val resolvedEmail = studentProfile?.email?.takeIf { it.isNotBlank() } ?: fallbackEmail

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("profile_screen"),
    topBar = {
      SpardhaTopBar(
        title = stringResource(id = R.string.profile_header_title),
        onSettingsClick = onOpenSettings,
      )
    },
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 720.dp)
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            StudentAvatar(
              photoBase64 = studentProfile?.photoBase64.orEmpty(),
              size = 88.dp,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
              text = resolvedName,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )

            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.CloudDone,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = if (resolvedUsername != null) {
                    "@$resolvedUsername"
                  } else {
                    stringResource(id = R.string.profile_synced_badge)
                  },
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }

            if (resolvedEmail.isNotBlank()) {
              Text(
                text = resolvedEmail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }

            val examText = studentProfile?.targetExam?.takeIf { it.isNotBlank() }
            val districtText = studentProfile?.district?.takeIf { it.isNotBlank() }
            if (examText != null || districtText != null) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (examText != null) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.School,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(15.dp),
                    )
                    Text(
                      text = examText,
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
                if (districtText != null) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.LocationCity,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(15.dp),
                    )
                    Text(
                      text = districtText,
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }

            val bioText = studentProfile?.bio?.takeIf { it.isNotBlank() }
            Text(
              text = bioText ?: stringResource(id = R.string.profile_complete_prompt),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
              onClick = onEditProfile,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("edit_profile_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(8.dp))
              Text(text = stringResource(id = R.string.profile_edit_button))
            }
          }
        }

        Text(
          text = stringResource(id = R.string.profile_preferences_section),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(horizontal = 4.dp),
        )

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            ProfileActionRow(
              icon = Icons.Outlined.Language,
              title = stringResource(id = R.string.profile_language_settings),
              value = currentLanguageLabel,
              testTag = "profile_language_row",
              onClick = onOpenSettings,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ProfileActionRow(
              icon = Icons.Outlined.Palette,
              title = stringResource(id = R.string.profile_theme_settings),
              value = currentThemeLabel,
              testTag = "profile_theme_row",
              onClick = onOpenSettings,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ProfileActionRow(
              icon = Icons.Outlined.SystemUpdate,
              title = stringResource(id = R.string.profile_check_updates),
              value = if (isCheckingForUpdate) {
                stringResource(id = R.string.update_checking)
              } else {
                "v${AppMetadata.versionName}"
              },
              testTag = "profile_check_updates_row",
              onClick = onCheckForUpdates,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ProfileActionRow(
              icon = Icons.Outlined.Info,
              title = stringResource(id = R.string.profile_about_app),
              value = null,
              testTag = "profile_about_row",
              onClick = onOpenAbout,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ProfileInfoRow(
              icon = Icons.Outlined.Verified,
              title = stringResource(id = R.string.profile_app_version),
              value = "v${AppMetadata.versionName}",
              testTag = "profile_version_row",
            )
          }
        }

        OutlinedButton(
          onClick = { showSignOutDialog = true },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sign_out_row"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Logout,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text(text = stringResource(id = R.string.profile_sign_out))
        }
      }
    }
  }

  if (showSignOutDialog) {
    AlertDialog(
      onDismissRequest = { showSignOutDialog = false },
      title = { Text(text = stringResource(id = R.string.profile_sign_out_confirm_title)) },
      text = { Text(text = stringResource(id = R.string.profile_sign_out_confirm_body)) },
      confirmButton = {
        Button(
          onClick = {
            showSignOutDialog = false
            onSignOut()
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          modifier = Modifier.testTag("confirm_sign_out_button"),
        ) {
          Text(text = stringResource(id = R.string.profile_sign_out_confirm_yes))
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutDialog = false }) {
          Text(text = stringResource(id = R.string.action_cancel))
        }
      },
    )
  }
}

@Composable
private fun ProfileActionRow(
  icon: ImageVector,
  title: String,
  value: String?,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      if (value != null) {
        Text(
          text = value,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.size(15.dp),
      )
    }
  }
}

@Composable
private fun ProfileInfoRow(
  icon: ImageVector,
  title: String,
  value: String,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(22.dp),
    )
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
    )
  }
}
