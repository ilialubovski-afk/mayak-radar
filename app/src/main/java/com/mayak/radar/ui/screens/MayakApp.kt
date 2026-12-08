package com.mayak.radar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayak.radar.i18n.Strings
import com.mayak.radar.model.AppLanguage
import com.mayak.radar.model.ChatThread
import com.mayak.radar.model.NetworkMode
import com.mayak.radar.model.QrLinkMode
import com.mayak.radar.model.RadarSignal
import com.mayak.radar.model.SignalCategory
import com.mayak.radar.model.ThemeMode
import com.mayak.radar.model.TransportChannel
import com.mayak.radar.network.InternetTransport
import com.mayak.radar.ui.components.RadarView
import com.mayak.radar.ui.theme.LocalMayakColors
import com.mayak.radar.util.AntiSpam
import com.mayak.radar.util.QrPlateGenerator
import com.mayak.radar.data.MayakUiState
import com.mayak.radar.notifications.MayakNotificationManager
import androidx.compose.material.icons.rounded.VolumeUp
import com.mayak.radar.viewmodel.MayakViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MayakApp(
    viewModel: MayakViewModel,
    onRequestPermissions: () -> Unit
) {
    val state by viewModel.ui.collectAsState()
    val ext = LocalMayakColors.current
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showLangMenu by remember { mutableStateOf(false) }
    val layoutDir = if (state.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
    val activeThread = state.chats.firstOrNull { it.id == state.activeChatId }
    if (activeThread != null) {
        ChatRoomScreen(
            thread = activeThread,
            lang = state.language,
            onBack = { viewModel.openChat(null) },
            onSend = { text, qr -> viewModel.sendChatMessage(activeThread.id, text, qr) },
            onSolveAndErase = { viewModel.solveAndEraseChat(activeThread.id) }
        )
        return@CompositionLocalProvider
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (state.isUsingMeshOnly) ext.meshAmber else ext.onlineGreen)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = Strings.t("app_name", state.language),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            val transportTag = when (state.internetTransport) {
                                InternetTransport.WIFI -> "Wi-Fi"
                                InternetTransport.CELLULAR -> "4G/5G"
                                else -> "GPS"
                            }
                            val modeTitle = if (state.isUsingMeshOnly) {
                                "${Strings.t("status_mesh", state.language)} · ${state.meshPeers} ${Strings.t("peers_short", state.language)}"
                            } else {
                                "${Strings.t("status_online", state.language)} ($transportTag + Mesh)"
                            }
                            Text(
                                text = modeTitle,
                                fontSize = 11.sp,
                                color = if (state.isUsingMeshOnly) ext.meshAmber else ext.onlineGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = (if (state.isUsingMeshOnly) ext.meshAmber else ext.onlineGreen).copy(alpha = 0.14f),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .clickable {
                                val next = if (state.networkMode == NetworkMode.MESH_ONLY)
                                    NetworkMode.HYBRID_AUTO else NetworkMode.MESH_ONLY
                                viewModel.setNetworkMode(next)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (state.isUsingMeshOnly) Icons.Rounded.Bluetooth else Icons.Rounded.Public,
                                contentDescription = null,
                                tint = if (state.isUsingMeshOnly) ext.meshAmber else ext.onlineGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            val pillLabel = if (state.isUsingMeshOnly) {
                                if (state.networkMode == NetworkMode.MESH_ONLY) "Mesh" else "Auto·Mesh"
                            } else {
                                when (state.internetTransport) {
                                    InternetTransport.WIFI -> "Auto·Wi-Fi"
                                    InternetTransport.CELLULAR -> "Auto·4G"
                                    else -> "Auto·GPS"
                                }
                            }
                            Text(
                                text = pillLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (state.isUsingMeshOnly) ext.meshAmber else ext.onlineGreen
                            )
                        }
                    }

                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .padding(end = 2.dp)
                                .clickable { showLangMenu = true }
                        ) {
                            Text(
                                text = state.language.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showLangMenu,
                            onDismissRequest = { showLangMenu = false }
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${lang.label} · ${lang.nativeName}",
                                            fontWeight = if (lang == state.language) FontWeight.Bold else FontWeight.Normal,
                                            color = if (lang == state.language) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        viewModel.setLanguage(lang)
                                        showLangMenu = false
                                    }
                                )
                            }
                        }
                    }

                    IconButton(onClick = { viewModel.toggleLightDark() }) {
                        Icon(
                            imageVector = if (ext.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Theme"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text(Strings.t("new_signal", state.language), fontWeight = FontWeight.Bold) }
                )
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Sensors, contentDescription = null) },
                    label = { Text(Strings.t("tab_radar", state.language)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        BadgedBox(badge = {
                            if (state.totalUnreadChats > 0) {
                                Badge { Text(state.totalUnreadChats.toString()) }
                            }
                        }) {
                            Icon(Icons.Rounded.ChatBubble, contentDescription = null)
                        }
                    },
                    label = { Text(Strings.t("tab_chats", state.language)) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Build, contentDescription = null) },
                    label = { Text(Strings.t("tab_tools", state.language)) }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                0 -> RadarTabScreen(
                    state = state,
                    onSelectCategory = viewModel::selectCategory,
                    onRespond = { sig -> viewModel.openOrStartChat(sig) },
                    onReport = viewModel::reportSignal
                )
                1 -> ChatsListScreen(
                    state = state,
                    onOpenChat = { viewModel.openChat(it.id) }
                )
                2 -> ToolsTabScreen(
                    state = state,
                    onUpdateQr = viewModel::updateQrSettings,
                    onSetTheme = viewModel::setThemeMode,
                    onSetLang = viewModel::setLanguage,
                    onSetMeshOnly = { meshOnly ->
                        viewModel.setNetworkMode(if (meshOnly) NetworkMode.MESH_ONLY else NetworkMode.HYBRID_AUTO)
                    },
                    onSetBgService = viewModel::setBackgroundServiceEnabled,
                    onSetDemo = viewModel::setDemoMode,
                    onRequestPermissions = onRequestPermissions
                )
            }
        }
    }

    if (showCreateSheet) {
        CreateSignalSheet(
            lang = state.language,
            onDismiss = { showCreateSheet = false },
            onSend = { cat, preset, custom, ttl ->
                viewModel.broadcastSignal(cat, preset, custom, ttl)
                showCreateSheet = false
            }
        )
    }
    }
}

