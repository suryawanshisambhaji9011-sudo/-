package com.example.data.update

import com.example.domain.model.RemoteAppVersionManifest
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

interface AppUpdateChecker {
  suspend fun fetchLatestVersionManifest(): RemoteAppVersionManifest?
}

class GitHubAppUpdateChecker(
  private val versionCheckUrl: String = DEFAULT_VERSION_CHECK_URL,
  private val json: Json = Json { ignoreUnknownKeys = true },
) : AppUpdateChecker {

  override suspend fun fetchLatestVersionManifest(): RemoteAppVersionManifest? =
    withContext(Dispatchers.IO) {
      runCatching {
        val connection = (URL(versionCheckUrl).openConnection() as HttpURLConnection).apply {
          requestMethod = "GET"
          connectTimeout = 4_000
          readTimeout = 4_000
          setRequestProperty("Accept", "application/json")
          setRequestProperty("Cache-Control", "no-cache")
        }
        try {
          if (connection.responseCode !in 200..299) {
            return@runCatching null
          }
          val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
          if (body.isBlank()) return@runCatching null
          json.decodeFromString<RemoteAppVersionManifest>(body)
        } finally {
          connection.disconnect()
        }
      }.getOrNull()
    }

  companion object {
    const val DEFAULT_VERSION_CHECK_URL =
      "https://raw.githubusercontent.com/suryawanshisambhaji9011-sudo/-/main/version.json"
  }
}
