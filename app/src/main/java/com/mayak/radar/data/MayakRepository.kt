package com.mayak.radar.data

import android.content.Context
import com.google.android.gms.location.LocationServices
import com.mayak.radar.BuildConfig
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
import com.mayak.radar.network.InternetTransport
import com.mayak.radar.network.NearbyMeshManager
import com.mayak.radar.network.NetworkMonitor
import com.mayak.radar.notifications.MayakNotificationManager
import com.mayak.radar.util.AntiSpam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject

data class MayakUiState(
    val language: AppLanguage = AppLanguage.RU,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val networkMode: NetworkMode = NetworkMode.HYBRID_AUTO,
    val hasInternet: Boolean = false,
    val internetTransport: InternetTransport = InternetTransport.NONE,
    val meshActive: Boolean = false,
    val meshPeers: Int = 0,
    val backgroundServiceEnabled: Boolean = true,
    val demoModeEnabled: Boolean = true,
    val signals: List<RadarSignal> = emptyList(),
    val selectedCategory: SignalCategory? = null,
    val chats: List<ChatThread> = emptyList(),
    val activeChatId: String? = null,
    val firebaseDbUrl: String = BuildConfig.FIREBASE_DB_URL,
    val webQrBaseUrl: String = BuildConfig.WEB_QR_BASE_URL,
    val qrPlateNumber: String = "A 777 MP 123",
    val qrCaption: String = "",
    val qrLinkMode: QrLinkMode = QrLinkMode.TELEGRAM,
    val qrContactValue: String = "mayak_driver",
    val deviceId: String = "",
    val myLat: Double = 0.0,
    val myLng: Double = 0.0,
    val toastMessage: String? = null
) {
    val isCloudConfigured: Boolean
        get() = firebaseDbUrl.isNotBlank()

    val isUsingMeshOnly: Boolean
        get() = networkMode == NetworkMode.MESH_ONLY || !hasInternet || !isCloudConfigured

    val totalUnreadChats: Int
        get() = chats.sumOf { it.unreadCount }
}

