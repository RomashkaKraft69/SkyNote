package ru.skynote.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.skynote.AppViewModel
import ru.skynote.data.db.ReminderEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RemindersScreen(vm: AppViewModel) {
    val reminders by vm.reminders.collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }
    val now = System.currentTimeMillis()

    Scaffold(floatingActionButton = {
        FloatingActionButton(onClick = { showDialog = true }) {
            Icon(Icons.Default.Add, "Добавить")
        }
    }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize()) {
            items(reminders, key = { it.id }) { r ->
                val overdue = r.timeMillis < now && !r.isDone
                Card(Modifier.fillMaxWidth().padding(8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(r.title, color = if (overdue) MaterialTheme.colorScheme.error else Color.Unspecified)
                        Text(SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(r.timeMillis)))
                        if (r.isDone) Text("Выполнено", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var minutes by remember { mutableStateOf("2") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Новое напоминание") },
            text = {
                Column {
                    OutlinedTextField(title, { title = it }, label = { Text("Текст") })
                    OutlinedTextField(minutes, { minutes = it }, label = { Text("Через сколько минут") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val at = System.currentTimeMillis() + (minutes.toLongOrNull() ?: 2) * 60_000
                    vm.saveReminder(ReminderEntity(title = title.ifBlank { "Напоминание" }, timeMillis = at))
                    showDialog = false
                }) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Отмена") } }
        )
    }
}