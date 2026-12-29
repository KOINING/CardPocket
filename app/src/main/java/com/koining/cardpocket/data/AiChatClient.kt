package com.koining.cardpocket.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URL

data class GeneratedFortune(
    val level: String,
    val title: String,
    val quote: String,
    val goodFor: String,
    val avoid: String
)

/**
 * Minimal zero-dependency AI chat client using HttpURLConnection.
 * Supports OpenAI-compatible (/chat/completions) and Anthropic native (/messages) APIs.
 * Only sends explicitly requested prompts — never touches vault secrets or card data.
 */
object AiChatClient {

    private val json = Json { ignoreUnknownKeys = true }

    fun isAnthropicEndpoint(baseUrl: String): Boolean =
        baseUrl.contains("anthropic.com", ignoreCase = true)

    fun buildChatUrl(baseUrl: String, isAnthropic: Boolean = isAnthropicEndpoint(baseUrl)): String {
        val trimmed = baseUrl.trim().trimEnd('/')
        return if (isAnthropic) {
            when {
                trimmed.endsWith("/messages") -> trimmed
                else -> "$trimmed/messages"
            }
        } else {
            when {
                trimmed.endsWith("/chat/completions") -> trimmed
                else -> "$trimmed/chat/completions"
            }
        }
    }

    fun extractJsonObject(raw: String): String {
        val withoutThink = raw
            .replace(Regex("<think>.*?</think>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
        val stripped = withoutThink
            .replace(Regex("```json\\s*", RegexOption.IGNORE_CASE), "")
            .replace("```", "")
            .trim()
        val start = stripped.indexOf('{')
        val end = stripped.lastIndexOf('}')
        return if (start >= 0 && end > start) stripped.substring(start, end + 1) else stripped
    }

    private fun readFieldAsText(obj: kotlinx.serialization.json.JsonObject, vararg keys: String): String {
        for (key in keys) {
            val el = obj[key] ?: continue
            val text = when (el) {
                is kotlinx.serialization.json.JsonPrimitive -> el.content
                is kotlinx.serialization.json.JsonArray -> el.mapNotNull {
                    (it as? kotlinx.serialization.json.JsonPrimitive)?.content?.trim()
                }.filter { it.isNotEmpty() }.joinToString("、")
                else -> ""
            }.trim()
            if (text.isNotEmpty()) return text
        }
        return ""
    }

    fun parseFortuneJson(raw: String): GeneratedFortune? {
        return runCatching {
            val obj = json.parseToJsonElement(extractJsonObject(raw)).jsonObject
            val level = readFieldAsText(obj, "level", "grade", "签级")
            val title = readFieldAsText(obj, "title", "name", "签题")
            val quote = readFieldAsText(obj, "quote", "content", "text", "签语")
                .trim('「', '」', '"', '“', '”', ' ')
            val goodFor = readFieldAsText(obj, "goodFor", "good_for", "good", "yi", "宜")
            val avoid = readFieldAsText(obj, "avoid", "bad", "ji", "忌")
            if (level.isBlank() || title.isBlank() || quote.isBlank()) {
                null
            } else {
                GeneratedFortune(
                    level = level.take(6),
                    title = title.take(8),
                    quote = quote.take(60),
                    goodFor = goodFor.ifBlank { "保持从容、专注当下" }.take(36),
                    avoid = avoid.ifBlank { "过度焦虑、匆忙决定" }.take(36)
                )
            }
        }.getOrNull()
    }

    suspend fun chatCompletion(
        config: AiConfig,
        systemInstruction: String,
        userPrompt: String,
        maxTokens: Int = 400
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = config.baseUrl.trim()
            val cleanKey = config.apiKey.trim()
            val cleanModel = config.modelName.trim()
            require(cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
                "请先在 AI 设置中填写有效的 Base URL"
            }
            require(cleanKey.isNotBlank()) { "请先在 AI 设置中填写 API Key" }
            require(cleanModel.isNotBlank()) { "请先在 AI 设置中选择模型" }

            val anthropic = isAnthropicEndpoint(cleanUrl)
            val endpoint = buildChatUrl(cleanUrl, anthropic)
            val maxTemp = if (anthropic) 1.0f else 2.0f
            val temp = config.temperature.coerceIn(0f, maxTemp).toDouble()

            val combinedSystem = listOfNotNull(
                config.systemPrompt.trim().takeIf { it.isNotBlank() },
                systemInstruction.trim().takeIf { it.isNotBlank() }
            ).joinToString("\n\n")

            val payload = if (anthropic) {
                buildJsonObject {
                    put("model", cleanModel)
                    put("max_tokens", maxTokens)
                    put("temperature", temp)
                    if (combinedSystem.isNotBlank()) {
                        put("system", combinedSystem)
                    }
                    put(
                        "messages",
                        buildJsonArray {
                            add(
                                buildJsonObject {
                                    put("role", "user")
                                    put("content", userPrompt)
                                }
                            )
                        }
                    )
                }.toString()
            } else {
                buildJsonObject {
                    put("model", cleanModel)
                    put("temperature", temp)
                    put("max_tokens", maxTokens)
                    put(
                        "messages",
                        buildJsonArray {
                            if (combinedSystem.isNotBlank()) {
                                add(
                                    buildJsonObject {
                                        put("role", "system")
                                        put("content", combinedSystem)
                                    }
                                )
                            }
                            add(
                                buildJsonObject {
                                    put("role", "user")
                                    put("content", userPrompt)
                                }
                            )
                        }
                    )
                }.toString()
            }

            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 12_000
                readTimeout = 25_000
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                if (anthropic) {
                    setRequestProperty("x-api-key", cleanKey)
                    setRequestProperty("anthropic-version", "2023-06-01")
                } else {
                    setRequestProperty("Authorization", "Bearer $cleanKey")
                }
            }

            try {
                conn.outputStream.use { os ->
                    os.write(payload.toByteArray(Charsets.UTF_8))
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) {
                    throw IllegalStateException(friendlyHttpError(code, body))
                }
                val root = json.parseToJsonElement(body).jsonObject
                val reply = if (anthropic) {
                    root["content"]?.jsonArray?.firstOrNull()?.jsonObject?.get("text")?.jsonPrimitive?.content
                } else {
                    root["choices"]?.jsonArray?.firstOrNull()?.jsonObject
                        ?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content
                }
                reply?.trim()?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("模型未返回有效内容")
            } finally {
                conn.disconnect()
            }
        }.recoverCatching { err ->
            throw IllegalStateException(friendlyExceptionMessage(err), err)
        }
    }