class MayakRepository private constructor(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val prefs = AppPreferences(appContext)
    private val cloud = CloudSyncClient()
    private val networkMonitor = NetworkMonitor(appContext)
    private val fusedLocation = LocationServices.getFusedLocationProviderClient(appContext)

    private val embeddedDbUrl = BuildConfig.FIREBASE_DB_URL.ifBlank { prefs.firebaseDbUrl }
    private val embeddedWebUrl = BuildConfig.WEB_QR_BASE_URL.ifBlank { prefs.webQrBaseUrl }

    private val _ui = MutableStateFlow(
        MayakUiState(
            language = prefs.language,
            themeMode = prefs.themeMode,
            networkMode = prefs.networkMode,
            backgroundServiceEnabled = prefs.backgroundServiceEnabled,
            demoModeEnabled = prefs.demoModeEnabled,
            firebaseDbUrl = embeddedDbUrl,
            webQrBaseUrl = embeddedWebUrl,
            qrPlateNumber = prefs.qrPlateNumber,
            qrCaption = prefs.qrCaption.ifBlank { Strings.t("qr_card_default_caption", prefs.language) },
            qrLinkMode = prefs.qrLinkMode,
            qrContactValue = prefs.qrContactValue,
            deviceId = prefs.deviceId
        )
    )
    val ui: StateFlow<MayakUiState> = _ui.asStateFlow()

    private val mesh = NearbyMeshManager(
        context = appContext,
        localDeviceId = prefs.deviceId,
        onPacketReceived = { json, isRelayed -> handleIncomingMeshPacket(json, isRelayed) }
    )

    init {
        MayakNotificationManager.ensureChannels(appContext)
        refreshDemoSignals()
        networkMonitor.start()

        scope.launch {
            var wasOnline = false
            networkMonitor.status.collect { net ->
                _ui.update {
                    it.copy(
                        hasInternet = net.isValidatedOnline,
                        internetTransport = net.transport
                    )
                }
                if (net.isValidatedOnline && !wasOnline &&
                    _ui.value.networkMode == NetworkMode.HYBRID_AUTO &&
                    _ui.value.isCloudConfigured
                ) {
                    syncCloudData()
                }
                wasOnline = net.isValidatedOnline
            }
        }

        scope.launch {
            mesh.connectedPeerCount.collect { count ->
                _ui.update { it.copy(meshPeers = count) }
            }
        }
        scope.launch {
            mesh.isActive.collect { active ->
                _ui.update { it.copy(meshActive = active) }
            }
        }

        scope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                _ui.update { state ->
                    state.copy(signals = state.signals.filter { it.expiresAtMillis > now })
                }
                if (!_ui.value.isUsingMeshOnly) {
                    syncCloudData()
                }
                delay(5000L)
            }
        }
    }

    fun startMeshAndLocation() {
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

    fun setLanguage(lang: AppLanguage) {
        val oldDefault = Strings.t("qr_card_default_caption", _ui.value.language)
        prefs.language = lang
        _ui.update { state ->
            val updatedCaption = if (state.qrCaption == oldDefault || state.qrCaption.isBlank()) {
                Strings.t("qr_card_default_caption", lang)
            } else state.qrCaption
            state.copy(language = lang, qrCaption = updatedCaption)
        }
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
        if (mode == NetworkMode.HYBRID_AUTO && _ui.value.hasInternet && _ui.value.isCloudConfigured) {
            scope.launch { syncCloudData() }
        }
    }

    fun setBackgroundServiceEnabled(enabled: Boolean) {
        prefs.backgroundServiceEnabled = enabled
        _ui.update { it.copy(backgroundServiceEnabled = enabled) }
    }

    fun setDemoMode(enabled: Boolean) {
        prefs.demoModeEnabled = enabled
        _ui.update { it.copy(demoModeEnabled = enabled) }
        refreshDemoSignals()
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

    fun clearToast() {
        _ui.update { it.copy(toastMessage = null) }
    }

    fun broadcastSignal(
        category: SignalCategory,
        presetCode: String?,
        customText: String,
        ttlMinutes: Int
    ): Boolean {
        val trimmed = customText.trim()
        if (presetCode == null) {
            val check = AntiSpam.validate(trimmed)
            if (!check.isAllowed) {
                val key = check.stringKey ?: "antispam_blocked"
                _ui.update { it.copy(toastMessage = Strings.t(key, it.language)) }
                return false
            }
        }

        val now = System.currentTimeMillis()
        val channel = if (_ui.value.isUsingMeshOnly) TransportChannel.BT_DIRECT else TransportChannel.ONLINE_GPS
        val signal = RadarSignal(
            senderId = _ui.value.deviceId,
            senderLabel = "You (${_ui.value.deviceId.takeLast(4)})",
            category = category,
            presetCode = presetCode,
            customText = trimmed,
            createdAtMillis = now,
            expiresAtMillis = now + ttlMinutes * 60_000L,
            channel = channel,
            distanceMeters = 5,
            isMine = true,
            lat = _ui.value.myLat,
            lng = _ui.value.myLng
        )

        _ui.update { it.copy(signals = listOf(signal) + it.signals) }
        mesh.broadcast(signal.toJson())

        if (!_ui.value.isUsingMeshOnly) {
            scope.launch {
                cloud.publishSignal(_ui.value.firebaseDbUrl, signal)
            }
        }
        return true
    }

    fun reportSignal(signalId: String) {
        _ui.update { state ->
            state.copy(signals = state.signals.filterNot { it.id == signalId })
        }
    }

    fun openOrStartChat(signal: RadarSignal): ChatThread {
        val existing = _ui.value.chats.firstOrNull { it.signalId == signal.id }
        if (existing != null) {
            openChat(existing.id)
            return existing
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
        return thread
    }

    fun openChat(threadId: String?) {
        if (threadId != null) {
            MayakNotificationManager.cancelThreadNotification(appContext, threadId)
        }
        _ui.update { state ->
            state.copy(
                activeChatId = threadId,
                chats = state.chats.map {
                    if (it.id == threadId) it.copy(unreadCount = 0) else it
                }
            )
        }
    }

    fun markThreadRead(threadId: String) {
        _ui.update { state ->
            state.copy(
                chats = state.chats.map {
                    if (it.id == threadId) it.copy(unreadCount = 0) else it
                }
            )
        }
    }

    fun sendChatMessage(threadId: String, text: String, quickReplyCode: String? = null): Boolean {
        val clean = text.trim()
        if (clean.isEmpty() && quickReplyCode == null) return false

        if (quickReplyCode == null) {
            val check = AntiSpam.validate(clean)
            if (!check.isAllowed) {
                val key = check.stringKey ?: "antispam_blocked"
                _ui.update { it.copy(toastMessage = Strings.t(key, it.language)) }
                return false
            }
        }

        val thread = _ui.value.chats.firstOrNull { it.id == threadId } ?: return false
        val msg = ChatMessage(
            threadId = threadId,
            senderId = _ui.value.deviceId,
            text = clean,
            quickReplyCode = quickReplyCode,
            isMine = true
        )
        appendMessage(threadId, msg, markUnread = false, notify = false)

        mesh.broadcast(msg.toJson())

        if (!_ui.value.isUsingMeshOnly) {
            scope.launch {
                cloud.sendChatMessage(_ui.value.firebaseDbUrl, threadId, msg)
            }
        }

        val relatedSignal = _ui.value.signals.firstOrNull { it.id == thread.signalId }
        if (relatedSignal?.isDemo == true) {
            scope.launch {
                delay(1400L)
                val reply = ChatMessage(
                    threadId = threadId,
                    senderId = relatedSignal.senderId,
                    text = "",
                    quickReplyCode = "QR_TWO_MIN",
                    isMine = false
                )
                appendMessage(
                    threadId = threadId,
                    msg = reply,
                    markUnread = _ui.value.activeChatId != threadId,
                    notify = _ui.value.activeChatId != threadId
                )
            }
        }
        return true
    }

    fun solveAndEraseChat(threadId: String) {
        val thread = _ui.value.chats.firstOrNull { it.id == threadId }
        MayakNotificationManager.cancelThreadNotification(appContext, threadId)
        _ui.update { state ->
            state.copy(
                chats = state.chats.filterNot { it.id == threadId },
                signals = if (thread != null) state.signals.filterNot { it.id == thread.signalId } else state.signals,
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
            if (_ui.value.isCloudConfigured && _ui.value.hasInternet) {
                scope.launch {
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
                val raw = RadarSignal.fromJson(
                    obj = json,
                    channel = channel,
                    myDeviceId = _ui.value.deviceId,
                    distanceMeters = if (isRelayed) 75 else 25
                )
                // Defense-in-depth: drop or scrub abusive/phone signals from modified clients
                val signal = if (raw.presetCode == null && !AntiSpam.validate(raw.customText).isAllowed) {
                    return
                } else raw

                var added = false
                _ui.update { state ->
                    if (state.signals.any { it.id == signal.id }) state
                    else {
                        added = true
                        state.copy(signals = listOf(signal) + state.signals)
                    }
                }
                if (added && !signal.isMine) {
                    MayakNotificationManager.showRadarSignalNotification(appContext, signal, _ui.value.language)
                }
            }
            "CHAT" -> {
                val rawMsg = ChatMessage.fromJson(json, _ui.value.deviceId)
                if (rawMsg.isMine) return
                val msg = if (rawMsg.quickReplyCode == null) {
                    rawMsg.copy(text = AntiSpam.sanitizeIncoming(rawMsg.text))
                } else rawMsg
                ensureThreadAndAppend(msg, TransportChannel.BT_DIRECT)
            }
            "ERASE" -> {
                val sigId = json.optString("signalId")
                val thId = json.optString("threadId")
                MayakNotificationManager.cancelThreadNotification(appContext, thId)
                _ui.update { state ->
                    state.copy(
                        signals = state.signals.filterNot { it.id == sigId },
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
                } ?: "QR Auto Chat",
                presetCode = sig?.presetCode,
                category = sig?.category ?: SignalCategory.AUTO,
                channel = sig?.channel ?: fallbackChannel,
                peerLabel = msg.senderId.take(10),
                messages = emptyList(),
                unreadCount = 0
            )
            _ui.update { it.copy(chats = listOf(thread) + it.chats) }
        }
        val shouldNotify = !msg.isMine && _ui.value.activeChatId != msg.threadId
        appendMessage(msg.threadId, msg, markUnread = shouldNotify, notify = shouldNotify)
    }

    private fun appendMessage(threadId: String, msg: ChatMessage, markUnread: Boolean, notify: Boolean) {
        var updatedThread: ChatThread? = null
        var inserted = false
        _ui.update { state ->
            state.copy(
                chats = state.chats.map { thread ->
                    if (thread.id != threadId) thread
                    else if (thread.messages.any { it.id == msg.id }) thread
                    else {
                        inserted = true
                        val next = thread.copy(
                            messages = thread.messages + msg,
                            unreadCount = if (markUnread) thread.unreadCount + 1 else thread.unreadCount
                        )
                        updatedThread = next
                        next
                    }
                }
            )
        }
        if (inserted && notify && updatedThread != null) {
            MayakNotificationManager.showChatNotification(appContext, updatedThread!!, msg, _ui.value.language)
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
        ).filter { it.presetCode != null || AntiSpam.validate(it.customText).isAllowed }

        if (onlineSignals.isNotEmpty()) {
            val freshSignals = mutableListOf<RadarSignal>()
            _ui.update { state ->
                val existingIds = state.signals.map { it.id }.toSet()
                val fresh = onlineSignals.filterNot { it.id in existingIds }
                freshSignals.addAll(fresh)
                state.copy(signals = fresh + state.signals)
            }
            freshSignals.filterNot { it.isMine }.forEach { sig ->
                MayakNotificationManager.showRadarSignalNotification(appContext, sig, _ui.value.language)
            }
        }

        val qrRoomId = "qr_${_ui.value.deviceId}"
        val qrMessages = cloud.fetchRoomMessages(dbUrl, qrRoomId, _ui.value.deviceId)
        if (qrMessages.isNotEmpty()) {
            qrMessages.forEach { raw ->
                val clean = if (raw.quickReplyCode == null) raw.copy(text = AntiSpam.sanitizeIncoming(raw.text)) else raw
                ensureThreadAndAppend(clean.copy(threadId = qrRoomId), TransportChannel.QR_WEB)
            }
        }

        _ui.value.chats.filter { it.channel == TransportChannel.ONLINE_GPS }.forEach { thread ->
            val msgs = cloud.fetchRoomMessages(dbUrl, thread.id, _ui.value.deviceId)
            msgs.forEach { raw ->
                val clean = if (raw.quickReplyCode == null) raw.copy(text = AntiSpam.sanitizeIncoming(raw.text)) else raw
                val shouldNotify = !clean.isMine && _ui.value.activeChatId != thread.id
                appendMessage(thread.id, clean, markUnread = shouldNotify, notify = shouldNotify)
            }
        }
    }

    private fun refreshDemoSignals() {
        if (!_ui.value.demoModeEnabled) {
            _ui.update { state -> state.copy(signals = state.signals.filterNot { it.isDemo }) }
            return
        }
        val now = System.currentTimeMillis()
        val demos = listOf(
            RadarSignal(
                id = "demo_taxi_1",
                senderId = "MK-419A",
                senderLabel = "Gate 14",
                category = SignalCategory.TAXI,
                presetCode = "TAXI_CENTER",
                expiresAtMillis = now + 42 * 60_000L,
                channel = TransportChannel.BT_DIRECT,
                distanceMeters = 35,
                angleDeg = 48f,
                isDemo = true
            ),
            RadarSignal(
                id = "demo_auto_2",
                senderId = "MK-882C",
                senderLabel = "P2 · B14",
                category = SignalCategory.AUTO,
                presetCode = "AUTO_JUMPSTART",
                expiresAtMillis = now + 28 * 60_000L,
                channel = TransportChannel.BT_MESH_RELAY,
                distanceMeters = 65,
                hops = 1,
                angleDeg = 165f,
                isDemo = true
            ),
            RadarSignal(
                id = "demo_help_3",
                senderId = "MK-205F",
                senderLabel = "Seat 18B",
                category = SignalCategory.HELP,
                presetCode = "HELP_CHARGER",
                expiresAtMillis = now + 55 * 60_000L,
                channel = TransportChannel.BT_DIRECT,
                distanceMeters = 18,
                angleDeg = 290f,
                isDemo = true
            ),
            RadarSignal(
                id = "demo_found_4",
                senderId = "MK-901K",
                senderLabel = "Lobby",
                category = SignalCategory.FOUND,
                presetCode = "FOUND_KEYS",
                expiresAtMillis = now + 85 * 60_000L,
                channel = TransportChannel.ONLINE_GPS,
                distanceMeters = 110,
                angleDeg = 225f,
                isDemo = true
            )
        )
        _ui.update { state ->
            val realOnly = state.signals.filterNot { it.isDemo }
            state.copy(signals = realOnly + demos)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: MayakRepository? = null

        fun getInstance(context: Context): MayakRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: MayakRepository(context.applicationContext).also { INSTANCE = it }
            }
    }
}
