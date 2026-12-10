package com.example.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.example.ui.navigation.BottomNavDestination

@Composable
fun SpardhaBottomBar(
  currentDestination: NavDestination?,
  onNavigate: (BottomNavDestination) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationBar(
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 3.dp,
    windowInsets = WindowInsets.navigationBars,
  ) {
    BottomNavDestination.entries.forEach { item ->
      val selected = currentDestination?.hasRoute(item.route::class) == true
      val label = stringResource(id = item.labelRes)
      NavigationBarItem(
        selected = selected,
        onClick = { onNavigate(item) },
        modifier = Modifier.testTag(item.testTag),
        icon = {
          Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = label,
          )
        },
        label = {
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
      )
    }
  }
}

@Composable
fun SpardhaNavigationRail(
  currentDestination: NavDestination?,
  onNavigate: (BottomNavDestination) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationRail(
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.surface,
    header = {
      Spacer(modifier = Modifier.height(12.dp))
      SpardhaBrandEmblem(size = 40.dp, cornerRadius = 10.dp, showBorder = false)
    },
  ) {
    Spacer(modifier = Modifier.height(12.dp))
    BottomNavDestination.entries.forEach { item ->
      val selected = currentDestination?.hasRoute(item.route::class) == true
      val label = stringResource(id = item.labelRes)
      NavigationRailItem(
        selected = selected,
        onClick = { onNavigate(item) },
        modifier = Modifier.testTag("${item.testTag}_rail"),
        icon = {
          Icon(
            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
            contentDescription = label,
          )
        },
        label = {
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        colors = NavigationRailItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
      )
    }
  }
}
