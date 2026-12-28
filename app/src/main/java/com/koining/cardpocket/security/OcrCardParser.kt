package com.koining.cardpocket.security

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.koining.cardpocket.data.CardColorTheme
import java.io.File
import kotlin.math.max
import kotlin.math.min

data class BankCardOcrResult(
    val cardNumber: String,
    val expiryDate: String,
    val cvv: String = "",
    val holderName: String = "",
    val bankName: String = "",
    val cardNetwork: String = "",
    val cardCategory: String = "",
    val binInfo: BankBinInfo? = null,
    val suggestedTheme: CardColorTheme? = null,
    val isCardNumberLuhnValid: Boolean = false,
    val isLikelyBackSide: Boolean = false
) {
    fun hasAnyRecognizedField(): Boolean =
        cardNumber.isNotBlank() ||
            expiryDate.isNotBlank() ||
            cvv.isNotBlank() ||
            holderName.isNotBlank() ||
            bankName.isNotBlank() ||
            cardCategory.isNotBlank() ||
            suggestedTheme != null
}

data class IdCardOcrResult(
    val idNumber: String,
    val holderName: String
)

/**
 * Pure Kotlin parser for OCR text extracted from Bank Cards and Chinese Resident ID Cards.
 */
object OcrCardParser {
    private val cardNumberCandidateRegex = Regex("""(?:\d[\s\-./|]?){14,22}""")
    private val expiryLabelOnlyRegex = Regex(
        """(?i)(?:VALID\s*THRU|GOOD\s*THRU|VALIDTHRU|EXP(?:IRES|IRY)?|MONTH\s*/\s*YEAR|有效期(?:至)?|THRU)"""
    )
    private val labeledExpiryRegex = Regex(
        """(?i)(?:VALID\s*THRU|GOOD\s*THRU|VALIDTHRU|EXP(?:IRES|IRY)?|有效期(?:至)?|THRU)[\s:./|\-]*?(0[1-9]|1[0-2])\s*[/\-.| ]\s*(\d{4}|\d{2})\b"""
    )
    private val expiryRegex = Regex("""(?<!\d)(0[1-9]|1[0-2])\s*[/\-.|]\s*(\d{4}|\d{2})(?!\d)""")
    private val labeledCvvRegex = Regex(
        """(?i)(?:CVV2?|CVC2?|CSC|SECURITY\s*CODE|安全码|验证码|校验码)[:：\s#\-]*(\d{3,4})\b"""
    )
    private val standaloneThreeDigitRegex = Regex("""(?<!\d)(\d{3})(?!\d)""")
    private val backSideKeywordRegex = Regex(
        """(?i)(?:AUTHORIZED\s*SIGNATURE|NOT\s*VALID\s*UNLESS|CUSTOMER\s*SERVICE|SERVICE\s*HOTLINE|HOTLINE|CVV2?|CVC2?|CSC|SECURITY\s*CODE|客服热线|服务热线|客户服务|签名栏|持卡人签名|安全码|此卡归属|本卡)"""
    )
    private val chinaIdRegex = Regex("""\b[1-9]\d{5}(19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]\b""")
    private val nameLineRegex = Regex("""姓名[:：\s]*([\u4E00-\u9FA5]{2,5})""")
    private val latinHolderLineRegex = Regex("""^[A-Z]{2,}(?:\s+[A-Z]{1,}){1,3}$""")

    private val holderNoiseWords = setOf(
        "BANK", "CHINA", "COMMERCIAL", "INDUSTRIAL", "CONSTRUCTION", "AGRICULTURAL",
        "MERCHANTS", "COMMUNICATIONS", "POSTAL", "SAVINGS", "DEVELOPMENT", "CITIC",
        "UNION", "UNIONPAY", "PAY", "QUICKPASS", "QUICK", "PASS", "VISA", "MASTER",
        "MASTERCARD", "AMERICAN", "EXPRESS", "AMEX", "JCB", "DEBIT", "CREDIT", "CARD",
        "PLATINUM", "GOLD", "CLASSIC", "TITANIUM", "INFINITE", "DIAMOND", "SIGNATURE",
        "WORLD", "ELITE", "BLACK", "BUSINESS", "GLOBAL", "MULTI", "CURRENCY", "PREMIER",
        "VALID", "THRU", "FROM", "EXP", "EXPIRES", "EXPIRY", "GOOD", "DATE", "MONTH",
        "YEAR", "MEMBER", "SINCE", "HOLDER", "AUTHORIZED", "SIGNATURE", "NOT", "UNLESS",
        "SIGNED", "CUSTOMER", "SERVICE", "HOTLINE", "CALL", "PLEASE", "WWW", "COM",
        "CVV", "CVC", "CSC", "PIN", "CHIP", "NFC", "EMV", "IC", "CN", "THE", "OF", "FOR"
    )

