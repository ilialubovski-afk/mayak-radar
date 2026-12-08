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

    var backgroundServiceEnabled: Boolean
        get() = prefs.getBoolean("bg_service", true)
        set(value) = prefs.edit().putBoolean("bg_service", value).apply()

    var demoModeEnabled: Boolean
        get() = prefs.getBoolean("demo_mode", true)
        set(value) = prefs.edit().putBoolean("demo_mode", value).apply()

    var firebaseDbUrl: String
        get() = prefs.getString("firebase_db_url", "") ?: ""
        set(value) = prefs.edit().putString("firebase_db_url", value.trim().trimEnd('/')).apply()

    var webQrBaseUrl: String
        get() = prefs.getString("web_qr_base_url", "") ?: ""
        set(value) = prefs.edit().putString("web_qr_base_url", value.trim()).apply()

    var qrPlateNumber: String
        get() = prefs.getString("qr_plate", "A 777 MP 123") ?: "A 777 MP 123"
        set(value) = prefs.edit().putString("qr_plate", value).apply()

    var qrCaption: String
        get() = prefs.getString("qr_caption", "") ?: ""
        set(value) = prefs.edit().putString("qr_caption", value).apply()

    var qrLinkMode: QrLinkMode
        get() = QrLinkMode.fromKey(prefs.getString("qr_link_mode", QrLinkMode.TELEGRAM.key))
        set(value) = prefs.edit().putString("qr_link_mode", value.key).apply()

    var qrContactValue: String
        get() = prefs.getString("qr_contact_value", "mayak_driver") ?: "mayak_driver"
        set(value) = prefs.edit().putString("qr_contact_value", value).apply()
}
