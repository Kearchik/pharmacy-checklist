package com.example.todolist.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val Pine = Color(0xFF07564D)
val Foam = Color(0xFFD8F5E9)
val Paper = Color(0xFFF4F7F5)
val Ink = Color(0xFF162E2C)
val Slate = Color(0xFF506865)

val PharmacyColors = lightColorScheme(
    primary = Pine, onPrimary = Color.White,
    primaryContainer = Foam, onPrimaryContainer = Ink,
    surface = Color.White, onSurface = Ink,
    surfaceVariant = Foam, onSurfaceVariant = Slate,
    background = Paper, onBackground = Ink
)
