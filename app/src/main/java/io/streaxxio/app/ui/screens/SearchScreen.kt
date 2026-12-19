package io.streaxxio.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.streaxxio.app.data.RepoSync

@Composable
fun SearchScreen(onOpenDetail: (apiName: String, url: String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val items = remember(query, RepoSync.cachedItems) {
        RepoSync.cachedItems.filter {
            query.isBlank() || it.title.contains(query, true) || it.kind.contains(query, true)
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Search Library", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(items, key = { "${it.apiName}|${it.pageUrl}" }) { item ->
                Column(Modifier.fillMaxWidth().clickable { onOpenDetail(item.apiName, item.pageUrl) }.padding(8.dp)) {
                    Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("${item.apiName} • ${item.kind}", color = Color.White.copy(0.65f))
                }
            }
        }
    }
}
