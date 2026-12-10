package com.example.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.domain.logic.ProfileValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

object PhotoCompressor {
  private const val MAX_DIMENSION_PX = 256
  private const val TARGET_MAX_BASE64_CHARS = 90_000

  suspend fun compressUriToBase64(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    try {
      val boundsOptions = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
      }
      context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, boundsOptions)
      }

      val srcWidth = boundsOptions.outWidth
      val srcHeight = boundsOptions.outHeight
      if (srcWidth <= 0 || srcHeight <= 0) return@withContext null

      var sampleSize = 1
      while (srcWidth / sampleSize > MAX_DIMENSION_PX * 2 && srcHeight / sampleSize > MAX_DIMENSION_PX * 2) {
        sampleSize *= 2
      }

      val decodeOptions = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
      }
      val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOptions)
      } ?: return@withContext null

      val cropped = cropCenterSquareAndScale(decoded, MAX_DIMENSION_PX)
      if (cropped !== decoded) {
        decoded.recycle()
      }

      val qualities = listOf(78, 64, 50, 38)
      var resultBase64: String? = null
      for (quality in qualities) {
        val output = ByteArrayOutputStream()
        cropped.compress(Bitmap.CompressFormat.JPEG, quality, output)
        val encoded = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
        if (encoded.length <= TARGET_MAX_BASE64_CHARS) {
          resultBase64 = encoded
          break
        }
        if (encoded.length <= ProfileValidator.MAX_PHOTO_BASE64 && resultBase64 == null) {
          resultBase64 = encoded
        }
      }
      cropped.recycle()
      resultBase64
    } catch (_: Exception) {
      null
    }
  }

  private fun cropCenterSquareAndScale(source: Bitmap, targetSize: Int): Bitmap {
    val width = source.width
    val height = source.height
    val squareSize = min(width, height)
    val startX = max(0, (width - squareSize) / 2)
    val startY = max(0, (height - squareSize) / 2)
    val squareBitmap = Bitmap.createBitmap(source, startX, startY, squareSize, squareSize)
    return if (squareSize > targetSize) {
      val scaled = Bitmap.createScaledBitmap(squareBitmap, targetSize, targetSize, true)
      if (scaled !== squareBitmap) {
        squareBitmap.recycle()
      }
      scaled
    } else {
      squareBitmap
    }
  }

  fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
    if (base64.isBlank()) return null
    return try {
      val bytes = Base64.decode(base64, Base64.DEFAULT)
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (_: Exception) {
      null
    }
  }
}
