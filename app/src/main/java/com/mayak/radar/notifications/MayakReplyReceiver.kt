package com.mayak.radar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.mayak.radar.data.MayakRepository
import com.mayak.radar.util.AntiSpam

class MayakReplyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val threadId = intent.getStringExtra(MayakNotificationManager.EXTRA_THREAD_ID) ?: return
        val repo = MayakRepository.getInstance(context)

        when (intent.action) {
            MayakNotificationManager.ACTION_REPLY -> {
                val input = RemoteInput.getResultsFromIntent(intent)
                val replyText = input?.getCharSequence(MayakNotificationManager.KEY_TEXT_REPLY)?.toString()?.trim()
                if (!replyText.isNullOrBlank()) {
                    // Enforce censorship & phone-number guard even on voice/inline replies
                    if (AntiSpam.validate(replyText).isAllowed) {
                        repo.sendChatMessage(threadId, replyText, null)
                    }
                }
                MayakNotificationManager.cancelThreadNotification(context, threadId)
            }
            MayakNotificationManager.ACTION_MARK_READ -> {
                repo.markThreadRead(threadId)
                MayakNotificationManager.cancelThreadNotification(context, threadId)
            }
        }
    }
}
