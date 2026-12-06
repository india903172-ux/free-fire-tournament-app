package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUser(userId: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("UPDATE users SET walletCoins = walletCoins + :delta WHERE id = :userId")
    suspend fun adjustCoins(userId: Long, delta: Int)
}

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY id ASC")
    fun observeAllTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentById(id: Int): TournamentEntity?

    @Query("SELECT COUNT(*) FROM tournaments")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(tournaments: List<TournamentEntity>)

    @Update
    suspend fun updateTournament(tournament: TournamentEntity)

    @Query("UPDATE tournaments SET joinedCount = joinedCount + 1 WHERE id = :tournamentId AND joinedCount < maxPlayers")
    suspend fun incrementJoinedCountIfAvailable(tournamentId: Int): Int

    @Query("UPDATE tournaments SET joinedCount = 0, roomId = '', roomPassword = '', status = 'UPCOMING', scheduleLabel = 'Upcoming 8 PM', roomUpdatedAt = 0 WHERE id = :tournamentId")
    suspend fun resetTournament(tournamentId: Int)
}

@Dao
interface TournamentEntryDao {
    @Query("SELECT * FROM tournament_entries WHERE userId = :userId ORDER BY joinedAt DESC")
    fun observeEntriesForUser(userId: Long): Flow<List<TournamentEntryEntity>>

    @Query("SELECT * FROM tournament_entries WHERE tournamentId = :tournamentId ORDER BY joinedAt ASC")
    fun observeEntriesForTournament(tournamentId: Int): Flow<List<TournamentEntryEntity>>

    @Query("SELECT * FROM tournament_entries ORDER BY joinedAt DESC")
    fun observeAllEntries(): Flow<List<TournamentEntryEntity>>

    @Query("SELECT * FROM tournament_entries WHERE tournamentId = :tournamentId AND userId = :userId LIMIT 1")
    suspend fun getEntry(tournamentId: Int, userId: Long): TournamentEntryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEntry(entry: TournamentEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: TournamentEntryEntity)

    @Query("DELETE FROM tournament_entries WHERE tournamentId = :tournamentId")
    suspend fun deleteEntriesForTournament(tournamentId: Int)
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM coin_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTransactions(userId: Long): Flow<List<CoinTransactionEntity>>

    @Insert
    suspend fun insertTransaction(tx: CoinTransactionEntity): Long

    @Query("SELECT * FROM deposit_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserDeposits(userId: Long): Flow<List<DepositRequestEntity>>

    @Query("SELECT * FROM deposit_requests ORDER BY createdAt DESC")
    fun observeAllDeposits(): Flow<List<DepositRequestEntity>>

    @Query("SELECT * FROM deposit_requests WHERE id = :id LIMIT 1")
    suspend fun getDepositById(id: Long): DepositRequestEntity?

    @Insert
    suspend fun insertDeposit(request: DepositRequestEntity): Long

    @Update
    suspend fun updateDeposit(request: DepositRequestEntity)

    @Query("SELECT * FROM withdraw_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserWithdraws(userId: Long): Flow<List<WithdrawRequestEntity>>

    @Query("SELECT * FROM withdraw_requests ORDER BY createdAt DESC")
    fun observeAllWithdraws(): Flow<List<WithdrawRequestEntity>>

    @Query("SELECT * FROM withdraw_requests WHERE id = :id LIMIT 1")
    suspend fun getWithdrawById(id: Long): WithdrawRequestEntity?

    @Insert
    suspend fun insertWithdraw(request: WithdrawRequestEntity): Long

    @Update
    suspend fun updateWithdraw(request: WithdrawRequestEntity)
}

@Dao
interface AppConfigDao {
    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    fun observeConfig(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    suspend fun getConfig(): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: AppConfigEntity)
}
