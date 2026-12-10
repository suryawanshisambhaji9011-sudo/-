package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.domain.model.UpdateCheckStatus
import com.example.ui.components.SpardhaTopBar
import com.example.utils.AppMetadata

@Composable
fun ProfileScreen(
  preferences: UserPreferences,
  onOpenSettings: () -> Unit,
  onOpenAbout: () -> Unit,
  modifier: Modifier = Modifier,
  isCheckingForUpdate: Boolean = false,
  updateCheckStatus: UpdateCheckStatus = UpdateCheckStatus.NONE,
  onCheckForUpdates: () -> Unit = {},
  onClearUpdateStatus: () -> Unit = {},
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val upToDateMessage = stringResource(id = R.string.update_up_to_date, AppMetadata.versionName)
  val checkFailedMessage = stringResource(id = R.string.update_check_failed)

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
            Image(
              painter = painterResource(id = R.drawable.img_student_avatar),
              contentDescription = stringResource(id = R.string.cd_student_avatar),
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
              text = stringResource(id = R.string.student_name_placeholder),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )

            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = stringResource(id = R.string.student_id_placeholder),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              )
            }

            Text(
              text = stringResource(id = R.string.profile_account_note),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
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
      }
    }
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
