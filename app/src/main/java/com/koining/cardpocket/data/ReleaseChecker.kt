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

    fun parseReleaseHtml(html: String, currentVersion: String): ReleaseCheckResult {
        val titleMatch = Regex("""<title[^>]*>([^<]+)</title>""", RegexOption.IGNORE_CASE).find(html)
        val titleText = titleMatch?.groupValues?.getOrNull(1).orEmpty()
        val found = extractVersionTag(titleText)
        val hasUpdate = found != null && compareSemVer(found, currentVersion) > 0
        return ReleaseCheckResult(
            latestVersion = found,
            hasUpdate = hasUpdate,
            releaseUrl = LATEST_RELEASE_URL
        )
    }

    private fun fetchLatestReleaseViaHtml(currentVersion: String): ReleaseCheckResult {
        val conn = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 8_000
            readTimeout = 10_000
            setRequestProperty("Accept", "text/html")
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android) CardPocket")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException(friendlyHttpError(code))
            }
            val html = conn.inputStream.bufferedReader().use { reader ->
                val buf = CharArray(8192)
                val sb = StringBuilder()
                var read: Int
                while (reader.read(buf).also { read = it } != -1) {
                    sb.append(buf, 0, read)
                    // Stop reading as soon as </title> is found to save bandwidth and time
                    if (sb.contains("</title>", ignoreCase = true) || sb.length >= 65_536) break
                }
                sb.toString()
            }
            val result = parseReleaseHtml(html, currentVersion)
            if (result.latestVersion == null) {
                throw IllegalStateException("暂未获取到版本信息，请点击上方按钮前往查看")
            }
            return result
        } finally {
            conn.disconnect()
        }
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
                    if (code == 403 || code == 429) {
                        return@runCatching fetchLatestReleaseViaHtml(currentVersion)
                    }
                    if (code !in 200..299) {
                        throw IllegalStateException(friendlyHttpError(code))
                    }
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    parseReleaseJson(body, currentVersion)
                } finally {
                    conn.disconnect()
                }
            }.recoverCatching { err ->
                throw IllegalStateException(friendlyExceptionMessage(err), err)
            }
        }

    fun friendlyHttpError(code: Int): String = when (code) {
        403, 429 -> "检查更新过于频繁，请稍后再试或直接点击上方查看"
        404 -> "暂未获取到版本信息，请点击上方按钮前往查看"
        in 500..599 -> "更新服务暂时不可用，请稍后再试"
        else -> "暂时无法检查更新，请点击上方按钮前往查看"
    }

    fun friendlyExceptionMessage(err: Throwable): String = when (err) {
        is java.net.SocketTimeoutException -> "检查超时，请检查网络连接后重试"
        is java.net.UnknownHostException,
        is java.net.ConnectException,
        is javax.net.ssl.SSLException -> "无法连接更新服务，请检查网络后重试"
        else -> err.message?.takeIf { it.isNotBlank() && !it.contains("HTTP") }
            ?: "暂时无法检查更新，请点击上方按钮前往查看"
    }
}
