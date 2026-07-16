package com.example.data

import com.example.data.local.AppDatabase
import com.example.data.local.DeletedNotification
import com.example.data.local.FavoriteGame
import com.example.data.local.HiddenGame
import com.example.data.local.RecentGame
import com.example.data.model.Game
import com.example.data.remote.GameApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class GameRepository(
    private val api: GameApi,
    private val db: AppDatabase
) {
    private val _allGames = MutableStateFlow<List<Game>>(emptyList())
    val allGames: StateFlow<List<Game>> = _allGames.asStateFlow()

    private val _aboutUs = MutableStateFlow("Welcome to R7 Game Zone!")
    val aboutUs: StateFlow<String> = _aboutUs.asStateFlow()

    private val _privacyPolicy = MutableStateFlow("Your privacy is important to us.")
    val privacyPolicy: StateFlow<String> = _privacyPolicy.asStateFlow()

    private val dao = db.gameDao()

    val favorites: Flow<Set<String>> = dao.getFavorites().map { it.map { f -> f.gameId }.toSet() }
    val recentGameIds: Flow<List<String>> = dao.getRecentGames().map { it.map { r -> r.gameId } }
    val hiddenIds: Flow<Set<String>> = dao.getHiddenGames().map { it.map { h -> h.gameId }.toSet() }
    val deletedNotifIds: Flow<Set<String>> = dao.getDeletedNotifications().map { it.map { d -> d.gameId }.toSet() }

    suspend fun refreshGames() {
        val githubUrl = "https://raw.githubusercontent.com/ahaanmesaniya-bot/r7-database/main/games.json"
        val gdUrl = "https://catalog.api.gamedistribution.com/api/v2.0/rss/all/?collection=all&type=all&format=json&queued=0"

        val githubItems = try {
            val githubResp = api.getGithubGames(githubUrl)
            _aboutUs.value = githubResp.aboutUs ?: _aboutUs.value
            _privacyPolicy.value = githubResp.privacyPolicy ?: _privacyPolicy.value
            githubResp.items.map { it.copy(isNewApi = true) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }

        val gdItems = try {
            val gdResp = api.getGDGames(gdUrl)
            gdResp.mapIndexed { index, gd ->
                val id = gd.Id ?: "gd-$index"
                val categoryString = gd.Category?.joinToString(",")?.lowercase() ?: ""
                val tagString = gd.Tags?.joinToString(",") { it.Name ?: "" }?.lowercase() ?: ""
                val combined = "$categoryString,$tagString"

                val type = when {
                    combined.contains("action") || combined.contains("shooting") -> "Action"
                    combined.contains("puzzle") || combined.contains("brain") -> "Puzzle"
                    combined.contains("racing") || combined.contains("car") || combined.contains("drive") -> "Racing"
                    combined.contains("fighting") || combined.contains("fight") || combined.contains("ninja") -> "Fighting"
                    else -> "Game"
                }

                Game(
                    id = id,
                    title = gd.Title ?: "Untitled",
                    logo = gd.Asset?.firstOrNull() ?: "https://via.placeholder.com/150?text=Game",
                    url = gd.Url ?: "",
                    type = type,
                    isNewApi = false
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }

        val pokiGames = listOf(
            Game("poki-custom-1", "My Perfect Hotel", "https://files.catbox.moe/w8i5bq.png", "https://poki.com/en/g/my-perfect-hotel", "Game", true, true),
            Game("poki-custom-2", "Burger Bounty", "https://files.catbox.moe/5tmiud.jpeg", "https://poki.com/en/g/burger-bounty", "Game", true, true),
            Game("poki-custom-3", "Gym Masters", "https://files.catbox.moe/gz8kck.png", "https://poki.com/en/g/gym-masters", "Action", true, true),
            Game("poki-1", "Scary Teacher 3D", "https://files.catbox.moe/mql6cc.png", "https://poki.com/en/g/scary-teacher-3d", "Game", true, true),
            Game("poki-2", "Perfect Landing Plane Pilot", "https://files.catbox.moe/vynmtv.png", "https://poki.com/en/g/perfect-landing-plane-pilot", "Racing", true, true),
            Game("poki-3", "Going Up Rooftop", "https://files.catbox.moe/4kt5ua.jfif", "https://poki.com/en/g/going-up-rooftop", "Action", true, true),
            Game("poki-4", "Hills of Steel", "https://files.catbox.moe/ey72z0.jpeg", "https://poki.com/en/g/hills-of-steel", "Action", true, true),
            Game("poki-5", "Urban Racer", "https://files.catbox.moe/bzsmsp.jfif", "https://poki.com/en/g/urban-racer", "Racing", true, true),
            Game("poki-6", "Truck Slam", "https://files.catbox.moe/cjqrpr.png", "https://poki.com/en/g/truck-slam", "Racing", true, true),
            Game("poki-7", "Level Devil", "https://files.catbox.moe/bkm8ad.png", "https://poki.com/en/g/level-devil", "Puzzle", true, true),
            Game("poki-8", "Hill Climb Racing Lite", "https://files.catbox.moe/qra22z.jpeg", "https://poki.com/en/g/hill-climb-racing-lite", "Racing", true, true),
            Game("poki-9", "Mine and Dig", "https://files.catbox.moe/z7zekg.jfif", "https://poki.com/en/g/mine-and-dig", "Puzzle", true, true),
            Game("poki-10", "Subway Surfers", "https://files.catbox.moe/tjf9ee.png", "https://poki.com/en/g/subway-surfers", "Game", true, true),
            Game("poki-11", "Super Oscar", "https://files.catbox.moe/zzcgjf.png", "https://poki.com/en/g/super-oscar", "Game", true, true),
            Game("poki-12", "Capitalist Bus Driver", "https://files.catbox.moe/5z19g4.jpeg", "https://poki.com/en/g/capitalist-bus-driver", "Racing", true, true),
            Game("poki-13", "Vectaria.io", "https://files.catbox.moe/hp7rgz.png", "https://poki.com/en/g/vectaria-io", "Action", true, true),
            Game("poki-14", "Cat Gunner: Super Zombie Shoot", "https://files.catbox.moe/cthn5j.png", "https://poki.com/en/g/cat-gunner-super-zombie-shoot", "Action", true, true),
            Game("poki-15", "Fear Response", "https://files.catbox.moe/cz3r5r.png", "https://poki.com/en/g/fear-response", "Action", true, true)
        )

        _allGames.value = pokiGames + githubItems + gdItems
    }

    suspend fun toggleFavorite(gameId: String) {
        val currentFavs = dao.getFavorites().map { it.map { f -> f.gameId } }.map { it.contains(gameId) }.map { !it }
        // Note: Simple logic for now
        // To do it properly we need to check if it exists
    }

    suspend fun addFavorite(gameId: String) = dao.insertFavorite(FavoriteGame(gameId))
    suspend fun removeFavorite(gameId: String) = dao.deleteFavorite(FavoriteGame(gameId))
    suspend fun addRecent(gameId: String) = dao.insertRecent(RecentGame(gameId))
    suspend fun addHidden(gameId: String) = dao.insertHidden(HiddenGame(gameId))
    suspend fun removeHidden(gameId: String) = dao.deleteHidden(HiddenGame(gameId))
    suspend fun deleteNotification(gameId: String) = dao.insertDeletedNotification(DeletedNotification(gameId))
}
