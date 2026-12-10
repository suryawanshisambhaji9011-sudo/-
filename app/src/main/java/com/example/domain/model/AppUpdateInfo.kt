package com.example.domain.model

import com.example.data.model.AppLanguage
import kotlinx.serialization.Serializable

@Serializable
data class RemoteAppVersionManifest(
  val latestVersionCode: Int = 0,
  val latestVersionName: String = "",
  val apkDownloadUrl: String = "",
  val releaseNotesMr: String = "",
  val releaseNotesHi: String = "",
  val releaseNotesEn: String = "",
  val isForceUpdate: Boolean = false,
)

data class AppUpdateInfo(
  val latestVersionCode: Int,
  val latestVersionName: String,
  val apkDownloadUrl: String,
  val releaseNotesMr: String,
  val releaseNotesHi: String,
  val releaseNotesEn: String,
  val isForceUpdate: Boolean,
) {
  fun localizedReleaseNotes(language: AppLanguage): String =
    when (language) {
      AppLanguage.MARATHI -> releaseNotesMr.ifBlank { releaseNotesEn }
      AppLanguage.HINDI -> releaseNotesHi.ifBlank { releaseNotesMr.ifBlank { releaseNotesEn } }
      AppLanguage.ENGLISH -> releaseNotesEn.ifBlank { releaseNotesMr }
    }
}

enum class UpdateCheckStatus {
  NONE,
  UP_TO_DATE,
  FAILED,
}

object AppUpdateEvaluator {
  fun evaluate(
    manifest: RemoteAppVersionManifest,
    currentVersionCode: Int,
    snoozedVersionCode: Int,
    ignoreSnooze: Boolean = false,
  ): AppUpdateInfo? {
    if (manifest.latestVersionCode <= currentVersionCode) return null
    val trimmedUrl = manifest.apkDownloadUrl.trim()
    if (!trimmedUrl.startsWith("https://")) return null
    if (!ignoreSnooze && !manifest.isForceUpdate && manifest.latestVersionCode <= snoozedVersionCode) {
      return null
    }
    return AppUpdateInfo(
      latestVersionCode = manifest.latestVersionCode,
      latestVersionName = manifest.latestVersionName.ifBlank { manifest.latestVersionCode.toString() },
      apkDownloadUrl = trimmedUrl,
      releaseNotesMr = manifest.releaseNotesMr.trim(),
      releaseNotesHi = manifest.releaseNotesHi.trim(),
      releaseNotesEn = manifest.releaseNotesEn.trim(),
      isForceUpdate = manifest.isForceUpdate,
    )
  }
}
