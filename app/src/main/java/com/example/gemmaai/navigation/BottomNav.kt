package com.example.gemmaai.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import com.example.gemmaai.ui.*

data class NavItem(val label: String, val icon: ImageVector, val route: String)

@Composable
fun BottomNav() {
    var appState by remember { mutableStateOf("splash") } // splash | ready | error
    var setupError by remember { mutableStateOf("") }

    when (appState) {
        "splash" -> SplashScreen(
            onReady = { appState = "ready" },
            onError = { err -> setupError = err; appState = "error" }
        )
        "error" -> ModelSetupScreen(
            errorMessage = setupError,
            onRetry = { appState = "splash" }
        )
        "ready" -> MainApp()
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val items = listOf(
        NavItem("Home",    Icons.Default.Home,       "home"),
        NavItem("Chat",    Icons.Default.ChatBubble, "chat"),
        NavItem("Write",   Icons.Default.Edit,       "write"),
        NavItem("Study",   Icons.Default.School,     "study"),
        NavItem("Journal", Icons.Default.Book,       "journal"),
    )

    Scaffold(
        containerColor = Color(0xFF0D1117),
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF161B22), tonalElevation = 0.dp) {
                val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = Color(0xFF4F8EF7),
                            selectedTextColor   = Color(0xFF4F8EF7),
                            unselectedIconColor = Color(0xFF8B949E),
                            unselectedTextColor = Color(0xFF8B949E),
                            indicatorColor      = Color(0xFF4F8EF7).copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home")    { HomeScreen(onNavigate = { navController.navigate(it) }) }
            composable("chat")    { ChatScreen() }
            composable("write")   { WriteScreen() }
            composable("study")   { StudyScreen() }
            composable("journal") { JournalScreen() }
        }
    }
}
