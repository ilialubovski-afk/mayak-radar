package com.mayak.radar.viewmodel

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.mayak.radar.data.AppPreferences
import com.mayak.radar.i18n.Strings
import com.mayak.radar.model.AppLanguage
import com.mayak.radar.model.ChatMessage
import com.mayak.radar.model.ChatThread
import com.mayak.radar.model.NetworkMode
import com.mayak.radar.model.QrLinkMode
import com.mayak.radar.model.RadarSignal
import com.mayak.radar.model.SignalCategory
import com.mayak.radar.model.ThemeMode
import com.mayak.radar.model.TransportChannel
import com.mayak.radar.network.CloudSyncClient
import com.mayak.radar.network.NearbyMeshManager
import com.mayak.radar.service.MayakMeshService
import com.mayak.radar.util.AntiSpam
import com.mayak.radar.util.SoundAlerts
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.system.exitProcess

object MayakSharedStore {
    val signalsFlow = MutableStateFlow<List<RadarSignal>>(emptyList())
    var currentLanguage: AppLanguage = AppLanguage.RU
}

data class MayakUiState(
    val language: AppLanguage = AppLanguage.RU,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val networkMode: NetworkMode = NetworkMode.HYBRID_AUTO,
    val hasInternet: Boolean = true,
    val meshActive: Boolean = false,
    val meshPeers: Int = 0,
    val signals: List<RadarSignal> = emptyList(),
    val selectedCategory: SignalCategory? = null,
    val chats: List<ChatThread> = emptyList(),
    val activeChatId: String? = null,
    val firebaseDbUrl: String = "",
    val webQrBaseUrl: String = "",
    val qrPlateNumber: String = "A 777 MP 123",
    val qrCaption: String = "",
    val qrLinkMode: QrLinkMode = QrLinkMode.SMS,
    val qrContactValue: String = "+79000000000",
    val deviceId: String = "",
    val myLat: Double = 0.0,
    val myLng: Double = 0.0,
    val toastMessage: String? = null
) {
    val isUsingMesh: Boolean
        get() = networkMode == NetworkMode.MESH_ONLY || !hasInternet || firebaseDbUrl.isBlank()

    val totalUnreadChats: Int
        get() = chats.sumOf { it.unreadCount }
}

class MayakViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = AppPreferences(application)
    private val cloud = CloudSyncClient()
    private val fusedLocation = LocationServices.getFusedLocationProviderClient(application)
    private var pollingJob: Job? = null

    private val _ui = MutableStateFlow(
        MayakUiState(
            language = prefs.language,
            themeMode = prefs.themeMode,
            networkMode = prefs.networkMode,
            firebaseDbUrl = prefs.firebaseDbUrl,
            webQrBaseUrl = prefs.webQrBaseUrl,
            qrPlateNumber = prefs.qrPlateNumber,
            qrCaption = prefs.qrCaption.ifBlank { Strings.t("qr_card_default_caption", prefs.language) },
            qrLinkMode = prefs.qrLinkMode,
            qrContactValue = prefs.qrContactValue,
            deviceId = prefs.deviceId
        )
    )
    val ui: StateFlow<MayakUiState> = _ui.asStateFlow()

    private val mesh = NearbyMeshManager(
        context = application,
        localDeviceId = prefs.deviceId,
        onPacketReceived = { json, isRelayed -> handleIncomingMeshPacket(json, isRelayed) }
    )

    init {
        MayakSharedStore.currentLanguage = prefs.language

        viewModelScope.launch {
            mesh.connectedPeerCount.collect { count ->
                _ui.update { it.copy(meshPeers = count) }
            }
        }
        viewModelScope.launch {
            mesh.isActive.collect { active ->
                _ui.update { it.copy(meshActive = active) }
            }
        }

        pollingJob = viewModelScope.launch {
            while (isActive) {
                val online = checkInternet(getApplication())
                _ui.update { state ->
                    val now = System.currentTimeMillis()
                    val filtered = state.signals.filter { it.expiresAtMillis > now }
                    MayakSharedStore.signalsFlow.value = filtered
                    state.copy(
                        hasInternet = online,
                        signals = filtered
                    )
                }
                if (online && _ui.value.networkMode == NetworkMode.HYBRID_AUTO && _ui.value.firebaseDbUrl.isNotBlank()) {
                    syncCloudData()
                }
                delay(5000L)
            }
        }
    }

    fun startMeshAndLocation() {
        MayakMeshService.start(getApplication())
        mesh.start()
        try {
            fusedLocation.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    _ui.update { it.copy(myLat = loc.latitude, myLng = loc.longitude) }
                }
            }
        } catch (_: SecurityException) {
        }
    }

    fun shutdownAndExit(activity: Activity?) {
        pollingJob?.cancel()
        mesh.stop()
        MayakMeshService.stop(getApplication())
        activity?.finishAffinity()
        exitProcess(0)
    }

    fun setLanguage(lang: AppLanguage) {
        val oldDefault = Strings.t("qr_card_default_caption", _ui.value.language)
        prefs.language = lang
        MayakSharedStore.currentLanguage = lang
        _ui.update { state ->
            val updatedCaption = if (state.qrCaption == oldDefault || state.qrCaption.isBlank()) {
                Strings.t("qr_card_default_caption", lang)
            } else state.qrCaption
            state.copy(language = lang, qrCaption = updatedCaption)
        }
    }

    fun cycleLanguage() {
        val list = AppLanguage.entries
        val next = list[(list.indexOf(_ui.value.language) + 1) % list.size]
        setLanguage(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.themeMode = mode
        _ui.update { it.copy(themeMode = mode) }
    }

    fun toggleLightDark() {
        val next = if (_ui.value.themeMode == ThemeMode.LIGHT) ThemeMode.DARK else ThemeMode.LIGHT
        setThemeMode(next)
    }

    fun setNetworkMode(mode: NetworkMode) {
        prefs.networkMode = mode
        _ui.update { it.copy(networkMode = mode) }
    }

    fun selectCategory(cat: SignalCategory?) {
        _ui.update { it.copy(selectedCategory = cat) }
    }

    fun updateQrSettings(
        plate: String = _ui.value.qrPlateNumber,
        caption: String = _ui.value.qrCaption,
        mode: QrLinkMode = _ui.value.qrLinkMode,
        contact: String = _ui.value.qrContactValue
    ) {
        prefs.qrPlateNumber = plate
        prefs.qrCaption = caption
        prefs.qrLinkMode = mode
        prefs.qrContactValue = contact
        _ui.update {
            it.copy(
                qrPlateNumber = plate,
                qrCaption = caption,
                qrLinkMode = mode,
                qrContactValue = contact
            )
        }
    }

    fun saveCloudSettings(dbUrl: String, webUrl: String) {
        prefs.firebaseDbUrl = dbUrl
        prefs.webQrBaseUrl = webUrl
        _ui.update {
            it.copy(
                firebaseDbUrl = prefs.firebaseDbUrl,
                webQrBaseUrl = prefs.webQrBaseUrl,
                toastMessage = Strings.t("cloud_saved", it.language)
            )
        }
    }

    fun clearToast() {
        _ui.update { it.copy(toastMessage = null) }
    }

    fun broadcastSignal(
        category: SignalCategory,
        presetCode: String?,
        customText: String,
        ttlMinutes: Int
    ) {
        val cleanText = customText.trim()
        if (AntiSpam.containsForbiddenContent(cleanText)) {
            _ui.update { it.copy(toastMessage = Strings.t("antispam_blocked", it.language)) }
            return
        }
        val now = System.currentTimeMillis()
        val channel = if (_ui.value.isUsingMesh) TransportChannel.BT_DIRECT else TransportChannel.ONLINE_GPS
        val signal = RadarSignal(
            senderId = _ui.value.deviceId,
            senderLabel = "You (${_ui.value.deviceId.takeLast(4)})",
            category = category,
            presetCode = presetCode,
            customText = cleanText,
            createdAtMillis = now,
            expiresAtMillis = now + ttlMinutes * 60_000L,
            channel = channel,
            distanceMeters = 5,
            isMine = true,
            lat = _ui.value.myLat,
            lng = _ui.value.myLng
        )

        _ui.update {
            val next = listOf(signal) + it.signals
            MayakSharedStore.signalsFlow.value = next
            it.copy(signals = next)
        }
        mesh.broadcast(signal.toJson())

        if (!_ui.value.isUsingMesh && _ui.value.firebaseDbUrl.isNotBlank()) {
            viewModelScope.launch {
                cloud.publishSignal(_ui.value.firebaseDbUrl, signal)
            }
        }
    }

    fun reportSignal(signalId: String) {
        _ui.update { state ->
            val next = state.signals.filterNot { it.id == signalId }
            MayakSharedStore.signalsFlow.value = next
            state.copy(signals = next)
        }
    }

    fun openOrStartChat(signal: RadarSignal) {
        val existing = _ui.value.chats.firstOrNull { it.signalId == signal.id }
        if (existing != null) {
            openChat(existing.id)
            return
        }
        val title = if (signal.presetCode != null) {
            Strings.presetText(signal.presetCode, _ui.value.language)
        } else signal.customText

        val thread = ChatThread(
            id = "chat_${signal.id}",
            signalId = signal.id,
            title = title,
            presetCode = signal.presetCode,
            category = signal.category,
            channel = signal.channel,
            peerLabel = signal.senderLabel,
            messages = emptyList(),
            unreadCount = 0
        )
        _ui.update {
            it.copy(
                chats = listOf(thread) + it.chats,
                activeChatId = thread.id
            )
        }
    }

    fun openChat(threadId: String?) {
        _ui.update { state ->
            state.copy(
                activeChatId = threadId,
                chats = state.chats.map {
                    if (it.id == threadId) it.copy(unreadCount = 0) else it
                }
            )
        }
    }

    fun sendChatMessage(threadId: String, text: String, quickReplyCode: String? = null) {
        val clean = text.trim()
        if (clean.isEmpty() && quickReplyCode == null) return
        if (AntiSpam.containsForbiddenContent(clean)) {
            _ui.update { it.copy(toastMessage = Strings.t("antispam_blocked", it.language)) }
            return
        }
        val thread = _ui.value.chats.firstOrNull { it.id == threadId } ?: return
        val msg = ChatMessage(
            threadId = threadId,
            senderId = _ui.value.deviceId,
            text = clean,
            quickReplyCode = quickReplyCode,
            isMine = true
        )
        appendMessage(threadId, msg, markUnread = false)

        mesh.broadcast(msg.toJson())

        if (_ui.value.firebaseDbUrl.isNotBlank() &&
            (thread.channel == TransportChannel.ONLINE_GPS || thread.channel == TransportChannel.QR_WEB)
        ) {
            viewModelScope.launch {
                cloud.sendChatMessage(_ui.value.firebaseDbUrl, threadId, msg)
            }
        }
    }

    fun solveAndEraseChat(threadId: String) {
        val thread = _ui.value.chats.firstOrNull { it.id == threadId }
        _ui.update { state ->
            val nextSignals = if (thread != null) state.signals.filterNot { it.id == thread.signalId } else state.signals
            MayakSharedStore.signalsFlow.value = nextSignals
            state.copy(
                chats = state.chats.filterNot { it.id == threadId },
                signals = nextSignals,
                activeChatId = if (state.activeChatId == threadId) null else state.activeChatId
            )
        }
        if (thread != null) {
            val erasePacket = JSONObject().apply {
                put("type", "ERASE")
                put("id", "erase_${thread.signalId}_${System.currentTimeMillis()}")
                put("signalId", thread.signalId)
                put("threadId", thread.id)
                put("hops", 0)
            }
            mesh.broadcast(erasePacket)
            if (_ui.value.firebaseDbUrl.isNotBlank()) {
                viewModelScope.launch {
                    cloud.deleteSignal(_ui.value.firebaseDbUrl, thread.signalId)
                    cloud.deleteRoom(_ui.value.firebaseDbUrl, thread.id)
                }
            }
        }
    }

    private fun handleIncomingMeshPacket(json: JSONObject, isRelayed: Boolean) {
        when (json.optString("type")) {
            "SIGNAL" -> {
                val channel = if (isRelayed) TransportChannel.BT_MESH_RELAY else TransportChannel.BT_DIRECT
                val signal = RadarSignal.fromJson(
                    obj = json,
                    channel = channel,
                    myDeviceId = _ui.value.deviceId,
                    distanceMeters = if (isRelayed) 75 else 25
                )
                if (AntiSpam.containsForbiddenContent(signal.customText)) return
                var added = false
                _ui.update { state ->
                    if (state.signals.any { it.id == signal.id }) state
                    else {
                        added = true
                        val next = listOf(signal) + state.signals
                        MayakSharedStore.signalsFlow.value = next
                        state.copy(signals = next)
                    }
                }
                if (added && !signal.isMine) {
                    SoundAlerts.playR1()
                }
            }
            "CHAT" -> {
                val msg = ChatMessage.fromJson(json, _ui.value.deviceId)
                if (msg.isMine || AntiSpam.containsForbiddenContent(msg.text)) return
                ensureThreadAndAppend(msg, TransportChannel.BT_DIRECT)
                SoundAlerts.playC2()
            }
            "ERASE" -> {
                val sigId = json.optString("signalId")
                val thId = json.optString("threadId")
                _ui.update { state ->
                    val nextSignals = state.signals.filterNot { it.id == sigId }
                    MayakSharedStore.signalsFlow.value = nextSignals
                    state.copy(
                        signals = nextSignals,
                        chats = state.chats.filterNot { it.id == thId },
                        activeChatId = if (state.activeChatId == thId) null else state.activeChatId
                    )
                }
            }
        }
    }

    private fun ensureThreadAndAppend(msg: ChatMessage, fallbackChannel: TransportChannel) {
        val exists = _ui.value.chats.any { it.id == msg.threadId }
        if (!exists) {
            val sigId = msg.threadId.removePrefix("chat_")
            val sig = _ui.value.signals.firstOrNull { it.id == sigId }
            val thread = ChatThread(
                id = msg.threadId,
                signalId = sigId,
                title = sig?.let {
                    if (it.presetCode != null) Strings.presetText(it.presetCode, _ui.value.language)
                    else it.customText
                } ?: "QR / Direct Chat",
                presetCode = sig?.presetCode,
                category = sig?.category ?: SignalCategory.AUTO,
                channel = sig?.channel ?: fallbackChannel,
                peerLabel = msg.senderId.take(10),
                messages = emptyList(),
                unreadCount = 0
            )
            _ui.update { it.copy(chats = listOf(thread) + it.chats) }
        }
        appendMessage(msg.threadId, msg, markUnread = _ui.value.activeChatId != msg.threadId)
    }

    private fun appendMessage(threadId: String, msg: ChatMessage, markUnread: Boolean) {
        _ui.update { state ->
            state.copy(
                chats = state.chats.map { thread ->
                    if (thread.id != threadId) thread
                    else if (thread.messages.any { it.id == msg.id }) thread
                    else thread.copy(
                        messages = thread.messages + msg,
                        unreadCount = if (markUnread) thread.unreadCount + 1 else thread.unreadCount
                    )
                }
            )
        }
    }

    private suspend fun syncCloudData() {
        val dbUrl = _ui.value.firebaseDbUrl
        if (dbUrl.isBlank()) return
        val onlineSignals = cloud.fetchNearbySignals(
            dbUrl = dbUrl,
            myDeviceId = _ui.value.deviceId,
            myLat = _ui.value.myLat,
            myLng = _ui.value.myLng
        ).filterNot { AntiSpam.containsForbiddenContent(it.customText) }

        if (onlineSignals.isNotEmpty()) {
            var hasNew = false
            _ui.update { state ->
                val existingIds = state.signals.map { it.id }.toSet()
                val fresh = onlineSignals.filterNot { it.id in existingIds }
                if (fresh.isNotEmpty()) hasNew = true
                val next = fresh + state.signals
                MayakSharedStore.signalsFlow.value = next
                state.copy(signals = next)
            }
            if (hasNew) SoundAlerts.playR1()
        }

        val qrRoomId = "qr_${_ui.value.deviceId}"
        val qrMessages = cloud.fetchRoomMessages(dbUrl, qrRoomId, _ui.value.deviceId)
        if (qrMessages.isNotEmpty()) {
            qrMessages.forEach { msg ->
                ensureThreadAndAppend(msg.copy(threadId = qrRoomId), TransportChannel.QR_WEB)
            }
        }

        _ui.value.chats.filter { it.channel == TransportChannel.ONLINE_GPS }.forEach { thread ->
            val msgs = cloud.fetchRoomMessages(dbUrl, thread.id, _ui.value.deviceId)
            msgs.forEach { msg ->
                appendMessage(thread.id, msg, markUnread = !msg.isMine && _ui.value.activeChatId != thread.id)
            }
        }
    }

    private fun checkInternet(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onCleared() {
        super.onCleared()
        mesh.stop()
    }
}
