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
        // 招商银行 (Crimson)
        BinEntry("621483", "招商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621485", "招商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621486", "招商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622588", "招商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622580", "招商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622609", "招商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622575", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622576", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622577", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622578", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622579", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("625802", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("625803", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("439225", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("439226", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("518710", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("528931", "招商银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("552534", "招商银行", "信用卡", CardColorTheme.CRIMSON),

        // 中国工商银行 (Crimson debit / Obsidian credit)
        BinEntry("622200", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622202", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622203", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622204", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622205", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622206", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622207", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622208", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622209", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621225", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621226", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621288", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621558", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621559", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621721", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621722", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621723", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621281", "中国工商银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622230", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622231", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622232", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622235", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622237", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622239", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("625964", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("625965", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("427020", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("427030", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("530980", "中国工商银行", "信用卡", CardColorTheme.OBSIDIAN),

        // 中国建设银行 (Sapphire)
        BinEntry("621700", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622700", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("621284", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("621467", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("621466", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622280", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("623668", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("436742", "中国建设银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622166", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622168", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622708", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("625362", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("625363", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("625960", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("532450", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("436745", "中国建设银行", "信用卡", CardColorTheme.SAPPHIRE),

        // 中国银行 (Obsidian)
        BinEntry("621660", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621661", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621662", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621663", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621665", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621667", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621668", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621669", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621785", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621786", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621787", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621788", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621789", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("621790", "中国银行", "储蓄卡", CardColorTheme.OBSIDIAN),
        BinEntry("622752", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622753", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622755", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622756", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622757", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622758", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622759", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("622760", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("625908", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("625909", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("456351", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),
        BinEntry("518378", "中国银行", "信用卡", CardColorTheme.OBSIDIAN),

        // 中国农业银行 (Emerald)
        BinEntry("622845", "中国农业银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622846", "中国农业银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622848", "中国农业银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622849", "中国农业银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("621282", "中国农业银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("621336", "中国农业银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("621619", "中国农业银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622821", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622822", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622823", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622824", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622825", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622826", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622836", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("625996", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("625997", "中国农业银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("625998", "中国农业银行", "信用卡", CardColorTheme.EMERALD),

        // 交通银行 (Sapphire)
        BinEntry("622260", "交通银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622261", "交通银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622262", "交通银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("621436", "交通银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("621002", "交通银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622250", "交通银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622251", "交通银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622252", "交通银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622253", "交通银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622254", "交通银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622258", "交通银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622259", "交通银行", "信用卡", CardColorTheme.SAPPHIRE),

        // 中国邮政储蓄银行 (Emerald)
        BinEntry("621797", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("621798", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("621799", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("621095", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("621096", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("621098", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622150", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622151", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622188", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622181", "中国邮政储蓄银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622810", "中国邮政储蓄银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622811", "中国邮政储蓄银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622812", "中国邮政储蓄银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("625919", "中国邮政储蓄银行", "信用卡", CardColorTheme.EMERALD),

        // 平安银行 (Amber Gold)
        BinEntry("621626", "平安银行", "储蓄卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622986", "平安银行", "储蓄卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622989", "平安银行", "储蓄卡", CardColorTheme.AMBER_GOLD),
        BinEntry("623058", "平安银行", "储蓄卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622155", "平安银行", "信用卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622156", "平安银行", "信用卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622157", "平安银行", "信用卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622298", "平安银行", "信用卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622518", "平安银行", "信用卡", CardColorTheme.AMBER_GOLD),

        // 中信银行 (Crimson / Obsidian)
        BinEntry("621771", "中信银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621767", "中信银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621768", "中信银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622690", "中信银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622691", "中信银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622692", "中信银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622696", "中信银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622698", "中信银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622918", "中信银行", "信用卡", CardColorTheme.OBSIDIAN),

        // 中国光大银行 (Aurora Purple)
        BinEntry("622660", "中国光大银行", "储蓄卡", CardColorTheme.AURORA_PURPLE),
        BinEntry("622662", "中国光大银行", "储蓄卡", CardColorTheme.AURORA_PURPLE),
        BinEntry("622663", "中国光大银行", "储蓄卡", CardColorTheme.AURORA_PURPLE),
        BinEntry("622656", "中国光大银行", "信用卡", CardColorTheme.AURORA_PURPLE),
        BinEntry("622655", "中国光大银行", "信用卡", CardColorTheme.AURORA_PURPLE),
        BinEntry("622658", "中国光大银行", "信用卡", CardColorTheme.AURORA_PURPLE),
        BinEntry("625977", "中国光大银行", "信用卡", CardColorTheme.AURORA_PURPLE),

        // 浦发银行 (Sapphire)
        BinEntry("622516", "浦发银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622517", "浦发银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("621792", "浦发银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622521", "浦发银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622522", "浦发银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622523", "浦发银行", "信用卡", CardColorTheme.SAPPHIRE),

        // 中国民生银行 (Emerald)
        BinEntry("622622", "中国民生银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622620", "中国民生银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622621", "中国民生银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("621691", "中国民生银行", "储蓄卡", CardColorTheme.EMERALD),
        BinEntry("622600", "中国民生银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622601", "中国民生银行", "信用卡", CardColorTheme.EMERALD),
        BinEntry("622602", "中国民生银行", "信用卡", CardColorTheme.EMERALD),

        // 兴业银行 (Sapphire)
        BinEntry("622909", "兴业银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622908", "兴业银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622901", "兴业银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622902", "兴业银行", "信用卡", CardColorTheme.SAPPHIRE),
        BinEntry("622922", "兴业银行", "信用卡", CardColorTheme.SAPPHIRE),

        // 广发银行 (Crimson)
        BinEntry("622568", "广发银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("621462", "广发银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622556", "广发银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622555", "广发银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622557", "广发银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622558", "广发银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("625072", "广发银行", "信用卡", CardColorTheme.CRIMSON),

        // 华夏银行 (Crimson)
        BinEntry("622630", "华夏银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622631", "华夏银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622632", "华夏银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622636", "华夏银行", "信用卡", CardColorTheme.CRIMSON),
        BinEntry("622637", "华夏银行", "信用卡", CardColorTheme.CRIMSON),

        // 地方城商行常见 BIN
        BinEntry("621468", "北京银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622858", "北京银行", "储蓄卡", CardColorTheme.CRIMSON),
        BinEntry("622898", "上海银行", "储蓄卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622966", "上海银行", "储蓄卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622878", "宁波银行", "储蓄卡", CardColorTheme.AMBER_GOLD),
        BinEntry("621414", "宁波银行", "储蓄卡", CardColorTheme.AMBER_GOLD),
        BinEntry("622876", "江苏银行", "储蓄卡", CardColorTheme.SAPPHIRE),
        BinEntry("622479", "江苏银行", "储蓄卡", CardColorTheme.SAPPHIRE)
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
