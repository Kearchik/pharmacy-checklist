package com.example.todolist.data.repository

import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.repository.TodoRepository

class DeliveryRepository(initial: List<TodoItem>) : TodoRepository {
    private var rows = initial.toList()

    override fun getTodos() = rows.toList()

    override fun toggleTodo(id: Int) {
        rows = rows.map { task ->
            if (task.id == id) task.copy(isCompleted = !task.isCompleted)
            else task
        }
    }
}
