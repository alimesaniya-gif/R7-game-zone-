package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "games")
data class Game(
    @PrimaryKey val id: String,
    val title: String,
    val logo: String,
    val url: String,
    val type: String = "Game",
    val isNewApi: Boolean = false,
    val openInNewTab: Boolean = false,
    val category: String? = null,
    val description: String? = null
)

@Serializable
data class GithubResponse(
    val aboutUs: String? = null,
    val privacyPolicy: String? = null,
    val items: List<Game> = emptyList()
)

@Serializable
data class GDGame(
    val Id: String? = null,
    val Title: String? = null,
    val Asset: List<String>? = null,
    val Url: String? = null,
    val Category: List<String>? = null,
    val Tags: List<GDTag>? = null
)

@Serializable
data class GDTag(
    val Name: String? = null
)
