package com.example.toddlerplay

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.toddlerplay.audio.SoundSynthesizer
import com.example.toddlerplay.ui.screens.BalloonPopScreen
import com.example.toddlerplay.ui.screens.MenuScreen
import com.example.toddlerplay.ui.screens.ShapeSorterScreen
import com.example.toddlerplay.ui.screens.XylophoneScreen
import com.example.toddlerplay.ui.screens.UtensilsScreen
import com.example.toddlerplay.ui.screens.ReadingScreen
import com.example.toddlerplay.ui.screens.SplashScreen

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Splash)
  val context = androidx.compose.ui.platform.LocalContext.current
  val synthesizer = remember { SoundSynthesizer(context) }

  androidx.compose.runtime.DisposableEffect(synthesizer) {
    onDispose {
      synthesizer.shutdown()
    }
  }

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Splash> {
          SplashScreen(
            synthesizer = synthesizer,
            onSplashFinished = {
              backStack.add(Main)
              backStack.remove(Splash)
            },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Main> {
          MenuScreen(
            onNavigateToGame = { gameKey -> backStack.add(gameKey) },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<BalloonPop> {
          BalloonPopScreen(
            synthesizer = synthesizer,
            onBackToMenu = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<ShapeSorter> {
          ShapeSorterScreen(
            synthesizer = synthesizer,
            onBackToMenu = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Xylophone> {
          XylophoneScreen(
            synthesizer = synthesizer,
            onBackToMenu = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<Utensils> {
          UtensilsScreen(
            synthesizer = synthesizer,
            onBackToMenu = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
        entry<ReadingGame> {
          ReadingScreen(
            synthesizer = synthesizer,
            onBackToMenu = { backStack.removeLastOrNull() },
            modifier = Modifier.fillMaxSize()
          )
        }
      },
  )
}
