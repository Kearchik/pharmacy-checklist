package com.example.todolist.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import com.example.todolist.R

private val rubik = FontFamily(Font(R.font.rubik))
private fun style(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = rubik, fontSize = size.sp,
        lineHeight = line.sp, fontWeight = weight)

val PharmacyType = Typography(
    headlineLarge = style(30, 36, FontWeight.Bold),
    titleLarge = style(22, 28, FontWeight.Bold),
    titleMedium = style(17, 22, FontWeight.Medium),
    bodyLarge = style(16, 24), bodyMedium = style(14, 20),
    labelLarge = style(15, 20, FontWeight.Medium),
    labelMedium = style(12, 16, FontWeight.Medium)
)
