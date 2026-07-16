package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameRepository
import com.example.data.model.Game
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class GameViewModel(private val repository: GameRepository) : ViewModel() {

    val allGames = repository.allGames
    val favorites = repository.favorites
    val hiddenIds = repository.hiddenIds
    val recentGameIds = repository.recentGameIds
    val deletedNotifIds = repository.deletedNotifIds
    val aboutUs = repository.aboutUs
    val privacyPolicy = repository.privacyPolicy

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    init {
        viewModelScope.launch {
            repository.refreshGames()
            delay(1000) // Match skeleton loader feel
            _isLoading.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    val filteredGames: Flow<List<Game>> = combine(
        allGames, searchQuery, selectedCategory, favorites, hiddenIds
    ) { games, query, category, favs, hiddens ->
        games.filter { game ->
            val matchesQuery = query.isEmpty() || game.title.lowercase().contains(query.lowercase()) || game.type.lowercase().contains(query.lowercase())
            val matchesCategory = when (category) {
                "All" -> true
                "Favorites" -> favs.contains(game.id)
                "Hidden" -> hiddens.contains(game.id)
                else -> game.type.equals(category, ignoreCase = true)
            }
            val isHidden = hiddens.contains(game.id) && category != "Hidden"
            
            matchesQuery && matchesCategory && !isHidden
        }
    }

    val recentGames: Flow<List<Game>> = combine(allGames, recentGameIds, hiddenIds) { games, ids, hiddens ->
        ids.mapNotNull { id -> games.find { it.id == id } }.filter { !hiddens.contains(it.id) }
    }

    val dailyPicks: Flow<List<Game>> = allGames.map { games ->
        val calendar = Calendar.getInstance()
        val seed = calendar.get(Calendar.DAY_OF_YEAR).toLong() + calendar.get(Calendar.YEAR)
        val random = Random(seed)
        games.filter { it.logo.isNotEmpty() }.shuffled(random).take(15)
    }

    val notifications: Flow<List<Game>> = combine(allGames, deletedNotifIds, hiddenIds) { games, deleted, hiddens ->
        games.filter { !deleted.contains(it.id) && !hiddens.contains(it.id) }.take(5)
    }

    fun toggleFavorite(gameId: String) {
        viewModelScope.launch {
            val favs = favorites.first()
            if (favs.contains(gameId)) repository.removeFavorite(gameId)
            else repository.addFavorite(gameId)
        }
    }

    fun toggleHidden(gameId: String) {
        viewModelScope.launch {
            val hiddens = hiddenIds.first()
            if (hiddens.contains(gameId)) repository.removeHidden(gameId)
            else repository.addHidden(gameId)
        }
    }

    fun addRecent(gameId: String) {
        viewModelScope.launch {
            repository.addRecent(gameId)
        }
    }

    fun deleteNotification(gameId: String) {
        viewModelScope.launch {
            repository.deleteNotification(gameId)
        }
    }
}
