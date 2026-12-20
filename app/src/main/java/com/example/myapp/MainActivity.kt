package com.example.myapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

val IosBlue = Color(0xFF007AFF)
val IosBackground = Color(0xFFF2F2F7)

data class Note(val id: Long, val text: String)
data class Task(val id: Long, val title: String, val done: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                IosStyleApp()
            }
        }
    }
}

@Composable
fun IosStyleApp() {
    var tab by remember { mutableIntStateOf(0) }
    val notes = remember { mutableStateListOf<Note>() }
    val tasks = remember { mutableStateListOf<Task>() }

    Scaffold(
        containerColor = IosBackground,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                IosTab(selected = tab == 0, label = "Catatan", icon = Icons.Default.Edit) { tab = 0 }
                IosTab(selected = tab == 1, label = "Tugas", icon = Icons.Default.Check) { tab = 1 }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (tab == 0) NotesScreen(notes) else TasksScreen(tasks)
        }
    }
}

@Composable
fun RowScope.IosTab(selected: Boolean, label: String, icon: ImageVector, onClick: () -> Unit) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = IosBlue,
            selectedTextColor = IosBlue,
            indicatorColor = Color.Transparent,
            unselectedIconColor = Color.Gray,
            unselectedTextColor = Color.Gray
        )
    )
}

@Composable
fun ScreenTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun AddRow(hint: String, onAdd: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextField(
            value = input,
            onValueChange = { input = it },
            placeholder = { Text(hint) },
            modifier = Modifier.weight(1f),
            singleLine = true
        )
        IconButton(onClick = {
            if (input.isNotBlank()) {
                onAdd(input.trim())
                input = ""
            }
        }) {
            Icon(Icons.Default.Add, contentDescription = "Tambah", tint = IosBlue)
        }
    }
}

@Composable
fun ItemCard(content: @Composable RowScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun NotesScreen(notes: MutableList<Note>) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenTitle("Catatan")
        AddRow("Tulis catatan baru…") { text ->
            notes.add(0, Note(System.nanoTime(), text))
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes, key = { it.id }) { note ->
                ItemCard {
                    Text(note.text, modifier = Modifier.weight(1f))
                    IconButton(onClick = { notes.remove(note) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun TasksScreen(tasks: MutableList<Task>) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        ScreenTitle("Tugas")
        AddRow("Tambah tugas…") { title ->
            tasks.add(0, Task(System.nanoTime(), title, false))
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasks, key = { it.id }) { task ->
                ItemCard {
                    Checkbox(
                        checked = task.done,
                        onCheckedChange = { checked ->
                            val i = tasks.indexOf(task)
                            if (i >= 0) {
                                tasks[i] = task.copy(done = checked)
                            }
                        }
                    )
                    Text(
                        task.title,
                        modifier = Modifier.weight(1f),
                        textDecoration = if (task.done) TextDecoration.LineThrough else null
                    )
                    IconButton(onClick = { tasks.remove(task) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Red)
                    }
                }
            }
        }
    }
}
