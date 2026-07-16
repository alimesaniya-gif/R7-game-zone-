package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Game
import com.example.ui.GameViewModel
import com.example.ui.components.GameCard
import com.example.ui.components.HeroSlider
import com.example.ui.components.SkeletonCard

@Composable
fun HomeScreen(
    viewModel: GameViewModel,
    onPlay: (Game) -> Unit
) {
    val games by viewModel.allGames.collectAsState()
    val favorites by viewModel.favorites.collectAsState(emptySet())
    val hiddenIds by viewModel.hiddenIds.collectAsState(emptySet())
    val isLoading by viewModel.isLoading.collectAsState()

    if (isLoading) {
        Column(modifier = Modifier.padding(15.dp)) {
            SkeletonCard()
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 15.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            val visibleGames = games.filter { !hiddenIds.contains(it.id) }
            
            item(span = { GridItemSpan(3) }) {
                HeroSlider(
                    games = visibleGames.filter { it.logo.isNotEmpty() }.take(5),
                    onGameClick = onPlay,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }

            item(span = { GridItemSpan(3) }) {
                Text(
                    text = "ALL CONTENT",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(visibleGames) { game ->
                GameCard(
                    game = game,
                    isFavorite = favorites.contains(game.id),
                    isHidden = hiddenIds.contains(game.id),
                    onPlay = { onPlay(game) },
                    onToggleFavorite = { viewModel.toggleFavorite(game.id) },
                    onToggleHidden = { viewModel.toggleHidden(game.id) }
                )
            }
            
            item(span = { GridItemSpan(3) }) {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}
