package com.mayak.radar.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.mayak.radar.i18n.Strings
import com.mayak.radar.model.AppLanguage
import com.mayak.radar.model.QrLinkMode
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder

object QrPlateGenerator {

    fun buildTargetUrl(
        mode: QrLinkMode,
        contactValue: String,
        deviceId: String,
        plateNumber: String,
        webQrBaseUrl: String,
        firebaseDbUrl: String,
        language: AppLanguage
    ): String {
        val clean = contactValue.trim()
        return when (mode) {
            QrLinkMode.SMS -> {
                val phone = clean.filter { it.isDigit() || it == '+' }.ifBlank { "+79000000000" }
                val plate = plateNumber.uppercase().ifBlank { "AUTO" }
                val body = Strings.t("qr_sms_prefill", language).format(plate)
                "smsto:$phone:$body"
            }
            QrLinkMode.TELEGRAM -> {
                val user = clean.removePrefix("@").removePrefix("https://t.me/").ifBlank { "telegram" }
                "https://t.me/$user"
            }
            QrLinkMode.WHATSAPP -> {
                val digits = clean.filter { it.isDigit() }.ifBlank { "79000000000" }
                "https://wa.me/$digits"
            }
            QrLinkMode.CUSTOM_URL -> {
                if (clean.startsWith("http://") || clean.startsWith("https://")) clean
                else "https://${clean.ifBlank { "example.com" }}"
            }
            QrLinkMode.ANONYMOUS_WEB -> {
                val base = webQrBaseUrl.ifBlank { "https://mayak-radar.github.io/web-qr-chat/" }
                val sep = if (base.contains("?")) "&" else "?"
                val encPlate = URLEncoder.encode(plateNumber, "UTF-8")
                val encDb = URLEncoder.encode(firebaseDbUrl, "UTF-8")
                "${base}${sep}room=qr_${deviceId}&plate=${encPlate}&lang=${language.code}&db=${encDb}"
            }
        }
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                bmp.setPixel(x, y, if (matrix[x, y]) Color.parseColor("#0F172A") else Color.WHITE)
            }
        }
        return bmp
    }

    fun renderPrintablePlate(
        plateNumber: String,
        caption: String,
        qrContent: String,
        darkCard: Boolean
    ): Bitmap {
        val width = 1080
        val height = 1480
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bg = if (darkCard) Color.parseColor("#0B111A") else Color.parseColor("#FFFFFF")
        val fg = if (darkCard) Color.parseColor("#F8FAFC") else Color.parseColor("#0F172A")
        val sub = if (darkCard) Color.parseColor("#94A3B8") else Color.parseColor("#475569")
        val accent = Color.parseColor("#10B981")

        canvas.drawColor(bg)

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 8f
            color = accent
        }
        canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 56f, 56f, framePaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 46f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("MAYAK · AUTO CONTACT", width / 2f, 145f, brandPaint)

        val plateBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (darkCard) Color.parseColor("#131C2B") else Color.parseColor("#F1F5F9")
        }
        canvas.drawRoundRect(RectF(140f, 195f, width - 140f, 335f), 28f, 28f, plateBoxPaint)

        val plateTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fg
            textSize = 72f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(plateNumber.uppercase().ifBlank { "A 777 MP" }, width / 2f, 290f, plateTextPaint)

        val qrSize = 640
        val qrLeft = (width - qrSize) / 2f
        val qrTop = 390f
        val quietPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(
            RectF(qrLeft - 36f, qrTop - 36f, qrLeft + qrSize + 36f, qrTop + qrSize + 36f),
            36f, 36f, quietPaint
        )
        val qrBmp = generateQrBitmap(qrContent, qrSize)
        canvas.drawBitmap(qrBmp, qrLeft, qrTop, null)

        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fg
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val words = caption.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        for (w in words) {
            val test = if (current.isEmpty()) w else "$current $w"
            if (capPaint.measureText(test) <= width - 180f) {
                current = test
            } else {
                lines.add(current)
                current = w
            }
        }
        if (current.isNotEmpty()) lines.add(current)

        var y = 1150f
        lines.take(3).forEach { line ->
            canvas.drawText(line, width / 2f, y, capPaint)
            y += 56f
        }

        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sub
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Scan with camera · Direct offline SMS", width / 2f, height - 92f, footPaint)
        return bmp
    }

    fun saveToGallery(context: Context, bitmap: Bitmap, plateNumber: String): Boolean {
        val safeName = "mayak_qr_${plateNumber.filter { it.isLetterOrDigit() }.ifBlank { "plate" }}_${System.currentTimeMillis()}.png"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, safeName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Mayak")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                @Suppress("DEPRECATION")
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Mayak")
                dir.mkdirs()
                val file = File(dir, safeName)
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                true
            }
        } catch (_: Exception) {
            false
        }
    }

    fun sharePlate(context: Context, bitmap: Bitmap) {
        val dir = File(context.cacheDir, "qr_plates").apply { mkdirs() }
        val file = File(dir, "mayak_qr_plate.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Mayak QR"))
    }
}
