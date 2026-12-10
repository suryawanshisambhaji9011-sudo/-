package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import kotlinx.serialization.Serializable

@Serializable
data object SplashRoute

@Serializable
data object HomeRoute

@Serializable
data object TestsRoute

@Serializable
data object LearnRoute

@Serializable
data object RankingRoute

@Serializable
data object ProfileRoute

@Serializable
data object SettingsRoute

@Serializable
data object AboutRoute

@Serializable
data object EditProfileRoute

@Serializable
data class SubjectDetailRoute(val subjectId: Long)

@Serializable
data class TestAttemptRoute(val testPaperId: Long)

@Serializable
data class TestResultRoute(val attemptId: Long)

@Serializable
data object AdminPanelRoute

@Serializable
data class AdminTestEditorRoute(val testPaperId: Long)

enum class BottomNavDestination(
  val route: Any,
  @StringRes val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  HOME(
    route = HomeRoute,
    labelRes = R.string.nav_home,
    selectedIcon = Icons.Filled.Home,
    unselectedIcon = Icons.Outlined.Home,
    testTag = "nav_home",
  ),
  TESTS(
    route = TestsRoute,
    labelRes = R.string.nav_tests,
    selectedIcon = Icons.Filled.Quiz,
    unselectedIcon = Icons.Outlined.Quiz,
    testTag = "nav_tests",
  ),
  LEARN(
    route = LearnRoute,
    labelRes = R.string.nav_learn,
    selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
    unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
    testTag = "nav_learn",
  ),
  RANKING(
    route = RankingRoute,
    labelRes = R.string.nav_ranking,
    selectedIcon = Icons.Filled.EmojiEvents,
    unselectedIcon = Icons.Outlined.EmojiEvents,
    testTag = "nav_ranking",
  ),
  PROFILE(
    route = ProfileRoute,
    labelRes = R.string.nav_profile,
    selectedIcon = Icons.Filled.Person,
    unselectedIcon = Icons.Outlined.Person,
    testTag = "nav_profile",
  ),
}
