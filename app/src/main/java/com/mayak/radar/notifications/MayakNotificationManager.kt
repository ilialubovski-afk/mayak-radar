package com.mayak.radar.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.mayak.radar.MainActivity
import com.mayak.radar.R
import com.mayak.radar.i18n.Strings
import com.mayak.radar.model.AppLanguage
import com.mayak.radar.model.ChatMessage
import com.mayak.radar.model.ChatThread
import com.mayak.radar.model.RadarSignal

object MayakNotificationManager {

    const val CHANNEL_CHAT_QR = "mayak_chat_qr_c2_v13"
    const val CHANNEL_RADAR_SIGNALS = "mayak_radar_r1_v13"
    const val CHANNEL_BACKGROUND = "mayak_bg_service_v13"

    const val ACTION_REPLY = "com.mayak.radar.ACTION_REPLY"
    const val ACTION_MARK_READ = "com.mayak.radar.ACTION_MARK_READ"
    const val EXTRA_THREAD_ID = "extra_thread_id"
    const val KEY_TEXT_REPLY = "key_text_reply"

    const val BG_SERVICE_NOTIFICATION_ID = 1001

    private var previewPlayer: MediaPlayer? = null

    fun ensureChannels(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val c2Uri = Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.mayak_chat_c2}")
        val r1Uri = Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.mayak_radar_r1}")

        // 1. High-priority Chat & Auto QR Plate channel (Sound C2 + double pulse vibration)
        val chatChannel = NotificationChannel(
            CHANNEL_CHAT_QR,
            "Chats & Car QR Plate (C2)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Direct chats, car windshield QR messages, and Android Auto voice alerts"
            setSound(c2Uri, audioAttrs)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 140, 90, 180)
            enableLights(true)
        }

        // 2. Medium-priority Nearby Radar Signal channel (Sound R1 + soft single vibration)
        val radarChannel = NotificationChannel(
            CHANNEL_RADAR_SIGNALS,
            "Nearby Radar Signals (R1)",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "New nearby help, auto, and ride signals"
            setSound(r1Uri, audioAttrs)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 110)
        }

        // 3. Silent persistent Foreground Service channel
        val bgChannel = NotificationChannel(
            CHANNEL_BACKGROUND,
            "Background Radar Status",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps Bluetooth Mesh and Cloud GPS listening when screen is off"
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }

        nm.createNotificationChannel(chatChannel)
        nm.createNotificationChannel(radarChannel)
        nm.createNotificationChannel(bgChannel)
    }

    fun buildForegroundNotification(context: Context, lang: AppLanguage, statusLine: String): Notification {
        ensureChannels(context)
        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, CHANNEL_BACKGROUND)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(Strings.t("notif_bg_title", lang))
            .setContentText(statusLine)
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun showRadarSignalNotification(context: Context, signal: RadarSignal, lang: AppLanguage) {
        if (!canPostNotifications(context)) return
        ensureChannels(context)

        val body = if (signal.presetCode != null) {
            Strings.presetText(signal.presetCode, lang)
        } else signal.customText

        val catLabel = Strings.categoryName(signal.category, lang)
        val openIntent = PendingIntent.getActivity(
            context,
            signal.id.hashCode(),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_RADAR_SIGNALS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("${Strings.t("app_name", lang)} · $catLabel (${signal.distanceMeters} ${Strings.t("meters", lang)})")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()

        NotificationManagerCompat.from(context).notify(signal.id.hashCode(), notif)
    }

    /**
     * MessagingStyle notification with RemoteInput + Mark-as-Read:
     * Automatically picked up by Android Auto for voice read-out and steering-wheel voice replies!
     */
    fun showChatNotification(context: Context, thread: ChatThread, latest: ChatMessage, lang: AppLanguage) {
        if (!canPostNotifications(context)) return
        ensureChannels(context)

        val notifId = thread.id.hashCode()
        val me = Person.Builder().setName(Strings.t("app_name", lang)).setKey("me").build()
        val peer = Person.Builder().setName(thread.peerLabel).setKey(thread.id).build()

        val style = NotificationCompat.MessagingStyle(me)
            .setConversationTitle(
                thread.presetCode?.let { Strings.presetText(it, lang) } ?: thread.title
            )
            .setGroupConversation(false)

        thread.messages.takeLast(5).forEach { m ->
            val txt = if (m.quickReplyCode != null) Strings.quickReply(m.quickReplyCode, lang) else m.text
            style.addMessage(txt, m.timestampMillis, if (m.isMine) me else peer)
        }

        val remoteInput = RemoteInput.Builder(KEY_TEXT_REPLY)
            .setLabel(Strings.t("notif_reply", lang))
            .build()

        val replyIntent = Intent(context, MayakReplyReceiver::class.java).apply {
            action = ACTION_REPLY
            putExtra(EXTRA_THREAD_ID, thread.id)
        }
        val replyFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val replyPendingIntent = PendingIntent.getBroadcast(context, notifId, replyIntent, replyFlags)

        val replyAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_send,
            Strings.t("notif_reply", lang),
            replyPendingIntent
        )
            .addRemoteInput(remoteInput)
            .setSemanticAction(NotificationCompat.Action.SEMANTIC_ACTION_REPLY)
            .setShowsUserInterface(false)
            .build()

        val readIntent = Intent(context, MayakReplyReceiver::class.java).apply {
            action = ACTION_MARK_READ
            putExtra(EXTRA_THREAD_ID, thread.id)
        }
        val readPendingIntent = PendingIntent.getBroadcast(
            context,
            notifId + 1,
            readIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val markReadAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_view,
            Strings.t("notif_mark_read", lang),
            readPendingIntent
        )
            .setSemanticAction(NotificationCompat.Action.SEMANTIC_ACTION_MARK_AS_READ)
            .setShowsUserInterface(false)
            .build()

        val openAppIntent = PendingIntent.getActivity(
            context,
            notifId + 2,
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_THREAD_ID, thread.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_CHAT_QR)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setStyle(style)
            .setContentIntent(openAppIntent)
            .addAction(replyAction)
            .addAction(markReadAction)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notif)
    }

    fun cancelThreadNotification(context: Context, threadId: String) {
        NotificationManagerCompat.from(context).cancel(threadId.hashCode())
    }

    fun previewSound(context: Context, isChatC2: Boolean) {
        try {
            previewPlayer?.release()
            val resId = if (isChatC2) R.raw.mayak_chat_c2 else R.raw.mayak_radar_r1
            previewPlayer = MediaPlayer.create(context.applicationContext, resId)?.apply {
                setOnCompletionListener { it.release() }
                start()
            }
        } catch (_: Exception) {
        }
    }

    private fun canPostNotifications(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
