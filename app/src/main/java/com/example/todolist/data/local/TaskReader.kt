package com.example.todolist.data.local

import com.example.todolist.domain.model.TodoItem
import org.json.JSONArray

fun readTasks(source: String): List<TodoItem> {
    val rows = JSONArray(source)
    val ids = mutableSetOf<Int>()
    return List(rows.length()) { index ->
        val row = rows.getJSONObject(index)
        val id = row.getInt("id")
        require(ids.add(id)) { "Повторяется номер задания $id" }
        TodoItem(
            id, row.getString("title"),
            row.getString("description"),
            row.getBoolean("isCompleted")
        )
    }
}
