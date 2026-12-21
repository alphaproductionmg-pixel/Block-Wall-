package com.quoridor.futuriste

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameSmokeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun checkBoard() {
        compose.onNodeWithTag("plateau").assertIsDisplayed()
        val left = compose.onNodeWithTag("joueur-gauche").fetchSemanticsNode().boundsInRoot
        val board = compose.onNodeWithTag("plateau").fetchSemanticsNode().boundsInRoot
        val right = compose.onNodeWithTag("joueur-droite").fetchSemanticsNode().boundsInRoot
        assertTrue(left.right <= board.left && board.right <= right.left)
        assertTrue(kotlin.math.abs((left.left + right.right) / 2 - board.center.x) < 2f)
    }

    @Test fun soloStartsAndAiPlays() {
        compose.onNodeWithText("♟️  Wall Block · Solo ou 2 joueurs").performClick()
        checkBoard()
        compose.onNodeWithText("Tour du Joueur 1").assertIsDisplayed()
        compose.onNodeWithTag("plateau").performTouchInput {
            click(Offset(width * 0.5f, height * (7.5f / 9f)))
        }
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasText("Tour du Joueur 1")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun twoPlayersMoveWallAndUndo() {
        compose.onNodeWithText("♟️  Wall Block · Solo ou 2 joueurs").performClick()
        compose.onNodeWithText("2 Joueurs").performScrollTo().performClick()
        checkBoard()
        compose.onNodeWithText("Tour du Joueur 1").assertIsDisplayed()
        compose.onNodeWithTag("plateau").performTouchInput {
            click(Offset(width * 0.5f, height * (7.5f / 9f)))
        }
        compose.onNodeWithText("Tour du Joueur 2").assertIsDisplayed()
        compose.onNodeWithTag("mur-j1").assertIsNotEnabled()
        compose.onNodeWithTag("mur-j2").performScrollTo().assertIsEnabled().performClick()
        compose.onNodeWithTag("plateau").performTouchInput {
            click(Offset(width * 0.45f, height * 0.45f))
        }
        compose.onNodeWithText("Tour du Joueur 2").assertIsDisplayed()
        compose.onNodeWithTag("annuler-mur").performScrollTo().performClick()
        compose.onNodeWithTag("confirmer-mur").assertDoesNotExist()
        compose.onNodeWithTag("mur-j2").performScrollTo().performClick()
        compose.onNodeWithTag("plateau").performTouchInput {
            click(Offset(width * 0.45f, height * 0.45f))
        }
        compose.onNodeWithTag("pivoter-mur").performScrollTo().performClick()
        compose.onNodeWithTag("confirmer-mur").performScrollTo().performClick()
        compose.onNodeWithText("Tour du Joueur 1").assertIsDisplayed()
        compose.onNodeWithTag("mur-j1").assertIsEnabled()
        compose.onNodeWithTag("mur-j2").assertIsNotEnabled()
        compose.onNodeWithText("↶ Annuler").performScrollTo().performClick()
        compose.onNodeWithText("Tour du Joueur 2").assertIsDisplayed()
        compose.onNodeWithText("JOURNAL TACTIQUE").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("1 coups").assertIsDisplayed()
    }

    @Test fun headerOptionsAndAvatarAreAccessible() {
        compose.onNodeWithText("♟️  Wall Block · Solo ou 2 joueurs").performClick()
        compose.onNodeWithText("2 Joueurs").performScrollTo().performClick()
        compose.onNodeWithText("10 Murs").performScrollTo().performClick()
        compose.onNodeWithText("IA : Tactique").performScrollTo().performClick()
        compose.onNodeWithText("IA : Maître").performClick()
        compose.onNodeWithContentDescription("Pion 1 👑").performScrollTo().assertIsDisplayed().performClick().assertIsSelected()
        checkBoard()
    }
    @Test fun menuOpensBothDuels() {
        compose.onNodeWithText("💣  Bomb Wall · 2 joueurs").performScrollTo().performClick()
        compose.onNodeWithTag("duel-plateau").assertIsDisplayed()
        compose.onNodeWithText("← Menu des jeux").performScrollTo().performClick()
        compose.onNodeWithText("🌀  Portal Quoridor · 2 joueurs").performScrollTo().performClick()
        compose.onNodeWithTag("duel-plateau").assertIsDisplayed()
        compose.onNodeWithText("← Menu des jeux").performScrollTo().performClick()
        compose.onNodeWithText("♟️  Wall Block · Solo ou 2 joueurs").assertIsDisplayed()
    }
}
