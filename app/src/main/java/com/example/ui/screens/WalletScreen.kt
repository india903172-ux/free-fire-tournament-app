package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.AppConfigEntity
import com.example.data.local.CoinTransactionEntity
import com.example.data.local.DepositRequestEntity
import com.example.data.local.WithdrawRequestEntity
import com.example.ui.components.UpiQrCodeCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonEmber
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianCardElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TigerGlow
import com.example.ui.theme.TigerOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    walletCoins: Int,
    appConfig: AppConfigEntity,
    transactions: List<CoinTransactionEntity>,
    deposits: List<DepositRequestEntity>,
    withdraws: List<WithdrawRequestEntity>,
    openAddCoinsInitially: Boolean,
    onConsumeOpenAddCoins: () -> Unit,
    onSubmitDeposit: (amountText: String, utr: String, onSuccess: () -> Unit) -> Unit,
    onSubmitWithdraw: (method: String, destination: String, amountText: String, onSuccess: () -> Unit) -> Unit,
    onCopyFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddCoinsSheet by rememberSaveable { mutableStateOf(openAddCoinsInitially) }
    var showWithdrawSheet by rememberSaveable { mutableStateOf(false) }
    var selectedHistoryTab by rememberSaveable { mutableIntStateOf(0) }

    if (openAddCoinsInitially) {
        showAddCoinsSheet = true
        onConsumeOpenAddCoins()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianCard),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(TigerGlow, ObsidianCard)))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "ARENA WALLET",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextSecondary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ObsidianBlack,
                                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "1 COIN = 1 RUPEE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "$walletCoins COINS",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = TextPrimary,
                                    modifier = Modifier.testTag("wallet_balance_text")
                                )
                                Text(
                                    text = "Equivalent Value: ₹$walletCoins INR",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EmeraldNeon
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { showAddCoinsSheet = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TigerOrange,
                                    contentColor = ObsidianBlack
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wallet_add_coins_button")
                            ) {
                                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Coins", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = { showWithdrawSheet = true },
                                border = BorderStroke(1.5.dp, AmberGold),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("wallet_withdraw_button")
                            ) {
                                Icon(Icons.Filled.Redeem, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Withdraw", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        item {
            TabRow(
                selectedTabIndex = selectedHistoryTab,
                containerColor = ObsidianCard,
                contentColor = TigerOrange
            ) {
                Tab(
                    selected = selectedHistoryTab == 0,
                    onClick = { selectedHistoryTab = 0 },
                    text = { Text("History (${transactions.size})") }
                )
                Tab(
                    selected = selectedHistoryTab == 1,
                    onClick = { selectedHistoryTab = 1 },
                    text = { Text("Deposits (${deposits.size})") }
                )
                Tab(
                    selected = selectedHistoryTab == 2,
                    onClick = { selectedHistoryTab = 2 },
                    text = { Text("Withdraws (${withdraws.size})") }
                )
            }
        }

        when (selectedHistoryTab) {
            0 -> {
                if (transactions.isEmpty()) {
                    item {
                        EmptyWalletHint("No coin activity yet. Tap Add Coins (Min 10 Coins) to get started.")
                    }
                } else {
                    items(transactions, key = { it.id }) { tx ->
                        TransactionRow(tx = tx)
                    }
                }
            }
            1 -> {
                if (deposits.isEmpty()) {
                    item { EmptyWalletHint("No Add Coin requests yet. Min Add: 10 Coins.") }
                } else {
                    items(deposits, key = { it.id }) { dep ->
                        DepositRow(dep = dep)
                    }
                }
            }
            2 -> {
                if (withdraws.isEmpty()) {
                    item { EmptyWalletHint("No Withdraw requests yet. Min Withdraw: 50 Coins (24h approval).") }
                } else {
                    items(withdraws, key = { it.id }) { w ->
                        WithdrawRow(withdraw = w, onCopyFeedback = onCopyFeedback)
                    }
                }
            }
        }
    }

    if (showAddCoinsSheet) {
        AddCoinsBottomSheet(
            appConfig = appConfig,
            onDismiss = { showAddCoinsSheet = false },
            onSubmit = { amount, utr ->
                onSubmitDeposit(amount, utr) {
                    showAddCoinsSheet = false
                    selectedHistoryTab = 1
                }
            },
            onCopyFeedback = onCopyFeedback
        )
    }

    if (showWithdrawSheet) {
        WithdrawBottomSheet(
            walletCoins = walletCoins,
            onDismiss = { showWithdrawSheet = false },
            onSubmit = { method, dest, amount ->
                onSubmitWithdraw(method, dest, amount) {
                    showWithdrawSheet = false
                    selectedHistoryTab = 2
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCoinsBottomSheet(
    appConfig: AppConfigEntity,
    onDismiss: () -> Unit,
    onSubmit: (amount: String, utr: String) -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf("50") }
    var utrText by rememberSaveable { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val dynamicQr = remember(appConfig.ownerQrPayload, amountText) {
        val amt = amountText.toIntOrNull()
        if (amt != null && amt >= 10 && appConfig.ownerQrPayload.startsWith("upi://")) {
            "${appConfig.ownerQrPayload}&am=$amt"
        } else {
            appConfig.ownerQrPayload
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCard
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.QrCode2, contentDescription = null, tint = TigerOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ADD COINS (MIN 10 COINS)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }
            Text(
                text = "1 Coin = ₹1 Rupee • Scan QR or copy UPI ID to pay, then enter UTR / Reference ID.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            UpiQrCodeCard(
                qrPayload = dynamicQr,
                upiId = appConfig.ownerUpiId,
                displayName = appConfig.ownerDisplayName,
                customQrImagePath = appConfig.customQrImagePath,
                onCopied = onCopyFeedback
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("10", "50", "100", "200").forEach { preset ->
                    FilterChip(
                        selected = amountText == preset,
                        onClick = { amountText = preset },
                        label = { Text("+$preset") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TigerOrange,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { input -> amountText = input.filter { it.isDigit() } },
                label = { Text("Coins to Add (Min 10 Coins)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TigerOrange,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_coins_amount_input")
            )

            OutlinedTextField(
                value = utrText,
                onValueChange = { utrText = it },
                label = { Text("UPI Transaction ID / UTR Number") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TigerOrange,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_coins_utr_input")
            )

            Button(
                onClick = { onSubmit(amountText, utrText) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TigerOrange,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_add_coins_button")
            ) {
                Text("SUBMIT PAYMENT REQUEST", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WithdrawBottomSheet(
    walletCoins: Int,
    onDismiss: () -> Unit,
    onSubmit: (method: String, destination: String, amount: String) -> Unit
) {
    var selectedMethod by rememberSaveable { mutableStateOf("PLAY_STORE") }
    var destination by rememberSaveable { mutableStateOf("") }
    var amountText by rememberSaveable { mutableStateOf("50") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCard
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = "WITHDRAW COINS (MIN 50 COINS)",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ObsidianBlack,
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Approval: Within 24 Hours • Available: $walletCoins Coins (₹$walletCoins)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmberGold
                    )
                }
            }

            Text("Select Withdrawal Option", style = MaterialTheme.typography.titleSmall, color = TextSecondary)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = selectedMethod == "PLAY_STORE",
                    onClick = { selectedMethod = "PLAY_STORE" },
                    label = { Text("Play Store Redeem Code") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TigerOrange,
                        selectedLabelColor = ObsidianBlack
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = selectedMethod == "PAYTM_UPI",
                    onClick = { selectedMethod = "PAYTM_UPI" },
                    label = { Text("Paytm / UPI") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TigerOrange,
                        selectedLabelColor = ObsidianBlack
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = {
                    Text(
                        if (selectedMethod == "PLAY_STORE") {
                            "Phone Number / Delivery Note for Redeem Code"
                        } else {
                            "Paytm Number or UPI ID"
                        }
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TigerOrange,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("withdraw_destination_input")
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { input -> amountText = input.filter { it.isDigit() } },
                label = { Text("Coins to Withdraw (Min 50 Coins)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TigerOrange,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("withdraw_amount_input")
            )

            Button(
                onClick = { onSubmit(selectedMethod, destination, amountText) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberGold,
                    contentColor = ObsidianBlack
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_withdraw_button")
            ) {
                Text("SUBMIT WITHDRAWAL", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EmptyWalletHint(message: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun TransactionRow(tx: CoinTransactionEntity) {
    val isPositive = tx.amountCoins >= 0
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (isPositive) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                    contentDescription = null,
                    tint = if (isPositive) EmeraldNeon else CrimsonEmber,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(tx.description, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                    Text(formatDateTime(tx.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
            Text(
                text = if (isPositive) "+${tx.amountCoins} C" else "${tx.amountCoins} C",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = if (isPositive) EmeraldNeon else CrimsonEmber
            )
        }
    }
}

@Composable
private fun DepositRow(dep: DepositRequestEntity) {
    val statusColor = when (dep.status) {
        "APPROVED" -> EmeraldNeon
        "REJECTED" -> CrimsonEmber
        else -> AmberGold
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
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
                Text("Add ${dep.amountCoins} Coins (₹${dep.amountCoins})", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text("UTR: ${dep.utrNumber}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text(formatDateTime(dep.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            Text(dep.status, style = MaterialTheme.typography.labelMedium, color = statusColor)
        }
    }
}

@Composable
private fun WithdrawRow(withdraw: WithdrawRequestEntity, onCopyFeedback: (String) -> Unit) {
    val statusColor = when (withdraw.status) {
        "APPROVED" -> EmeraldNeon
        "REJECTED" -> CrimsonEmber
        else -> AmberGold
    }
    val methodLabel = if (withdraw.method == "PLAY_STORE") "Play Store Redeem Code" else "Paytm / UPI"
    val clipboard = LocalClipboardManager.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${withdraw.amountCoins} Coins (₹${withdraw.amountCoins}) • $methodLabel", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text("To: ${withdraw.destination}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Text(
                        text = if (withdraw.status == "PENDING") "Approval: Within 24 Hours" else formatDateTime(withdraw.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                Text(withdraw.status, style = MaterialTheme.typography.labelMedium, color = statusColor)
            }
            if (withdraw.status == "APPROVED" && withdraw.redeemCodeOrRef.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianCardElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Code / Ref: ${withdraw.redeemCodeOrRef}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(withdraw.redeemCodeOrRef))
                            onCopyFeedback("Copied: ${withdraw.redeemCodeOrRef}")
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy code", tint = TigerOrange, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun formatDateTime(ts: Long): String {
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(ts))
}
