package com.quoridor.futuriste

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.geometry.Offset
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameSmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun startGame(mode: String) {
        compose.onNodeWithText(mode).performScrollTo().performClick()
        compose.onNodeWithTag("plateau").assertIsDisplayed()
        val left = compose.onNodeWithTag("joueur-gauche").fetchSemanticsNode().boundsInRoot
        val board = compose.onNodeWithTag("plateau").fetchSemanticsNode().boundsInRoot
        val right = compose.onNodeWithTag("joueur-droite").fetchSemanticsNode().boundsInRoot
        assertTrue(left.right <= board.left && board.right <= right.left)
        assertTrue(kotlin.math.abs((left.left + right.right) / 2 - board.center.x) < 2f)
        compose.onNodeWithText("Tour de Joueur 1 · Murs illimités").assertIsDisplayed()
    }

    @Test fun soloStartsAndMoveTriggersAi() {
        startGame("1 joueur vs ordinateur")
        compose.onNodeWithTag("plateau").performTouchInput {
            click(Offset(width * 0.5f, height * (7.5f / 9f)))
        }
        compose.waitUntil(10_000) {
            compose.onAllNodes(androidx.compose.ui.test.hasText("Tour de Joueur 1 · Murs illimités")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun twoPlayersStartsAndMoves() {
        startGame("2 joueurs")
        compose.onNodeWithTag("plateau").performTouchInput {
            click(Offset(width * 0.5f, height * (7.5f / 9f)))
        }
        compose.onNodeWithText("Tour de Joueur 2 · Murs illimités").assertIsDisplayed()
        compose.onNodeWithText("—  Horizontal").performClick()
        compose.onNodeWithTag("plateau").performTouchInput {
            click(Offset(width * 0.45f, height * 0.45f))
        }
        compose.onNodeWithText("Mur prêt — confirmez ou annulez").assertIsDisplayed()
        compose.onNodeWithText("✓ CONFIRMER").performClick()
        compose.onNodeWithText("Tour de Joueur 1 · Murs illimités").assertIsDisplayed()
        compose.onNodeWithText("⟲  ANNULER LE COUP").performScrollTo().performClick()
        compose.onNodeWithText("Tour de Joueur 2 · Murs illimités").assertIsDisplayed()
        compose.onNodeWithText("HISTORIQUE & SCORES").performScrollTo().performClick()
        compose.onNodeWithText("Historique (1 coups)").assertIsDisplayed()
        compose.onNodeWithText("FERMER").performClick()
    }

    @Test fun settingsChangeWallBudgetAndDifficulty() {
        startGame("2 joueurs")
        compose.onNodeWithContentDescription("Réglages").performClick()
        compose.onNodeWithText("Maître").performScrollTo().performClick()
        compose.onNodeWithText("10 Murs").performScrollTo().performClick()
        compose.onNodeWithText("Pion Joueur 2 / IA").performScrollTo()
        compose.onNodeWithContentDescription("Pion 1 👑").assertIsDisplayed().performClick().assertIsSelected()
        compose.onNodeWithText("APPLIQUER").performClick()
        compose.onNodeWithText("Tour de Joueur 1 · Murs 10").assertIsDisplayed()
        compose.onNodeWithTag("plateau").assertIsDisplayed()
        compose.onNodeWithContentDescription("Réglages").performClick()
        compose.onNodeWithText("Pion Joueur 2 / IA").performScrollTo()
        compose.onNodeWithContentDescription("Pion 1 👑").assertIsDisplayed().assertIsSelected()
        compose.onNodeWithText("ANNULER").performClick()
    }
}
