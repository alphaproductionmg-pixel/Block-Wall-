package com.quoridor.futuriste.model

import com.quoridor.futuriste.ai.AiPlayer
import org.junit.Assert.*
import org.junit.Test

class AiPlayerTest {
    private val pawns = listOf(Position(2, 4), Position(1, 4))

    @Test fun allDifficultiesProduceLegalAction() {
        for (difficulty in AiDifficulty.entries) {
            repeat(5) {
                when (val action = AiPlayer.chooseAction(pawns, emptyList(), 1, 0, difficulty)) {
                    is AiPlayer.Action.Move -> assertTrue(action.to in QuoridorRules.legalMoves(pawns, emptyList(), 1))
                    is AiPlayer.Action.PlaceWall -> assertTrue(QuoridorRules.canPlaceWall(pawns, emptyList(), action.wall))
                    null -> fail("L'ordinateur doit jouer")
                }
            }
        }
    }

    @Test fun wallBudgetCountsOnlyTheOwnersWalls() {
        val state = GameState.initial(GameMode.TWO_PLAYERS)
        assertNull(state.remainingWalls(0))
        val placed = List(10) { Wall(it / 8, it % 8, Orientation.HORIZONTAL, 0) } +
            Wall(3, 3, Orientation.VERTICAL, 1)
        val limited = state.copy(wallLimit = 10, walls = placed)
        assertEquals(0, limited.remainingWalls(0))
        assertEquals(9, limited.remainingWalls(1))
    }

    @Test fun noWallWhenBudgetExhausted() {
        for (difficulty in AiDifficulty.entries) {
            val action = AiPlayer.chooseAction(pawns, emptyList(), 1, 0, difficulty, allowWalls = false)
            assertTrue(action is AiPlayer.Action.Move)
        }
    }
}
