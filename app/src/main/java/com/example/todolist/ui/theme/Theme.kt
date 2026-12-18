package com.example.todolist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun PharmacyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PharmacyColors,
        typography = PharmacyType,
        shapes = PharmacyShapes,
        content = content
    )
}
