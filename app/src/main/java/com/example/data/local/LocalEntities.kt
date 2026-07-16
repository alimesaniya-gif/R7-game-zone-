package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_games")
data class FavoriteGame(
    @PrimaryKey val gameId: String
)

@Entity(tableName = "recent_games")
data class RecentGame(
    @PrimaryKey val gameId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "hidden_games")
data class HiddenGame(
    @PrimaryKey val gameId: String
)

@Entity(tableName = "deleted_notifications")
data class DeletedNotification(
    @PrimaryKey val gameId: String
)
