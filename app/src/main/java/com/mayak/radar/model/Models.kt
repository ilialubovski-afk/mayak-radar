package com.mayak.radar.model

import org.json.JSONObject
import java.util.UUID

enum class AppLanguage(
    val code: String,
    val label: String,
    val nativeName: String,
    val isRtl: Boolean = false
) {
    RU("ru", "RU", "Русский"),
    EN("en", "EN", "English"),
    ES("es", "ES", "Español"),
    FR("fr", "FR", "Français"),
    DE("de", "DE", "Deutsch"),
    IT("it", "IT", "Italiano"),
    TR("tr", "TR", "Türkçe"),
    PL("pl", "PL", "Polski"),
    AR("ar", "AR", "العربية", isRtl = true),
    ZH("zh", "ZH", "中文");

    companion object {
        fun fromCode(code: String?): AppLanguage {
            val base = code?.lowercase()?.substringBefore("-")?.substringBefore("_")
            return entries.firstOrNull { it.code == base } ?: EN
        }
    }
}

enum class ThemeMode(val key: String) {
    DARK("dark"),
    LIGHT("light"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: DARK
    }
}

enum class NetworkMode {
    HYBRID_AUTO,
    MESH_ONLY
}

enum class SignalCategory(val key: String) {
    HELP("help"),
    TAXI("taxi"),
    AUTO("auto"),
    FOUND("found");

    companion object {
        fun fromKey(key: String?): SignalCategory =
            entries.firstOrNull { it.key == key } ?: HELP
    }
}

enum class TransportChannel(val key: String) {
    ONLINE_GPS("online_gps"),
    BT_DIRECT("bt_direct"),
    BT_MESH_RELAY("bt_mesh"),
    QR_WEB("qr_web");

    companion object {
        fun fromKey(key: String?): TransportChannel =
            entries.firstOrNull { it.key == key } ?: BT_DIRECT
    }
}

enum class QrLinkMode(val key: String) {
    TELEGRAM("telegram"),
    WHATSAPP("whatsapp"),
    CUSTOM_URL("custom_url"),
    ANONYMOUS_WEB("anonymous_web");

    companion object {
        fun fromKey(key: String?): QrLinkMode =
            entries.firstOrNull { it.key == key } ?: TELEGRAM
    }
}

data class RadarSignal(
    val id: String = UUID.randomUUID().toString(),
    val senderId: String,
    val senderLabel: String,
    val category: SignalCategory,
    val presetCode: String? = null,
    val customText: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val expiresAtMillis: Long = System.currentTimeMillis() + 60 * 60 * 1000L,
    val channel: TransportChannel = TransportChannel.BT_DIRECT,
    val distanceMeters: Int = 35,
    val hops: Int = 0,
    val angleDeg: Float = (0..359).random().toFloat(),
    val isMine: Boolean = false,
    val isDemo: Boolean = false,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val reportedCount: Int = 0
) {
    fun remainingMinutes(now: Long = System.currentTimeMillis()): Int {
        val diff = expiresAtMillis - now
        return if (diff <= 0L) 0 else ((diff / 60_000L).toInt().coerceAtLeast(1))
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("type", "SIGNAL")
        put("id", id)
        put("senderId", senderId)
        put("senderLabel", senderLabel)
        put("category", category.key)
        put("presetCode", presetCode ?: "")
        put("customText", customText)
        put("createdAtMillis", createdAtMillis)
        put("expiresAtMillis", expiresAtMillis)
        put("hops", hops)
        put("lat", lat)
        put("lng", lng)
    }

    companion object {
        fun fromJson(obj: JSONObject, channel: TransportChannel, myDeviceId: String, distanceMeters: Int = 40): RadarSignal {
            val preset = obj.optString("presetCode", "").ifBlank { null }
            val senderId = obj.optString("senderId", "unknown")
            return RadarSignal(
                id = obj.optString("id", UUID.randomUUID().toString()),
                senderId = senderId,
                senderLabel = obj.optString("senderLabel", "Peer"),
                category = SignalCategory.fromKey(obj.optString("category")),
                presetCode = preset,
                customText = obj.optString("customText", ""),
                createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                expiresAtMillis = obj.optLong("expiresAtMillis", System.currentTimeMillis() + 3600_000L),
                channel = channel,
                distanceMeters = distanceMeters,
                hops = obj.optInt("hops", 0),
                angleDeg = ((obj.optString("id").hashCode() and 0x7FFFFFFF) % 360).toFloat(),
                isMine = senderId == myDeviceId,
                lat = obj.optDouble("lat", 0.0),
                lng = obj.optDouble("lng", 0.0)
            )
        }
    }
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val threadId: String,
    val senderId: String,
    val text: String,
    val quickReplyCode: String? = null,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isMine: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("type", "CHAT")
        put("id", id)
        put("threadId", threadId)
        put("senderId", senderId)
        put("text", text)
        put("quickReplyCode", quickReplyCode ?: "")
        put("timestampMillis", timestampMillis)
    }

    companion object {
        fun fromJson(obj: JSONObject, myDeviceId: String): ChatMessage {
            val sender = obj.optString("senderId", "peer")
            val qr = obj.optString("quickReplyCode", "").ifBlank { null }
            return ChatMessage(
                id = obj.optString("id", UUID.randomUUID().toString()),
                threadId = obj.optString("threadId", ""),
                senderId = sender,
                text = obj.optString("text", ""),
                quickReplyCode = qr,
                timestampMillis = obj.optLong("timestampMillis", System.currentTimeMillis()),
                isMine = sender == myDeviceId
            )
        }
    }
}

data class ChatThread(
    val id: String,
    val signalId: String,
    val title: String,
    val presetCode: String? = null,
    val category: SignalCategory,
    val channel: TransportChannel,
    val peerLabel: String,
    val messages: List<ChatMessage> = emptyList(),
    val unreadCount: Int = 0
)

data class OfflinePreset(
    val code: String,
    val category: SignalCategory
)
