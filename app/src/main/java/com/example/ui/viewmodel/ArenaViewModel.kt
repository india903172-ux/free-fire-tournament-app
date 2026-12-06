package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppConfigEntity
import com.example.data.local.AppDatabase
import com.example.data.local.CoinTransactionEntity
import com.example.data.local.DepositRequestEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentEntryEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawRequestEntity
import com.example.data.repository.RepoResult
import com.example.data.repository.SessionManager
import com.example.data.repository.TournamentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ArenaUiState(
    val isReady: Boolean = false,
    val currentUser: UserEntity? = null,
    val tournaments: List<TournamentEntity> = emptyList(),
    val userEntries: List<TournamentEntryEntity> = emptyList(),
    val transactions: List<CoinTransactionEntity> = emptyList(),
    val userDeposits: List<DepositRequestEntity> = emptyList(),
    val userWithdraws: List<WithdrawRequestEntity> = emptyList(),
    val appConfig: AppConfigEntity = AppConfigEntity(),
    val isAdminUnlocked: Boolean = false,
    val allUsers: List<UserEntity> = emptyList(),
    val allDeposits: List<DepositRequestEntity> = emptyList(),
    val allWithdraws: List<WithdrawRequestEntity> = emptyList(),
    val allEntries: List<TournamentEntryEntity> = emptyList(),
    val feedbackMessage: String? = null,
    val isErrorFeedback: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class ArenaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val sessionManager = SessionManager(application)
    private val repository = TournamentRepository(application, db, sessionManager)

    private val isReadyFlow = MutableStateFlow(false)
    private val adminUnlockedFlow = MutableStateFlow(false)
    private val feedbackFlow = MutableStateFlow<Pair<String, Boolean>?>(null)

    private val userFlow = repository.loggedInUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(null) else repository.observeUser(userId)
    }

    private val userEntriesFlow = repository.loggedInUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(emptyList()) else repository.observeUserEntries(userId)
    }

    private val userTransactionsFlow = repository.loggedInUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(emptyList()) else repository.observeTransactions(userId)
    }

    private val userDepositsFlow = repository.loggedInUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(emptyList()) else repository.observeUserDeposits(userId)
    }

    private val userWithdrawsFlow = repository.loggedInUserId.flatMapLatest { userId ->
        if (userId == null) flowOf(emptyList()) else repository.observeUserWithdraws(userId)
    }

    private val adminUsersFlow = adminUnlockedFlow.flatMapLatest { unlocked ->
        if (unlocked) repository.observeAllUsers() else flowOf(emptyList())
    }

    private val adminDepositsFlow = adminUnlockedFlow.flatMapLatest { unlocked ->
        if (unlocked) repository.observeAllDeposits() else flowOf(emptyList())
    }

    private val adminWithdrawsFlow = adminUnlockedFlow.flatMapLatest { unlocked ->
        if (unlocked) repository.observeAllWithdraws() else flowOf(emptyList())
    }

    private val adminEntriesFlow = adminUnlockedFlow.flatMapLatest { unlocked ->
        if (unlocked) repository.observeAllEntries() else flowOf(emptyList())
    }

    private val userBundleFlow = combine(
        userFlow,
        userEntriesFlow,
        userTransactionsFlow,
        userDepositsFlow,
        userWithdrawsFlow
    ) { user, entries, txs, deposits, withdraws ->
        UserBundle(user, entries, txs, deposits, withdraws)
    }

    private val adminBundleFlow = combine(
        adminUnlockedFlow,
        adminUsersFlow,
        adminDepositsFlow,
        adminWithdrawsFlow,
        adminEntriesFlow
    ) { unlocked, users, deposits, withdraws, entries ->
        AdminBundle(unlocked, users, deposits, withdraws, entries)
    }

    val uiState: StateFlow<ArenaUiState> = combine(
        isReadyFlow,
        userBundleFlow,
        repository.observeTournaments(),
        repository.observeConfig(),
        adminBundleFlow,
        feedbackFlow
    ) { values ->
        val ready = values[0] as Boolean
        val userBundle = values[1] as UserBundle
        @Suppress("UNCHECKED_CAST")
        val tournaments = values[2] as List<TournamentEntity>
        val config = values[3] as AppConfigEntity
        val adminBundle = values[4] as AdminBundle
        @Suppress("UNCHECKED_CAST")
        val feedback = values[5] as Pair<String, Boolean>?

        ArenaUiState(
            isReady = ready,
            currentUser = userBundle.user,
            tournaments = tournaments,
            userEntries = userBundle.entries,
            transactions = userBundle.txs,
            userDeposits = userBundle.deposits,
            userWithdraws = userBundle.withdraws,
            appConfig = config,
            isAdminUnlocked = adminBundle.unlocked,
            allUsers = adminBundle.users,
            allDeposits = adminBundle.deposits,
            allWithdraws = adminBundle.withdraws,
            allEntries = adminBundle.entries,
            feedbackMessage = feedback?.first,
            isErrorFeedback = feedback?.second ?: false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArenaUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isReadyFlow.value = true
        }
    }

    fun clearFeedback() {
        feedbackFlow.value = null
    }

    private fun showResult(result: RepoResult<*>, customSuccess: String? = null) {
        when (result) {
            is RepoResult.Success -> {
                val msg = customSuccess ?: (result.data as? String)
                if (!msg.isNullOrBlank()) {
                    feedbackFlow.value = msg to false
                }
            }
            is RepoResult.Error -> {
                feedbackFlow.value = result.message to true
            }
        }
    }

    fun signUp(phone: String, password: String, ffUid: String, ffName: String) {
        viewModelScope.launch {
            val res = repository.signUp(phone, password, ffUid, ffName)
            showResult(res, "Account created! Wallet starts at 0 Coins (1 Coin = ₹1).")
        }
    }

    fun login(phone: String, password: String) {
        viewModelScope.launch {
            val res = repository.login(phone, password)
            if (res is RepoResult.Success) {
                feedbackFlow.value = "Welcome back, ${res.data.ffName}!" to false
            } else if (res is RepoResult.Error) {
                feedbackFlow.value = res.message to true
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            adminUnlockedFlow.value = false
            feedbackFlow.value = "Logged out successfully." to false
        }
    }

    fun joinTournament(tournamentId: Int) {
        val userId = uiState.value.currentUser?.id ?: return
        viewModelScope.launch {
            val res = repository.joinTournament(userId, tournamentId)
            showResult(res)
        }
    }

    fun submitDeposit(amountText: String, utrNumber: String, onSuccess: () -> Unit) {
        val userId = uiState.value.currentUser?.id ?: return
        val amount = amountText.trim().toIntOrNull()
        if (amount == null || amount < 10) {
            feedbackFlow.value = "Minimum Add Coins is 10 Coins (₹10)." to true
            return
        }
        viewModelScope.launch {
            val res = repository.submitDepositRequest(userId, amount, utrNumber)
            showResult(res)
            if (res is RepoResult.Success) onSuccess()
        }
    }

    fun submitWithdraw(
        method: String,
        destination: String,
        amountText: String,
        onSuccess: () -> Unit
    ) {
        val userId = uiState.value.currentUser?.id ?: return
        val amount = amountText.trim().toIntOrNull()
        if (amount == null || amount < 50) {
            feedbackFlow.value = "Minimum Withdraw is 50 Coins (₹50)." to true
            return
        }
        viewModelScope.launch {
            val res = repository.submitWithdrawRequest(userId, method, destination, amount)
            showResult(res)
            if (res is RepoResult.Success) onSuccess()
        }
    }

    fun unlockAdmin(keyInput: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val ok = repository.verifyAdminKey(keyInput)
            if (ok) {
                adminUnlockedFlow.value = true
                feedbackFlow.value = "Admin Panel Unlocked." to false
                onSuccess()
            } else {
                feedbackFlow.value = "Invalid Admin Control Key." to true
            }
        }
    }

    fun lockAdmin() {
        adminUnlockedFlow.value = false
    }

    fun updateTournamentRoom(
        tournamentId: Int,
        roomId: String,
        roomPass: String,
        scheduleLabel: String,
        status: TournamentStatus,
        pushNotification: Boolean
    ) {
        viewModelScope.launch {
            val res = repository.updateTournamentRoomAndStatus(
                tournamentId = tournamentId,
                roomIdRaw = roomId,
                roomPassRaw = roomPass,
                scheduleLabelRaw = scheduleLabel,
                status = status,
                pushNotification = pushNotification
            )
            showResult(res)
        }
    }

    fun resetTournament(tournamentId: Int) {
        viewModelScope.launch {
            val res = repository.resetTournament(tournamentId)
            showResult(res)
        }
    }

    fun approveDeposit(depositId: Long) {
        viewModelScope.launch {
            showResult(repository.approveDeposit(depositId))
        }
    }

    fun rejectDeposit(depositId: Long) {
        viewModelScope.launch {
            showResult(repository.rejectDeposit(depositId))
        }
    }

    fun approveWithdraw(withdrawId: Long, redeemCodeOrRef: String) {
        viewModelScope.launch {
            showResult(repository.approveWithdraw(withdrawId, redeemCodeOrRef))
        }
    }

    fun rejectWithdraw(withdrawId: Long) {
        viewModelScope.launch {
            showResult(repository.rejectWithdraw(withdrawId))
        }
    }

    fun scoreEntry(entry: TournamentEntryEntity, kills: Int, isBooyah: Boolean) {
        viewModelScope.launch {
            showResult(repository.scoreAndCreditPlayer(entry, kills, isBooyah))
        }
    }

    fun adjustUserCoins(userId: Long, delta: Int, reason: String) {
        viewModelScope.launch {
            showResult(repository.adminAdjustUserCoins(userId, delta, reason))
        }
    }

    fun updateOwnerPaymentConfig(upiId: String, qrPayload: String, displayName: String) {
        viewModelScope.launch {
            showResult(repository.updateOwnerPaymentConfig(upiId, qrPayload, displayName))
        }
    }

    fun uploadCustomQrImage(uri: Uri) {
        viewModelScope.launch {
            showResult(repository.saveCustomQrImageFromUri(uri))
        }
    }

    fun clearCustomQrImage() {
        viewModelScope.launch {
            showResult(repository.clearCustomQrImage())
        }
    }

    private data class UserBundle(
        val user: UserEntity?,
        val entries: List<TournamentEntryEntity>,
        val txs: List<CoinTransactionEntity>,
        val deposits: List<DepositRequestEntity>,
        val withdraws: List<WithdrawRequestEntity>
    )

    private data class AdminBundle(
        val unlocked: Boolean,
        val users: List<UserEntity>,
        val deposits: List<DepositRequestEntity>,
        val withdraws: List<WithdrawRequestEntity>,
        val entries: List<TournamentEntryEntity>
    )
}
