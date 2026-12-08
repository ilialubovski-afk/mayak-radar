package com.mayak.radar.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.mayak.radar.data.MayakRepository
import com.mayak.radar.data.MayakUiState
import com.mayak.radar.model.AppLanguage
import com.mayak.radar.model.NetworkMode
import com.mayak.radar.model.QrLinkMode
import com.mayak.radar.model.RadarSignal
import com.mayak.radar.model.SignalCategory
import com.mayak.radar.model.ThemeMode
import com.mayak.radar.service.MayakBackgroundService
import kotlinx.coroutines.flow.StateFlow

class MayakViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = MayakRepository.getInstance(application)
    val ui: StateFlow<MayakUiState> = repo.ui

    fun startMeshAndLocation() {
        repo.startMeshAndLocation()
        if (ui.value.backgroundServiceEnabled) {
            MayakBackgroundService.start(getApplication())
        }
    }

    fun setLanguage(lang: AppLanguage) = repo.setLanguage(lang)
    fun setThemeMode(mode: ThemeMode) = repo.setThemeMode(mode)
    fun toggleLightDark() = repo.toggleLightDark()
    fun setNetworkMode(mode: NetworkMode) = repo.setNetworkMode(mode)

    fun setBackgroundServiceEnabled(enabled: Boolean) {
        repo.setBackgroundServiceEnabled(enabled)
        if (enabled) {
            MayakBackgroundService.start(getApplication())
        } else {
            MayakBackgroundService.stop(getApplication())
        }
    }

    fun setDemoMode(enabled: Boolean) = repo.setDemoMode(enabled)
    fun selectCategory(cat: SignalCategory?) = repo.selectCategory(cat)

    fun updateQrSettings(
        plate: String = ui.value.qrPlateNumber,
        caption: String = ui.value.qrCaption,
        mode: QrLinkMode = ui.value.qrLinkMode,
        contact: String = ui.value.qrContactValue
    ) = repo.updateQrSettings(plate, caption, mode, contact)

    fun clearToast() = repo.clearToast()

    fun broadcastSignal(
        category: SignalCategory,
        presetCode: String?,
        customText: String,
        ttlMinutes: Int
    ): Boolean = repo.broadcastSignal(category, presetCode, customText, ttlMinutes)

    fun reportSignal(signalId: String) = repo.reportSignal(signalId)
    fun openOrStartChat(signal: RadarSignal) { repo.openOrStartChat(signal) }
    fun openChat(threadId: String?) = repo.openChat(threadId)

    fun sendChatMessage(threadId: String, text: String, quickReplyCode: String? = null): Boolean =
        repo.sendChatMessage(threadId, text, quickReplyCode)

    fun solveAndEraseChat(threadId: String) = repo.solveAndEraseChat(threadId)
}
