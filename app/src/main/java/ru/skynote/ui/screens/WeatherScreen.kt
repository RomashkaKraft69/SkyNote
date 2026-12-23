package ru.skynote.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.skynote.AppViewModel

@Composable
fun WeatherScreen(vm: AppViewModel) {
    val weather by vm.weather.collectAsState()
    val error by vm.error.collectAsState()
    var city by remember { mutableStateOf("Москва") }

    LaunchedEffect(Unit) {
        vm.refreshWeatherByCity("Москва")
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Погода", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(city, { city = it }, label = { Text("Город") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Button(onClick = { vm.refreshWeatherByCity(city) }) { Text("Загрузить") }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        weather?.current?.let { c ->
            Spacer(Modifier.height(16.dp))
            Text("${c.temp?.toInt()}°C", style = MaterialTheme.typography.displayMedium)
            Text("Ощущается как ${c.feelsLike?.toInt()}°C")
            Text("Влажность: ${c.humidity}%")
            Text("Ветер: ${c.wind} м/с")
            Text("Давление: ${c.pressure?.toInt()} гПа")
            Text("Видимость: ${c.visibility} м")
        }
    }
}