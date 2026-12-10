package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.ui.graphics.vector.ImageVector

fun subjectIconForKey(iconKey: String): ImageVector =
  when (iconKey) {
    "language" -> Icons.Rounded.Translate
    "public" -> Icons.Rounded.Public
    "calculate" -> Icons.Rounded.Calculate
    "menu_book" -> Icons.AutoMirrored.Rounded.MenuBook
    "newspaper" -> Icons.Rounded.Newspaper
    else -> Icons.Rounded.School
  }
