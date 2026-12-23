package ru.skynote.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.skynote.AppViewModel

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val theme by vm.settings.theme.collectAsState(initial = "system")
    var city by remember { mutableStateOf("Москва") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Тема", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.padding(vertical = 8.dp)) {
            listOf("light" to "Светлая", "dark" to "Тёмная", "system" to "Системная").forEach { (k, v) ->
                FilterChip(
                    selected = theme == k,
                    onClick = {
                        CoroutineScope(Dispatchers.Main).launch { vm.settings.setTheme(k) }
                    },
                    label = { Text(v) }
                )
                Spacer(Modifier.width(8.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(city, { city = it }, label = { Text("Город по умолчанию") })
        Button(onClick = {
            CoroutineScope(Dispatchers.Main).launch { vm.settings.setCity(city) }
        }) { Text("Сохранить город") }
    }
}