package com.quoridor.futuriste.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quoridor.futuriste.model.GameMode
import com.quoridor.futuriste.viewmodel.GameViewModel

private enum class Screen { MENU, GAME }

/** Racine de l'application : menu principal puis écran de jeu. */
@Composable
fun QuoridorApp(
    reduceAnimations: Boolean,
    viewModel: GameViewModel = viewModel()
) {
    var screen by remember { mutableStateOf(Screen.MENU) }

    when (screen) {
        Screen.MENU -> MainMenuScreen(
            onModeSelected = { mode ->
                viewModel.newGame(mode)
                screen = Screen.GAME
            }
        )
        Screen.GAME -> GameScreen(
            viewModel = viewModel,
            onBack = { screen = Screen.MENU },
            reduceAnimations = reduceAnimations
        )
    }
}
