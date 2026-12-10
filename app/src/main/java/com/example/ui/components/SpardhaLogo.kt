package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun SpardhaBrandEmblem(
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
  cornerRadius: Dp = 12.dp,
  showBorder: Boolean = true,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Image(
    painter = painterResource(id = R.drawable.img_launcher_emblem),
    contentDescription = stringResource(id = R.string.cd_app_logo),
    contentScale = ContentScale.Crop,
    modifier = modifier
      .size(size)
      .clip(shape)
      .then(
        if (showBorder) {
          Modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f),
            shape = shape,
          )
        } else {
          Modifier
        },
      ),
  )
}
