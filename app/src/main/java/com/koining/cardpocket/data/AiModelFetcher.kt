package com.koining.cardpocket.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

object AiModelFetcher {

    private val json = Json { ignoreUnknownKeys = true }

    fun buildModelsUrl(baseUrl: String): String {
        val trimmed = baseUrl.trim().trimEnd('/')
        return when {
            trimmed.endsWith("/models") -> trimmed
            else -> "$trimmed/models"
        }
    }

    fun parseModelIds(body: String): List<String> {
        val root = json.parseToJsonElement(body).jsonObject
        val ids = LinkedHashSet<String>()

        root["data"]?.jsonArray?.forEach { elem ->
            val obj = runCatching { elem.jsonObject }.getOrNull() ?: return@forEach
            val id = obj["id"]?.jsonPrimitive?.content?.trim()
                ?: obj["name"]?.jsonPrimitive?.content?.trim()?.removePrefix("models/")
            if (!id.isNullOrBlank()) {
                ids.add(id)
            }
        }

        if (ids.isEmpty()) {
            root["models"]?.jsonArray?.forEach { elem ->
                val obj = runCatching { elem.jsonObject }.getOrNull() ?: return@forEach
                val id = obj["id"]?.jsonPrimitive?.content?.trim()
                    ?: obj["name"]?.jsonPrimitive?.content?.trim()?.removePrefix("models/")
                if (!id.isNullOrBlank()) {
                    ids.add(id)
                }
            }
        }

        return ids.toList().sorted()
    }

    data class ConnectionTestResult(
        val latencyMs: Long,
        val modelCount: Int,
        val modelFound: Boolean?,
        val models: List<String> = emptyList()
    )

    suspend fun testConnection(
        baseUrl: String,
        apiKey: String,
        modelName: String
    ): Result<ConnectionTestResult> = withContext(Dispatchers.IO) {
        val startNanos = System.nanoTime()
        fetchModels(baseUrl = baseUrl, apiKey = apiKey).map { models ->
            val latencyMs = ((System.nanoTime() - startNanos) / 1_000_000L).coerceAtLeast(1L)
            val targetModel = modelName.trim()
            val found = if (targetModel.isNotEmpty()) {
                models.any { it.equals(targetModel, ignoreCase = true) }
            } else {
                null
            }
            ConnectionTestResult(
                latencyMs = latencyMs,
                modelCount = models.size,
                modelFound = found,
                models = models
            )
        }
    }

    suspend fun fetchModels(baseUrl: String, apiKey: String): Result<List<String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val cleanUrl = baseUrl.trim()
                val cleanKey = apiKey.trim()
                require(cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
                    "请先填写有效的 API Base URL"
                }
                require(cleanKey.isNotBlank()) {
                    "请先填写 API Key"
                }

                val endpoint = buildModelsUrl(cleanUrl)
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Authorization", "Bearer $cleanKey")
                    if (endpoint.contains("anthropic.com", ignoreCase = true)) {
                        setRequestProperty("x-api-key", cleanKey)
                        setRequestProperty("anthropic-version", "2023-06-01")
                    }
                }

                try {
                    val code = conn.responseCode
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                    if (code !in 200..299) {
                        val hint = body.take(120).replace("\n", " ").trim()
                        throw IllegalStateException("请求失败 ($code)${if (hint.isNotEmpty()) "：$hint" else ""}")
                    }
                    val models = parseModelIds(body)
                    if (models.isEmpty()) {
                        throw IllegalStateException("接口未返回可用模型列表")
                    }
                    models
                } finally {
                    conn.disconnect()
                }
            }
        }
}
