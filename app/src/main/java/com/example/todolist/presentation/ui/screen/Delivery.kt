package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.todolist.domain.model.TodoItem
import com.example.todolist.presentation.ui.component.*
import com.example.todolist.ui.theme.*

@Composable
fun Home(width: WindowWidthSizeClass, tasks: List<TodoItem>,
         mark: (Int) -> Unit, navigate: (String) -> Unit) {
    val wide = when (width) {
        WindowWidthSizeClass.Compact -> false
        WindowWidthSizeClass.Medium, WindowWidthSizeClass.Expanded -> true
        else -> true
    }
    var selected by rememberSaveable { mutableIntStateOf(22) }
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1f)) {
            TodoListScreen(tasks, mark, navigate) { id ->
                if (wide) selected = id else navigate("task/$id")
            }
        }
        if (wide) {
            Column(Modifier.weight(1f)) {
                TodoDetailScreen(tasks.first { it.id == selected }, null)
            }
        }
    }
}

@Composable
fun TodoListScreen(tasks: List<TodoItem>, mark: (Int) -> Unit,
                   navigate: (String) -> Unit, open: (Int) -> Unit) {
    val done = tasks.count { it.isCompleted }
    val type = MaterialTheme.typography
    Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("✚   АПТЕКА     /     АП-024", color = Pine, style = type.labelLarge)
        Text("Приёмка поставки", style = type.headlineLarge)
        Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = Pine) {
            Column(Modifier.padding(20.dp)) {
                Text("Выполнено $done из ${tasks.size}", style = type.titleLarge, color = Color.White)
                Spacer(Modifier.height(15.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(tasks.size) { i ->
                        Spacer(Modifier.weight(1f).height(7.dp).background(
                            if (i < done) Color(0xFFA0F1C8) else Color(0xFF427A71),
                            MaterialTheme.shapes.small))
                    }
                }
            }
        }
        tasks.forEachIndexed { index, task ->
            TaskRow(task, index + 1, { mark(task.id) }, { open(task.id) })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button({ navigate("counter") }, Modifier.weight(1f)) { Text("Счётчик") }
            FilledTonalButton({ navigate("catalog") }, Modifier.weight(1f)) { Text("Каталог") }
        }
        TextButton({ navigate("Details") }) { Text("Как вести приёмку  ›") }
    }
}

@Composable
fun TodoDetailScreen(task: TodoItem, back: (() -> Unit)?) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 12.dp)) {
        if (back != null) Heading("Задание", back)
        Surface(color = Color.White, shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Text("АП-024     /     ЗАДАНИЕ ${task.id}", color = Pine)
                Text(task.title, style = MaterialTheme.typography.headlineLarge)
                Text(task.description)
                Text(if (task.isCompleted) "Выполнено" else "Ожидает проверки", color = Pine)
            }
        }
    }
}
