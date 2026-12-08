package com.mayak.radar.data

import android.content.Context
import com.mayak.radar.model.AppLanguage
import com.mayak.radar.model.NetworkMode
import com.mayak.radar.model.QrLinkMode
import com.mayak.radar.model.ThemeMode
import java.util.Locale
import java.util.UUID

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("mayak_radar_prefs", Context.MODE_PRIVATE)

    val deviceId: String
        get() {
            var id = prefs.getString("device_id", null)
            if (id.isNullOrBlank()) {
                id = "MK-" + UUID.randomUUID().toString().take(8).uppercase(Locale.US)
                prefs.edit().putString("device_id", id).apply()
            }
            return id
        }

    var language: AppLanguage
        get() {
            val saved = prefs.getString("language", null)
            return if (saved != null) {
                AppLanguage.fromCode(saved)
            } else {
                AppLanguage.fromCode(Locale.getDefault().language)
            }
        }
        set(value) = prefs.edit().putString("language", value.code).apply()

    var themeMode: ThemeMode
        get() = ThemeMode.fromKey(prefs.getString("theme_mode", ThemeMode.DARK.key))
        set(value) = prefs.edit().putString("theme_mode", value.key).apply()

    var networkMode: NetworkMode
        get() = if (prefs.getBoolean("mesh_only", false)) NetworkMode.MESH_ONLY else NetworkMode.HYBRID_AUTO
        set(value) = prefs.edit().putBoolean("mesh_only", value == NetworkMode.MESH_ONLY).apply()

    var firebaseDbUrl: String
        get() = prefs.getString("firebase_db_url", DEFAULT_FIREBASE_DB_URL)
            ?.trim()
            ?.trimEnd('/')
            ?.ifBlank { DEFAULT_FIREBASE_DB_URL }
            ?: DEFAULT_FIREBASE_DB_URL
        set(value) {
            val clean = value.trim().trimEnd('/').ifBlank { DEFAULT_FIREBASE_DB_URL }
            prefs.edit().putString("firebase_db_url", clean).apply()
        }

    var webQrBaseUrl: String
        get() = prefs.getString("web_qr_base_url", DEFAULT_WEB_QR_BASE_URL)
            ?.trim()
            ?.trimEnd('/')
            ?.ifBlank { DEFAULT_WEB_QR_BASE_URL }
            ?: DEFAULT_WEB_QR_BASE_URL
        set(value) {
            val clean = value.trim().trimEnd('/').ifBlank { DEFAULT_WEB_QR_BASE_URL }
            prefs.edit().putString("web_qr_base_url", clean).apply()
        }

    var qrPlateNumber: String
        get() = prefs.getString("qr_plate", "A 777 MP 123") ?: "A 777 MP 123"
        set(value) = prefs.edit().putString("qr_plate", value).apply()

    var qrCaption: String
        get() = prefs.getString("qr_caption", "") ?: ""
        set(value) = prefs.edit().putString("qr_caption", value).apply()

    var qrLinkMode: QrLinkMode
        get() = QrLinkMode.fromKey(prefs.getString("qr_link_mode", QrLinkMode.SMS.key))
        set(value) = prefs.edit().putString("qr_link_mode", value.key).apply()

    var qrContactValue: String
        get() = prefs.getString("qr_contact_value", "+79000000000") ?: "+79000000000"
        set(value) = prefs.edit().putString("qr_contact_value", value).apply()

    companion object {
        const val DEFAULT_FIREBASE_DB_URL = "https://mayak-radar-default-rtdb.europe-west1.firebasedatabase.app"
        const val DEFAULT_WEB_QR_BASE_URL = "https://ilialubovski-afk.github.io/mayak-radar"
    }
}
