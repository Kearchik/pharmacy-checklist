package com.example.todolist.presentation.ui.component

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.todolist.domain.model.TodoItem
import com.example.todolist.ui.theme.*

@Composable
fun Heading(title: String, back: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = back) { Text("‹  Назад") }
        Spacer(Modifier.width(10.dp))
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun TaskRow(task: TodoItem, index: Int, mark: () -> Unit, open: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clickable(onClick = open).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("0$index", color = Pine, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(task.title, style = MaterialTheme.typography.titleMedium)
                    Text(if (task.isCompleted) "Готово" else "Открыть задание  ›",
                        color = Slate, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Checkbox(task.isCompleted, { mark() }, Modifier.testTag("check-${task.id}"))
        }
    }
}
