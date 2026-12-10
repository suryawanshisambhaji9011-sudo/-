package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.ui.components.SpardhaTopBar

@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("settings_screen"),
    topBar = {
      SpardhaTopBar(
        title = stringResource(id = R.string.settings_title),
        onBackClick = onBackClick,
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Text(
            text = stringResource(id = R.string.settings_appearance_section),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
        }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectablePreferenceCard(
              title = stringResource(id = R.string.settings_theme_light),
              subtitle = stringResource(id = R.string.settings_theme_light_desc),
              icon = Icons.Outlined.LightMode,
              selected = preferences.themeMode == ThemeMode.LIGHT,
              testTag = "theme_option_light",
              onClick = { onSelectThemeMode(ThemeMode.LIGHT) },
            )
            SelectablePreferenceCard(
              title = stringResource(id = R.string.settings_theme_dark),
              subtitle = stringResource(id = R.string.settings_theme_dark_desc),
              icon = Icons.Outlined.DarkMode,
              selected = preferences.themeMode == ThemeMode.DARK,
              testTag = "theme_option_dark",
              onClick = { onSelectThemeMode(ThemeMode.DARK) },
            )
            SelectablePreferenceCard(
              title = stringResource(id = R.string.settings_theme_system),
              subtitle = stringResource(id = R.string.settings_theme_system_desc),
              icon = Icons.Outlined.BrightnessAuto,
              selected = preferences.themeMode == ThemeMode.SYSTEM,
              testTag = "theme_option_system",
              onClick = { onSelectThemeMode(ThemeMode.SYSTEM) },
            )
          }
        }

        item {
          Column(
            modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = stringResource(id = R.string.settings_language_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = stringResource(id = R.string.settings_language_desc),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectablePreferenceCard(
              title = stringResource(id = R.string.lang_marathi),
              subtitle = stringResource(id = R.string.lang_marathi_sub),
              icon = Icons.Outlined.Translate,
              selected = preferences.language == AppLanguage.MARATHI,
              testTag = "language_option_mr",
              onClick = { onSelectLanguage(AppLanguage.MARATHI) },
            )
            SelectablePreferenceCard(
              title = stringResource(id = R.string.lang_hindi),
              subtitle = stringResource(id = R.string.lang_hindi_sub),
              icon = Icons.Outlined.Translate,
              selected = preferences.language == AppLanguage.HINDI,
              testTag = "language_option_hi",
              onClick = { onSelectLanguage(AppLanguage.HINDI) },
            )
            SelectablePreferenceCard(
              title = stringResource(id = R.string.lang_english),
              subtitle = stringResource(id = R.string.lang_english_sub),
              icon = Icons.Outlined.Translate,
              selected = preferences.language == AppLanguage.ENGLISH,
              testTag = "language_option_en",
              onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SelectablePreferenceCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  val containerColor = if (selected) {
    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
  } else {
    MaterialTheme.colorScheme.surface
  }

  val borderColor = if (selected) {
    MaterialTheme.colorScheme.primary
  } else {
    MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
  }

  Card(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) {
              MaterialTheme.colorScheme.onPrimary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      RadioButton(
        selected = selected,
        onClick = onClick,
      )
    }
  }
}
