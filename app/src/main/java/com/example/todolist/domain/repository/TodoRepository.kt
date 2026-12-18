package com.example.todolist.domain.repository

import com.example.todolist.domain.model.TodoItem

interface TodoRepository {
    fun getTodos(): List<TodoItem>
    fun toggleTodo(id: Int)
}
