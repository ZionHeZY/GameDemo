package com.gamedemo.bbk4980

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.gamedemo.bbk4980.engine.BBKEmulatorController
import com.gamedemo.bbk4980.ui.console.ConsoleScreen

class MainActivity : ComponentActivity() {
    private lateinit var controller: BBKEmulatorController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = BBKEmulatorController(applicationContext)

        setContent {
            var isDarkMode by rememberSaveable { mutableStateOf(true) }

            SideEffect {
                val barStyle = if (isDarkMode) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            ConsoleScreen(
                controller = controller,
                isDarkMode = isDarkMode,
                onToggleDarkMode = { isDarkMode = !isDarkMode }
            )
        }
    }

    override fun onPause() {
        super.onPause()
        controller.onPause()
    }

    override fun onResume() {
        super.onResume()
        controller.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        controller.dispose()
    }
}
