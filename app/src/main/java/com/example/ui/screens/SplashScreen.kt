package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.SpardhaBrandEmblem
import com.example.ui.theme.SpardhaBrightBlue
import com.example.ui.theme.SpardhaDeepRoyal
import com.example.ui.theme.SpardhaPrimaryBlue
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  onSplashComplete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LaunchedEffect(Unit) {
    delay(850L)
    onSplashComplete()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        brush = Brush.verticalGradient(
          colors = listOf(SpardhaDeepRoyal, SpardhaPrimaryBlue, SpardhaBrightBlue),
        ),
      )
      .safeDrawingPadding()
      .padding(24.dp)
      .testTag("splash_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      SpardhaBrandEmblem(
        size = 104.dp,
        cornerRadius = 26.dp,
        showBorder = true,
      )

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = stringResource(id = R.string.app_name),
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        color = Color.White,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = stringResource(id = R.string.app_tagline),
        style = MaterialTheme.typography.titleMedium,
        color = Color.White.copy(alpha = 0.92f),
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(36.dp))

      LinearProgressIndicator(
        modifier = Modifier
          .width(140.dp)
          .height(4.dp)
          .clip(RoundedCornerShape(50)),
        color = Color.White,
        trackColor = Color.White.copy(alpha = 0.28f),
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = stringResource(id = R.string.splash_preparing),
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.8f),
      )
    }
  }
}
