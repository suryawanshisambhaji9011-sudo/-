package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PlusJakartaSansFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val NotoSansDevanagariFamily = FontFamily(
  Font(R.font.noto_sans_devanagari, FontWeight.Normal),
  Font(R.font.noto_sans_devanagari, FontWeight.Medium),
  Font(R.font.noto_sans_devanagari, FontWeight.SemiBold),
  Font(R.font.noto_sans_devanagari, FontWeight.Bold),
)

fun buildSpardhaTypography(useDevanagariPrimary: Boolean): Typography {
  val bodyFont = if (useDevanagariPrimary) NotoSansDevanagariFamily else PlusJakartaSansFamily
  val displayFont = if (useDevanagariPrimary) NotoSansDevanagariFamily else PlusJakartaSansFamily

  return Typography(
    displayLarge = TextStyle(
      fontFamily = displayFont,
      fontWeight = FontWeight.Bold,
      fontSize = 36.sp,
      lineHeight = 46.sp,
      letterSpacing = (-0.25).sp,
    ),
    headlineMedium = TextStyle(
      fontFamily = displayFont,
      fontWeight = FontWeight.Bold,
      fontSize = 26.sp,
      lineHeight = 35.sp,
    ),
    headlineSmall = TextStyle(
      fontFamily = displayFont,
      fontWeight = FontWeight.SemiBold,
      fontSize = 22.sp,
      lineHeight = 30.sp,
    ),
    titleLarge = TextStyle(
      fontFamily = displayFont,
      fontWeight = FontWeight.SemiBold,
      fontSize = 20.sp,
      lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
      fontFamily = bodyFont,
      fontWeight = FontWeight.SemiBold,
      fontSize = 16.sp,
      lineHeight = 24.sp,
    ),
    titleSmall = TextStyle(
      fontFamily = bodyFont,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      lineHeight = 21.sp,
    ),
    bodyLarge = TextStyle(
      fontFamily = bodyFont,
      fontWeight = FontWeight.Normal,
      fontSize = 16.sp,
      lineHeight = 25.sp,
    ),
    bodyMedium = TextStyle(
      fontFamily = bodyFont,
      fontWeight = FontWeight.Normal,
      fontSize = 14.sp,
      lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
      fontFamily = bodyFont,
      fontWeight = FontWeight.Normal,
      fontSize = 12.sp,
      lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
      fontFamily = bodyFont,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
      fontFamily = bodyFont,
      fontWeight = FontWeight.Medium,
      fontSize = 12.sp,
      lineHeight = 17.sp,
    ),
    labelSmall = TextStyle(
      fontFamily = bodyFont,
      fontWeight = FontWeight.Medium,
      fontSize = 11.sp,
      lineHeight = 16.sp,
    ),
  )
}
