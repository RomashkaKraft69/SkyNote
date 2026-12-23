package ru.skynote.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.skynote.AppViewModel

@Composable
fun NotesScreen(vm: AppViewModel, onOpen: (Long?) -> Unit) {
    var query by remember { mutableStateOf("") }
    val notes by vm.notes.collectAsState(initial = emptyList())
    val filtered = remember(notes, query) {
        notes.filter { it.title.contains(query, true) || it.text.contains(query, true) }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Заметки", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            IconButton(onClick = { onOpen(null) }) { Icon(Icons.Default.Add, "Новая") }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Поиск") },
            modifier = Modifier.fillMaxWidth()
        )
        LazyColumn(Modifier.fillMaxSize()) {
            items(filtered, key = { it.id }) { n ->
                Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onOpen(n.id) }) {
                    Column(Modifier.padding(12.dp)) {
                        Text(n.title, style = MaterialTheme.typography.titleMedium)
                        Text(n.text.take(80), maxLines = 2)
                    }
                }
            }
        }
    }
}