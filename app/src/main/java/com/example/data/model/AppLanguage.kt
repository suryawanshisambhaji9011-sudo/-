package com.example.data.model

enum class AppLanguage(val code: String) {
  MARATHI("mr"),
  HINDI("hi"),
  ENGLISH("en");

  companion object {
    fun fromCode(code: String?): AppLanguage =
      entries.firstOrNull { it.code == code } ?: MARATHI
  }
}
