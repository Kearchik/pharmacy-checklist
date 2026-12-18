package com.example.todolist.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel

class CounterViewModel(private val state: SavedStateHandle) : ViewModel() {
    val count = state.getStateFlow("packages", 0)

    fun add() {
        state["packages"] = count.value + 1
    }

    fun undo() {
        state["packages"] = (count.value - 1).coerceAtLeast(0)
    }
}
