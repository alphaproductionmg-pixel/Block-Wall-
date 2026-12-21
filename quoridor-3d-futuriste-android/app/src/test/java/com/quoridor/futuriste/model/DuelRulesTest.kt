package com.quoridor.futuriste.model

import org.junit.Assert.*
import org.junit.Test

class DuelRulesTest {
    @Test fun portalTeleportsUnlessDestinationOccupied() {
        val state = DuelState(DuelKind.PORTAL, pawns = listOf(Position(3,2), Position(0,4)))
        assertEquals(Position(6,6), DuelRules.move(state, Position(2,2)).pawns[0])
        val occupied = state.copy(pawns = listOf(Position(3,2), Position(6,6)))
        assertEquals(Position(2,2), DuelRules.move(occupied, Position(2,2)).pawns[0])
    }
    @Test fun portalWallsCannotCross() {
        val state = DuelState(DuelKind.PORTAL, walls = listOf(Wall(4,4,Orientation.HORIZONTAL,0)))
        assertEquals(1, DuelRules.wall(state, Position(4,4), Orientation.VERTICAL).walls.size)
    }
    @Test fun bombsTickAndDestroyWalls() {
        val state = DuelState(DuelKind.BOMB, pawns = listOf(Position(8,4),Position(0,4)), blocks = setOf(Position(4,5)))
        val planted = DuelRules.bomb(state, Position(4,4))
        assertEquals(1, planted.bombs.single().timer)
        val exploded = DuelRules.move(planted, Position(1,4))
        assertTrue(exploded.bombs.isEmpty())
        assertTrue(exploded.blocks.isEmpty())
    }
    @Test fun blastDefeatsPlayerAndBlocksMovement() {
        val state = DuelState(DuelKind.BOMB, pawns = listOf(Position(4,4),Position(0,4)), blocks = setOf(Position(3,4)))
        assertFalse(DuelRules.moves(state).contains(Position(3,4)))
        val planted = DuelRules.bomb(state, Position(4,4))
        val exploded = DuelRules.move(planted, Position(1,4))
        assertEquals(1, exploded.winner)
    }
}
