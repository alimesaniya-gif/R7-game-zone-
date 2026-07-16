package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Game
import com.example.ui.GameViewModel
import com.example.ui.components.GameCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchCategoryScreen(
    viewModel: GameViewModel,
    onPlay: (Game) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val filteredGames by viewModel.filteredGames.collectAsState(emptyList())
    val favorites by viewModel.favorites.collectAsState(emptySet())
    val hiddenIds by viewModel.hiddenIds.collectAsState(emptySet())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 15.dp)
                .padding(horizontal = 4.dp),
            placeholder = { Text("Search for games or apps...", fontSize = 14.sp) },
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                focusedIndicatorColor = MaterialTheme.colorScheme.primary
            ),
            singleLine = true
        )

        val categories = listOf(
            CategoryItem("All", Icons.Default.Layers),
            CategoryItem("Game", Icons.Default.Gamepad),
            CategoryItem("App", Icons.Default.Smartphone),
            CategoryItem("Action", Icons.Default.Bolt),
            CategoryItem("Puzzle", Icons.Default.Extension),
            CategoryItem("Racing", Icons.Default.DirectionsCar),
            CategoryItem("Online", Icons.Default.EmojiEvents),
            CategoryItem("Favorites", Icons.Default.Favorite, Color(0xFFFF4757)),
            CategoryItem("Hidden", Icons.Default.VisibilityOff, Color(0xFF6B7280))
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
        ) {
            items(categories) { category ->
                CategoryBox(
                    item = category,
                    isSelected = selectedCategory == category.name,
                    onClick = { viewModel.setCategory(category.name) }
                )
            }
        }

        if (searchQuery.isEmpty() && selectedCategory == "All") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 100.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(15.dp))
                    Text(
                        text = "Search above or select a category to explore games.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.tertiary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 15.dp, bottom = 100.dp)
            ) {
                if (filteredGames.isEmpty()) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(3) }) {
                        Text(
                            text = "No games found.",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                } else {
                    items(filteredGames) { game ->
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
    }
}

data class CategoryItem(
    val name: String,
    val icon: ImageVector,
    val color: Color? = null
)

@Composable
fun CategoryBox(
    item: CategoryItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(85.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = if (isSelected) Color.White else (item.color ?: MaterialTheme.colorScheme.primary)
                )
            }
            Text(
                text = item.name.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
