package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.DashboardFeature
import com.example.ui.components.FeatureCard
import com.example.ui.components.SpardhaTopBar

private val LearnModules = listOf(
  DashboardFeature.SUBJECT_STUDY,
  DashboardFeature.CURRENT_AFFAIRS,
  DashboardFeature.AI_LEARNING,
)

@Composable
fun LearnScreen(
  onFeatureClick: (DashboardFeature) -> Unit,
  onSettingsClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("learn_screen"),
    topBar = {
      SpardhaTopBar(
        title = stringResource(id = R.string.nav_learn),
        onSettingsClick = onSettingsClick,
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
          SectionPlaceholderBanner(
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            headline = stringResource(id = R.string.learn_subtitle),
            note = stringResource(id = R.string.learn_placeholder_note),
          )
        }

        items(LearnModules, key = { it.name }) { feature ->
          FeatureCard(
            feature = feature,
            onClick = onFeatureClick,
          )
        }
      }
    }
  }
}
