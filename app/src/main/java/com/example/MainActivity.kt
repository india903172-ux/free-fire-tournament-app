package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CoinBalanceChip
import com.example.ui.components.TigerLogoAvatar
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CrimsonEmber
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.FreeFireTournamentTheme
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TigerOrange
import com.example.ui.viewmodel.ArenaUiState
import com.example.ui.viewmodel.ArenaViewModel
import kotlinx.coroutines.launch

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    ARENA("Arena", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    MY_MATCHES("My Matches", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    WALLET("Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FreeFireTournamentTheme {
                FreeFireArenaRoot()
            }
        }
    }
}

@Composable
fun FreeFireArenaRoot(
    viewModel: ArenaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showAdminKeyDialog by rememberSaveable { mutableStateOf(false) }
    var showAdminPanel by rememberSaveable { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            snackbarHostState.showSnackbar(
                if (granted) {
                    "Offline Room Push Notifications enabled!"
                } else {
                    "Notification permission denied. Enable in Profile to receive Room ID alerts."
                }
            )
        }
    }

    LaunchedEffect(state.currentUser?.id) {
        if (state.currentUser != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(state.feedbackMessage) {
        val msg = state.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ObsidianCard,
                    contentColor = if (state.isErrorFeedback) CrimsonEmber else EmeraldNeon
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                !state.isReady -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        CircularProgressIndicator(color = TigerOrange)
                    }
                }

                showAdminPanel && state.isAdminUnlocked -> {
                    AdminPanelScreen(
                        tournaments = state.tournaments,
                        entries = state.allEntries,
                        users = state.allUsers,
                        deposits = state.allDeposits,
                        withdraws = state.allWithdraws,
                        appConfig = state.appConfig,
                        onUpdateRoom = viewModel::updateTournamentRoom,
                        onResetTournament = viewModel::resetTournament,
                        onScoreEntry = viewModel::scoreEntry,
                        onApproveDeposit = viewModel::approveDeposit,
                        onRejectDeposit = viewModel::rejectDeposit,
                        onApproveWithdraw = viewModel::approveWithdraw,
                        onRejectWithdraw = viewModel::rejectWithdraw,
                        onAdjustUserCoins = viewModel::adjustUserCoins,
                        onUpdateOwnerPaymentConfig = viewModel::updateOwnerPaymentConfig,
                        onUploadCustomQrImage = viewModel::uploadCustomQrImage,
                        onClearCustomQrImage = viewModel::clearCustomQrImage,
                        onExitAdmin = { showAdminPanel = false }
                    )
                }

                state.currentUser == null -> {
                    AuthScreen(
                        onLogin = viewModel::login,
                        onSignUp = viewModel::signUp,
                        onOpenAdminPrompt = { showAdminKeyDialog = true }
                    )
                }

                else -> {
                    MainArenaShell(
                        state = state,
                        onJoinTournament = viewModel::joinTournament,
                        onSubmitDeposit = viewModel::submitDeposit,
                        onSubmitWithdraw = viewModel::submitWithdraw,
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onOpenAdminPanel = {
                            if (state.isAdminUnlocked) {
                                showAdminPanel = true
                            } else {
                                showAdminKeyDialog = true
                            }
                        },
                        onLogout = viewModel::logout,
                        onCopyFeedback = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                }
            }
        }
    }

    if (showAdminKeyDialog) {
        AdminKeyDialog(
            onDismiss = { showAdminKeyDialog = false },
            onUnlock = { key ->
                viewModel.unlockAdmin(key) {
                    showAdminKeyDialog = false
                    showAdminPanel = true
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainArenaShell(
    state: ArenaUiState,
    onJoinTournament: (Int) -> Unit,
    onSubmitDeposit: (String, String, () -> Unit) -> Unit,
    onSubmitWithdraw: (String, String, String, () -> Unit) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onLogout: () -> Unit,
    onCopyFeedback: (String) -> Unit
) {
    val user = state.currentUser ?: return
    var currentTab by rememberSaveable { mutableStateOf(MainTab.ARENA) }
    var openAddCoinsInitially by rememberSaveable { mutableStateOf(false) }

    if (currentTab != MainTab.ARENA) {
        BackHandler {
            currentTab = MainTab.ARENA
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = ObsidianSurface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ObsidianBlack,
                                selectedTextColor = TigerOrange,
                                indicatorColor = TigerOrange,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }

            Scaffold(
                containerColor = ObsidianBlack,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TigerLogoAvatar(size = 38.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "FREE FIRE TOURNAMENT",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${user.ffName} • UID ${user.ffUid}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        },
                        actions = {
                            CoinBalanceChip(
                                coins = user.walletCoins,
                                onAddCoinsClick = {
                                    openAddCoinsInitially = true
                                    currentTab = MainTab.WALLET
                                },
                                modifier = Modifier.padding(end = 10.dp)
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianSurface)
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(containerColor = ObsidianSurface) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    modifier = Modifier.testTag("nav_${tab.name}"),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianBlack,
                                        selectedTextColor = TigerOrange,
                                        indicatorColor = TigerOrange,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(ObsidianBlack)
                ) {
                    when (currentTab) {
                        MainTab.ARENA -> TournamentsScreen(
                            tournaments = state.tournaments,
                            userEntries = state.userEntries,
                            walletCoins = user.walletCoins,
                            onJoinTournament = onJoinTournament,
                            onGoToAddCoins = {
                                openAddCoinsInitially = true
                                currentTab = MainTab.WALLET
                            },
                            onCopyFeedback = onCopyFeedback
                        )

                        MainTab.MY_MATCHES -> MyMatchesScreen(
                            tournaments = state.tournaments,
                            userEntries = state.userEntries,
                            onBrowseTournaments = { currentTab = MainTab.ARENA },
                            onCopyFeedback = onCopyFeedback
                        )

                        MainTab.WALLET -> WalletScreen(
                            walletCoins = user.walletCoins,
                            appConfig = state.appConfig,
                            transactions = state.transactions,
                            deposits = state.userDeposits,
                            withdraws = state.userWithdraws,
                            openAddCoinsInitially = openAddCoinsInitially,
                            onConsumeOpenAddCoins = { openAddCoinsInitially = false },
                            onSubmitDeposit = onSubmitDeposit,
                            onSubmitWithdraw = onSubmitWithdraw,
                            onCopyFeedback = onCopyFeedback
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            user = user,
                            onRequestNotificationPermission = onRequestNotificationPermission,
                            onOpenAdminPanel = onOpenAdminPanel,
                            onLogout = onLogout
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKeyDialog(
    onDismiss: () -> Unit,
    onUnlock: (String) -> Unit
) {
    var keyInput by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = {
            Text(
                text = "Admin Panel Control Key",
                style = MaterialTheme.typography.headlineSmall,
                color = TigerOrange
            )
        },
        text = {
            Column {
                Text(
                    text = "Enter your Admin Control Key to manage Room ID/Password, push alerts, deposits, and withdrawals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.padding(top = 12.dp))
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text("Admin Control Key") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TigerOrange,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_key_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onUnlock(keyInput) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TigerOrange,
                    contentColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("admin_key_unlock_button")
            ) {
                Text("Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
