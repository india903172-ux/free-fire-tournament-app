package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["phoneNumber"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phoneNumber: String,
    val passwordHash: String,
    val passwordSalt: String,
    val ffUid: String,
    val ffName: String,
    val walletCoins: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TournamentMode(val displayName: String, val ruleBadge: String) {
    BATTLE_ROYALE("Battle Royale", "Per Kill + Booyah"),
    LONE_WOLF("Lone Wolf", "Only Booyah"),
    CRAFTLAND("Craftland", "Only Booyah")
}

enum class TournamentStatus(val label: String) {
    UPCOMING("Upcoming"),
    ROOM_READY("Room Ready"),
    LIVE("Live"),
    COMPLETED("Completed")
}

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey val id: Int,
    val mode: String,
    val title: String,
    val entryCoins: Int,
    val perKillCoins: Int,
    val booyahCoins: Int,
    val maxPlayers: Int = 30,
    val joinedCount: Int = 0,
    val scheduleLabel: String = "Upcoming 8 PM",
    val status: String = TournamentStatus.UPCOMING.name,
    val roomId: String = "",
    val roomPassword: String = "",
    val roomUpdatedAt: Long = 0L
)

@Entity(
    tableName = "tournament_entries",
    indices = [Index(value = ["tournamentId", "userId"], unique = true)]
)
data class TournamentEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tournamentId: Int,
    val userId: Long,
    val playerPhone: String,
    val ffUid: String,
    val ffName: String,
    val kills: Int = 0,
    val isBooyah: Boolean = false,
    val winningsCredited: Int = 0,
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "coin_transactions")
data class CoinTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: String, // DEPOSIT, WITHDRAW, ENTRY_FEE, WINNINGS, REFUND, ADMIN_ADJUST
    val amountCoins: Int,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "deposit_requests")
data class DepositRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val playerPhone: String,
    val ffName: String,
    val amountCoins: Int,
    val utrNumber: String,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdraw_requests")
data class WithdrawRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val playerPhone: String,
    val ffName: String,
    val method: String, // PLAY_STORE, PAYTM_UPI
    val destination: String,
    val amountCoins: Int,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val redeemCodeOrRef: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: Int = 1,
    val ownerUpiId: String = "tigerff.arena@okaxis",
    val ownerQrPayload: String = "upi://pay?pa=tigerff.arena@okaxis&pn=FreeFireTournament&cu=INR",
    val ownerDisplayName: String = "Free Fire Tournament",
    val customQrImagePath: String = "",
    val adminKeySalt: String = "ff_tiger_arena_v1",
    val adminKeyHash: String = "c20b8ea5ac80934128a2cf7ff728775083c58a8991c108fbb6fcdd8551168d07"
)
