package ru.skynote.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.skynote.AppViewModel
import ru.skynote.data.db.NoteEntity

@Composable
fun NoteEditorScreen(vm: AppViewModel, noteId: Long?, onBack: () -> Unit) {
    val app = vm.getApplication<ru.skynote.SkyNoteApp>()
    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }

    LaunchedEffect(noteId) {
        if (noteId != null) {
            val note = app.notesRepo.get(noteId)
            if (note != null) {
                title = note.title
                text = note.text
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Заголовок") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Текст") },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        Row(Modifier.padding(top = 8.dp)) {
            Button(onClick = {
                vm.saveNote(NoteEntity(id = noteId ?: 0, title = title, text = text))
                onBack()
            }) { Text("Сохранить") }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = onBack) { Text("Назад") }
        }
    }
}