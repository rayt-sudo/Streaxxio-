package io.streaxxio.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.streaxxio.app.data.RepoRow
import io.streaxxio.app.data.Store

private data class RepoCard(val name: String, val downloaded: String, val desc: String)

private val reposList = listOf(
    RepoCard("Mega repository", "Downloaded: 1/1", "Add all repositories easily."),
    RepoCard("Cloudstream providers repository", "Downloaded: 0/5", "Cloudstream extension Repository"),
    RepoCard("Aniyomi Compat", "Downloaded: 0/1", "Use Aniyomi Extensions in CloudStream!"),
    RepoCard("Italian providers repository", "Downloaded: 0/2", "Cloudstream Italian Plugin Repository"),
    RepoCard("CakesTwix Providers Repository Codeberg", "Downloaded: 0/21", "Cloudstream Ukraine Plugin Repository"),
    RepoCard("SkillShare-Repo", "Downloaded: 0/1", "Cloudstream SkillShare Plugin Repository"),
    RepoCard("Megix Repo(Hindi & English)", "Downloaded: 0/5", "Hindi and English"),
)

@Composable
fun ExtensionsScreen(onBack: () -> Unit = {}) {
    var repos by remember { mutableStateOf<List<RepoRow>>(emptyList()) }
    LaunchedEffect(Unit) { repos = runCatching { Store.repos() }.getOrDefault(emptyList()) }

    Column(Modifier.fillMaxSize().background(Color(0xFF07090E))) {
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
            item {
                Text("Extensions", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            items(reposList.size) { i ->
                val r = reposList[i]
                Column(Modifier.padding(vertical = 12.dp)) {
                    Text(r.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(r.downloaded, color = Color.White.copy(0.7f), style = MaterialTheme.typography.bodySmall)
                    Text(r.desc, color = Color.White.copy(0.6f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Column(Modifier.fillMaxWidth().background(Color(0xFF12151C)).padding(12.dp)) {
            Text("Extensions", color = Color.White, fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(progress = { 14f / 809f }, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
            Text("Downloaded: 14   Disabled: 0   Not downloaded: 795", color = Color.White.copy(0.8f), style = MaterialTheme.typography.labelSmall)
        }
    }
}
