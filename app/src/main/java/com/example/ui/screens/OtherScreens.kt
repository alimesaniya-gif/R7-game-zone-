package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Game
import com.example.ui.GameViewModel
import com.example.ui.components.GameCard

@Composable
fun RecommendationScreen(
    viewModel: GameViewModel,
    onPlay: (Game) -> Unit
) {
    val dailyPicks by viewModel.dailyPicks.collectAsState(emptyList())
    val favorites by viewModel.favorites.collectAsState(emptySet())
    val hiddenIds by viewModel.hiddenIds.collectAsState(emptySet())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp, start = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFFFF007F),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "DAILY PICKS",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 15.dp, bottom = 100.dp)
        ) {
            items(dailyPicks) { game ->
                GameCard(
                    game = game,
                    isFavorite = favorites.contains(game.id),
                    isHidden = hiddenIds.contains(game.id),
                    onPlay = { onPlay(game) },
                    onToggleFavorite = { viewModel.toggleFavorite(game.id) },
                    onToggleHidden = { viewModel.toggleHidden(game.id) }
                )
            }
        }
    }
}

@Composable
fun TournamentScreen(
    viewModel: GameViewModel,
    onPlay: (Game) -> Unit
) {
    val games by viewModel.allGames.collectAsState()
    val favorites by viewModel.favorites.collectAsState(emptySet())
    val hiddenIds by viewModel.hiddenIds.collectAsState(emptySet())
    
    val onlineGames = games.filter { !hiddenIds.contains(it.id) }.take(12)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp, start = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "LIVE TOURNAMENTS",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            items(onlineGames) { game ->
                GameCard(
                    game = game,
                    isFavorite = favorites.contains(game.id),
                    isHidden = hiddenIds.contains(game.id),
                    onPlay = { onPlay(game) },
                    onToggleFavorite = { viewModel.toggleFavorite(game.id) },
                    onToggleHidden = { viewModel.toggleHidden(game.id) }
                )
            }
        }
    }
}
