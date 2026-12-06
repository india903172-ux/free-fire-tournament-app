package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentEntryEntity
import com.example.ui.components.TournamentMatchCard
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TigerOrange

@Composable
fun MyMatchesScreen(
    tournaments: List<TournamentEntity>,
    userEntries: List<TournamentEntryEntity>,
    onBrowseTournaments: () -> Unit,
    onCopyFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tournamentMap = remember(tournaments) {
        tournaments.associateBy { it.id }
    }

    if (userEntries.isEmpty()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = null,
                tint = TigerOrange,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "No Joined Matches Yet",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Join Battle Royale, Lone Wolf, or Craftland matches to get Room ID & Password via offline push notifications.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onBrowseTournaments,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TigerOrange,
                    contentColor = ObsidianBlack
                ),
                modifier = Modifier.testTag("browse_matches_button")
            ) {
                Text("Browse Tournaments")
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "MY JOINED MATCHES (${userEntries.size})",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
        }

        items(userEntries, key = { it.id }) { entry ->
            val match = tournamentMap[entry.tournamentId]
            if (match != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TournamentMatchCard(
                        tournament = match,
                        isJoined = true,
                        onJoinClick = {},
                        onCopyFeedback = onCopyFeedback
                    )

                    if (entry.kills > 0 || entry.isBooyah || entry.winningsCredited > 0) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = AmberGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "  Kills: ${entry.kills}" + if (entry.isBooyah) " • BOOYAH!" else "",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = "+${entry.winningsCredited} Coins",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EmeraldNeon
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
