package com.mayak.radar.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import com.mayak.radar.data.MayakRepository
import com.mayak.radar.i18n.Strings
import com.mayak.radar.notifications.MayakNotificationManager

class MayakBackgroundService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val repo = MayakRepository.getInstance(applicationContext)
        val state = repo.ui.value
        val statusText = if (state.isUsingMeshOnly) {
            Strings.t("status_mesh", state.language)
        } else {
            Strings.t("status_online", state.language)
        }
        val notif = MayakNotificationManager.buildForegroundNotification(
            context = this,
            lang = state.language,
            statusLine = statusText
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    MayakNotificationManager.BG_SERVICE_NOTIFICATION_ID,
                    notif,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(MayakNotificationManager.BG_SERVICE_NOTIFICATION_ID, notif)
            }
        } catch (_: Exception) {
            stopSelf()
            return START_NOT_STICKY
        }

        repo.startMeshAndLocation()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(
                    context.applicationContext,
                    Intent(context.applicationContext, MayakBackgroundService::class.java)
                )
            } catch (_: Exception) {
            }
        }

        fun stop(context: Context) {
            context.applicationContext.stopService(
                Intent(context.applicationContext, MayakBackgroundService::class.java)
            )
        }
    }
}
