package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.data.local.AppConfigEntity
import com.example.data.local.AppDatabase
import com.example.data.local.CoinTransactionEntity
import com.example.data.local.DepositRequestEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentEntryEntity
import com.example.data.local.TournamentMode
import com.example.data.local.TournamentSeedData
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawRequestEntity
import com.example.util.RoomNotificationHelper
import com.example.util.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed interface RepoResult<out T> {
    data class Success<T>(val data: T) : RepoResult<T>
    data class Error(val message: String) : RepoResult<Nothing>
}

class TournamentRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val sessionManager: SessionManager
) {
    private val userDao = db.userDao()
    private val tournamentDao = db.tournamentDao()
    private val entryDao = db.tournamentEntryDao()
    private val walletDao = db.walletDao()
    private val configDao = db.appConfigDao()

    val loggedInUserId: Flow<Long?> = sessionManager.loggedInUserId

    fun observeUser(userId: Long): Flow<UserEntity?> = userDao.observeUser(userId)
    fun observeAllUsers(): Flow<List<UserEntity>> = userDao.observeAllUsers()
    fun observeTournaments(): Flow<List<TournamentEntity>> = tournamentDao.observeAllTournaments()
    fun observeUserEntries(userId: Long): Flow<List<TournamentEntryEntity>> =
        entryDao.observeEntriesForUser(userId)
    fun observeAllEntries(): Flow<List<TournamentEntryEntity>> = entryDao.observeAllEntries()
    fun observeEntriesForTournament(tournamentId: Int): Flow<List<TournamentEntryEntity>> =
        entryDao.observeEntriesForTournament(tournamentId)

    fun observeTransactions(userId: Long): Flow<List<CoinTransactionEntity>> =
        walletDao.observeTransactions(userId)
    fun observeUserDeposits(userId: Long): Flow<List<DepositRequestEntity>> =
        walletDao.observeUserDeposits(userId)
    fun observeAllDeposits(): Flow<List<DepositRequestEntity>> = walletDao.observeAllDeposits()
    fun observeUserWithdraws(userId: Long): Flow<List<WithdrawRequestEntity>> =
        walletDao.observeUserWithdraws(userId)
    fun observeAllWithdraws(): Flow<List<WithdrawRequestEntity>> = walletDao.observeAllWithdraws()

    fun observeConfig(): Flow<AppConfigEntity> = configDao.observeConfig().map {
        it ?: AppConfigEntity()
    }

    suspend fun ensureSeeded() {
        db.withTransaction {
            if (tournamentDao.getCount() == 0) {
                tournamentDao.insertAll(TournamentSeedData.defaultTournaments)
            }
            if (configDao.getConfig() == null) {
                configDao.upsertConfig(AppConfigEntity())
            }
        }
        RoomNotificationHelper.ensureChannel(context)
    }

    private fun normalizePhone(raw: String): String {
        return raw.filter { it.isDigit() }
    }

    suspend fun signUp(
        phoneRaw: String,
        password: String,
        ffUidRaw: String,
        ffNameRaw: String
    ): RepoResult<UserEntity> {
        val phone = normalizePhone(phoneRaw)
        val ffUid = ffUidRaw.trim()
        val ffName = ffNameRaw.trim()

        if (phone.length < 10) {
            return RepoResult.Error("Enter a valid 10-digit phone number.")
        }
        if (password.length < 4) {
            return RepoResult.Error("Password must be at least 4 characters.")
        }
        if (ffUid.length < 5 || !ffUid.all { it.isDigit() }) {
            return RepoResult.Error("Enter a valid numeric Free Fire UID.")
        }
        if (ffName.length < 2) {
            return RepoResult.Error("Enter your Free Fire in-game name.")
        }

        val existing = userDao.getUserByPhone(phone)
        if (existing != null) {
            return RepoResult.Error("An account with this phone number already exists.")
        }

        val salt = SecurityUtils.generateSaltHex()
        val hash = SecurityUtils.hashPassword(password, salt)
        val newUser = UserEntity(
            phoneNumber = phone,
            passwordHash = hash,
            passwordSalt = salt,
            ffUid = ffUid,
            ffName = ffName,
            walletCoins = 0
        )

        return try {
            val id = userDao.insertUser(newUser)
            val saved = newUser.copy(id = id)
            sessionManager.setLoggedInUserId(id)
            RepoResult.Success(saved)
        } catch (_: Exception) {
            RepoResult.Error("An account with this phone number already exists.")
        }
    }

    suspend fun login(phoneRaw: String, password: String): RepoResult<UserEntity> {
        val phone = normalizePhone(phoneRaw)
        if (phone.length < 10) {
            return RepoResult.Error("Enter your registered phone number.")
        }
        if (password.isEmpty()) {
            return RepoResult.Error("Enter your password.")
        }

        val user = userDao.getUserByPhone(phone)
            ?: return RepoResult.Error("No account found with this phone number.")

        val valid = SecurityUtils.verifyPassword(password, user.passwordSalt, user.passwordHash)
        if (!valid) {
            return RepoResult.Error("Incorrect password. Please try again.")
        }

        sessionManager.setLoggedInUserId(user.id)
        return RepoResult.Success(user)
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    suspend fun joinTournament(userId: Long, tournamentId: Int): RepoResult<String> {
        return db.withTransaction {
            val user = userDao.getUserById(userId)
                ?: return@withTransaction RepoResult.Error("Please log in first.")
            val tournament = tournamentDao.getTournamentById(tournamentId)
                ?: return@withTransaction RepoResult.Error("Tournament not found.")

            if (tournament.status == TournamentStatus.COMPLETED.name) {
                return@withTransaction RepoResult.Error("This match is already completed.")
            }
            if (entryDao.getEntry(tournamentId, userId) != null) {
                return@withTransaction RepoResult.Error("You have already joined this match.")
            }
            if (tournament.joinedCount >= tournament.maxPlayers) {
                return@withTransaction RepoResult.Error("Match slots are full (Max ${tournament.maxPlayers} players).")
            }
            if (user.walletCoins < tournament.entryCoins) {
                val needed = tournament.entryCoins - user.walletCoins
                return@withTransaction RepoResult.Error("Insufficient Coins! Need $needed more Coins (1 Coin = ₹1).")
            }

            val updatedRows = tournamentDao.incrementJoinedCountIfAvailable(tournamentId)
            if (updatedRows == 0) {
                return@withTransaction RepoResult.Error("Match slots just filled up!")
            }

            userDao.adjustCoins(userId, -tournament.entryCoins)
            entryDao.insertEntry(
                TournamentEntryEntity(
                    tournamentId = tournamentId,
                    userId = userId,
                    playerPhone = user.phoneNumber,
                    ffUid = user.ffUid,
                    ffName = user.ffName
                )
            )
            walletDao.insertTransaction(
                CoinTransactionEntity(
                    userId = userId,
                    type = "ENTRY_FEE",
                    amountCoins = -tournament.entryCoins,
                    description = "Joined ${tournament.title}"
                )
            )
            RepoResult.Success("Joined ${tournament.title}! Room ID & Password notification will arrive when Admin updates it.")
        }
    }

    suspend fun submitDepositRequest(
        userId: Long,
        amountCoins: Int,
        utrRaw: String
    ): RepoResult<String> {
        if (amountCoins < 10) {
            return RepoResult.Error("Minimum Add Coins is 10 Coins (₹10).")
        }
        val utr = utrRaw.trim()
        if (utr.length < 6) {
            return RepoResult.Error("Enter valid 6+ character UPI Ref / UTR number.")
        }
        val user = userDao.getUserById(userId)
            ?: return RepoResult.Error("User session not found.")

        walletDao.insertDeposit(
            DepositRequestEntity(
                userId = userId,
                playerPhone = user.phoneNumber,
                ffName = user.ffName,
                amountCoins = amountCoins,
                utrNumber = utr
            )
        )
        return RepoResult.Success("Add $amountCoins Coins request submitted (UTR: $utr). Owner will verify & approve shortly.")
    }

    suspend fun submitWithdrawRequest(
        userId: Long,
        method: String,
        destinationRaw: String,
        amountCoins: Int
    ): RepoResult<String> {
        if (amountCoins < 50) {
            return RepoResult.Error("Minimum Withdraw is 50 Coins (₹50).")
        }
        val destination = destinationRaw.trim()
        if (destination.length < 5) {
            val label = if (method == "PLAY_STORE") "delivery phone/note" else "Paytm number or UPI ID"
            return RepoResult.Error("Enter a valid $label.")
        }

        return db.withTransaction {
            val user = userDao.getUserById(userId)
                ?: return@withTransaction RepoResult.Error("User session not found.")
            if (user.walletCoins < amountCoins) {
                return@withTransaction RepoResult.Error("Insufficient Coins. Available: ${user.walletCoins} Coins.")
            }

            userDao.adjustCoins(userId, -amountCoins)
            val methodLabel = if (method == "PLAY_STORE") "Play Store Redeem Code" else "Paytm / UPI"
            walletDao.insertWithdraw(
                WithdrawRequestEntity(
                    userId = userId,
                    playerPhone = user.phoneNumber,
                    ffName = user.ffName,
                    method = method,
                    destination = destination,
                    amountCoins = amountCoins
                )
            )
            walletDao.insertTransaction(
                CoinTransactionEntity(
                    userId = userId,
                    type = "WITHDRAW",
                    amountCoins = -amountCoins,
                    description = "Withdraw ($methodLabel) - Pending 24h approval"
                )
            )
            RepoResult.Success("Withdraw request for $amountCoins Coins (₹$amountCoins) submitted! Approval within 24 Hours.")
        }
    }

    // --- ADMIN OPERATIONS ---

    suspend fun verifyAdminKey(inputKey: String): Boolean {
        val config = configDao.getConfig() ?: AppConfigEntity()
        return SecurityUtils.verifyAdminKey(inputKey, config.adminKeySalt, config.adminKeyHash)
    }

    suspend fun updateTournamentRoomAndStatus(
        tournamentId: Int,
        roomIdRaw: String,
        roomPassRaw: String,
        scheduleLabelRaw: String,
        status: TournamentStatus,
        pushNotification: Boolean
    ): RepoResult<String> {
        val existing = tournamentDao.getTournamentById(tournamentId)
            ?: return RepoResult.Error("Tournament not found.")

        val roomId = roomIdRaw.trim()
        val roomPass = roomPassRaw.trim()
        val schedule = scheduleLabelRaw.trim().ifEmpty { "Upcoming 8 PM" }

        val effectiveStatus = if (roomId.isNotEmpty() && roomPass.isNotEmpty() && status == TournamentStatus.UPCOMING) {
            TournamentStatus.ROOM_READY.name
        } else {
            status.name
        }

        val updated = existing.copy(
            roomId = roomId,
            roomPassword = roomPass,
            scheduleLabel = schedule,
            status = effectiveStatus,
            roomUpdatedAt = if (roomId.isNotEmpty()) System.currentTimeMillis() else existing.roomUpdatedAt
        )
        tournamentDao.updateTournament(updated)

        var notifSent = false
        if (pushNotification && roomId.isNotEmpty() && roomPass.isNotEmpty()) {
            val modeName = TournamentMode.entries.firstOrNull { it.name == updated.mode }?.displayName ?: updated.mode
            notifSent = RoomNotificationHelper.sendRoomCredentialsNotification(
                context = context,
                tournamentId = updated.id,
                tournamentTitle = updated.title,
                modeLabel = modeName,
                roomId = roomId,
                roomPassword = roomPass
            )
        }

        return RepoResult.Success(
            if (notifSent) {
                "Room ID & Password saved! Offline push notification sent to phone notification panel."
            } else if (roomId.isNotEmpty() && roomPass.isNotEmpty()) {
                "Room ID & Password saved! (Grant notification permission to see system bar alert)"
            } else {
                "Tournament updated (${updated.scheduleLabel})."
            }
        )
    }

    suspend fun resetTournament(tournamentId: Int): RepoResult<String> {
        val maxPlayers = tournamentDao.getTournamentById(tournamentId)?.maxPlayers ?: 30
        db.withTransaction {
            entryDao.deleteEntriesForTournament(tournamentId)
            tournamentDao.resetTournament(tournamentId)
        }
        return RepoResult.Success("Tournament reset to Upcoming 8 PM (0/$maxPlayers slots).")
    }

    suspend fun approveDeposit(depositId: Long): RepoResult<String> {
        return db.withTransaction {
            val req = walletDao.getDepositById(depositId)
                ?: return@withTransaction RepoResult.Error("Deposit request not found.")
            if (req.status != "PENDING") {
                return@withTransaction RepoResult.Error("Request already ${req.status}.")
            }
            walletDao.updateDeposit(req.copy(status = "APPROVED"))
            userDao.adjustCoins(req.userId, req.amountCoins)
            walletDao.insertTransaction(
                CoinTransactionEntity(
                    userId = req.userId,
                    type = "DEPOSIT",
                    amountCoins = req.amountCoins,
                    description = "Added ${req.amountCoins} Coins (UTR: ${req.utrNumber})"
                )
            )
            RepoResult.Success("Approved! Credited ${req.amountCoins} Coins to ${req.ffName}.")
        }
    }

    suspend fun rejectDeposit(depositId: Long): RepoResult<String> {
        val req = walletDao.getDepositById(depositId)
            ?: return RepoResult.Error("Deposit request not found.")
        if (req.status != "PENDING") {
            return RepoResult.Error("Request already ${req.status}.")
        }
        walletDao.updateDeposit(req.copy(status = "REJECTED"))
        return RepoResult.Success("Deposit request rejected.")
    }

    suspend fun approveWithdraw(withdrawId: Long, redeemCodeOrRef: String): RepoResult<String> {
        val req = walletDao.getWithdrawById(withdrawId)
            ?: return RepoResult.Error("Withdraw request not found.")
        if (req.status != "PENDING") {
            return RepoResult.Error("Request already ${req.status}.")
        }
        val ref = redeemCodeOrRef.trim()
        if (req.method == "PLAY_STORE" && ref.isEmpty()) {
            return RepoResult.Error("Enter the Play Store Redeem Code to deliver to player.")
        }
        walletDao.updateWithdraw(
            req.copy(
                status = "APPROVED",
                redeemCodeOrRef = ref.ifEmpty { "Paid via Paytm/UPI" }
            )
        )
        return RepoResult.Success("Withdrawal approved for ${req.ffName}.")
    }

    suspend fun rejectWithdraw(withdrawId: Long): RepoResult<String> {
        return db.withTransaction {
            val req = walletDao.getWithdrawById(withdrawId)
                ?: return@withTransaction RepoResult.Error("Withdraw request not found.")
            if (req.status != "PENDING") {
                return@withTransaction RepoResult.Error("Request already ${req.status}.")
            }
            walletDao.updateWithdraw(req.copy(status = "REJECTED"))
            userDao.adjustCoins(req.userId, req.amountCoins)
            walletDao.insertTransaction(
                CoinTransactionEntity(
                    userId = req.userId,
                    type = "REFUND",
                    amountCoins = req.amountCoins,
                    description = "Withdraw rejected - ${req.amountCoins} Coins refunded"
                )
            )
            RepoResult.Success("Withdrawal rejected and ${req.amountCoins} Coins refunded.")
        }
    }

    suspend fun scoreAndCreditPlayer(
        entry: TournamentEntryEntity,
        kills: Int,
        isBooyah: Boolean
    ): RepoResult<String> {
        val safeKills = kills.coerceAtLeast(0)
        return db.withTransaction {
            val tournament = tournamentDao.getTournamentById(entry.tournamentId)
                ?: return@withTransaction RepoResult.Error("Tournament not found.")
            val totalPrize = (safeKills * tournament.perKillCoins) +
                (if (isBooyah) tournament.booyahCoins else 0)
            val delta = totalPrize - entry.winningsCredited

            entryDao.updateEntry(
                entry.copy(
                    kills = safeKills,
                    isBooyah = isBooyah,
                    winningsCredited = totalPrize
                )
            )
            if (delta != 0) {
                userDao.adjustCoins(entry.userId, delta)
                walletDao.insertTransaction(
                    CoinTransactionEntity(
                        userId = entry.userId,
                        type = "WINNINGS",
                        amountCoins = delta,
                        description = "${tournament.title}: $safeKills Kills" +
                            if (isBooyah) " + BOOYAH!" else ""
                    )
                )
            }
            RepoResult.Success("Updated ${entry.ffName}: Total Prize = $totalPrize Coins.")
        }
    }

    suspend fun adminAdjustUserCoins(userId: Long, deltaCoins: Int, reason: String): RepoResult<String> {
        if (deltaCoins == 0) return RepoResult.Error("Enter non-zero coin amount.")
        return db.withTransaction {
            val user = userDao.getUserById(userId)
                ?: return@withTransaction RepoResult.Error("Player not found.")
            if (user.walletCoins + deltaCoins < 0) {
                return@withTransaction RepoResult.Error("Cannot reduce wallet below 0 Coins.")
            }
            userDao.adjustCoins(userId, deltaCoins)
            walletDao.insertTransaction(
                CoinTransactionEntity(
                    userId = userId,
                    type = "ADMIN_ADJUST",
                    amountCoins = deltaCoins,
                    description = reason.trim().ifEmpty { "Admin wallet adjustment" }
                )
            )
            RepoResult.Success("Adjusted ${user.ffName}'s wallet by ${if (deltaCoins > 0) "+$deltaCoins" else "$deltaCoins"} Coins.")
        }
    }

    suspend fun updateOwnerPaymentConfig(
        upiIdRaw: String,
        qrPayloadRaw: String,
        displayNameRaw: String
    ): RepoResult<String> {
        val upiId = upiIdRaw.trim()
        if (!upiId.contains("@")) {
            return RepoResult.Error("Enter a valid UPI ID (e.g. name@okaxis).")
        }
        val displayName = displayNameRaw.trim().ifEmpty { "Free Fire Tournament" }
        val qrPayload = qrPayloadRaw.trim().ifEmpty {
            "upi://pay?pa=$upiId&pn=${displayName.replace(" ", "")}&cu=INR"
        }
        val current = configDao.getConfig() ?: AppConfigEntity()
        configDao.upsertConfig(
            current.copy(
                ownerUpiId = upiId,
                ownerQrPayload = qrPayload,
                ownerDisplayName = displayName
            )
        )
        return RepoResult.Success("Owner UPI ID & QR Code updated!")
    }

    suspend fun saveCustomQrImageFromUri(uri: Uri): RepoResult<String> {
        return withContext(Dispatchers.IO) {
            try {
                val destFile = File(context.filesDir, "owner_qr_scanner_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext RepoResult.Error("Could not read selected image.")

                val current = configDao.getConfig() ?: AppConfigEntity()
                if (current.customQrImagePath.isNotBlank()) {
                    runCatching { File(current.customQrImagePath).delete() }
                }
                configDao.upsertConfig(current.copy(customQrImagePath = destFile.absolutePath))
                RepoResult.Success("Custom QR Scanner image uploaded!")
            } catch (_: Exception) {
                RepoResult.Error("Failed to save QR image. Try another image.")
            }
        }
    }

    suspend fun clearCustomQrImage(): RepoResult<String> {
        val current = configDao.getConfig() ?: AppConfigEntity()
        if (current.customQrImagePath.isNotBlank()) {
            runCatching { File(current.customQrImagePath).delete() }
        }
        configDao.upsertConfig(current.copy(customQrImagePath = ""))
        return RepoResult.Success("Switched back to auto-generated UPI QR Code.")
    }
}
