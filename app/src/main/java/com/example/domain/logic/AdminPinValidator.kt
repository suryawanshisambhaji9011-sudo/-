package com.example.domain.logic

import java.security.MessageDigest

object AdminPinValidator {
  private const val EXPECTED_PIN_SHA256 =
    "ed946f65d2c785d90e827c5ffd879ce3b49c68d4c88013074176a7e73bc58bcf"

  fun verifyPin(inputPin: String): Boolean {
    if (inputPin.length != 4 || !inputPin.all { it.isDigit() }) {
      return false
    }
    val digest = MessageDigest.getInstance("SHA-256").digest(inputPin.toByteArray(Charsets.UTF_8))
    val actualHash = digest.joinToString(separator = "") { "%02x".format(it) }
    return MessageDigest.isEqual(
      actualHash.toByteArray(Charsets.UTF_8),
      EXPECTED_PIN_SHA256.toByteArray(Charsets.UTF_8),
    )
  }
}
