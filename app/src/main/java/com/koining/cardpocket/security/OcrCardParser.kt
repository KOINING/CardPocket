package com.koining.cardpocket.security

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions

data class BankCardOcrResult(
    val cardNumber: String,
    val expiryDate: String,
    val binInfo: BankBinInfo?
)

data class IdCardOcrResult(
    val idNumber: String,
    val holderName: String
)

/**
 * Pure Kotlin parser for OCR text extracted from Bank Cards and Chinese Resident ID Cards.
 */
object OcrCardParser {
    private val cardNumberCandidateRegex = Regex("""(?:\d[\s-]?){15,19}""")
    private val expiryRegex = Regex("""\b(0[1-9]|1[0-2])\s*[/\-]\s*(\d{2})\b""")
    private val chinaIdRegex = Regex("""\b[1-9]\d{5}(19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]\b""")
    private val nameLineRegex = Regex("""姓名[:：\s]*([\u4E00-\u9FA5]{2,5})""")

    fun parseBankCard(rawText: String): BankCardOcrResult {
        val normalized = rawText.replace('O', '0').replace('o', '0')
        val candidates = cardNumberCandidateRegex.findAll(normalized)
            .map { it.value.filter { ch -> ch.isDigit() } }
            .filter { it.length in 15..19 }
            .toList()

        val bestCardNumber = candidates.firstOrNull { isValidLuhn(it) }
            ?: candidates.maxByOrNull { it.length }
            ?: ""

        val expiryMatch = expiryRegex.find(normalized)
        val expiry = if (expiryMatch != null) {
            "${expiryMatch.groupValues[1]}/${expiryMatch.groupValues[2]}"
        } else {
            ""
        }

        val binInfo = if (bestCardNumber.length >= 6) {
            BankBinDatabase.lookup(bestCardNumber)
        } else {
            null
        }

        return BankCardOcrResult(
            cardNumber = bestCardNumber,
            expiryDate = expiry,
            binInfo = binInfo
        )
    }

    fun parseChinaIdCard(rawText: String): IdCardOcrResult {
        val compact = rawText.replace(" ", "")
        val idCandidate = chinaIdRegex.find(compact)?.value?.uppercase()
            ?: chinaIdRegex.find(rawText)?.value?.uppercase()
            ?: ""

        val validId = if (idCandidate.length == 18 && isValidChinaIdChecksum(idCandidate)) {
            idCandidate
        } else {
            idCandidate
        }

        val name = nameLineRegex.find(rawText)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        return IdCardOcrResult(
            idNumber = validId,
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
}
