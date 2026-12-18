package com.example.todolist.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.todolist.presentation.ui.screen.*
import com.example.todolist.presentation.viewmodel.*
import com.example.todolist.ui.theme.Paper

@Composable
fun PharmacyNav(width: WindowWidthSizeClass) {
    val nav = rememberNavController()
    val delivery: DeliveryViewModel = viewModel()
    val counter: CounterViewModel = viewModel()
    val back: () -> Unit = { nav.popBackStack() }

    Surface(Modifier.fillMaxSize(), color = Paper) {
        NavHost(nav, startDestination = "Home",
            modifier = Modifier.safeDrawingPadding().padding(horizontal = 18.dp)) {
            composable("Home") {
                Home(width, delivery.tasks, delivery::mark) { nav.navigate(it) }
            }
            composable("task/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toInt()
                val task = delivery.tasks.first { it.id == id }
                TodoDetailScreen(task, back)
            }
            composable("catalog") { Catalog(back) }
            composable("counter") { Counter(counter, back) { nav.navigate("Details") } }
            composable("Details") { Help(back) }
        }
    }
}
