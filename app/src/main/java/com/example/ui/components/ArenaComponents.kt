package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import java.io.File
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentMode
import com.example.data.local.TournamentStatus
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
import com.example.ui.theme.TigerOrange
import com.example.util.QrCodeGenerator

@Composable
fun TigerLogoAvatar(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.img_tiger_logo),
        contentDescription = "Free Fire Tournament Tiger Logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .border(1.5.dp, TigerOrange, RoundedCornerShape(12.dp))
    )
}

@Composable
fun CoinBalanceChip(
    coins: Int,
    onAddCoinsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = ObsidianCardElevated,
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
        modifier = modifier
            .clickable(onClick = onAddCoinsClick)
            .testTag("top_wallet_chip")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = "Coins",
                tint = AmberGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$coins",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = AmberGold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(TigerOrange)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add Coins",
                    tint = ObsidianBlack,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun StatusPill(status: TournamentStatus) {
    val (bg, fg) = when (status) {
        TournamentStatus.UPCOMING -> TigerOrange.copy(alpha = 0.16f) to TigerOrange
        TournamentStatus.ROOM_READY -> EmeraldNeon.copy(alpha = 0.18f) to EmeraldNeon
        TournamentStatus.LIVE -> CrimsonEmber.copy(alpha = 0.2f) to CrimsonEmber
        TournamentStatus.COMPLETED -> TextMuted.copy(alpha = 0.2f) to TextSecondary
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f))
    ) {
        Text(
            text = status.label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TournamentMatchCard(
    tournament: TournamentEntity,
    isJoined: Boolean,
    onJoinClick: () -> Unit,
    onCopyFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val mode = TournamentMode.entries.firstOrNull { it.name == tournament.mode }
        ?: TournamentMode.BATTLE_ROYALE
    val status = TournamentStatus.entries.firstOrNull { it.name == tournament.status }
        ?: TournamentStatus.UPCOMING
    val modeAccent = when (mode) {
        TournamentMode.BATTLE_ROYALE -> TigerOrange
        TournamentMode.LONE_WOLF -> EmeraldNeon
        TournamentMode.CRAFTLAND -> ElectricCyan
    }
    val hasRoomCredentials = tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()
    val isFull = tournament.joinedCount >= tournament.maxPlayers
    val progress = (tournament.joinedCount.toFloat() / tournament.maxPlayers.coerceAtLeast(1)).coerceIn(0f, 1f)
    val clipboard = LocalClipboardManager.current

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(
            width = if (isJoined) 1.5.dp else 1.dp,
            color = if (isJoined) EmeraldNeon.copy(alpha = 0.6f) else ObsidianBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = modeAccent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "SOLO • ${mode.ruleBadge.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = modeAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                StatusPill(status = status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = TigerOrange,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = tournament.scheduleLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCardElevated,
                    border = BorderStroke(1.dp, TigerOrange.copy(alpha = 0.5f))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "ENTRY",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = "${tournament.entryCoins} COINS",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TigerOrange
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Prize Breakdown Grid
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (tournament.perKillCoins > 0) {
                    PrizeBox(
                        label = "PER KILL",
                        value = "${tournament.perKillCoins} Coins",
                        accent = CrimsonEmber,
                        modifier = Modifier.weight(1f)
                    )
                }
                PrizeBox(
                    label = "BOOYAH PRIZE",
                    value = "${tournament.booyahCoins} Coins",
                    accent = AmberGold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Slots progress
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Group,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${tournament.joinedCount}/${tournament.maxPlayers} Solo Players",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Text(
                    text = if (isFull) {
                        "MATCH FULL (0 Spots Left)"
                    } else {
                        "${tournament.maxPlayers - tournament.joinedCount} Spots Left"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isFull) CrimsonEmber else EmeraldNeon
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = if (isFull) CrimsonEmber else modeAccent,
                trackColor = ObsidianBlack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            if (isJoined) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianBlack,
                    border = BorderStroke(
                        1.dp,
                        if (hasRoomCredentials) EmeraldNeon.copy(alpha = 0.6f) else ObsidianBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (hasRoomCredentials) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = EmeraldNeon,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ROOM ID & PASSWORD READY",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldNeon
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text("Room ID", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(
                                        text = tournament.roomId,
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TextPrimary
                                    )
                                }
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString(tournament.roomId))
                                    onCopyFeedback("Room ID copied!")
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Room ID", tint = TigerOrange)
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text("Password", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(
                                        text = tournament.roomPassword,
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TextPrimary
                                    )
                                }
                                IconButton(onClick = {
                                    clipboard.setText(AnnotatedString(tournament.roomPassword))
                                    onCopyFeedback("Password copied!")
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Password", tint = TigerOrange)
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = TigerOrange,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Joined! Push notification will alert you as soon as Admin sets Room ID & Password.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onJoinClick,
                    enabled = !isFull && status != TournamentStatus.COMPLETED,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TigerOrange,
                        contentColor = ObsidianBlack,
                        disabledContainerColor = ObsidianCardElevated,
                        disabledContentColor = TextMuted
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("join_button_${tournament.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SportsEsports,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            status == TournamentStatus.COMPLETED -> "MATCH COMPLETED"
                            isFull -> "SLOTS FULL (${tournament.joinedCount}/${tournament.maxPlayers})"
                            else -> "JOIN SOLO • ${tournament.entryCoins} COINS (₹${tournament.entryCoins})"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun PrizeBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianBlack,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(
                    value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
fun UpiQrCodeCard(
    qrPayload: String,
    upiId: String,
    displayName: String,
    customQrImagePath: String = "",
    onCopied: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val customBitmap = remember(customQrImagePath) {
        if (customQrImagePath.isNotBlank()) {
            val file = File(customQrImagePath)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        } else null
    }
    val qrBitmap = remember(qrPayload, customBitmap) {
        if (customBitmap == null) QrCodeGenerator.generateQrBitmap(qrPayload, 512) else null
    }
    val displayBitmap = customBitmap ?: qrBitmap
    val clipboard = LocalClipboardManager.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCardElevated,
        border = BorderStroke(1.dp, TigerOrange.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "SCAN QR OR PAY VIA UPI",
                style = MaterialTheme.typography.titleSmall,
                color = TigerOrange
            )
            Text(
                text = displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (displayBitmap != null) {
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .padding(if (customBitmap != null) 4.dp else 10.dp)
                ) {
                    Image(
                        bitmap = displayBitmap.asImageBitmap(),
                        contentDescription = "UPI Payment QR Code",
                        contentScale = if (customBitmap != null) ContentScale.Fit else ContentScale.FillBounds,
                        modifier = Modifier.size(if (customBitmap != null) 172.dp else 160.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ObsidianBlack,
                border = BorderStroke(1.dp, ObsidianBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("UPI ID", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = upiId,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = {
                        clipboard.setText(AnnotatedString(upiId))
                        onCopied("UPI ID copied: $upiId")
                    }) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy UPI ID",
                            tint = TigerOrange
                        )
                    }
                }
            }
        }
    }
}
