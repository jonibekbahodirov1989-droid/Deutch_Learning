package com.azim.deutsch

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.azim.deutsch.ui.AppShell
import com.azim.deutsch.ui.theme.DeutschTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val loaded by vm.settings.collectAsStateWithLifecycle()
            val settings = loaded ?: return@setContent
            val dark = settings.themeMode.isDark(isSystemInDarkTheme())

            // Keep status/navigation bar icons readable in every theme.
            DisposableEffect(dark) {
                val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }

            DeutschTheme(mode = settings.themeMode, fontScale = settings.fontSize.scale) {
                AppShell(vm)
            }
        }
    }
}
