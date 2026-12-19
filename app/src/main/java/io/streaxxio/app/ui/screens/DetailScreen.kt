package io.streaxxio.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.streaxxio.app.data.CatalogItem
import io.streaxxio.app.data.HybridCatalogBridge
import io.streaxxio.app.data.RepoSync
import io.streaxxio.app.ui.NavBus
import kotlinx.coroutines.launch

@Composable
fun DetailScreen(onBack: () -> Unit, onOpenPlayer: () -> Unit) {
    val scope = rememberCoroutineScope()
    val api = NavBus.detailApi
    val url = NavBus.detailUrl
    val item: CatalogItem? = remember(api, url) {
        RepoSync.cachedItems.firstOrNull { it.apiName == api && it.pageUrl == url }
            ?: RepoSync.cachedItems.firstOrNull { it.pageUrl == url }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF0A0D14))) {
        if (item == null) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Item not found", color = Color.White)
                OutlinedButton(onClick = onBack) { Text("Go Back") }
            }
            return@Box
        }
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(20.dp)) {
            Text(item.title, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${item.apiName} • ${item.kind}", color = Color.White.copy(0.7f))
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                scope.launch {
                    val resolved = HybridCatalogBridge.resolveForPlayback(item)
                    if (resolved != null) {
                        NavBus.play = NavBus.PlayArgs(
                            apiName = item.apiName, data = resolved.url, title = item.title,
                            poster = item.posterUrl, pageUrl = item.pageUrl, kind = item.kind,
                            headers = resolved.headers,
                        )
                        onOpenPlayer()
                    }
                }
            }) { Text("Watch Now") }
        }
    }
}
