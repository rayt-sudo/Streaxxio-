package io.streaxxio.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.streaxxio.app.data.CatalogItem
import io.streaxxio.app.data.HybridCatalogBridge
import io.streaxxio.app.data.RepoSync
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val CATEGORY_PILLS = listOf("Movies", "TV Series", "Anime", "Cartoons", "Livestreams")
private val PROVIDERS = listOf(
    "None", "Random", "🇬🇧 Anikage", "🇬🇧 AniKoto", "🇬🇧 AniKoto Anime", "🇬🇧 AniStream",
    "🇬🇧 Goojara", "🇬🇧 JustPlay", "🇬🇧 Movy", "🇬🇧 NetNaija", "🇬🇧 ShowBox",
    "🇬🇧 SmartTube", "🇬🇧 StreamPlay", "🇬🇧 StreamPlay-Anime", "🇬🇧 Netflix",
    "🇬🇧 Prime Video", "🇬🇧 Disney+ Hotstar"
)

@Composable
fun HomeScreen(
    onOpenDetail: (apiName: String, url: String) -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Movies") }
    var selectedProvider by remember { mutableStateOf("NetNaija") }
    var showProviders by remember { mutableStateOf(false) }
    var catalog by remember { mutableStateOf<List<CatalogItem>>(emptyList()) }

    LaunchedEffect(selectedCategory) {
        val items: List<CatalogItem> = runCatching {
            withContext(Dispatchers.IO) {
                HybridCatalogBridge.fetchAllItems(syncReposFirst = false)
            }
        }.getOrElse { RepoSync.cachedItems }
        catalog = items
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF07090E))) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("rayT", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("Settings", color = Color.White.copy(0.7f), style = MaterialTheme.typography.bodySmall, modifier = Modifier.clickable { onOpenSettings() })
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search...", color = Color.White.copy(0.5f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedProvider, color = Color.White, modifier = Modifier.clickable { showProviders = !showProviders })
                    Text("Filter", color = Color.White.copy(0.7f), modifier = Modifier.clickable { showProviders = !showProviders })
                }
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(CATEGORY_PILLS) { cat ->
                        val selected = cat == selectedCategory
                        Text(
                            text = cat,
                            color = Color.White,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (selected) Color(0xFFD32F2F) else Color(0xFF22252E))
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            val filtered = catalog.filter {
                query.isBlank() || it.title.contains(query, true) || it.kind.contains(query, true)
            }
            items(filtered, key = { "${it.apiName}|${it.pageUrl}" }) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenDetail(item.apiName, item.pageUrl) }.padding(16.dp, 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("${item.apiName} • ${item.kind}", color = Color.White.copy(0.65f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        if (showProviders) {
            Surface(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.75f).align(Alignment.BottomCenter),
                color = Color(0xFF0B0D12),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            ) {
                LazyColumn(contentPadding = PaddingValues(bottom = 80.dp)) {
                    items(PROVIDERS) { provider ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                selectedProvider = provider
                                showProviders = false
                            }.padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (provider == selectedProvider) Text("✓ ", color = Color.White)
                            Text(provider, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
