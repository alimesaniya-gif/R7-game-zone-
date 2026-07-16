package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM favorite_games")
    fun getFavorites(): Flow<List<FavoriteGame>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteGame)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteGame)

    @Query("SELECT * FROM recent_games ORDER BY timestamp DESC LIMIT 20")
    fun getRecentGames(): Flow<List<RecentGame>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecent(recent: RecentGame)

    @Query("SELECT * FROM hidden_games")
    fun getHiddenGames(): Flow<List<HiddenGame>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHidden(hidden: HiddenGame)

    @Delete
    suspend fun deleteHidden(hidden: HiddenGame)

    @Query("SELECT * FROM deleted_notifications")
    fun getDeletedNotifications(): Flow<List<DeletedNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeletedNotification(deleted: DeletedNotification)
}

@Database(entities = [FavoriteGame::class, RecentGame::class, HiddenGame::class, DeletedNotification::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
}