    fun friendlyHttpError(code: Int, rawBody: String = ""): String {
        val hint = rawBody.take(100).replace("\n", " ").trim()
        return when (code) {
            401, 403 -> "API Key 无效或无权限（HTTP $code），请检查 AI 设置"
            404 -> "接口地址或模型不存在（HTTP 404），请确认 Base URL 与模型名"
            429 -> "请求过于频繁或额度不足（HTTP 429），请稍后再试"
            in 500..599 -> "AI 服务商暂时异常（HTTP $code），请稍后重试"
            else -> "请求失败（HTTP $code）${if (hint.isNotEmpty()) "：$hint" else ""}"
        }
    }

    fun friendlyExceptionMessage(err: Throwable): String {
        val msg = err.message.orEmpty()
        return when {
            err is java.net.SocketTimeoutException -> "连接超时，请检查网络或代理设置后重试"
            err is java.net.UnknownHostException -> "无法解析服务商域名，请检查 Base URL 与网络连接"
            err is javax.net.ssl.SSLException -> "SSL 安全连接失败，请确认接口地址正确"
            err is java.net.ConnectException -> "无法连接到接口地址，请检查网络或服务是否可达"
            msg.isNotBlank() -> msg
            else -> "请求失败，请稍后重试"
        }
    }

    suspend fun generateDailyFortune(
        config: AiConfig,
        dateLabel: String,
        dayOfWeekLabel: String
    ): Result<GeneratedFortune> {
        val system = """
            你是一位克制、温柔、生活化的每日签文作者。
            请只返回一段严格 JSON 对象，不要附加任何解释或 Markdown 代码块，字段如下：
            {"level":"上上签/上签/顺心签/中上签 之一","title":"4字签题","quote":"一句温柔有节奏感、不陈词滥调、不加引号或「」的签语（12~26字）","goodFor":"1~2件具体宜做的日常小事，顿号分隔","avoid":"1件具体忌做的小事"}
        """.trimIndent()
        val prompt = "今天是 $dateLabel（$dayOfWeekLabel），请为我生成一张今日签文。"
        return chatCompletion(config, system, prompt, maxTokens = 600).mapCatching { text ->
            parseFortuneJson(text) ?: throw IllegalStateException("签文格式解析失败")
        }
    }

    suspend fun interpretFortune(
        config: AiConfig,
        fortune: GeneratedFortune,
        dateLabel: String,
        userQuestion: String
    ): Result<String> {
        val system = """
            你是一位温暖、务实、不灌鸡汤的解签伙伴。
            请用简体中文、纯文本（不要用 Markdown 标题或星号加粗）回复，字数控制在 60~120 字，给出 1~2 条具体可落地的今日小建议。
        """.trimIndent()
        val q = userQuestion.trim()
        val prompt = buildString {
            appendLine("日期：$dateLabel")
            appendLine("签级：${fortune.level}")
            appendLine("签题：${fortune.title}")
            appendLine("签语：${fortune.quote}")
            appendLine("宜：${fortune.goodFor}｜忌：${fortune.avoid}")
            if (q.isNotEmpty()) {
                appendLine("我当下想问：$q")
            } else {
                appendLine("请帮我解读这张签，并给今天一点实用的小建议。")
            }
        }
        return chatCompletion(config, system, prompt, maxTokens = 500)
    }
}
