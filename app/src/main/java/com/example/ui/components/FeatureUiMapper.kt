package com.example.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.domain.model.DashboardFeature

data class FeaturePresentation(
  @StringRes val titleRes: Int,
  @StringRes val descriptionRes: Int,
  val icon: ImageVector,
  val testTag: String,
)

fun DashboardFeature.toPresentation(): FeaturePresentation =
  when (this) {
    DashboardFeature.LIVE_TEST -> FeaturePresentation(
      titleRes = R.string.feature_live_test_title,
      descriptionRes = R.string.feature_live_test_desc,
      icon = Icons.Rounded.Podcasts,
      testTag = "card_live_test",
    )
    DashboardFeature.PRACTICE_TEST -> FeaturePresentation(
      titleRes = R.string.feature_practice_test_title,
      descriptionRes = R.string.feature_practice_test_desc,
      icon = Icons.Rounded.EditNote,
      testTag = "card_practice_test",
    )
    DashboardFeature.SUBJECT_STUDY -> FeaturePresentation(
      titleRes = R.string.feature_subject_study_title,
      descriptionRes = R.string.feature_subject_study_desc,
      icon = Icons.AutoMirrored.Rounded.MenuBook,
      testTag = "card_subject_study",
    )
    DashboardFeature.CURRENT_AFFAIRS -> FeaturePresentation(
      titleRes = R.string.feature_current_affairs_title,
      descriptionRes = R.string.feature_current_affairs_desc,
      icon = Icons.Rounded.Newspaper,
      testTag = "card_current_affairs",
    )
    DashboardFeature.AI_LEARNING -> FeaturePresentation(
      titleRes = R.string.feature_ai_learning_title,
      descriptionRes = R.string.feature_ai_learning_desc,
      icon = Icons.Rounded.AutoAwesome,
      testTag = "card_ai_learning",
    )
    DashboardFeature.LEADERBOARD -> FeaturePresentation(
      titleRes = R.string.feature_leaderboard_title,
      descriptionRes = R.string.feature_leaderboard_desc,
      icon = Icons.Rounded.EmojiEvents,
      testTag = "card_leaderboard",
    )
    DashboardFeature.MY_PROGRESS -> FeaturePresentation(
      titleRes = R.string.feature_my_progress_title,
      descriptionRes = R.string.feature_my_progress_desc,
      icon = Icons.AutoMirrored.Rounded.TrendingUp,
      testTag = "card_my_progress",
    )
    DashboardFeature.PREVIOUS_PAPERS -> FeaturePresentation(
      titleRes = R.string.feature_pyq_title,
      descriptionRes = R.string.feature_pyq_desc,
      icon = Icons.Rounded.Description,
      testTag = "card_previous_papers",
    )
  }
