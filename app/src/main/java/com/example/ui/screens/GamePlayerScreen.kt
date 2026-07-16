package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.Game
import com.example.ui.GameViewModel
import com.example.ui.components.GameCard
import kotlin.math.roundToInt

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun GamePlayerScreen(
    game: Game,
    viewModel: GameViewModel,
    onClose: () -> Unit,
    onGameChange: (Game) -> Unit
) {
    val context = LocalContext.current
    var isDrawerOpen by remember { mutableStateOf(false) }
    val allGames by viewModel.allGames.collectAsState()
    val favorites by viewModel.favorites.collectAsState(emptySet())
    val hiddenIds by viewModel.hiddenIds.collectAsState(emptySet())

    BackHandler {
        if (isDrawerOpen) isDrawerOpen = false
        else onClose()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = {
                WebView(it).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    webViewClient = WebViewClient()
                    webChromeClient = WebChromeClient()
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    loadUrl(game.url)
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { it.loadUrl(game.url) }
        )

        // Draggable Controller
        var offsetX by remember { mutableFloatStateOf(0f) }
        var offsetY by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .padding(20.dp)
                .align(Alignment.TopEnd)
        ) {
            FloatingController(
                onClose = onClose,
                onToggleDrawer = { isDrawerOpen = !isDrawerOpen },
                onDrag = { x, y ->
                    offsetX += x
                    offsetY += y
                }
            )
        }

        // Quick Game Drawer
        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            QuickGameDrawer(
                games = allGames.filter { !hiddenIds.contains(it.id) },
                favorites = favorites,
                hiddenIds = hiddenIds,
                onClose = { isDrawerOpen = false },
                onGameClick = { clickedGame ->
                    isDrawerOpen = false
                    onGameChange(clickedGame)
                },
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun FloatingController(
    onClose: () -> Unit,
    onToggleDrawer: () -> Unit,
    onDrag: (Float, Float) -> Unit
) {
    Surface(
        modifier = Modifier
            .size(90.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            },
        color = Color.Black.copy(alpha = 0.6f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF1A8CFF).copy(alpha = 0.3f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            // center circle
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A8CFF).copy(alpha = 0.2f))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(6.dp).background(Color(0xFF1A8CFF), CircleShape))
            }

            // Top Zone (Close)
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopCenter).size(30.dp)
            ) {
                Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }

            // Bottom Zone (Drawer)
            IconButton(
                onClick = onToggleDrawer,
                modifier = Modifier.align(Alignment.BottomCenter).size(30.dp)
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFF1A8CFF), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun QuickGameDrawer(
    games: List<Game>,
    favorites: Set<String>,
    hiddenIds: Set<String>,
    onClose: () -> Unit,
    onGameClick: (Game) -> Unit,
    viewModel: GameViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFF1A8CFF), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "QUICK GAME SWITCH",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 10.dp)
            ) {
                items(games) { game ->
                    GameCard(
                        game = game,
                        isFavorite = favorites.contains(game.id),
                        isHidden = hiddenIds.contains(game.id),
                        onPlay = { onGameClick(game) },
                        onToggleFavorite = { viewModel.toggleFavorite(game.id) },
                        onToggleHidden = { viewModel.toggleHidden(game.id) },
                        modifier = Modifier.width(90.dp)
                    )
                }
            }
        }
    }
}
