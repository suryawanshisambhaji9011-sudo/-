package com.example.data.model

data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val language: AppLanguage = AppLanguage.MARATHI,
  val snoozedUpdateVersionCode: Int = 0,
  val lastSignedInUid: String = "",
)
