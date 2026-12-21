package com.quoridor.futuriste.model

/** Les trois modes de jeu proposés dans le menu principal. */
enum class GameMode { VS_AI, TWO_PLAYERS, FOUR_PLAYERS }
enum class AiDifficulty(val label: String) { EASY("Facile"), MEDIUM("Tactique"), HARD("Maître") }

data class GameStats(val p1Wins: Int = 0, val p2Wins: Int = 0, val games: Int = 0, val wallsPlaced: Int = 0)

/** Dernier coup joué (pour les animations). */
data class LastMove(
    val player: Int,
    val from: Position,
    val to: Position,
    val wall: Wall?
)

/** État complet et immuable d'une partie. */
data class GameState(
    val mode: GameMode,
    val playerCount: Int,
    val pawns: List<Position>,
    val walls: List<Wall>,
    val currentPlayer: Int,
    val winner: Int? = null,
    val wallMode: Boolean = false,
    val orientation: Orientation = Orientation.HORIZONTAL,
    val previewWall: Wall? = null,
    val validMoves: List<Position> = emptyList(),
    val aiThinking: Boolean = false,
    val lastMove: LastMove? = null,
    val toast: String? = null,
    val wallLimit: Int? = null,
    val difficulty: AiDifficulty = AiDifficulty.MEDIUM,
    val avatars: List<String> = listOf("♟️", "🐉", "☀️", "🌙"),
    val history: List<String> = emptyList(),
    val stats: GameStats = GameStats()
) {
    /** Nombre de murs restants, ou null lorsque les murs sont illimités. */
    fun remainingWalls(player: Int): Int? = wallLimit?.let { limit ->
        (limit - walls.count { it.owner == player }).coerceAtLeast(0)
    }

    companion object {
        fun initial(mode: GameMode): GameState {
            val count = if (mode == GameMode.FOUR_PLAYERS) 4 else 2
            val pawns = Players.startPositions(count)
            return GameState(
                mode = mode,
                playerCount = count,
                pawns = pawns,
                walls = emptyList(),
                currentPlayer = 0,
                validMoves = QuoridorRules.legalMoves(pawns, emptyList(), 0)
            )
        }
    }
}
