package io.streaxxio.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class SettingItem(val title: String, val subtitle: String)

private val settingItems = listOf(
    SettingItem("General", "Language, Downloads, ISP Bypasses, Links"),
    SettingItem("Player", "Subtitles, Player features, Gestures, Layout, Cache"),
    SettingItem("Layout", "Looks, Features, Poster, Toggle UI elements on poster"),
    SettingItem("Updates and Backup", "App updates, Backup, Extensions, Actions"),
    SettingItem("Accounts and Security", "Accounts, Security"),
    SettingItem("Extensions", "Add repository"),
)

@Composable
fun SettingsScreen(onBack: () -> Unit = {}, onOpenExtensions: () -> Unit = {}) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFF07090E)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column {
                Text("rayT", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Settings", color = Color.White.copy(0.7f))
            }
        }
        item {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                placeholder = { Text("Search...", color = Color.White.copy(0.5f)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(settingItems) { item ->
            Column(
                modifier = Modifier.fillMaxWidth().clickable {
                    if (item.title == "Extensions") onOpenExtensions()
                }.padding(vertical = 6.dp)
            ) {
                Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(item.subtitle, color = Color.White.copy(0.65f), style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Text("4.9.1  •  c92e0cf  •  November 9, 2026 12:53:14 PM", color = Color.White.copy(0.7f), style = MaterialTheme.typography.labelSmall)
        }
    }
}
