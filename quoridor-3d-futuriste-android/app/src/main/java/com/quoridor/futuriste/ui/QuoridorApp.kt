package com.quoridor.futuriste.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quoridor.futuriste.viewmodel.GameViewModel

/** Comme sur le site, une partie solo démarre directement à l'ouverture. */
@Composable
fun QuoridorApp(reduceAnimations: Boolean, viewModel: GameViewModel = viewModel()) {
    GameScreen(viewModel = viewModel, reduceAnimations = reduceAnimations)
}