    private val bankKeywordTable: List<Pair<List<String>, String>> = listOf(
        listOf("工商银行", "ICBC") to "中国工商银行",
        listOf("建设银行", "CCB") to "中国建设银行",
        listOf("农业银行", "ABC") to "中国农业银行",
        listOf("中国银行", "BANK OF CHINA", "BOC") to "中国银行",
        listOf("招商银行", "CMB") to "招商银行",
        listOf("交通银行", "BOCOM", "BANK OF COMMUNICATIONS") to "交通银行",
        listOf("邮储银行", "邮政储蓄", "PSBC") to "中国邮政储蓄银行",
        listOf("浦发银行", "上海浦东发展", "SPDB") to "浦发银行",
        listOf("中信银行", "CITIC") to "中信银行",
        listOf("兴业银行", "CIB") to "兴业银行",
        listOf("民生银行", "CMBC") to "中国民生银行",
        listOf("光大银行", "CEB") to "中国光大银行",
        listOf("平安银行", "PING AN BANK", "PAB") to "平安银行",
        listOf("广发银行", "CGB") to "广发银行",
        listOf("华夏银行", "HXB") to "华夏银行",
        listOf("上海银行", "BANK OF SHANGHAI") to "上海银行",
        listOf("北京银行", "BANK OF BEIJING") to "北京银行",
        listOf("宁波银行", "BANK OF NINGBO") to "宁波银行",
        listOf("南京银行", "BANK OF NANJING") to "南京银行",
        listOf("微众银行", "WEBANK") to "微众银行",
        listOf("网商银行", "MYBANK") to "网商银行",
        listOf("汇丰", "HSBC") to "汇丰银行",
        listOf("花旗", "CITIBANK", "CITI") to "花旗银行"
    )

    /**
     * Normalizes common embossed-digit OCR confusions inside numeric lines.
     */
    private fun normalizeDigitsOnlyContext(text: String): String = buildString(text.length) {
        for (ch in text) {
            append(
                when (ch) {
                    'O', 'o', 'Q', 'D' -> '0'
                    'I', 'l', '|', '!' -> '1'
                    'Z', 'z' -> '2'
                    'S', 's' -> '5'
                    'G' -> '6'
                    'B' -> '8'
                    else -> ch
                }
            )
        }
    }

    /**
     * Scores candidate PAN strings so Luhn-valid + BIN-matched numbers always win over noise.
     */
    private fun scoreCardNumberCandidate(digits: String): Int {
        if (digits.length !in 15..19) return 0
        val luhnValid = isValidLuhn(digits)
        val binMatched = BankBinDatabase.lookup(digits) != null
        val standardLength = digits.length == 16 || digits.length == 19 || digits.length == 15
        return when {
            luhnValid && binMatched && standardLength -> 100
            luhnValid && binMatched -> 92
            luhnValid && standardLength -> 80
            luhnValid -> 65
            binMatched && (digits.length == 16 || digits.length == 19) -> 35
            else -> 0
        }
    }

    private fun extractBestCardNumber(rawText: String): String {
        val candidates = linkedSetOf<String>()

        fun collectFrom(source: String) {
            cardNumberCandidateRegex.findAll(source).forEach { match ->
                val digits = match.value.filter { it.isDigit() }
                if (digits.length in 15..19) {
                    candidates.add(digits)
                }
            }
        }

        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }

        // 1. Per-line raw and digit-normalized extraction
        for (line in lines) {
            collectFrom(line)
            // Only apply aggressive letter→digit normalization on lines that are mostly numeric
            val digitCount = line.count { it.isDigit() }
            val letterCount = line.count { it.isLetter() }
            if (digitCount >= 6 && digitCount >= letterCount) {
                collectFrom(normalizeDigitsOnlyContext(line))
            }
        }

