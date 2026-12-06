package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import com.example.ui.components.UpiQrCodeCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppConfigEntity
import com.example.data.local.DepositRequestEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentEntryEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawRequestEntity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonEmber
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TigerOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    tournaments: List<TournamentEntity>,
    entries: List<TournamentEntryEntity>,
    users: List<UserEntity>,
    deposits: List<DepositRequestEntity>,
    withdraws: List<WithdrawRequestEntity>,
    appConfig: AppConfigEntity,
    onUpdateRoom: (
        tournamentId: Int,
        roomId: String,
        roomPass: String,
        scheduleLabel: String,
        status: TournamentStatus,
        pushNotification: Boolean
    ) -> Unit,
    onResetTournament: (Int) -> Unit,
    onScoreEntry: (TournamentEntryEntity, Int, Boolean) -> Unit,
    onApproveDeposit: (Long) -> Unit,
    onRejectDeposit: (Long) -> Unit,
    onApproveWithdraw: (Long, String) -> Unit,
    onRejectWithdraw: (Long) -> Unit,
    onAdjustUserCoins: (Long, Int, String) -> Unit,
    onUpdateOwnerPaymentConfig: (String, String, String) -> Unit,
    onUploadCustomQrImage: (Uri) -> Unit,
    onClearCustomQrImage: () -> Unit,
    onExitAdmin: () -> Unit
) {
    BackHandler { onExitAdmin() }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopAppBar(
            title = {
                Column {
                    Text("ADMIN CONTROL PANEL", style = MaterialTheme.typography.titleLarge, color = TigerOrange)
                    Text("Rooms • Push Alerts • Payments • Winnings", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            },
            navigationIcon = {
                IconButton(onClick = onExitAdmin, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianSurface)
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianSurface,
            contentColor = TigerOrange,
            edgePadding = 8.dp
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Rooms & Push") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Results (${entries.size})") })
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Deposits (${deposits.count { it.status == "PENDING" }})") }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("Withdraws (${withdraws.count { it.status == "PENDING" }})") }
            )
            Tab(selected = selectedTab == 4, onClick = { selectedTab = 4 }, text = { Text("Players (${users.size})") })
        }

        when (selectedTab) {
            0 -> AdminRoomsTab(
                tournaments = tournaments,
                onUpdateRoom = onUpdateRoom,
                onResetTournament = onResetTournament
            )
            1 -> AdminResultsTab(
                tournaments = tournaments,
                entries = entries,
                onScoreEntry = onScoreEntry
            )
            2 -> AdminDepositsAndQrTab(
                deposits = deposits,
                appConfig = appConfig,
                onApproveDeposit = onApproveDeposit,
                onRejectDeposit = onRejectDeposit,
                onUpdateOwnerPaymentConfig = onUpdateOwnerPaymentConfig,
                onUploadCustomQrImage = onUploadCustomQrImage,
                onClearCustomQrImage = onClearCustomQrImage
            )
            3 -> AdminWithdrawsTab(
                withdraws = withdraws,
                onApproveWithdraw = onApproveWithdraw,
                onRejectWithdraw = onRejectWithdraw
            )
            4 -> AdminPlayersTab(
                users = users,
                onAdjustUserCoins = onAdjustUserCoins
            )
        }
    }
}

