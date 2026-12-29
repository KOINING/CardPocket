package com.koining.cardpocket.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale
import kotlin.math.abs

data class LedgerDraft(
    val type: LedgerType,
    val amount: Double,
    val category: String,
    val date: String,
    val note: String
)

/**
 * AI helpers for non-sensitive everyday tools (Ledger quick entry, anonymized monthly summary,
 * and Wooden Fish milestone zen quotes). Never accesses or sends bank card numbers, passwords, or IDs.
 */
object ToolsAiHelper {

    private val json = Json { ignoreUnknownKeys = true }

    val DEFAULT_EXPENSE_CATEGORIES = listOf("餐饮", "购物", "交通", "日用", "娱乐", "医疗", "住房", "其他")
    val DEFAULT_INCOME_CATEGORIES = listOf("工资", "兼职", "理财", "红包", "其他")

    val LOCAL_ZEN_QUOTES = listOf(
        "心静则风平，慢下来也是一种前进。",
        "放下未发生的事，安住在此刻呼吸。",
        "一呼一吸之间，烦恼已悄悄减半。",
        "不必事事满分，能照顾好自己就很好。",
        "顺境不躁，逆境不馁，自有清风来。",
        "这一刻的平静，是送给自己的礼物。",
        "慢慢走，把今天过得柔软一点。",
        "允许一切发生，也允许自己歇一歇。"
    )

    fun isAiReady(config: AiConfig): Boolean =
        config.enabled &&
            config.baseUrl.isNotBlank() &&
            config.apiKey.isNotBlank() &&
            config.modelName.isNotBlank()

    fun pickLocalZenQuote(seed: Int): String =
        LOCAL_ZEN_QUOTES[abs(seed) % LOCAL_ZEN_QUOTES.size]

    fun sanitizeZenQuote(raw: String): String {
        val cleaned = raw
            .replace("\"", "")
            .replace("“", "")
            .replace("”", "")
            .replace("「", "")
            .replace("」", "")
            .lines()
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            .orEmpty()
        return cleaned.take(40)
    }

    fun parseLedgerDraftJson(
        raw: String,
        defaultDate: String = LocalDate.now().toString(),
        expenseCategories: List<String> = DEFAULT_EXPENSE_CATEGORIES,
        incomeCategories: List<String> = DEFAULT_INCOME_CATEGORIES
    ): LedgerDraft? {
        return runCatching {
            val obj = json.parseToJsonElement(AiChatClient.extractJsonObject(raw)).jsonObject
            val rawType = obj["type"]?.jsonPrimitive?.content?.trim()?.uppercase(Locale.ROOT).orEmpty()
            val type = when {
                rawType == "INCOME" || rawType.contains("收") -> LedgerType.INCOME
                else -> LedgerType.EXPENSE
            }
            val amount = obj["amount"]?.jsonPrimitive?.doubleOrNull
                ?: obj["amount"]?.jsonPrimitive?.content
                    ?.replace(Regex("[^0-9.]"), "")
                    ?.toDoubleOrNull()
                ?: return null
            if (amount <= 0.0 || amount.isNaN() || amount.isInfinite()) return null

            val allowedCategories = if (type == LedgerType.INCOME) incomeCategories else expenseCategories
            val rawCategory = obj["category"]?.jsonPrimitive?.content?.trim().orEmpty()
            val category = when {
                rawCategory in allowedCategories -> rawCategory
                allowedCategories.any { rawCategory.contains(it) || it.contains(rawCategory) && rawCategory.isNotBlank() } ->
                    allowedCategories.first { rawCategory.contains(it) || it.contains(rawCategory) && rawCategory.isNotBlank() }
                else -> allowedCategories.lastOrNull() ?: "其他"
            }

            val rawDate = obj["date"]?.jsonPrimitive?.content?.trim().orEmpty()
            val validDate = runCatching { LocalDate.parse(rawDate).toString() }.getOrElse { defaultDate }
            val note = obj["note"]?.jsonPrimitive?.content?.trim().orEmpty().take(48)

            LedgerDraft(
                type = type,
                amount = amount,
                category = category,
                date = validDate,
                note = note
            )
        }.getOrNull()
    }

