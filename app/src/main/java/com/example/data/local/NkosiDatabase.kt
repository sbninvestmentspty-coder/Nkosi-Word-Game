package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Word Explorer",
    val coins: Long = 150L,
    val currentLevel: Long = 1L,
    val highestLevelUnlocked: Long = 1L,
    val totalWordsFound: Long = 0L,
    val totalBonusWords: Long = 0L,
    val dailyStreak: Long = 0L,
    val lastDailyDate: String? = null,
    val hintsUsed: Long = 0L,
    val soundEnabled: Boolean = true,
    val levelsCompleted: Long = 0L,
    val totalStars: Long = 0L
)

@Entity(tableName = "level_states")
data class LevelStateEntity(
    @PrimaryKey val id: String,
    val levelNumber: Long,
    val dailyChallenge: Boolean,
    val foundWords: List<String>,
    val bonusWords: List<String>,
    val revealedCells: List<String>,
    val completed: Boolean,
    val starsEarned: Long,
    val bestStars: Long = 0L,
    val lastPlayedAtMillis: Long = 0L
)

class StringListConverters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(separator = "|")

    @TypeConverter
    fun toStringList(raw: String): List<String> =
        if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotEmpty() }
}

@Dao
interface NkosiDao {
    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM level_states ORDER BY levelNumber ASC")
    fun observeLevelStates(): Flow<List<LevelStateEntity>>

    @Query("SELECT * FROM level_states WHERE id = :id LIMIT 1")
    suspend fun getLevelStateOnce(id: String): LevelStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelState(state: LevelStateEntity)

    @Query("DELETE FROM level_states")
    suspend fun clearAllLevelStates()

    @Query("DELETE FROM player_profile")
    suspend fun clearProfile()

    @Transaction
    suspend fun resetAllProgress() {
        clearAllLevelStates()
        clearProfile()
        upsertProfile(PlayerProfileEntity())
    }
}

@Database(
    entities = [PlayerProfileEntity::class, LevelStateEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(StringListConverters::class)
abstract class NkosiWordsDatabase : RoomDatabase() {
    abstract fun nkosiDao(): NkosiDao

    companion object {
        @Volatile
        private var INSTANCE: NkosiWordsDatabase? = null

        fun getInstance(context: Context): NkosiWordsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NkosiWordsDatabase::class.java,
                    "nkosi_words.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
