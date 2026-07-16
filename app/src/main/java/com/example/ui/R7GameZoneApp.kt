package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.Game
import com.example.ui.screens.*
import com.example.ui.theme.PinkRibbon
import kotlinx.serialization.Serializable

sealed class Screen(val route: String, val icon: ImageVector, val label: String) {
    object Home : Screen("home", Icons.Default.Home, "Home")
    object Category : Screen("category", Icons.Default.Search, "Category")
    object DailyPicks : Screen("daily_picks", Icons.Default.AutoAwesome, "Daily Picks")
    object Online : Screen("online", Icons.Default.EmojiEvents, "Online")
    object Recent : Screen("recent", Icons.Default.History, "Recent")
    object Settings : Screen("settings", Icons.Default.Settings, "Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun R7GameZoneApp(
    viewModel: GameViewModel,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    var activeGame by remember { mutableStateOf<Game?>(null) }
    var modalContent by remember { mutableStateOf<Pair<String, String>?>(null) }
    var isNotificationModalOpen by remember { mutableStateOf(false) }

    val notifications by viewModel.notifications.collectAsState(emptyList())

    Scaffold(
        topBar = {
            if (activeGame == null) {
                TopAppBar(
                    title = {
                        Text(
                            text = "R7 GAME ZONE",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFFF007F), Color(0xFF1A8CFF), Color(0xFF00CEC9), Color(0xFFFF007F))
                                )
                            )
                        )
                    },
                    actions = {
                        Box(modifier = Modifier.padding(end = 16.dp).clickable { isNotificationModalOpen = true }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                            if (notifications.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = (-4).dp)
                                        .background(Color(0xFFE74C3C), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = notifications.size.toString(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            if (activeGame == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    val screens = listOf(
                        Screen.Home, Screen.Category, Screen.DailyPicks, Screen.Online, Screen.Recent, Screen.Settings
                    )
                    screens.forEach { screen ->
                        val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(screen.icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            label = { Text(screen.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.tertiary,
                                unselectedTextColor = MaterialTheme.colorScheme.tertiary,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Screen.Home.route) {
                composable(Screen.Home.route) { 
                    HomeScreen(viewModel = viewModel, onPlay = { 
                        activeGame = it
                        viewModel.addRecent(it.id)
                    }) 
                }
                composable(Screen.Category.route) { 
                    SearchCategoryScreen(viewModel = viewModel, onPlay = { 
                        activeGame = it
                        viewModel.addRecent(it.id)
                    }) 
                }
                composable(Screen.DailyPicks.route) { 
                    RecommendationScreen(viewModel = viewModel, onPlay = { 
                        activeGame = it
                        viewModel.addRecent(it.id)
                    }) 
                }
                composable(Screen.Online.route) { 
                    TournamentScreen(viewModel = viewModel, onPlay = { 
                        activeGame = it
                        viewModel.addRecent(it.id)
                    }) 
                }
                composable(Screen.Recent.route) { 
                    RecentScreen(viewModel = viewModel, onPlay = { 
                        activeGame = it
                        viewModel.addRecent(it.id)
                    }) 
                }
                composable(Screen.Settings.route) { 
                    SettingsScreen(
                        viewModel = viewModel,
                        isDarkMode = isDarkMode,
                        onToggleDarkMode = onToggleDarkMode,
                        onShowModal = { title, content -> modalContent = title to content }
                    ) 
                }
            }
            
            // Fullscreen Game Player
            activeGame?.let { game ->
                GamePlayerScreen(
                    game = game,
                    viewModel = viewModel,
                    onClose = { activeGame = null },
                    onGameChange = { 
                        activeGame = it
                        viewModel.addRecent(it.id)
                    }
                )
            }

            // Modals
            modalContent?.let { (title, content) ->
                AlertDialog(
                    onDismissRequest = { modalContent = null },
                    title = { Text(title, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                    text = { Text(content, fontSize = 13.sp, lineHeight = 20.sp) },
                    confirmButton = {
                        TextButton(onClick = { modalContent = null }) { Text("CLOSE") }
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                )
            }

            // Notification Modal
            if (isNotificationModalOpen) {
                AlertDialog(
                    onDismissRequest = { isNotificationModalOpen = false },
                    title = { Text("NOTIFICATIONS", fontWeight = FontWeight.Bold) },
                    text = {
                        if (notifications.isEmpty()) {
                            Text("No new notifications", modifier = Modifier.padding(vertical = 20.dp).fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(notifications) { game ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.Black.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            AsyncImage(
                                                model = game.logo,
                                                contentDescription = null,
                                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(6.dp)),
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(game.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("New game added! Play now.", fontSize = 10.sp, color = Color.Gray)
                                            }
                                        }
                                        IconButton(onClick = { viewModel.deleteNotification(game.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFE74C3C), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { isNotificationModalOpen = false }) { Text("CLOSE") }
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                )
            }
        }
    }
}

// Minimal AsyncImage for use in Modal
@Composable
fun AsyncImage(model: Any?, contentDescription: String?, modifier: Modifier, contentScale: androidx.compose.ui.layout.ContentScale) {
    coil.compose.AsyncImage(model = model, contentDescription = contentDescription, modifier = modifier, contentScale = contentScale)
}
