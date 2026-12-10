package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.utils.PhotoCompressor

@Composable
fun StudentAvatar(
  photoBase64: String,
  size: Dp,
  modifier: Modifier = Modifier,
  borderColor: Color = MaterialTheme.colorScheme.primary,
  borderWidth: Dp = 2.dp,
) {
  val bitmap = remember(photoBase64) {
    PhotoCompressor.decodeBase64ToImageBitmap(photoBase64)
  }

  val avatarModifier = modifier
    .size(size)
    .clip(CircleShape)
    .border(borderWidth, borderColor, CircleShape)

  if (bitmap != null) {
    Image(
      bitmap = bitmap,
      contentDescription = stringResource(id = R.string.cd_student_avatar),
      contentScale = ContentScale.Crop,
      modifier = avatarModifier,
    )
  } else {
    Image(
      painter = painterResource(id = R.drawable.img_student_avatar),
      contentDescription = stringResource(id = R.string.cd_student_avatar),
      contentScale = ContentScale.Crop,
      modifier = avatarModifier,
    )
  }
}
