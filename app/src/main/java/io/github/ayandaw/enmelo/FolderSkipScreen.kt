package io.github.ayandaw.enmelo

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun FolderSkipScreen(onClose: () -> Unit, onSave: () -> Unit) {
    val context = LocalContext.current
    var folders by remember { mutableStateOf<List<String>>(emptyList()) }
    var ticked by rememberSaveable { mutableStateOf(loadSkipped(context)) }   // a working copy

    LaunchedEffect(Unit) {
        val saved = loadSkipped(context)
        folders = withContext(Dispatchers.IO) { loadFolders(context) }
            .sortedWith(
                compareBy<String> { it !in saved }                       // 1st rule: skipped on top
                    .thenBy { it.substringAfterLast('/').lowercase() }   // 2nd rule: by folder name
            )
    }
    BackHandler(onBack = onClose)   // back gesture = discard

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.systemBarsPadding()) {
            // Top bar: X, title, tick
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("✕", Modifier.tapNoRipple(onClose).padding(12.dp), style = MaterialTheme.typography.titleLarge)
                Text("Folders to skip", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                Text(
                    "✓",
                    Modifier.tapNoRipple {
                        val kept = if (folders.isEmpty()) ticked else ticked intersect folders.toSet()
                        saveSkipped(context, kept)
                        onSave()
                    }.padding(12.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            // One row per folder
            LazyColumn {
                items(folders) { folder ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { ticked = if (folder in ticked) ticked - folder else ticked + folder }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(folder.substringAfterLast('/'))              // folder name
                            Text(folder, style = MaterialTheme.typography.bodySmall)   // full path
                        }
                        Checkbox(checked = folder in ticked, onCheckedChange = null)   // the row handles taps
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 20.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
    }
}