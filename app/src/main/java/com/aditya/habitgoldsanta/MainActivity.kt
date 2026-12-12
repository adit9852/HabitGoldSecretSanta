package com.aditya.habitgoldsanta

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.aditya.habitgoldsanta.data.AppViewModel
import com.aditya.habitgoldsanta.ui.HabitGoldApp
import com.aditya.habitgoldsanta.ui.theme.HabitGoldTheme

class MainActivity : ComponentActivity() {

    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark strip at the top (white status icons), light bottom bar (dark nav icons).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (savedInstanceState == null) handleGiftLink(intent)
        setContent {
            HabitGoldTheme {
                HabitGoldApp(vm)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleGiftLink(intent)
    }

    /** habitgold://santa/CODE or https://habitgold.com/santa/CODE opens the gift on the friend's phone. */
    private fun handleGiftLink(intent: Intent?) {
        val data = intent?.data ?: return
        val code = when {
            data.scheme == "habitgold" && data.host == "santa" -> data.lastPathSegment
            data.host == "habitgold.com" -> data.pathSegments.getOrNull(1)
            else -> null
        }
        if (!code.isNullOrBlank()) vm.openGiftLink(code)
    }
}
