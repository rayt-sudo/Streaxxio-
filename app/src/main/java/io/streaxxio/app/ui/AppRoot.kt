package io.streaxxio.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import io.streaxxio.app.player.PlayerScreen
import io.streaxxio.app.ui.screens.*
import io.streaxxio.app.ui.theme.LiquidBackground

object NavBus {
    @Volatile var detailApi: String? = null
    @Volatile var detailUrl: String? = null
    @Volatile var play: PlayArgs? = null

    data class PlayArgs(
        val apiName: String,
        val data: String,
        val title: String,
        val poster: String?,
        val pageUrl: String,
        val kind: String,
        val startMs: Long = 0L,
        val headers: Map<String, String> = emptyMap(),
    )
}

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    var showSplash by remember { mutableStateOf(true) }

    Box(Modifier.fillMaxSize()) {
        LiquidBackground {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    Row(
                        Modifier.fillMaxWidth().background(Color(0xFF11141B)).padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Home, "Home", tint = Color.White, modifier = Modifier.clickable { nav.navigate("home") })
                        Icon(Icons.Rounded.Search, "Search", tint = Color.White, modifier = Modifier.clickable { nav.navigate("search") })
                        Text("MAL", color = Color.White)
                        Icon(Icons.Rounded.Download, "Downloads", tint = Color.White, modifier = Modifier.clickable { nav.navigate("downloads") })
                        Icon(Icons.Rounded.Settings, "Settings", tint = Color(0xFFD32F2F), modifier = Modifier.clickable { nav.navigate("settings") })
                    }
                }
            ) { padding ->
                NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
                    composable("home") {
                        HomeScreen(
                            onOpenDetail = { api, url -> NavBus.detailApi = api; NavBus.detailUrl = url; nav.navigate("detail") },
                            onOpenPlayer = { nav.navigate("player") },
                            onOpenSettings = { nav.navigate("settings") },
                        )
                    }
                    composable("search") { SearchScreen(onOpenDetail = { api, url -> NavBus.detailApi = api; NavBus.detailUrl = url; nav.navigate("detail") }) }
                    composable("downloads") { DownloadsScreen(onPlay = { nav.navigate("player") }) }
                    composable("settings") { SettingsScreen(onBack = { nav.popBackStack() }, onOpenExtensions = { nav.navigate("extensions") }) }
                    composable("extensions") { ExtensionsScreen(onBack = { nav.popBackStack() }) }
                    composable("detail") { DetailScreen(onBack = { nav.popBackStack() }, onOpenPlayer = { nav.navigate("player") }) }
                    composable("player") { PlayerScreen(onBack = { nav.popBackStack() }) }
                }
            }
        }
        if (showSplash) SplashOverlay { showSplash = false }
    }
}
