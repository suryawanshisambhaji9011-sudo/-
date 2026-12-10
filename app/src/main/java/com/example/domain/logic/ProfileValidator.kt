package com.example.domain.logic

enum class ProfileValidationError {
  FULL_NAME_REQUIRED,
  FULL_NAME_TOO_LONG,
  USERNAME_INVALID_FORMAT,
  TARGET_EXAM_TOO_LONG,
  DISTRICT_TOO_LONG,
  BIO_TOO_LONG,
  PHOTO_TOO_LARGE,
}

data class ProfileValidationResult(
  val isValid: Boolean,
  val error: ProfileValidationError? = null,
)

object ProfileValidator {
  const val MAX_FULL_NAME = 80
  const val MIN_USERNAME = 3
  const val MAX_USERNAME = 24
  const val MAX_EMAIL = 120
  const val MAX_TARGET_EXAM = 80
  const val MAX_DISTRICT = 60
  const val MAX_BIO = 240
  const val MAX_PHOTO_BASE64 = 120_000

  private val USERNAME_REGEX = Regex("^[a-z0-9_]{3,24}$")

  fun normalizeUsername(raw: String): String =
    raw.trim().removePrefix("@").lowercase()

  fun isValidOptionalUsername(raw: String): Boolean {
    val normalized = normalizeUsername(raw)
    return normalized.isEmpty() || USERNAME_REGEX.matches(normalized)
  }

  fun isValidRequiredUsername(raw: String): Boolean {
    val normalized = normalizeUsername(raw)
    return USERNAME_REGEX.matches(normalized)
  }

  fun validate(
    fullName: String,
    rawUsername: String,
    targetExam: String,
    district: String,
    bio: String,
    photoBase64: String,
    requireUsername: Boolean = true,
  ): ProfileValidationResult {
    val trimmedName = fullName.trim()
    if (trimmedName.isEmpty()) {
      return ProfileValidationResult(false, ProfileValidationError.FULL_NAME_REQUIRED)
    }
    if (trimmedName.length > MAX_FULL_NAME) {
      return ProfileValidationResult(false, ProfileValidationError.FULL_NAME_TOO_LONG)
    }

    val normalizedUsername = normalizeUsername(rawUsername)
    val usernameValid = if (requireUsername) {
      USERNAME_REGEX.matches(normalizedUsername)
    } else {
      normalizedUsername.isEmpty() || USERNAME_REGEX.matches(normalizedUsername)
    }
    if (!usernameValid) {
      return ProfileValidationResult(false, ProfileValidationError.USERNAME_INVALID_FORMAT)
    }

    if (targetExam.trim().length > MAX_TARGET_EXAM) {
      return ProfileValidationResult(false, ProfileValidationError.TARGET_EXAM_TOO_LONG)
    }
    if (district.trim().length > MAX_DISTRICT) {
      return ProfileValidationResult(false, ProfileValidationError.DISTRICT_TOO_LONG)
    }
    if (bio.trim().length > MAX_BIO) {
      return ProfileValidationResult(false, ProfileValidationError.BIO_TOO_LONG)
    }
    if (photoBase64.length > MAX_PHOTO_BASE64) {
      return ProfileValidationResult(false, ProfileValidationError.PHOTO_TOO_LARGE)
    }

    return ProfileValidationResult(true, null)
  }
}
