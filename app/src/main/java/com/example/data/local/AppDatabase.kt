package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        TournamentEntity::class,
        TournamentEntryEntity::class,
        CoinTransactionEntity::class,
        DepositRequestEntity::class,
        WithdrawRequestEntity::class,
        AppConfigEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tournamentDao(): TournamentDao
    abstract fun tournamentEntryDao(): TournamentEntryDao
    abstract fun walletDao(): WalletDao
    abstract fun appConfigDao(): AppConfigDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_config ADD COLUMN customQrImagePath TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE tournaments SET maxPlayers = 2 WHERE mode IN ('LONE_WOLF', 'CRAFTLAND')")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ff_tiger_arena.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { INSTANCE = it }
            }
        }
    }
}

object TournamentSeedData {
    val defaultTournaments: List<TournamentEntity> = listOf(
        // A) BATTLE ROYALE (Per Kill + Booyah)
        TournamentEntity(
            id = 1,
            mode = TournamentMode.BATTLE_ROYALE.name,
            title = "BR Solo • Tier 1",
            entryCoins = 10,
            perKillCoins = 5,
            booyahCoins = 50,
            maxPlayers = 30
        ),
        TournamentEntity(
            id = 2,
            mode = TournamentMode.BATTLE_ROYALE.name,
            title = "BR Solo • Tier 2",
            entryCoins = 12,
            perKillCoins = 6,
            booyahCoins = 60,
            maxPlayers = 30
        ),
        TournamentEntity(
            id = 3,
            mode = TournamentMode.BATTLE_ROYALE.name,
            title = "BR Solo • Tier 3",
            entryCoins = 16,
            perKillCoins = 8,
            booyahCoins = 80,
            maxPlayers = 30
        ),
        TournamentEntity(
            id = 4,
            mode = TournamentMode.BATTLE_ROYALE.name,
            title = "BR Solo • Pro Tier",
            entryCoins = 20,
            perKillCoins = 10,
            booyahCoins = 100,
            maxPlayers = 30
        ),

        // B) LONE WOLF (Only Booyah - Max 2 Players)
        TournamentEntity(
            id = 5,
            mode = TournamentMode.LONE_WOLF.name,
            title = "Lone Wolf • Solo 8",
            entryCoins = 8,
            perKillCoins = 0,
            booyahCoins = 12,
            maxPlayers = 2
        ),
        TournamentEntity(
            id = 6,
            mode = TournamentMode.LONE_WOLF.name,
            title = "Lone Wolf • Solo 10",
            entryCoins = 10,
            perKillCoins = 0,
            booyahCoins = 15,
            maxPlayers = 2
        ),
        TournamentEntity(
            id = 7,
            mode = TournamentMode.LONE_WOLF.name,
            title = "Lone Wolf • Solo 14",
            entryCoins = 14,
            perKillCoins = 0,
            booyahCoins = 21,
            maxPlayers = 2
        ),
        TournamentEntity(
            id = 8,
            mode = TournamentMode.LONE_WOLF.name,
            title = "Lone Wolf • Pro 20",
            entryCoins = 20,
            perKillCoins = 0,
            booyahCoins = 30,
            maxPlayers = 2
        ),

        // C) CRAFTLAND (Only Booyah - Max 2 Players)
        TournamentEntity(
            id = 9,
            mode = TournamentMode.CRAFTLAND.name,
            title = "Craftland • Solo 8",
            entryCoins = 8,
            perKillCoins = 0,
            booyahCoins = 12,
            maxPlayers = 2
        ),
        TournamentEntity(
            id = 10,
            mode = TournamentMode.CRAFTLAND.name,
            title = "Craftland • Solo 10",
            entryCoins = 10,
            perKillCoins = 0,
            booyahCoins = 15,
            maxPlayers = 2
        ),
        TournamentEntity(
            id = 11,
            mode = TournamentMode.CRAFTLAND.name,
            title = "Craftland • Solo 14",
            entryCoins = 14,
            perKillCoins = 0,
            booyahCoins = 21,
            maxPlayers = 2
        ),
        TournamentEntity(
            id = 12,
            mode = TournamentMode.CRAFTLAND.name,
            title = "Craftland • Pro 20",
            entryCoins = 20,
            perKillCoins = 0,
            booyahCoins = 30,
            maxPlayers = 2
        )
    )
}
