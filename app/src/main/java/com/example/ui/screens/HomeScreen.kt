package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.remote.CloudStudentProfile
import com.example.domain.model.DashboardFeature
import com.example.ui.components.FeatureCard
import com.example.ui.components.SpardhaBrandEmblem
import com.example.ui.components.StudentAvatar
import com.example.ui.components.rememberMultiTapTrigger
import com.example.ui.theme.SpardhaDeepRoyal
import com.example.ui.theme.SpardhaPrimaryBlue

private val HomeDashboardFeatures = listOf(
  DashboardFeature.LIVE_TEST,
  DashboardFeature.PRACTICE_TEST,
  DashboardFeature.SUBJECT_STUDY,
  DashboardFeature.CURRENT_AFFAIRS,
  DashboardFeature.MY_PROGRESS,
  DashboardFeature.AI_LEARNING,
  DashboardFeature.LEADERBOARD,
)

private val ComingSoonFeatures = setOf(
  DashboardFeature.AI_LEARNING,
  DashboardFeature.LEADERBOARD,
)

@Composable
fun HomeScreen(
  onFeatureClick: (DashboardFeature) -> Unit,
  onProfileClick: () -> Unit,
  onSettingsClick: () -> Unit,
  onAdminLogoTriggered: () -> Unit,
  modifier: Modifier = Modifier,
  studentProfile: CloudStudentProfile? = null,
  fallbackDisplayName: String = "",
) {
  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    val useTwoColumns = maxWidth >= 600.dp

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("home_screen"),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "hero_banner") {
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          HomeHeroCard(
            studentProfile = studentProfile,
            fallbackDisplayName = fallbackDisplayName,
            onProfileClick = onProfileClick,
            onSettingsClick = onSettingsClick,
            onAdminLogoTriggered = onAdminLogoTriggered,
            modifier = Modifier.widthIn(max = 840.dp),
          )
        }
      }

      item(key = "section_header") {
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 840.dp)
              .padding(top = 6.dp, bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(id = R.string.section_explore_title),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = stringResource(id = R.string.phase_badge),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
      }

      if (useTwoColumns) {
        val rows = HomeDashboardFeatures.chunked(2)
        items(rows.size, key = { index -> "row_$index" }) { rowIndex ->
          val pair = rows[rowIndex]
          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              FeatureCard(
                feature = pair[0],
                isComingSoon = pair[0] in ComingSoonFeatures,
                onClick = onFeatureClick,
                modifier = Modifier.weight(1f),
              )
              if (pair.size > 1) {
                FeatureCard(
                  feature = pair[1],
                  isComingSoon = pair[1] in ComingSoonFeatures,
                  onClick = onFeatureClick,
                  modifier = Modifier.weight(1f),
                )
              } else {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      } else {
        items(HomeDashboardFeatures.size, key = { index -> HomeDashboardFeatures[index].name }) { idx ->
          val feature = HomeDashboardFeatures[idx]
          FeatureCard(
            feature = feature,
            isComingSoon = feature in ComingSoonFeatures,
            onClick = onFeatureClick,
          )
        }
      }

      item(key = "bottom_spacer") {
        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun HomeHeroCard(
  studentProfile: CloudStudentProfile?,
  fallbackDisplayName: String,
  onProfileClick: () -> Unit,
  onSettingsClick: () -> Unit,
  onAdminLogoTriggered: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val onLogoTap = rememberMultiTapTrigger(
    requiredTaps = 5,
    windowMillis = 3_000L,
    onTriggered = onAdminLogoTriggered,
  )

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_hero_banner),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )

      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            brush = Brush.linearGradient(
              colors = listOf(
                SpardhaDeepRoyal.copy(alpha = 0.90f),
                SpardhaPrimaryBlue.copy(alpha = 0.84f),
              ),
            ),
          ),
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            SpardhaBrandEmblem(
              size = 48.dp,
              cornerRadius = 12.dp,
              modifier = Modifier
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = onLogoTap,
                )
                .testTag("spardha_logo_admin_trigger"),
            )
            Column {
              Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = stringResource(id = R.string.app_tagline),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.90f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          IconButton(
            onClick = onSettingsClick,
            modifier = Modifier.testTag("home_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Settings,
              contentDescription = stringResource(id = R.string.cd_settings),
              tint = Color.White,
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(id = R.string.welcome_greeting),
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
          )
          Text(
            text = stringResource(id = R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.90f),
          )
        }

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onProfileClick)
            .testTag("home_student_placeholder_card"),
          shape = MaterialTheme.shapes.medium,
          color = Color.White.copy(alpha = 0.16f),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            StudentAvatar(
              photoBase64 = studentProfile?.photoBase64.orEmpty(),
              size = 42.dp,
              borderColor = Color.White.copy(alpha = 0.75f),
              borderWidth = 1.5.dp,
            )
            val resolvedName = studentProfile?.fullName?.takeIf { it.isNotBlank() }
              ?: fallbackDisplayName.takeIf { it.isNotBlank() }
              ?: stringResource(id = R.string.student_name_placeholder)
            val resolvedSubtitle = buildString {
              val uname = studentProfile?.username?.takeIf { it.isNotBlank() }
              val exam = studentProfile?.targetExam?.takeIf { it.isNotBlank() }
              if (uname != null) append("@$uname")
              if (uname != null && exam != null) append(" • ")
              if (exam != null) append(exam)
            }.ifBlank { stringResource(id = R.string.profile_complete_prompt) }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = resolvedName,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = resolvedSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}
