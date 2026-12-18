package com.example.todolist

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.*
import com.example.todolist.navigation.PharmacyNav
import com.example.todolist.ui.theme.PharmacyTheme

class MainActivity : ComponentActivity() {
    private val tag = "PharmacyLife"

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate")
        enableEdgeToEdge()
        setContent {
            val width = calculateWindowSizeClass(this).widthSizeClass
            PharmacyTheme { PharmacyNav(width) }
        }
    }

    override fun onStart() { super.onStart(); Log.d(tag, "onStart") }
    override fun onResume() { super.onResume(); Log.d(tag, "onResume") }
    override fun onPause() { Log.d(tag, "onPause"); super.onPause() }
    override fun onStop() { Log.d(tag, "onStop"); super.onStop() }
    override fun onDestroy() { Log.d(tag, "onDestroy"); super.onDestroy() }
}
