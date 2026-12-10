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
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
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
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.mayak.radar.ui.components.RadarView
import com.mayak.radar.ui.theme.LocalMayakColors
import com.mayak.radar.util.AntiSpam
import com.mayak.radar.util.QrPlateGenerator
import com.mayak.radar.viewmodel.MayakUiState
import com.mayak.radar.viewmodel.MayakViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MayakApp(
    viewModel: MayakViewModel,
    onRequestPermissions: () -> Unit,
    onExitApp: () -> Unit
) {
    val state by viewModel.ui.collectAsState()
    val ext = LocalMayakColors.current
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateSheet by remember { mutableStateOf(false) }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val activeThread = state.chats.firstOrNull { it.id == state.activeChatId }
    if (activeThread != null) {
        ChatRoomScreen(
            thread = activeThread,
            lang = state.language,
            onBack = { viewModel.openChat(null) },
            onSend = { text, qr -> viewModel.sendChatMessage(activeThread.id, text, qr) },
            onSolveAndErase = { viewModel.solveAndEraseChat(activeThread.id) }
        )
        return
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
                                .background(if (state.isUsingMesh) ext.meshAmber else ext.onlineGreen)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = Strings.t("app_name", state.language),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            val modeTitle = if (state.isUsingMesh) {
                                "${Strings.t("status_mesh", state.language)} · ${state.meshPeers}${Strings.t("peers_short", state.language)}"
                            } else {
                                Strings.t("status_online", state.language)
                            }
                            Text(
                                text = modeTitle,
                                fontSize = 11.sp,
                                color = if (state.isUsingMesh) ext.meshAmber else ext.onlineGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = (if (state.isUsingMesh) ext.meshAmber else ext.onlineGreen).copy(alpha = 0.14f),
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
                                imageVector = if (state.isUsingMesh) Icons.Rounded.Bluetooth else Icons.Rounded.Public,
                                contentDescription = null,
                                tint = if (state.isUsingMesh) ext.meshAmber else ext.onlineGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (state.isUsingMesh) "Mesh" else "GPS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (state.isUsingMesh) ext.meshAmber else ext.onlineGreen
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .clickable { viewModel.cycleLanguage() }
                    ) {
                        Text(
                            text = state.language.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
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
                    onSaveCloud = viewModel::saveCloudSettings,
                    onRequestPermissions = onRequestPermissions,
                    onExitApp = onExitApp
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
                isMeshMode = state.isUsingMesh,
                rangeLabel = if (state.isUsingMesh) "Bluetooth / Wi-Fi Direct · 30–100m" else "Hybrid GPS · 300m"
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
                    text = "${signal.remainingMinutes()}${Strings.t("min_left", lang)}",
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
    var spamError by remember { mutableStateOf(false) }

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
            presetsForCat.
resetsForCat.forEach { preset ->
                val isSelected = selectedPreset == preset.id
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    border = if (isSelected) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedPreset = if (isSelected) null else preset.id
                        }
                ) {
                    Text(
                        text = Strings.presetText(preset.id, lang),
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            OutlinedTextField(
                value = customText,
                onValueChange = {
                    customText = it
                    spamError = false
                },
                label = { Text(Strings.t("custom_text_hint", lang)) },
                singleLine = false,
                maxLines = 3,
                isError = spamError,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            if (spamError) {
                Text(
                    text = Strings.t("antispam_warning", lang),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Strings.t("ttl_label", lang),
                    fontSize = 12.sp,
                    color = ext.textMuted
                )
                listOf(30, 60, 180).forEach { mins ->
                    FilterChip(
                        selected = ttlMinutes == mins,
                        onClick = { ttlMinutes = mins },
                        label = { Text("${mins}m") }
                    )
                }
            }

            Button(
                onClick = {
                    val textToSend = customText.trim()
                    if (selectedPreset == null && textToSend.isEmpty()) return@Button
                    if (textToSend.isNotEmpty() && !AntiSpam.isClean(textToSend)) {
                        spamError = true
                        return@Button
                    }
                    onSend(selectedCat, selectedPreset, textToSend, ttlMinutes)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = Strings.t("broadcast_btn", lang),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ChatsListScreen(
    chats: List<ChatThread>,
    lang: AppLanguage,
    onOpenChat: (String) -> Unit
) {
    val ext = LocalMayakColors.current

    if (chats.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubble,
                    contentDescription = null,
                    tint = ext.textMuted,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = Strings.t("no_chats_title", lang),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.textMuted
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(chats, key = { it.id }) { thread ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenChat(thread.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sensors,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = thread.peerName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val preview = thread.messages.lastOrNull()?.text ?: thread.signalSummary
                        Text(
                            text = preview,
                            fontSize = 13.sp,
                            color = ext.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (thread.unreadCount > 0) {
                        Badge {
                            Text(thread.unreadCount.toString())
                        }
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
    onSend: (String, Boolean) -> Unit,
    onSolveAndErase: () -> Unit
) {
    val ext = LocalMayakColors.current
    var input by remember { mutableStateOf("") }
    var shareQr by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                },
                title = {
                    Column {
                        Text(
                            text = thread.peerName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = thread.signalSummary,
                            fontSize = 11.sp,
                            color = ext.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSolveAndErase) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ext.onlineGreen
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(thread.messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (msg.isMine) {
                                MaterialTheme.colorScheme.primary
                            } else {
