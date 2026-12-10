package com.example

import com.example.domain.model.AppUpdateEvaluator
import com.example.domain.model.RemoteAppVersionManifest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AppUpdateEvaluatorTest {

  private val testJson = Json { ignoreUnknownKeys = true }

  private fun sampleManifest(
    versionCode: Int = 3,
    isForceUpdate: Boolean = false,
    url: String = "https://github.com/suryawanshisambhaji9011-sudo/-/releases/download/latest/app-debug.apk",
  ) = RemoteAppVersionManifest(
    latestVersionCode = versionCode,
    latestVersionName = "1.2",
    apkDownloadUrl = url,
    releaseNotesMr = "नवीन प्रश्न",
    releaseNotesHi = "नए प्रश्न",
    releaseNotesEn = "New questions",
    isForceUpdate = isForceUpdate,
  )

  @Test
  fun `returns update info when remote versionCode is higher than current`() {
    val result = AppUpdateEvaluator.evaluate(
      manifest = sampleManifest(versionCode = 3),
      currentVersionCode = 2,
      snoozedVersionCode = 0,
    )
    assertNotNull(result)
    assertEquals(3, result?.latestVersionCode)
    assertEquals("1.2", result?.latestVersionName)
  }

  @Test
  fun `returns null when current app is already up to date`() {
    val result = AppUpdateEvaluator.evaluate(
      manifest = sampleManifest(versionCode = 2),
      currentVersionCode = 2,
      snoozedVersionCode = 0,
    )
    assertNull(result)
  }

  @Test
  fun `snoozed Update Later suppresses prompt until newer version or manual check or force update`() {
    val suppressed = AppUpdateEvaluator.evaluate(
      manifest = sampleManifest(versionCode = 3),
      currentVersionCode = 2,
      snoozedVersionCode = 3,
      ignoreSnooze = false,
    )
    assertNull(suppressed)

    val manualCheck = AppUpdateEvaluator.evaluate(
      manifest = sampleManifest(versionCode = 3),
      currentVersionCode = 2,
      snoozedVersionCode = 3,
      ignoreSnooze = true,
    )
    assertNotNull(manualCheck)

    val forcedUpdate = AppUpdateEvaluator.evaluate(
      manifest = sampleManifest(versionCode = 3, isForceUpdate = true),
      currentVersionCode = 2,
      snoozedVersionCode = 3,
      ignoreSnooze = false,
    )
    assertNotNull(forcedUpdate)

    val newerVersion = AppUpdateEvaluator.evaluate(
      manifest = sampleManifest(versionCode = 4),
      currentVersionCode = 2,
      snoozedVersionCode = 3,
      ignoreSnooze = false,
    )
    assertNotNull(newerVersion)
  }

  @Test
  fun `rejects insecure non-https apk download urls and parses json cleanly`() {
    val httpRejected = AppUpdateEvaluator.evaluate(
      manifest = sampleManifest(url = "http://example.com/app.apk"),
      currentVersionCode = 1,
      snoozedVersionCode = 0,
    )
    assertNull(httpRejected)

    val rawJson = """
      {
        "latestVersionCode": 2,
        "latestVersionName": "1.1",
        "apkDownloadUrl": "https://github.com/suryawanshisambhaji9011-sudo/-/releases/download/latest/app-debug.apk",
        "releaseNotesMr": "मराठी टीप",
        "releaseNotesHi": "हिंदी नोट",
        "releaseNotesEn": "English note",
        "isForceUpdate": false,
        "extraField": true
      }
    """.trimIndent()
    val parsed = testJson.decodeFromString<RemoteAppVersionManifest>(rawJson)
    assertEquals(2, parsed.latestVersionCode)
    assertEquals("1.1", parsed.latestVersionName)
  }
}
