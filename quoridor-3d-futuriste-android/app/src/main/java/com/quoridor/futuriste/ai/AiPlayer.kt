package com.quoridor.futuriste.ai

import com.quoridor.futuriste.model.AiDifficulty
import com.quoridor.futuriste.model.Orientation
import com.quoridor.futuriste.model.Position
import com.quoridor.futuriste.model.QuoridorRules
import com.quoridor.futuriste.model.Wall

/**
 * Intelligence artificielle (mode 1 joueur).
 *
 * Stratégie :
 * 1. Si le joueur humain est à 2 cases (ou moins) de son objectif, l'IA
 *    cherche un mur qui retarde le joueur d'au moins 2 cases sans
 *    trop se pénaliser elle-même (et sans jamais bloquer un chemin).
 * 2. Sinon, l'IA avance vers son objectif en choisissant, parmi les
 *    coups légaux, ceux qui réduisent le plus la distance à l'objectif.
 */
object AiPlayer {

    sealed interface Action {
        data class Move(val to: Position) : Action
        data class PlaceWall(val wall: Wall) : Action
    }

    fun chooseAction(
        pawns: List<Position>,
        walls: List<Wall>,
        ai: Int,
        human: Int,
        difficulty: AiDifficulty = AiDifficulty.MEDIUM,
        allowWalls: Boolean = true
    ): Action? {
        if (difficulty == AiDifficulty.EASY) {
            return QuoridorRules.legalMoves(pawns, walls, ai).randomOrNull()?.let { Action.Move(it) }
        }
        val humanDist = QuoridorRules.distanceToGoal(walls, pawns[human], human)
        val aiDist = QuoridorRules.distanceToGoal(walls, pawns[ai], ai)

        // 1) Mur défensif quand le joueur est proche de la victoire.
        if (allowWalls && humanDist <= (if (difficulty == AiDifficulty.HARD) 5 else 2)) {
            var bestWall: Wall? = null
            var bestImpact = 0
            for (r in 0 until QuoridorRules.SIZE - 1) {
                for (c in 0 until QuoridorRules.SIZE - 1) {
                    for (o in Orientation.values()) {
                        val w = Wall(r, c, o, ai)
                        if (!QuoridorRules.canPlaceWall(pawns, walls, w)) continue
                        val delay = QuoridorRules.distanceToGoal(walls, pawns[human], human, w) - humanDist
                        val own = QuoridorRules.distanceToGoal(walls, pawns[ai], ai, w)
                        if (delay > bestImpact && delay >= (if (difficulty == AiDifficulty.HARD) 1 else 2) && own <= aiDist + 1) {
                            bestWall = w
                            bestImpact = delay
                        }
                    }
                }
            }
            if (bestWall != null) return Action.PlaceWall(bestWall)
        }

        // 2) Avancée vers l'objectif.
        val options = QuoridorRules.legalMoves(pawns, walls, ai)
        if (options.isEmpty()) return null
        val scored = options.map { it to QuoridorRules.distanceToGoal(walls, it, ai) }
        val minDist = scored.minOf { it.second }
        val best = scored.filter { it.second == minDist }.map { it.first }
        return Action.Move(best.random())
    }
}
