package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentEntryEntity
import com.example.data.local.TournamentMode
import com.example.ui.components.TournamentMatchCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonEmber
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TigerOrange

@Composable
fun TournamentsScreen(
    tournaments: List<TournamentEntity>,
    userEntries: List<TournamentEntryEntity>,
    walletCoins: Int,
    onJoinTournament: (Int) -> Unit,
    onGoToAddCoins: () -> Unit,
    onCopyFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMode by rememberSaveable { mutableStateOf(TournamentMode.BATTLE_ROYALE) }
    var pendingJoinMatch by remember { mutableStateOf<TournamentEntity?>(null) }

    val joinedIds = remember(userEntries) {
        userEntries.map { it.tournamentId }.toSet()
    }

    val filteredTournaments = remember(tournaments, selectedMode) {
        tournaments.filter { it.mode == selectedMode.name }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            ArenaHeroCard(selectedMode = selectedMode)
        }

        item {
            ScrollableTabRow(
                selectedTabIndex = TournamentMode.entries.indexOf(selectedMode),
                containerColor = ObsidianCard,
                contentColor = TigerOrange,
                edgePadding = 4.dp,
                divider = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
            ) {
                TournamentMode.entries.forEach { mode ->
                    val selected = mode == selectedMode
                    Tab(
                        selected = selected,
                        onClick = { selectedMode = mode },
                        modifier = Modifier.testTag("mode_tab_${mode.name}"),
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = when (mode) {
                                        TournamentMode.BATTLE_ROYALE -> Icons.Filled.LocalFireDepartment
                                        TournamentMode.LONE_WOLF -> Icons.Filled.SportsEsports
                                        TournamentMode.CRAFTLAND -> Icons.Filled.EmojiEvents
                                    },
                                    contentDescription = null,
                                    tint = if (selected) TigerOrange else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = mode.displayName,
                                    color = if (selected) TigerOrange else TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    )
                }
            }
        }

        item {
            ModeSummaryStrip(mode = selectedMode)
        }

        items(filteredTournaments, key = { it.id }) { match ->
            TournamentMatchCard(
                tournament = match,
                isJoined = match.id in joinedIds,
                onJoinClick = { pendingJoinMatch = match },
                onCopyFeedback = onCopyFeedback
            )
        }
    }

    pendingJoinMatch?.let { match ->
        val hasEnough = walletCoins >= match.entryCoins
        AlertDialog(
            onDismissRequest = { pendingJoinMatch = null },
            containerColor = ObsidianCard,
            title = {
                Text(
                    text = if (hasEnough) "Confirm Solo Entry" else "Insufficient Coins",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = match.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TigerOrange
                    )
                    Text(
                        text = "Entry Fee: ${match.entryCoins} Coins (₹${match.entryCoins})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Your Balance: $walletCoins Coins (₹$walletCoins)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (hasEnough) EmeraldNeon else CrimsonEmber
                    )
                    if (!hasEnough) {
                        Text(
                            text = "Add at least ${match.entryCoins - walletCoins} more Coins via QR / UPI to join this match.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else {
                        Text(
                            text = "Schedule: ${match.scheduleLabel}. Offline push notification will be sent when Admin publishes Room ID & Password.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            },
            confirmButton = {
                if (hasEnough) {
                    Button(
                        onClick = {
                            onJoinTournament(match.id)
                            pendingJoinMatch = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TigerOrange,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier.testTag("confirm_join_dialog_button")
                    ) {
                        Text("Pay ${match.entryCoins} Coins & Join")
                    }
                } else {
                    Button(
                        onClick = {
                            pendingJoinMatch = null
                            onGoToAddCoins()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberGold,
                            contentColor = ObsidianBlack
                        ),
                        modifier = Modifier.testTag("dialog_add_coins_button")
                    ) {
                        Icon(Icons.Filled.Wallet, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Coins")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingJoinMatch = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ArenaHeroCard(selectedMode: TournamentMode) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(18.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_arena_banner),
            contentDescription = "Free Fire Tournament Arena",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBlack.copy(alpha = 0.92f),
                            ObsidianBlack.copy(alpha = 0.6f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TigerOrange.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, TigerOrange)
            ) {
                Text(
                    text = if (selectedMode == TournamentMode.BATTLE_ROYALE) {
                        "SOLO TOURNAMENTS • MAX 30 PLAYERS"
                    } else {
                        "SOLO 1v1 • MAX 2 PLAYERS"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TigerOrange,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Column {
                Text(
                    text = "${selectedMode.displayName.uppercase()} ARENA",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "1 Coin = ₹1 • Room ID & Password via Offline Push Alert",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmberGold
                )
            }
        }
    }
}

@Composable
private fun ModeSummaryStrip(mode: TournamentMode) {
    val (title, subtitle, accent) = when (mode) {
        TournamentMode.BATTLE_ROYALE -> Triple(
            "Battle Royale • Per Kill + Booyah",
            "Earn coins for every single elimination plus big Booyah bonus!",
            TigerOrange
        )
        TournamentMode.LONE_WOLF -> Triple(
            "Lone Wolf • Only Booyah",
            "Pure 1v1 survival skill. Winner takes the Booyah prize!",
            EmeraldNeon
        )
        TournamentMode.CRAFTLAND -> Triple(
            "Craftland • Only Booyah",
            "Custom tactical maps. Dominate the arena and claim Booyah!",
            ElectricCyan
        )
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = accent)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
    }
}
