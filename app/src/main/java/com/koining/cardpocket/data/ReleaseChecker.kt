package com.koining.cardpocket.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseCheckResult(
    val latestVersion: String?,
    val hasUpdate: Boolean,
    val releaseUrl: String
)

/**
 * Lightweight, privacy-clean checker against the public GitHub Release metadata endpoint.
 * Never sends any device or vault data — only performs an anonymous GET request on user tap.
 */
object ReleaseChecker {
    private val json = Json { ignoreUnknownKeys = true }
    const val LATEST_RELEASE_API =
        "https://api.github.com/repos/KOINING/CardPocket/releases/tags/latest-debug"
    const val LATEST_RELEASE_URL =
        "https://github.com/KOINING/CardPocket/releases/tag/latest-debug"

    fun extractVersionTag(text: String): String? {
        val match = Regex("""v?(\d+\.\d+\.\d+)""").find(text)
        return match?.groupValues?.getOrNull(1)
    }

    fun compareSemVer(a: String, b: String): Int {
        val pa = a.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val pb = b.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(pa.size, pb.size)
        for (i in 0 until maxLen) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    fun parseReleaseJson(raw: String, currentVersion: String): ReleaseCheckResult {
        val obj = json.parseToJsonElement(raw).jsonObject
        val name = obj["name"]?.jsonPrimitive?.content.orEmpty()
        val body = obj["body"]?.jsonPrimitive?.content.orEmpty()
        val htmlUrl = obj["html_url"]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
            ?: LATEST_RELEASE_URL
        val found = extractVersionTag(name) ?: extractVersionTag(body)
        val hasUpdate = found != null && compareSemVer(found, currentVersion) > 0
        return ReleaseCheckResult(
            latestVersion = found,
            hasUpdate = hasUpdate,
            releaseUrl = htmlUrl
        )
    }

    suspend fun checkLatestRelease(currentVersion: String): Result<ReleaseCheckResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 10_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "CardPocket-Android")
                }
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        throw IllegalStateException("检查失败（HTTP $code）")
                    }
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    parseReleaseJson(body, currentVersion)
                } finally {
                    conn.disconnect()
                }
            }
        }
}
