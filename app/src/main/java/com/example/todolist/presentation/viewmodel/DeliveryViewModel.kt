package com.example.todolist.presentation.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import com.example.todolist.data.local.readTasks
import com.example.todolist.data.repository.DeliveryRepository
import com.example.todolist.domain.usecase.*

class DeliveryViewModel(app: Application) : AndroidViewModel(app) {
    private val source = app.assets.open("tasks.json").bufferedReader().use { it.readText() }
    private val repository = DeliveryRepository(readTasks(source))
    private val getTodos = GetTodosUseCase(repository)
    private val toggleTodo = ToggleTodoUseCase(repository)

    var tasks by mutableStateOf(getTodos())
        private set

    fun mark(id: Int) {
        toggleTodo(id)
        tasks = getTodos()
    }
}
