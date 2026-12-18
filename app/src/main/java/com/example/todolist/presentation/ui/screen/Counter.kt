package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.example.todolist.presentation.ui.component.Heading
import com.example.todolist.presentation.viewmodel.CounterViewModel
import com.example.todolist.ui.theme.*

@Composable
fun Counter(model: CounterViewModel, back: () -> Unit, help: () -> Unit) {
    val count by model.count.collectAsState()
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Heading("Счётчик", back)
        Surface(color = Pine, shape = MaterialTheme.shapes.large) {
            Column(Modifier.fillMaxWidth().padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ПЕРЕСЧЁТ   /   АП-024", color = Foam)
                Text(count.toString(), fontSize = 76.sp, lineHeight = 90.sp, color = Color.White)
                Text("Упаковок принято", color = Foam)
            }
        }
        Spacer(Modifier.height(18.dp))
        Button(model::add, Modifier.fillMaxWidth()) { Text("+  Добавить упаковку") }
        OutlinedButton(model::undo, Modifier.fillMaxWidth(), enabled = count > 0) {
            Text("Отменить последнее")
        }
        TextButton(help) { Text("Как считать упаковки?") }
    }
}

@Composable
fun Help(back: () -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Heading("Справка", back)
        Text("Одна упаковка — одно нажатие", style = MaterialTheme.typography.headlineLarge)
        Text("Сначала сверьте поставку с накладной. Откройте каталог, если нужно уточнить единицу учёта.")
        Text("Переложите одну упаковку в проверенную партию и нажмите «Добавить упаковку». Если нажали дважды, отмените последнее действие.")
        Text("Вернитесь в список и поставьте флажок после сверки итогового количества.", color = Pine)
    }
}
