package com.example.todolist

import com.example.todolist.data.local.readTasks
import com.example.todolist.data.repository.DeliveryRepository
import com.example.todolist.domain.usecase.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class DeliveryTest {
    private val source = File("src/main/assets/tasks.json").readText()
    private val repo = DeliveryRepository(readTasks(source))
    private val list = GetTodosUseCase(repo)
    private val toggle = ToggleTodoUseCase(repo)

    @Test fun threeTasksFromJson() {
        assertEquals(3, list().size)
        assertEquals(listOf(11, 22, 33), list().map { it.id })
    }

    @Test fun changeOnlyInspectedBox() {
        val before = list()
        toggle(22)
        val after = list()
        assertFalse(before[1].isCompleted)
        assertTrue(after[1].isCompleted)
        assertEquals(before.filter { it.id != 22 }, after.filter { it.id != 22 })
    }

    @Test fun secondClickRestoresList() {
        val before = list()
        toggle(33)
        toggle(33)
        assertEquals(before, list())
    }

    @Test fun missingIdKeepsList() {
        val before = list()
        toggle(404)
        assertEquals(before, list())
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidDuplicateId() {
        readTasks(source.replace("\"id\": 22", "\"id\": 11"))
    }
}