        // 2. Adjacent-line merge (handles ML Kit splitting a 16-digit card number across 2 blocks)
        for (i in 0 until lines.lastIndex) {
            val l1 = lines[i]
            val l2 = lines[i + 1]
            val d1 = normalizeDigitsOnlyContext(l1).filter { it.isDigit() }
            val d2 = normalizeDigitsOnlyContext(l2).filter { it.isDigit() }
            if (d1.length in 4..12 && d2.length in 4..12) {
                val merged = d1 + d2
                if (merged.length in 15..19) {
                    candidates.add(merged)
                }
            }
        }

        // 3. Full text normalized fallback
        collectFrom(rawText.replace('O', '0').replace('o', '0').replace('Q', '0'))

        if (candidates.isEmpty()) return ""

        val scored = candidates
            .map { it to scoreCardNumberCandidate(it) }
            .filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenByDescending { it.first.length == 16 })

        return scored.firstOrNull()?.first.orEmpty()
    }

    /**
     * Parses bank card OCR output. When [isBackSide] is null, automatically detects whether the
     * image is likely the card back (CVV / hotline / signature strip) vs front.
     */
    fun parseBankCard(
        rawText: String,
        dominantTheme: CardColorTheme? = null,
        isBackSide: Boolean? = null
    ): BankCardOcrResult {
        val normalized = rawText
            .replace('O', '0')
            .replace('o', '0')
            .replace('Q', '0')

        val bestCardNumber = extractBestCardNumber(rawText)
        val luhnValid = bestCardNumber.isNotBlank() && isValidLuhn(bestCardNumber)

        val detectedBack = isBackSide ?: (
            backSideKeywordRegex.containsMatchIn(rawText) &&
                !luhnValid &&
                bestCardNumber.isBlank()
            )

        val expiry = extractExpiryDate(rawText, normalized)
        val cvv = extractCvv(
            rawText = rawText,
            cardNumber = bestCardNumber,
            expiryDate = expiry,
            isBackSide = detectedBack
        )
        val holderName = if (detectedBack) "" else extractHolderName(rawText)

        val binInfo = if (bestCardNumber.length >= 6) {
            BankBinDatabase.lookup(bestCardNumber)
        } else {
            null
        }

        val textBankName = extractBankName(rawText)
        val textNetwork = extractCardNetwork(rawText)
        val textCategory = extractCardCategory(rawText)
        val textThemeHint = extractThemeHintFromText(rawText)

        val resolvedBankName = binInfo?.bankName?.takeIf { it.isNotBlank() } ?: textBankName
        val resolvedNetwork = binInfo?.cardNetwork?.takeIf { it.isNotBlank() } ?: textNetwork
        val resolvedCategory = binInfo?.cardCategory?.takeIf { it.isNotBlank() } ?: textCategory

        val resolvedTheme = if (detectedBack) {
            null
        } else {
            when {
                dominantTheme != null -> dominantTheme
                textThemeHint != null -> textThemeHint
                else -> binInfo?.suggestedTheme
            }
        }

        return BankCardOcrResult(
            cardNumber = bestCardNumber,
            expiryDate = expiry,
            cvv = cvv,
            holderName = holderName,
            bankName = resolvedBankName,
            cardNetwork = resolvedNetwork,
            cardCategory = resolvedCategory,
            binInfo = binInfo,
            suggestedTheme = resolvedTheme,
            isCardNumberLuhnValid = luhnValid,
            isLikelyBackSide = detectedBack
        )
    }

    private fun extractExpiryDate(rawText: String, normalized: String): String {
        val labeled = labeledExpiryRegex.find(normalized)
        if (labeled != null) {
            return normalizeExpiry(labeled.groupValues[1], labeled.groupValues[2])
        }
        val rawLines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        for (i in rawLines.indices) {
            if (expiryLabelOnlyRegex.containsMatchIn(rawLines[i])) {
                val window = listOfNotNull(rawLines.getOrNull(i), rawLines.getOrNull(i + 1))
                    .joinToString(" ")
                    .replace('O', '0')
                    .replace('o', '0')
                    .replace('Q', '0')
                val m = expiryRegex.find(window)
                if (m != null) {
                    return normalizeExpiry(m.groupValues[1], m.groupValues[2])
                }
            }
        }
        val matches = expiryRegex.findAll(normalized).toList()
        if (matches.isEmpty()) return ""
        val plausible = matches.lastOrNull { match ->
            val yy = normalizeYearTwoDigits(match.groupValues[2]).toIntOrNull() ?: return@lastOrNull false
            yy in 20..49
        } ?: matches.last()
        return normalizeExpiry(plausible.groupValues[1], plausible.groupValues[2])
    }

    private fun normalizeExpiry(month: String, yearRaw: String): String {
        return "${month.padStart(2, '0')}/${normalizeYearTwoDigits(yearRaw)}"
    }

    private fun normalizeYearTwoDigits(yearRaw: String): String {
        return if (yearRaw.length == 4) yearRaw.takeLast(2) else yearRaw.padStart(2, '0')
    }

    private val pureThreeDigitLineRegex = Regex("""^\d{3}$""")
    private val phoneFragmentRegex = Regex("""(?<!\d)(?:400|800|95\d{3}|96\d{3}|0\d{2,3})[\s\-]*\d{3,4}[\s\-]*\d{3,4}(?!\d)""")

    private fun extractCvv(
        rawText: String,
        cardNumber: String,
        expiryDate: String,
        isBackSide: Boolean
    ): String {
        val labeled = labeledCvvRegex.find(rawText)
        if (labeled != null) {
            return labeled.groupValues[1]
        }

        val expiryDigits = expiryDate.filter { it.isDigit() }
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }

        // Pattern 1: Signature-strip "last4  CVV" (e.g., "4408 386") works even without CVV text.
        if (cardNumber.length >= 4) {
            val last4 = cardNumber.takeLast(4)
            val tailPlusCvvRegex = Regex("""(?<!\d)$last4\s+(\d{3})(?!\d)""")
            for (line in lines.asReversed()) {
                val m = tailPlusCvvRegex.find(line)
                if (m != null) {
                    val code = m.groupValues[1]
                    if (code != "000" && (expiryDigits.isBlank() || !expiryDigits.contains(code))) {
                        return code
                    }
                }
            }
        }

        // Pattern 2: Standalone pure 3-digit line (common on cards with no CVV label printed).
        for (line in lines.asReversed()) {
            val compact = line.replace(" ", "")
            if (pureThreeDigitLineRegex.matches(compact)) {
                if (compact != "000" &&
                    (cardNumber.isBlank() || !cardNumber.contains(compact)) &&
                    (expiryDigits.isBlank() || !expiryDigits.contains(compact))
                ) {
                    return compact
                }
            }
        }

        if (!isBackSide) return ""

        // Pattern 3: Back-side contextual fallback, stripping service hotlines & phone numbers first.
        for (line in lines.asReversed()) {
            val stripped = phoneFragmentRegex.replace(line, " ")
            val cleaned = stripped.replace(" ", "")
            if (cleaned.startsWith("400") || cleaned.startsWith("800") || cleaned.startsWith("955") || cleaned.startsWith("95")) {
                continue
            }
            val matches = standaloneThreeDigitRegex.findAll(stripped)
                .map { it.groupValues[1] }
                .filter { code ->
                    code != "000" &&
                        (cardNumber.isBlank() || !cardNumber.contains(code)) &&
                        (expiryDigits.isBlank() || !expiryDigits.contains(code))
                }
                .toList()
            if (matches.isNotEmpty()) {
                return matches.last()
            }
        }
        return ""
    }

    private fun extractHolderName(rawText: String): String {
        val cnName = nameLineRegex.find(rawText)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        if (cnName.isNotBlank()) return cnName

        val lines = rawText.lines()
            .map { it.trim().uppercase().replace(Regex("""\s+"""), " ") }
            .filter { it.length in 4..26 }

        for (line in lines.asReversed()) {
            if (!latinHolderLineRegex.matches(line)) continue
            val words = line.split(' ')
            if (words.any { it in holderNoiseWords }) continue
            if (words.size in 2..4 && words.all { it.length >= 2 }) {
                return line
            }
        }
        return ""
    }

    private fun extractBankName(rawText: String): String {
        val upper = rawText.uppercase()
        for ((keywords, bankName) in bankKeywordTable) {
            if (keywords.any { upper.contains(it.uppercase()) }) {
                return bankName
            }
        }
        return ""
    }

    private fun extractCardNetwork(rawText: String): String {
        val upper = rawText.uppercase()
        return when {
            upper.contains("UNIONPAY") || upper.contains("银联") || upper.contains("QUICKPASS") -> "银联"
            upper.contains("MASTERCARD") || upper.contains("MASTER CARD") || upper.contains("万事达") -> "Mastercard"
            upper.contains("AMERICAN EXPRESS") || upper.contains("AMEX") || upper.contains("运通") -> "American Express"
            upper.contains("VISA") || upper.contains("维萨") -> "Visa"
            upper.contains("JCB") -> "JCB"
            else -> ""
        }
    }

    private fun extractCardCategory(rawText: String): String {
        val upper = rawText.uppercase()
        return when {
            upper.contains("信用卡") || upper.contains("贷记卡") || upper.contains("CREDIT") -> "信用卡"
            upper.contains("储蓄卡") || upper.contains("借记卡") || upper.contains("DEBIT") -> "储蓄卡"
            else -> ""
        }
    }

    private fun extractThemeHintFromText(rawText: String): CardColorTheme? {
        val upper = rawText.uppercase()
        return when {
            upper.contains("黑金") || upper.contains("曜石") || upper.contains("无限卡") ||
                upper.contains("INFINITE") || upper.contains("BLACK CARD") -> CardColorTheme.OBSIDIAN
            upper.contains("翡翠") || upper.contains("EMERALD") -> CardColorTheme.EMERALD
            upper.contains("琥珀") || upper.contains("黄金卡") || upper.contains("金卡") ||
                upper.contains("GOLD") -> CardColorTheme.AMBER_GOLD
            upper.contains("绯红") || upper.contains("玫瑰金") || upper.contains("CRIMSON") -> CardColorTheme.CRIMSON
            upper.contains("极光") || upper.contains("AURORA") || upper.contains("紫") -> CardColorTheme.AURORA_PURPLE
            else -> null
        }
    }

    fun classifyThemeFromArgb(argb: Int): CardColorTheme? {
        val r = ((argb ushr 16) and 0xFF) / 255f
        val g = ((argb ushr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f

        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC

        val value = maxC
        val saturation = if (maxC == 0f) 0f else delta / maxC

        if (value < 0.28f) return CardColorTheme.OBSIDIAN
        if (value > 0.85f && saturation < 0.16f) return null
        if (saturation < 0.18f) {
            return if (value < 0.45f) CardColorTheme.OBSIDIAN else null
        }

        val hue = when {
            delta == 0f -> 0f
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        return when {
            hue < 18f || hue >= 325f -> CardColorTheme.CRIMSON
            hue < 62f -> CardColorTheme.AMBER_GOLD
            hue < 168f -> CardColorTheme.EMERALD
            hue < 252f -> CardColorTheme.SAPPHIRE
            else -> CardColorTheme.AURORA_PURPLE
        }
    }

    fun parseChinaIdCard(rawText: String): IdCardOcrResult {
        val compact = rawText.replace(" ", "")
        val idCandidate = chinaIdRegex.find(compact)?.value?.uppercase()
            ?: chinaIdRegex.find(rawText)?.value?.uppercase()
            ?: ""

        val name = nameLineRegex.find(rawText)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        return IdCardOcrResult(
            idNumber = idCandidate,
            holderName = name
        )
    }

    fun isValidLuhn(digits: String): Boolean {
        if (digits.length < 13 || digits.any { !it.isDigit() }) return false
        var sum = 0
        var doubleNext = false
        for (i in digits.lastIndex downTo 0) {
            var n = digits[i] - '0'
            if (doubleNext) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            doubleNext = !doubleNext
        }
        return sum % 10 == 0
    }

    fun isValidChinaIdChecksum(id18: String): Boolean {
        if (id18.length != 18) return false
        val weights = intArrayOf(7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2)
        val checkChars = charArrayOf('1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2')
        var sum = 0
        for (i in 0 until 17) {
            val digit = id18[i].digitToIntOrNull() ?: return false
            sum += digit * weights[i]
        }
        return id18[17].uppercaseChar() == checkChars[sum % 11]
    }
}

/**
 * On-device offline ML Kit OCR helper for scanning bank cards and ID cards.
 * Uses dual Latin + Chinese models for bank cards so embossed digits/dates are read accurately
 * alongside Chinese bank names, with an automatic contrast-enhanced fallback when needed.
 */
object OnDeviceOcrScanner {
    fun recognizeText(
        bitmap: Bitmap,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val image = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(
            ChineseTextRecognizerOptions.Builder().build()
        )
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                recognizer.close()
                onSuccess(visionText.text)
            }
            .addOnFailureListener { err ->
                recognizer.close()
                onError(err.message ?: "离线文字识别失败")
            }
    }

    /**
     * Runs both Latin (optimized for embossed PAN digits, expiry, CVV, Latin names) and
     * Chinese ML Kit recognizers on a bank card photo. If no Luhn-valid card number is found,
     * performs one extra Latin pass on a high-contrast grayscale copy.
     */
    fun recognizeBankCardDual(
        bitmap: Bitmap,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val image = InputImage.fromBitmap(bitmap, 0)
        val latinClient = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val chineseClient = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())

        latinClient.process(image)
            .addOnSuccessListener { latinVision ->
                val latinText = latinVision.text
                chineseClient.process(image)
                    .addOnSuccessListener { cnVision ->
                        chineseClient.close()
                        val merged = "$latinText\n${cnVision.text}"
                        val initial = OcrCardParser.parseBankCard(merged)
                        if (initial.isCardNumberLuhnValid || initial.isLikelyBackSide) {
                            latinClient.close()
                            onSuccess(merged)
                        } else {
                            // Contrast-enhanced fallback pass for shiny/embossed cards
                            val enhanced = createHighContrastGrayscale(bitmap)
                            val enhancedImg = InputImage.fromBitmap(enhanced, 0)
                            latinClient.process(enhancedImg)
                                .addOnSuccessListener { enhVision ->
                                    latinClient.close()
                                    if (enhanced !== bitmap) enhanced.recycle()
                                    onSuccess("$latinText\n${enhVision.text}\n${cnVision.text}")
                                }
                                .addOnFailureListener {
                                    latinClient.close()
                                    if (enhanced !== bitmap) enhanced.recycle()
                                    onSuccess(merged)
                                }
                        }
                    }
                    .addOnFailureListener {
                        chineseClient.close()
                        latinClient.close()
                        onSuccess(latinText)
                    }
            }
            .addOnFailureListener { err ->
                latinClient.close()
                chineseClient.close()
                onError(err.message ?: "离线文字识别失败")
            }
    }

    private fun createHighContrastGrayscale(src: Bitmap): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val gray = ColorMatrix().apply { setSaturation(0f) }
        val contrast = 1.65f
        val translate = (-0.5f * contrast + 0.5f) * 255f
        val boost = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        gray.postConcat(boost)
        val paint = Paint().apply { colorFilter = ColorMatrixColorFilter(gray) }
        canvas.drawBitmap(src, 0f, 0f, paint)
        return out
    }

    fun extractDominantTheme(bitmap: Bitmap): CardColorTheme? {
        if (bitmap.width <= 0 || bitmap.height <= 0) return null
        val startX = (bitmap.width * 0.15f).toInt().coerceIn(0, bitmap.width - 1)
        val endX = (bitmap.width * 0.85f).toInt().coerceIn(startX + 1, bitmap.width)
        val startY = (bitmap.height * 0.18f).toInt().coerceIn(0, bitmap.height - 1)
        val endY = (bitmap.height * 0.82f).toInt().coerceIn(startY + 1, bitmap.height)

        val stepX = ((endX - startX) / 14).coerceAtLeast(1)
        val stepY = ((endY - startY) / 10).coerceAtLeast(1)

        val votes = mutableMapOf<CardColorTheme, Int>()
        var totalSamples = 0
        var y = startY
        while (y < endY) {
            var x = startX
            while (x < endX) {
                totalSamples++
                val pixel = bitmap.getPixel(x, y)
                val theme = OcrCardParser.classifyThemeFromArgb(pixel)
                if (theme != null) {
                    votes[theme] = (votes[theme] ?: 0) + 1
                }
                x += stepX
            }
            y += stepY
        }

        if (totalSamples == 0) return null
        val winner = votes.maxByOrNull { it.value } ?: return null
        return if (winner.value.toFloat() / totalSamples >= 0.22f) winner.key else null
    }

    fun loadFullResBitmap(file: File, maxDim: Int = 1800): Bitmap? {
        if (!file.exists() || file.length() == 0L) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (max(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > maxDim) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val raw = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null

        val orientation = runCatching {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return raw

        val matrix = Matrix().apply { postRotate(degrees) }
        val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (rotated !== raw) raw.recycle()
        return rotated
    }
}
