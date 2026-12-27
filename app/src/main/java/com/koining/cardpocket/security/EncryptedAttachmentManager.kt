package com.koining.cardpocket.security

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import javax.crypto.SecretKey

/**
 * Encrypts and stores photo attachments locally using AES-256-GCM inside app-private storage.
 * Files never enter the Android system gallery.
 */
class EncryptedAttachmentManager(private val baseDir: File) {

    private val attachmentsDir: File
        get() = File(baseDir, "attachments").apply { mkdirs() }

    fun saveEncryptedBytes(plainBytes: ByteArray, key: SecretKey): String {
        val id = UUID.randomUUID().toString()
        val (iv, cipherText) = CryptoEngine.encrypt(plainBytes, key)
        val combined = ByteArray(iv.size + cipherText.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
        File(attachmentsDir, "$id.enc").writeBytes(combined)
        return id
    }

    fun loadDecryptedBytes(attachmentId: String, key: SecretKey): Result<ByteArray> = runCatching {
        val file = File(attachmentsDir, "$attachmentId.enc")
        require(file.exists()) { "加密附件不存在" }
        val combined = file.readBytes()
        require(combined.size > CryptoEngine.IV_LENGTH_BYTES) { "加密附件已损坏" }
        val iv = combined.copyOfRange(0, CryptoEngine.IV_LENGTH_BYTES)
        val cipherText = combined.copyOfRange(CryptoEngine.IV_LENGTH_BYTES, combined.size)
        CryptoEngine.decrypt(cipherText, iv, key)
    }

    fun deleteAttachment(attachmentId: String) {
        val file = File(attachmentsDir, "$attachmentId.enc")
        if (file.exists()) file.delete()
    }

    fun reEncryptAll(oldKey: SecretKey, newKey: SecretKey) {
        val files = attachmentsDir.listFiles { f -> f.isFile && f.name.endsWith(".enc") } ?: return
        for (file in files) {
            val id = file.name.removeSuffix(".enc")
            loadDecryptedBytes(id, oldKey).onSuccess { plain ->
                val (iv, cipherText) = CryptoEngine.encrypt(plain, newKey)
                val combined = ByteArray(iv.size + cipherText.size)
                System.arraycopy(iv, 0, combined, 0, iv.size)
                System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
                file.writeBytes(combined)
            }
        }
    }

    fun compressBitmapToJpeg(bitmap: Bitmap, maxDimension: Int = 1600): ByteArray {
        val scaled = if (bitmap.width > maxDimension || bitmap.height > maxDimension) {
            val ratio = maxDimension.toFloat() / maxOf(bitmap.width, bitmap.height).toFloat()
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * ratio).toInt().coerceAtLeast(1),
                (bitmap.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            bitmap
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 86, out)
        return out.toByteArray()
    }

    fun decodeBitmap(bytes: ByteArray): Bitmap? =
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}

/**
 * Draws a diagonal tiled anti-theft watermark over an ID/document photo and shares via FileProvider.
 */
object WatermarkExporter {
    fun applyDiagonalWatermark(source: Bitmap, watermarkText: String): Bitmap {
        val text = watermarkText.trim().ifBlank { "仅供本人办理指定业务使用，他用无效" }
        val result = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(result)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(92, 180, 30, 45)
            textSize = (minOf(result.width, result.height) * 0.045f).coerceIn(24f, 64f)
            isFakeBoldText = true
        }

        val textWidth = paint.measureText(text)
        val stepX = (textWidth + 140f).coerceAtLeast(220f)
        val stepY = (paint.textSize * 4.2f).coerceAtLeast(150f)

        canvas.save()
        canvas.rotate(-30f, result.width / 2f, result.height / 2f)
        val diag = kotlin.math.hypot(result.width.toDouble(), result.height.toDouble()).toFloat()
        var y = -diag * 0.5f
        var rowIndex = 0
        while (y < diag * 1.5f) {
            var x = -diag * 0.5f + if (rowIndex % 2 == 1) stepX / 2f else 0f
            while (x < diag * 1.5f) {
                canvas.drawText(text, x, y, paint)
                x += stepX
            }
            y += stepY
            rowIndex++
        }
        canvas.restore()
        return result
    }

    fun shareWatermarkedBitmap(
        context: Context,
        source: Bitmap,
        watermarkText: String,
        shareTitle: String = "分享带水印证件照"
    ): Result<Unit> = runCatching {
        val watermarked = applyDiagonalWatermark(source, watermarkText)
        val exportDir = File(context.cacheDir, "shared_exports").apply { mkdirs() }
        // Clean old temporary shared images
        exportDir.listFiles()?.forEach { it.delete() }

        val tempFile = File(exportDir, "cardpocket_watermarked_${System.currentTimeMillis()}.jpg")
        tempFile.outputStream().use { out ->
            watermarked.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        watermarked.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, shareTitle))
    }
}
