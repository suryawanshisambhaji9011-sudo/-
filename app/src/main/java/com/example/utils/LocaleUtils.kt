package com.example.utils

import android.content.Context
import android.content.res.Configuration
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import java.util.Locale

fun Context.createLocalizedContext(language: AppLanguage): Context {
  val locale = Locale.forLanguageTag(language.code)
  val config = Configuration(resources.configuration)
  config.setLocale(locale)
  config.setLayoutDirection(locale)
  return createConfigurationContext(config)
}

object AppMetadata {
  val versionName: String
    get() = BuildConfig.VERSION_NAME

  val versionCode: Int
    get() = BuildConfig.VERSION_CODE
}
