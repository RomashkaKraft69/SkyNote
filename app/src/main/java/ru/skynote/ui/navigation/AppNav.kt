package ru.skynote.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ru.skynote.AppViewModel
import ru.skynote.ui.screens.*

@Composable
fun AppNav(vm: AppViewModel) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                vm,
                onWeather = { nav.navigate("weather") },
                onNotes = { nav.navigate("notes") },
                onReminders = { nav.navigate("reminders") },
                onSettings = { nav.navigate("settings") }
            )
        }
        composable("weather") { WeatherScreen(vm) }
        composable("notes") {
            NotesScreen(vm) { id -> nav.navigate("note/${id ?: 0}") }
        }
        composable("note/{id}") { back ->
            val id = back.arguments?.getString("id")?.toLongOrNull()?.takeIf { it != 0L }
            NoteEditorScreen(vm, id) { nav.popBackStack() }
        }
        composable("reminders") { RemindersScreen(vm) }
        composable("settings") { SettingsScreen(vm) }
    }
}