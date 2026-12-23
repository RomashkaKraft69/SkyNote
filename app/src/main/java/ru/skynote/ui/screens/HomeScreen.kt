package ru.skynote.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.skynote.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onWeather: () -> Unit,
    onNotes: () -> Unit,
    onReminders: () -> Unit,
    onSettings: () -> Unit
) {
    val weather by vm.weather.collectAsState()
    val upcoming by vm.upcoming.collectAsState(initial = emptyList())
    val notes by vm.notes.collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row {
            Text("SkyNote", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onSettings) { Text("Настройки") }
        }
        Spacer(Modifier.height(16.dp))

        Card(Modifier.fillMaxWidth().clickable { onWeather() }) {
            Column(Modifier.padding(16.dp)) {
                Text("Погода", style = MaterialTheme.typography.titleMedium)
                Text(weather?.current?.temp?.let { "${it.toInt()}°C" } ?: "Нажмите, чтобы загрузить")
            }
        }
        Spacer(Modifier.height(12.dp))

        Text("Ближайшие напоминания", style = MaterialTheme.typography.titleMedium)
        upcoming.forEach { r ->
            Text("• ${r.title} — ${SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(r.timeMillis))}")
        }
        Spacer(Modifier.height(12.dp))

        Text("Последние заметки", style = MaterialTheme.typography.titleMedium)
        notes.take(3).forEach { n -> Text("• ${n.title}") }

        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = onNotes) { Text("Заметки") }
            Button(onClick = onReminders) { Text("Напоминания") }
        }
    }
}