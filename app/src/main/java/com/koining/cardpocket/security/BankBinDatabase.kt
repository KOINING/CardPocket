package com.koining.cardpocket.security

import com.koining.cardpocket.data.CardColorTheme

data class BankBinInfo(
    val bankName: String,
    val cardNetwork: String,
    val cardCategory: String,
    val suggestedTheme: CardColorTheme
)

/**
 * Pure offline bank card BIN (first 6 digits) & card network recognition database.
 * Automatically identifies major Chinese & international banks, card network, category, and card theme.
 */
object BankBinDatabase {

    private data class BinEntry(
        val prefix: String,
        val bankName: String,
        val cardCategory: String,
        val theme: CardColorTheme
    )

    private val entries = listOf(
        // 招商银行
        BinEntry("621483", "招商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621485", "招商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622588", "招商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622575", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622576", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("439225", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("518710", "招商银行", "信用卡", CardColorTheme.CRIMSON),

        // 中国工商银行
        BinEntry("622202", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622208", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621226", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622200", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622230", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622235", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("427020", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),

        // 中国建设银行
        BinEntry("621700", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622700", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("436742", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622166", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("625362", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("532450", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),

        // 中国银行
        BinEntry("621661", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621660", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("456351", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("625908", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("518378", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),

        // 中国农业银行
        BinEntry("622848", "中国农业银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622845", "中国农业银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622821", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("625996", "中国农业银行", "信用卡", CardColorTheme.EMERALD),

        // 交通银行
        BinEntry("622260", "交通银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622262", "交通银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622252", "交通银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622253", "交通银行", "信用卡", CardColorTheme.SAPPHIRE),

        // 中国邮政储蓄银行
        BinEntry("621799", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622150", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622188", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622810", "中国邮政储蓄银行", "信用卡", CardColorTheme.EMERALD),

        // 平安银行
        BinEntry("621626", "平安银行", "储蓄卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622155", "平安银行", "信用卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622156", "平安银行", "信用卡", CardColorTheme.AMBER_GOLD),

        // 中信银行
        BinEntry("621771", "中信银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622690", "中信银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622918", "中信银行", "信用卡", CardColorTheme.OBSIDIAN),

        // 光大银行
        BinEntry("622660", "中国光大银行", "储蓄卡", CardColorTheme.AURORA_PURPLE),
        BinEntry("622656", "中国光大银行", "信用卡", CardColorTheme.AURORA_PURPLE),

        // 浦发银行
        BinEntry("622516", "浦发银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622521", "浦发银行", "信用卡", CardColorTheme.SAPPHIRE),

        // 民生银行
        BinEntry("622622", "中国民生银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622600", "中国民生银行", "信用卡", CardColorTheme.EMERALD),

        // 兴业银行
        BinEntry("622909", "兴业银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622901", "兴业银行", "信用卡", CardColorTheme.SAPPHIRE),

        // 广发银行
        BinEntry("622568", "广发银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622556", "广发银行", "信用卡", CardColorTheme.CRIMSON)
    )

    fun detectNetwork(digits: String): String = when {
        digits.startsWith("62") -> "银联"
        digits.startsWith("4") -> "Visa"
        digits.startsWith("51") || digits.startsWith("52") ||
            digits.startsWith("53") || digits.startsWith("54") ||
            digits.startsWith("55") ||
            (digits.length >= 4 && digits.take(4).toIntOrNull() in 2221..2720) -> "Mastercard"
        digits.startsWith("34") || digits.startsWith("37") -> "American Express"
        digits.startsWith("35") -> "JCB"
        else -> ""
    }

    fun lookup(rawCardNumber: String): BankBinInfo? {
        val digits = PasswordUtils.normalizeCardNumber(rawCardNumber)
        if (digits.length < 6) return null
        val prefix6 = digits.take(6)
        val network = detectNetwork(digits)

        val matched = entries.firstOrNull { it.prefix == prefix6 }
        if (matched != null) {
            return BankBinInfo(
                bankName = matched.bankName,
                cardNetwork = network,
                cardCategory = matched.cardCategory,
                suggestedTheme = matched.theme
            )
        }

        // Fallback to card network recognition when exact 6-digit BIN is not in table
        if (network.isNotEmpty()) {
            val fallbackTheme = when (network) {
                "Visa" -> CardColorTheme.SAPPHIRE
                "Mastercard" -> CardColorTheme.AMBER_GOLD
                "American Express" -> CardColorTheme.OBSIDIAN
                else -> CardColorTheme.SAPPHIRE
            }
            return BankBinInfo(
                bankName = "",
                cardNetwork = network,
                cardCategory = if (network == "银联") "储蓄卡" else "信用卡",
                suggestedTheme = fallbackTheme
            )
        }

        return null
    }
}
