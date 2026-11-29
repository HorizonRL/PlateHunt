package com.platehunt.app

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import com.platehunt.app.data.ThemeMode
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.platehunt.app.ui.AppViewModel
import com.platehunt.app.ui.PlateHuntRoot
import com.platehunt.app.ui.theme.PlateHuntTheme

class MainActivity : ComponentActivity() {
  private val vm: AppViewModel by viewModels()
  private val joinCode = mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    installSplashScreen()
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    handleIntent(intent)
    setContent {
      val theme by vm.theme.collectAsState()
      val dark = when (theme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
      }
      // Status/navigation bar icons follow the in-app theme, not just the system one.
      DisposableEffect(dark) {
        val style = if (dark) SystemBarStyle.dark(Color.TRANSPARENT)
        else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        onDispose {}
      }
      PlateHuntTheme(theme) {
        PlateHuntRoot(vm, joinCode.value) { joinCode.value = null }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handleIntent(intent)
  }

  /** platehunt://join/ABC123 */
  private fun handleIntent(intent: Intent?) {
    val data = intent?.data ?: return
    if (data.scheme == "platehunt" && data.host == "join") {
      data.lastPathSegment?.uppercase()?.filter(Char::isLetterOrDigit)?.take(6)?.let { joinCode.value = it }
    }
  }
}