    suspend fun parseLedgerEntry(
        config: AiConfig,
        userText: String,
        today: LocalDate = LocalDate.now(),
        expenseCategories: List<String> = DEFAULT_EXPENSE_CATEGORIES,
        incomeCategories: List<String> = DEFAULT_INCOME_CATEGORIES
    ): Result<LedgerDraft> {
        val cleanText = userText.trim()
        if (cleanText.isBlank()) {
            return Result.failure(IllegalArgumentException("请输入一句消费或收入描述"))
        }
        val systemPrompt = """
            你是极简记账助手。把用户一句话解析为严格 JSON 对象，不要输出多余文字或 Markdown。
            字段：
            - type: "EXPENSE" 或 "INCOME"
            - amount: 正数金额（数字，不含货币符号）
            - category: 支出只能选 [${expenseCategories.joinToString(",")}]；收入只能选 [${incomeCategories.joinToString(",")}]
            - date: YYYY-MM-DD（未提及时用 $today）
            - note: 简短备注（如商品/商户/支付方式，最多 18 字）
        """.trimIndent()
        val result = AiChatClient.chatCompletion(
            config = config,
            systemInstruction = systemPrompt,
            userPrompt = "今天是 $today。请解析：$cleanText",
            maxTokens = 180
        )
        return result.mapCatching { raw ->
            parseLedgerDraftJson(
                raw = raw,
                defaultDate = today.toString(),
                expenseCategories = expenseCategories,
                incomeCategories = incomeCategories
            ) ?: error("未能识别出有效金额，请换个说法重试")
        }
    }

    suspend fun analyzeMonthlyLedger(
        config: AiConfig,
        yearMonth: YearMonth,
        incomeTotal: Double,
        expenseTotal: Double,
        subMonthlyTotal: Double,
        categoryStats: List<Pair<String, Double>>
    ): Result<String> {
        val catLines = if (categoryStats.isEmpty()) {
            "暂无具体分类明细"
        } else {
            categoryStats.joinToString("；") { (cat, sum) ->
                "$cat ¥${String.format(Locale.CHINA, "%.2f", sum)}"
            }
        }
        val systemPrompt = """
            你是简洁务实的个人财务顾问。只根据用户提供的脱敏汇总数字，给出 3 条以内的简短中文分析与下月建议。
            要求：纯文本、不要 Markdown 标题或加粗符号、语气温和客观、总字数不超过 110 字。
        """.trimIndent()
        val userPrompt = buildString {
            appendLine("月份：${yearMonth.year}年${yearMonth.monthValue}月")
            appendLine("本月记账支出：¥${String.format(Locale.CHINA, "%.2f", expenseTotal)}")
            appendLine("月度固定订阅折算：¥${String.format(Locale.CHINA, "%.2f", subMonthlyTotal)}")
            appendLine("本月收入：¥${String.format(Locale.CHINA, "%.2f", incomeTotal)}")
            appendLine("支出分类汇总：$catLines")
        }
        return AiChatClient.chatCompletion(
            config = config,
            systemInstruction = systemPrompt,
            userPrompt = userPrompt,
            maxTokens = 240
        ).map { text ->
            text.replace("**", "").trim()
        }
    }

    suspend fun generateWoodenFishZenQuote(
        config: AiConfig,
        todayCount: Int,
        totalCount: Int
    ): Result<String> {
        val systemPrompt = """
            你是电子木鱼的禅意寄语生成助手。请写一句简短、温柔、让人放松的现代禅语或解压寄语。
            要求：只输出这一句话本身，不加引号或前后缀，不超过 24 个汉字。
        """.trimIndent()
        val userPrompt = "用户今日已敲击木鱼 $todayCount 次，累计 $totalCount 次，请送上一句此刻的寄语。"
        return AiChatClient.chatCompletion(
            config = config,
            systemInstruction = systemPrompt,
            userPrompt = userPrompt,
            maxTokens = 80
        ).mapCatching { raw ->
            sanitizeZenQuote(raw).ifBlank { pickLocalZenQuote(todayCount + totalCount) }
        }
    }
}