@Composable
private fun AdminRoomsTab(
    tournaments: List<TournamentEntity>,
    onUpdateRoom: (Int, String, String, String, TournamentStatus, Boolean) -> Unit,
    onResetTournament: (Int) -> Unit
) {
    var selectedMatchId by rememberSaveable { mutableIntStateOf(tournaments.firstOrNull()?.id ?: 1) }
    val selectedMatch = tournaments.firstOrNull { it.id == selectedMatchId } ?: tournaments.firstOrNull()

    var roomId by remember(selectedMatch?.id, selectedMatch?.roomId) {
        mutableStateOf(selectedMatch?.roomId ?: "")
    }
    var roomPass by remember(selectedMatch?.id, selectedMatch?.roomPassword) {
        mutableStateOf(selectedMatch?.roomPassword ?: "")
    }
    var scheduleLabel by remember(selectedMatch?.id, selectedMatch?.scheduleLabel) {
        mutableStateOf(selectedMatch?.scheduleLabel ?: "Upcoming 8 PM")
    }
    var status by remember(selectedMatch?.id, selectedMatch?.status) {
        mutableStateOf(
            TournamentStatus.entries.firstOrNull { it.name == selectedMatch?.status }
                ?: TournamentStatus.UPCOMING
        )
    }
    var sendPush by rememberSaveable { mutableStateOf(true) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = TigerOrange,
        unfocusedBorderColor = ObsidianBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Select Tournament", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tournaments.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { t ->
                            FilterChip(
                                selected = t.id == selectedMatchId,
                                onClick = { selectedMatchId = t.id },
                                label = { Text("${t.title} (${t.entryCoins}C)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TigerOrange,
                                    selectedLabelColor = ObsidianBlack
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (selectedMatch != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Edit: ${selectedMatch.title} (${selectedMatch.joinedCount}/${selectedMatch.maxPlayers})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TigerOrange
                        )

                        OutlinedTextField(
                            value = roomId,
                            onValueChange = { roomId = it },
                            label = { Text("Room ID") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_room_id_input")
                        )

                        OutlinedTextField(
                            value = roomPass,
                            onValueChange = { roomPass = it },
                            label = { Text("Room Password") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_room_pass_input")
                        )

                        OutlinedTextField(
                            value = scheduleLabel,
                            onValueChange = { scheduleLabel = it },
                            label = { Text("Schedule Text (Default: Upcoming 8 PM)") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Match Status", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TournamentStatus.entries.forEach { st ->
                                FilterChip(
                                    selected = status == st,
                                    onClick = { status = st },
                                    label = { Text(st.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldNeon,
                                        selectedLabelColor = ObsidianBlack
                                    )
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = EmeraldNeon, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Send Offline Push Notification to Notification Panel",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                            Switch(
                                checked = sendPush,
                                onCheckedChange = { sendPush = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = EmeraldNeon)
                            )
                        }

                        Button(
                            onClick = {
                                onUpdateRoom(selectedMatch.id, roomId, roomPass, scheduleLabel, status, sendPush)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TigerOrange,
                                contentColor = ObsidianBlack
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_save_room_button")
                        ) {
                            Text("SAVE & PUSH ROOM NOTIFICATION")
                        }

                        OutlinedButton(
                            onClick = { onResetTournament(selectedMatch.id) },
                            border = BorderStroke(1.dp, CrimsonEmber),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonEmber),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset Slots & Schedule to Upcoming 8 PM")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminResultsTab(
    tournaments: List<TournamentEntity>,
    entries: List<TournamentEntryEntity>,
    onScoreEntry: (TournamentEntryEntity, Int, Boolean) -> Unit
) {
    val tournamentMap = remember(tournaments) { tournaments.associateBy { it.id } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (entries.isEmpty()) {
            item {
                Text(
                    "No players have joined any tournament yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                val match = tournamentMap[entry.tournamentId]
                var killsText by remember(entry.id, entry.kills) { mutableStateOf(entry.kills.toString()) }
                var isBooyah by remember(entry.id, entry.isBooyah) { mutableStateOf(entry.isBooyah) }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "${entry.ffName} (UID: ${entry.ffUid})",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "${match?.title ?: "Match #${entry.tournamentId}"} • Phone: ${entry.playerPhone} • Credited: ${entry.winningsCredited} C",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = killsText,
                                onValueChange = { s -> killsText = s.filter { it.isDigit() } },
                                label = { Text("Kills") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.width(100.dp)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isBooyah,
                                    onCheckedChange = { isBooyah = it },
                                    colors = CheckboxDefaults.colors(checkedColor = AmberGold)
                                )
                                Text("Booyah", color = AmberGold)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Button(
                                onClick = {
                                    onScoreEntry(entry, killsText.toIntOrNull() ?: 0, isBooyah)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldNeon,
                                    contentColor = ObsidianBlack
                                )
                            ) {
                                Text("Credit")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDepositsAndQrTab(
    deposits: List<DepositRequestEntity>,
    appConfig: AppConfigEntity,
    onApproveDeposit: (Long) -> Unit,
    onRejectDeposit: (Long) -> Unit,
    onUpdateOwnerPaymentConfig: (String, String, String) -> Unit,
    onUploadCustomQrImage: (Uri) -> Unit,
    onClearCustomQrImage: () -> Unit
) {
    var upiId by remember(appConfig.ownerUpiId) { mutableStateOf(appConfig.ownerUpiId) }
    var displayName by remember(appConfig.ownerDisplayName) { mutableStateOf(appConfig.ownerDisplayName) }
    var qrPayload by remember(appConfig.ownerQrPayload) { mutableStateOf(appConfig.ownerQrPayload) }

    val qrImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUploadCustomQrImage(uri)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, TigerOrange.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text("Owner UPI & QR Scanner Settings", style = MaterialTheme.typography.titleMedium, color = TigerOrange)

                    UpiQrCodeCard(
                        qrPayload = qrPayload,
                        upiId = upiId,
                        displayName = displayName,
                        customQrImagePath = appConfig.customQrImagePath
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                qrImagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, ElectricCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_upload_qr_button")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload QR Photo")
                        }

                        if (appConfig.customQrImagePath.isNotBlank()) {
                            OutlinedButton(
                                onClick = onClearCustomQrImage,
                                border = BorderStroke(1.dp, AmberGold),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Use Auto UPI QR")
                            }
                        }
                    }

                    OutlinedTextField(
                        value = upiId,
                        onValueChange = {
                            upiId = it
                            qrPayload = "upi://pay?pa=${it.trim()}&pn=${displayName.trim().replace(" ", "")}&cu=INR"
                        },
                        label = { Text("Owner UPI ID") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_upi_id_input")
                    )
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qrPayload,
                        onValueChange = { qrPayload = it },
                        label = { Text("QR Code Payload URI") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_qr_payload_input")
                    )
                    Button(
                        onClick = { onUpdateOwnerPaymentConfig(upiId, qrPayload, displayName) },
                        colors = ButtonDefaults.buttonColors(containerColor = TigerOrange, contentColor = ObsidianBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_save_upi_qr_button")
                    ) {
                        Text("Save UPI ID & QR Settings")
                    }
                }
            }
        }

        item {
            Text("Add Coin Requests", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }

        if (deposits.isEmpty()) {
            item { Text("No deposit requests yet.", color = TextSecondary) }
        } else {
            items(deposits, key = { it.id }) { dep ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${dep.ffName} (${dep.playerPhone})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                dep.status,
                                style = MaterialTheme.typography.labelMedium,
                                color = when (dep.status) {
                                    "APPROVED" -> EmeraldNeon
                                    "REJECTED" -> CrimsonEmber
                                    else -> AmberGold
                                }
                            )
                        }
                        Text(
                            text = "Amount: ${dep.amountCoins} Coins (₹${dep.amountCoins}) • UTR: ${dep.utrNumber}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = TextSecondary
                        )
                        if (dep.status == "PENDING") {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onApproveDeposit(dep.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBlack),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Approve")
                                }
                                OutlinedButton(
                                    onClick = { onRejectDeposit(dep.id) },
                                    border = BorderStroke(1.dp, CrimsonEmber),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonEmber),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminWithdrawsTab(
    withdraws: List<WithdrawRequestEntity>,
    onApproveWithdraw: (Long, String) -> Unit,
    onRejectWithdraw: (Long) -> Unit
) {
    var approvingWithdraw by remember { mutableStateOf<WithdrawRequestEntity?>(null) }
    var codeOrRef by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (withdraws.isEmpty()) {
            item { Text("No withdrawal requests yet.", color = TextSecondary) }
        } else {
            items(withdraws, key = { it.id }) { w ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${w.ffName} (${w.playerPhone})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                w.status,
                                style = MaterialTheme.typography.labelMedium,
                                color = when (w.status) {
                                    "APPROVED" -> EmeraldNeon
                                    "REJECTED" -> CrimsonEmber
                                    else -> AmberGold
                                }
                            )
                        }
                        Text(
                            text = "${w.amountCoins} Coins (₹${w.amountCoins}) • ${if (w.method == "PLAY_STORE") "Play Store Redeem Code" else "Paytm/UPI"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan
                        )
                        Text("Destination: ${w.destination}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        if (w.redeemCodeOrRef.isNotBlank()) {
                            Text("Delivered: ${w.redeemCodeOrRef}", style = MaterialTheme.typography.labelSmall, color = EmeraldNeon)
                        }
                        if (w.status == "PENDING") {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        codeOrRef = ""
                                        approvingWithdraw = w
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBlack),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Approve")
                                }
                                OutlinedButton(
                                    onClick = { onRejectWithdraw(w.id) },
                                    border = BorderStroke(1.dp, CrimsonEmber),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonEmber),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Reject & Refund")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    approvingWithdraw?.let { w ->
        AlertDialog(
            onDismissRequest = { approvingWithdraw = null },
            containerColor = ObsidianCard,
            title = {
                Text(
                    if (w.method == "PLAY_STORE") "Enter Play Store Redeem Code" else "Approve Paytm / UPI Payout",
                    color = TextPrimary
                )
            },
            text = {
                OutlinedTextField(
                    value = codeOrRef,
                    onValueChange = { codeOrRef = it },
                    label = {
                        Text(
                            if (w.method == "PLAY_STORE") "Redeem Code (Required)" else "UPI Reference ID (Optional)"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onApproveWithdraw(w.id, codeOrRef)
                        approvingWithdraw = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = ObsidianBlack)
                ) {
                    Text("Confirm Approval")
                }
            },
            dismissButton = {
                TextButton(onClick = { approvingWithdraw = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AdminPlayersTab(
    users: List<UserEntity>,
    onAdjustUserCoins: (Long, Int, String) -> Unit
) {
    var selectedUser by remember { mutableStateOf<UserEntity?>(null) }
    var deltaText by remember { mutableStateOf("") }
    var reasonText by remember { mutableStateOf("Admin Coin Bonus") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (users.isEmpty()) {
            item { Text("No registered players yet.", color = TextSecondary) }
        } else {
            items(users, key = { it.id }) { u ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.ffName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("UID: ${u.ffUid} • ${u.phoneNumber}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text("Wallet: ${u.walletCoins} Coins (₹${u.walletCoins})", style = MaterialTheme.typography.labelMedium, color = AmberGold)
                        }
                        OutlinedButton(
                            onClick = {
                                deltaText = "50"
                                selectedUser = u
                            },
                            border = BorderStroke(1.dp, TigerOrange)
                        ) {
                            Text("Edit Coins", color = TigerOrange, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    selectedUser?.let { u ->
        AlertDialog(
            onDismissRequest = { selectedUser = null },
            containerColor = ObsidianCard,
            title = { Text("Adjust Coins: ${u.ffName}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Current Balance: ${u.walletCoins} Coins", color = TextMuted)
                    OutlinedTextField(
                        value = deltaText,
                        onValueChange = { deltaText = it },
                        label = { Text("Coins (+ to add, - to deduct)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reasonText,
                        onValueChange = { reasonText = it },
                        label = { Text("Reason") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val delta = deltaText.trim().toIntOrNull() ?: 0
                        onAdjustUserCoins(u.id, delta, reasonText)
                        selectedUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TigerOrange, contentColor = ObsidianBlack)
                ) {
                    Text("Apply")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedUser = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
