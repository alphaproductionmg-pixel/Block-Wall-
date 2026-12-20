package com.quoridor.futuriste.model

import org.junit.Assert.*
import org.junit.Test

class QuoridorRulesTest {
    private val start = listOf(Position(8, 4), Position(0, 4))
    @Test fun initialMoves() {
        val moves = QuoridorRules.legalMoves(start, emptyList(), 0)
        assertEquals(3, moves.size)
        assertTrue(Position(7, 4) in moves)
        assertFalse(Position(9, 4) in moves)
    }
    @Test fun jumpAndDiagonals() {
        val pawns = listOf(Position(4, 4), Position(3, 4))
        assertTrue(Position(2, 4) in QuoridorRules.legalMoves(pawns, emptyList(), 0))
        val wall = Wall(2, 4, Orientation.HORIZONTAL, 0)
        val moves = QuoridorRules.legalMoves(pawns, listOf(wall), 0)
        assertFalse(Position(2, 4) in moves)
        assertTrue(Position(3, 3) in moves)
        assertTrue(Position(3, 5) in moves)
    }
    @Test fun wallsCannotCrossOverlapOrTrap() {
        val walls = listOf(Wall(4, 4, Orientation.HORIZONTAL, 0))
        assertFalse(QuoridorRules.canPlaceWall(start, walls, Wall(4, 4, Orientation.VERTICAL, 1)))
        assertFalse(QuoridorRules.canPlaceWall(start, walls, Wall(4, 5, Orientation.HORIZONTAL, 1)))
        assertTrue(QuoridorRules.canPlaceWall(start, walls, Wall(0, 0, Orientation.HORIZONTAL, 1)))
        val enclosure = listOf(Wall(3, 3, Orientation.HORIZONTAL, 0), Wall(4, 4, Orientation.HORIZONTAL, 0), Wall(4, 3, Orientation.VERTICAL, 0))
        val pawns = listOf(Position(4, 4), Position(0, 4))
        assertFalse(QuoridorRules.canPlaceWall(pawns, enclosure, Wall(3, 4, Orientation.VERTICAL, 1)))
    }
    @Test fun goalLines() {
        assertTrue(QuoridorRules.isGoal(Position(0, 4), 0))
        assertTrue(QuoridorRules.isGoal(Position(8, 4), 1))
        assertTrue(QuoridorRules.isGoal(Position(4, 8), 2))
        assertTrue(QuoridorRules.isGoal(Position(4, 0), 3))
    }
}