@Composable
private fun RadarTabScreen(
    state: MayakUiState,
    onSelectCategory: (SignalCategory?) -> Unit,
    onRespond: (RadarSignal) -> Unit,
    onReport: (String) -> Unit
) {
    val ext = LocalMayakColors.current
    val filtered = remember(state.signals, state.selectedCategory) {
        if (state.selectedCategory == null) state.signals
        else state.signals.filter { it.category == state.selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            RadarView(
                signals = filtered,
                isMeshMode = state.isUsingMeshOnly,
                rangeLabel = if (state.isUsingMeshOnly) "Bluetooth / Wi-Fi Direct · 30–100m" else "Hybrid GPS · 300m"
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text(Strings.t("all", state.language)) }
                )
                SignalCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat,
                        onClick = { onSelectCategory(if (state.selectedCategory == cat) null else cat) },
                        label = { Text(Strings.categoryName(cat, state.language)) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.cardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = Strings.t("no_signals", state.language),
                        color = ext.textMuted,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { signal ->
                SignalCard(
                    signal = signal,
                    lang = state.language,
                    onRespond = { onRespond(signal) },
                    onReport = { onReport(signal.id) }
                )
            }
        }
    }
}

@Composable
private fun SignalCard(
    signal: RadarSignal,
    lang: AppLanguage,
    onRespond: () -> Unit,
    onReport: () -> Unit
) {
    val ext = LocalMayakColors.current
    val catColor = when (signal.category) {
        SignalCategory.HELP -> ext.catHelp
        SignalCategory.TAXI -> ext.catTaxi
        SignalCategory.AUTO -> ext.catAuto
        SignalCategory.FOUND -> ext.catFound
    }
    val catIcon: ImageVector = when (signal.category) {
        SignalCategory.HELP -> Icons.Rounded.PanTool
        SignalCategory.TAXI -> Icons.Rounded.LocalTaxi
        SignalCategory.AUTO -> Icons.Rounded.DirectionsCar
        SignalCategory.FOUND -> Icons.Rounded.Search
    }
    val displayText = if (signal.presetCode != null) {
        Strings.presetText(signal.presetCode, lang)
    } else signal.customText

    val channelText = when (signal.channel) {
        TransportChannel.ONLINE_GPS -> Strings.t("channel_online", lang)
        TransportChannel.BT_DIRECT -> Strings.t("channel_bt", lang)
        TransportChannel.BT_MESH_RELAY -> "${Strings.t("channel_mesh", lang)} (${signal.hops})"
        TransportChannel.QR_WEB -> Strings.t("channel_qr", lang)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = catColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(catIcon, null, tint = catColor, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = Strings.categoryName(signal.category, lang),
                                color = catColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${signal.distanceMeters} ${Strings.t("meters", lang)} · $channelText",
                        fontSize = 11.sp,
                        color = ext.textMuted
                    )
                }

                Text(
                    text = "${signal.remainingMinutes()} ${Strings.t("min_left", lang)}",
                    fontSize = 11.sp,
                    color = ext.textMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = displayText,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 20.sp
            )

            if (signal.presetCode != null) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = Strings.t("offline_translated", lang),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (signal.isMine) Strings.t("your_signal", lang) else signal.senderLabel,
                    fontSize = 12.sp,
                    color = ext.textMuted
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!signal.isMine) {
                        IconButton(onClick = onReport, modifier = Modifier.size(34.dp)) {
                            Icon(
                                Icons.Rounded.Flag,
                                contentDescription = "Report",
                                tint = ext.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    Button(
                        onClick = onRespond,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (signal.isMine) Strings.t("open_chat", lang) else Strings.t("respond", lang),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateSignalSheet(
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSend: (SignalCategory, String?, String, Int) -> Unit
) {
    val ext = LocalMayakColors.current
    var selectedCat by remember { mutableStateOf(SignalCategory.HELP) }
    var selectedPreset by remember { mutableStateOf<String?>(null) }
    var customText by remember { mutableStateOf("") }
    var ttlMinutes by remember { mutableIntStateOf(60) }
    var blockReasonKey by remember { mutableStateOf<String?>(null) }

    val presetsForCat = remember(selectedCat) {
        Strings.OFFLINE_PRESETS.filter { it.category == selectedCat }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = Strings.t("create_signal_title", lang),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SignalCategory.entries.forEach { cat ->
                    val chosen = selectedCat == cat
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                selectedCat = cat
                                selectedPreset = null
                            }
                    ) {
                        Text(
                            text = Strings.categoryName(cat, lang),
                            color = if (chosen) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                        )
                    }
                }
            }

            Text(
                text = Strings.t("presets_label", lang),
                fontSize = 12.sp,
                color = ext.textMuted,
                fontWeight = FontWeight.Medium
            )
            presetsForCat.forEach { preset ->
                val isSelected = selectedPreset == preset.code
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedPreset = if (isSelected) null else preset.code
                            if (selectedPreset != null) customText = ""
                            blockReasonKey = null
                        }
                ) {
                    Text(
                        text = Strings.presetText(preset.code, lang),
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = customText,
                onValueChange = {
                    if (it.length <= 140) {
                        customText = it
                        if (it.isNotBlank()) selectedPreset = null
                        blockReasonKey = AntiSpam.validate(it).stringKey
                    }
                },
                label = { Text(Strings.t("custom_text_hint", lang), fontSize = 12.sp) },
                isError = blockReasonKey != null,
                supportingText = {
                    if (blockReasonKey != null) {
                        Text(Strings.t(blockReasonKey!!, lang), color = MaterialTheme.colorScheme.error)
                    } else {
                        Text("${customText.length}/140")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(Strings.t("ttl_label", lang), fontSize = 13.sp, color = ext.textMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30 to "30m", 60 to "1h", 120 to "2h").forEach { (mins, label) ->
                        FilterChip(
                            selected = ttlMinutes == mins,
                            onClick = { ttlMinutes = mins },
                            label = { Text(label) }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (blockReasonKey == null && (selectedPreset != null || customText.isNotBlank())) {
                        onSend(selectedCat, selectedPreset, customText, ttlMinutes)
                    }
                },
                enabled = blockReasonKey == null && (selectedPreset != null || customText.isNotBlank()),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(Strings.t("send_signal", lang), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun ChatsListScreen(
    state: MayakUiState,
    onOpenChat: (ChatThread) -> Unit
) {
    val ext = LocalMayakColors.current
    if (state.chats.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(Strings.t("no_chats", state.language), color = ext.textMuted, fontSize = 14.sp)
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(state.chats, key = { it.id }) { thread ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChat(thread) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = thread.presetCode?.let { Strings.presetText(it, state.language) } ?: thread.title,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        val lastMsg = thread.messages.lastOrNull()
                        val preview = when {
                            lastMsg == null -> thread.peerLabel
                            lastMsg.quickReplyCode != null -> Strings.quickReply(lastMsg.quickReplyCode, state.language)
                            else -> lastMsg.text
                        }
                        Text(preview, fontSize = 13.sp, color = ext.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (thread.unreadCount > 0) {
                        Badge { Text(thread.unreadCount.toString()) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatRoomScreen(
    thread: ChatThread,
    lang: AppLanguage,
    onBack: () -> Unit,
    onSend: (String, String?) -> Unit,
    onSolveAndErase: () -> Unit
) {
    val ext = LocalMayakColors.current
    var draft by remember { mutableStateOf("") }
    var chatBlockKey by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = thread.presetCode?.let { Strings.presetText(it, lang) } ?: thread.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val ch = when (thread.channel) {
                            TransportChannel.ONLINE_GPS -> Strings.t("channel_online", lang)
                            TransportChannel.BT_DIRECT -> Strings.t("channel_bt", lang)
                            TransportChannel.BT_MESH_RELAY -> Strings.t("channel_mesh", lang)
                            TransportChannel.QR_WEB -> Strings.t("channel_qr", lang)
                        }
                        Text("${thread.peerLabel} · $ch", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    Button(
                        onClick = onSolveAndErase,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(Strings.t("solve_and_erase", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(thread.messages, key = { it.id }) { msg ->
                    val text = if (msg.quickReplyCode != null) {
                        Strings.quickReply(msg.quickReplyCode, lang)
                    } else msg.text

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (msg.isMine) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = text,
                                color = if (msg.isMine) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Strings.QUICK_REPLY_CODES.forEach { code ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier.clickable { onSend("", code) }
                    ) {
                        Text(
                            text = Strings.quickReply(code, lang),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            if (chatBlockKey != null) {
                Text(
                    text = Strings.t(chatBlockKey!!, lang),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = {
                        draft = it
                        chatBlockKey = AntiSpam.validate(it).stringKey
                    },
                    isError = chatBlockKey != null,
                    placeholder = { Text(Strings.t("message_hint", lang)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val check = AntiSpam.validate(draft)
                        if (draft.isNotBlank() && check.isAllowed) {
                            onSend(draft, null)
                            draft = ""
                            chatBlockKey = null
                        } else {
                            chatBlockKey = check.stringKey
                        }
                    },
                    enabled = draft.isNotBlank() && chatBlockKey == null,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (draft.isNotBlank() && chatBlockKey == null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = if (draft.isNotBlank() && chatBlockKey == null) MaterialTheme.colorScheme.onPrimary
                        else ext.textMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolsTabScreen(
    state: MayakUiState,
    onUpdateQr: (String, String, QrLinkMode, String) -> Unit,
    onSetTheme: (ThemeMode) -> Unit,
    onSetLang: (AppLanguage) -> Unit,
    onSetMeshOnly: (Boolean) -> Unit,
    onSetBgService: (Boolean) -> Unit,
    onSetDemo: (Boolean) -> Unit,
    onRequestPermissions: () -> Unit
) {
    val context = LocalContext.current
    val ext = LocalMayakColors.current

    var savedBanner by remember { mutableStateOf(false) }

    val qrTargetUrl = remember(
        state.qrLinkMode,
        state.qrContactValue,
        state.deviceId,
        state.qrPlateNumber,
        state.webQrBaseUrl,
        state.firebaseDbUrl,
        state.language
    ) {
        QrPlateGenerator.buildTargetUrl(
            mode = state.qrLinkMode,
            contactValue = state.qrContactValue,
            deviceId = state.deviceId,
            plateNumber = state.qrPlateNumber,
            webQrBaseUrl = state.webQrBaseUrl,
            firebaseDbUrl = state.firebaseDbUrl,
            language = state.language
        )
    }

    val qrBitmap = remember(qrTargetUrl) {
        QrPlateGenerator.generateQrBitmap(qrTargetUrl, 420)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. REAL SCANNABLE QR AUTO PLATE GENERATOR (BOTH MODES)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.QrCode2, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        Strings.t("qr_section_title", state.language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        QrLinkMode.TELEGRAM to Strings.t("qr_mode_tg", state.language),
                        QrLinkMode.WHATSAPP to Strings.t("qr_mode_wa", state.language),
                        QrLinkMode.ANONYMOUS_WEB to Strings.t("qr_mode_anon", state.language),
                        QrLinkMode.CUSTOM_URL to Strings.t("qr_mode_url", state.language)
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = state.qrLinkMode == mode,
                            onClick = { onUpdateQr(state.qrPlateNumber, state.qrCaption, mode, state.qrContactValue) },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (ext.isDark) Color(0xFF09121D) else Color(0xFFF8FAFC),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.qrPlateNumber.uppercase().ifBlank { "A 777 MP" },
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(10.dp)
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Scannable QR Code",
                                modifier = Modifier.size(176.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = state.qrCaption,
                            fontSize = 12.sp,
                            color = ext.textMuted
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = qrTargetUrl,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (state.qrLinkMode == QrLinkMode.ANONYMOUS_WEB) {
                    Text(
                        text = Strings.t("qr_anon_info", state.language),
                        fontSize = 12.sp,
                        color = ext.textMuted
                    )
                } else {
                    val contactHint = when (state.qrLinkMode) {
                        QrLinkMode.TELEGRAM -> Strings.t("qr_contact_tg", state.language)
                        QrLinkMode.WHATSAPP -> Strings.t("qr_contact_wa", state.language)
                        else -> Strings.t("qr_contact_url", state.language)
                    }
                    OutlinedTextField(
                        value = state.qrContactValue,
                        onValueChange = { onUpdateQr(state.qrPlateNumber, state.qrCaption, state.qrLinkMode, it) },
                        label = { Text(contactHint, fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = state.qrPlateNumber,
                    onValueChange = { onUpdateQr(it, state.qrCaption, state.qrLinkMode, state.qrContactValue) },
                    label = { Text(Strings.t("qr_plate_hint", state.language), fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.qrCaption,
                    onValueChange = { onUpdateQr(state.qrPlateNumber, it, state.qrLinkMode, state.qrContactValue) },
                    label = { Text(Strings.t("qr_caption_hint", state.language), fontSize = 12.sp) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val bmp = QrPlateGenerator.renderPrintablePlate(
                                plateNumber = state.qrPlateNumber,
                                caption = state.qrCaption,
                                qrContent = qrTargetUrl,
                                darkCard = ext.isDark
                            )
                            savedBanner = QrPlateGenerator.saveToGallery(context, bmp, state.qrPlateNumber)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(Strings.t("save_png", state.language), fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            val bmp = QrPlateGenerator.renderPrintablePlate(
                                plateNumber = state.qrPlateNumber,
                                caption = state.qrCaption,
                                qrContent = qrTargetUrl,
                                darkCard = ext.isDark
                            )
                            QrPlateGenerator.sharePlate(context, bmp)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(Strings.t("share", state.language), fontSize = 13.sp)
                    }
                }

                if (savedBanner) {
                    Text(
                        text = Strings.t("saved_to_gallery", state.language),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 2. THEME SWITCHER (DARK + LIGHT + SYSTEM) & LANGUAGE
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(Strings.t("theme_title", state.language), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ThemeMode.DARK to Strings.t("theme_dark", state.language),
                        ThemeMode.LIGHT to Strings.t("theme_light", state.language),
                        ThemeMode.SYSTEM to Strings.t("theme_system", state.language)
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = state.themeMode == mode,
                            onClick = { onSetTheme(mode) },
                            label = { Text(label) }
                        )
                    }
                }

                Text(Strings.t("lang_title", state.language), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = state.language == lang,
                            onClick = { onSetLang(lang) },
                            label = { Text("${lang.label} · ${lang.nativeName}") }
                        )
                    }
                }
            }
        }

        // 3. HYBRID NETWORK & PERMISSIONS
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(Strings.t("network_title", state.language), fontWeight = FontWeight.Bold, fontSize = 15.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        Strings.t("mesh_only_switch", state.language),
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Switch(
                        checked = state.networkMode == NetworkMode.MESH_ONLY,
                        onCheckedChange = onSetMeshOnly
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        Strings.t("bg_service_switch", state.language),
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Switch(
                        checked = state.backgroundServiceEnabled,
                        onCheckedChange = onSetBgService
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        Strings.t("demo_signals_switch", state.language),
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Switch(
                        checked = state.demoModeEnabled,
                        onCheckedChange = onSetDemo
                    )
                }

                OutlinedButton(
                    onClick = onRequestPermissions,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Security, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(Strings.t("grant_permissions", state.language))
                }
            }
        }



        // 4. SIGNATURE SOUNDS (R1 + C2) & ANDROID AUTO STATUS
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(Strings.t("sound_test_title", state.language), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { MayakNotificationManager.previewSound(context, isChatC2 = false) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(Strings.t("sound_test_r1", state.language), fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { MayakNotificationManager.previewSound(context, isChatC2 = true) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(Strings.t("sound_test_c2", state.language), fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}
