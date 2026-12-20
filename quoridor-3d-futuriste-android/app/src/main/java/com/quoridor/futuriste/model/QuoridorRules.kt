package com.quoridor.futuriste.model

import kotlin.math.abs
import kotlin.math.min

/** Une case du plateau. [row] et [col] vont de 0 à 8. */
data class Position(val row: Int, val col: Int)

/** Orientation d'un mur. */
enum class Orientation { HORIZONTAL, VERTICAL }

/**
 * Un mur placé sur une intersection du plateau.
 * [row] et [col] vont de 0 à 7 (intersection entre 4 cases).
 * Un mur horizontal en (row, col) bloque le passage entre les lignes
 * [row] et [row]+1 sur les colonnes [col] et [col]+1.
 * Un mur vertical en (row, col) bloque le passage entre les colonnes
 * [col] et [col]+1 sur les lignes [row] et [row]+1.
 */
data class Wall(
    val row: Int,
    val col: Int,
    val orientation: Orientation,
    val owner: Int
)

/**
 * Règles du Quoridor — fonctions pures, sans dépendance Android.
 * Testables en pur Kotlin (voir les tests unitaires).
 */
object QuoridorRules {

    const val SIZE = 9

    private val DIRS = arrayOf(
        intArrayOf(-1, 0), intArrayOf(1, 0), intArrayOf(0, -1), intArrayOf(0, 1)
    )

    /** Vrai si la case [pos] est sur la ligne d'arrivée du joueur [player]. */
    fun isGoal(pos: Position, player: Int): Boolean = when (player) {
        0 -> pos.row == 0
        1 -> pos.row == SIZE - 1
        2 -> pos.col == SIZE - 1
        else -> pos.col == 0
    }

    /**
     * Vrai si le déplacement de [from] vers [to] est bloqué par un mur
     * (ou sort du plateau). [extra] permet de tester un mur candidat
     * sans l'avoir encore placé (utilisé pour valider les chemins).
     */
    fun isBlocked(walls: List<Wall>, from: Position, to: Position, extra: Wall? = null): Boolean {
        if (to.row !in 0 until SIZE || to.col !in 0 until SIZE) return true

        fun hit(w: Wall): Boolean {
            return if (to.row == from.row) {
                // Déplacement horizontal : bloqué par un mur vertical.
                w.orientation == Orientation.VERTICAL &&
                    w.col == min(from.col, to.col) &&
                    (w.row == from.row || w.row == from.row - 1)
            } else {
                // Déplacement vertical : bloqué par un mur horizontal.
                w.orientation == Orientation.HORIZONTAL &&
                    w.row == min(from.row, to.row) &&
                    (w.col == from.col || w.col == from.col - 1)
            }
        }
        return walls.any(::hit) || (extra != null && hit(extra))
    }

    /**
     * Cases accessibles au joueur [player] : pas orthogonaux libres,
     * saut par-dessus un adversaire, et diagonales si le saut est bloqué.
     */
    fun legalMoves(pawns: List<Position>, walls: List<Wall>, player: Int): List<Position> {
        val p = pawns[player]
        val result = mutableListOf<Position>()

        for (d in DIRS) {
            val dr = d[0]
            val dc = d[1]
            val r = p.row + dr
            val c = p.col + dc
            if (r !in 0 until SIZE || c !in 0 until SIZE) continue
            if (isBlocked(walls, p, Position(r, c))) continue

            // Cherche un adversaire sur la case voisine.
            var opponent = -1
            for (idx in pawns.indices) {
                if (idx != player && pawns[idx].row == r && pawns[idx].col == c) {
                    opponent = idx
                    break
                }
            }
            if (opponent == -1) {
                result.add(Position(r, c))
                continue
            }

            // Saut droit par-dessus l'adversaire.
            val jr = r + dr
            val jc = c + dc
            var jumpOk = jr in 0 until SIZE && jc in 0 until SIZE &&
                !isBlocked(walls, Position(r, c), Position(jr, jc))
            if (jumpOk) {
                for (idx in pawns.indices) {
                    if (idx != player && idx != opponent &&
                        pawns[idx].row == jr && pawns[idx].col == jc
                    ) {
                        jumpOk = false
                        break
                    }
                }
            }
            if (jumpOk) {
                result.add(Position(jr, jc))
                continue
            }

            // Saut bloqué : les deux diagonales à côté de l'adversaire.
            val diagDirs = arrayOf(intArrayOf(dc, dr), intArrayOf(-dc, -dr))
            for (dd in diagDirs) {
                val ar = r + dd[0]
                val ac = c + dd[1]
                if (ar !in 0 until SIZE || ac !in 0 until SIZE) continue
                if (isBlocked(walls, Position(r, c), Position(ar, ac))) continue
                var occupied = false
                for (idx in pawns.indices) {
                    if (idx != player && pawns[idx].row == ar && pawns[idx].col == ac) {
                        occupied = true
                        break
                    }
                }
                if (!occupied) result.add(Position(ar, ac))
            }
        }
        return result
    }

    /**
     * Vrai si le mur [wall] peut être placé : dans les limites, sans
     * chevauchement ni croisement, et sans couper le dernier chemin
     * d'aucun joueur.
     */
    fun canPlaceWall(pawns: List<Position>, walls: List<Wall>, wall: Wall): Boolean {
        if (wall.row !in 0 until SIZE - 1 || wall.col !in 0 until SIZE - 1) return false
        // Pas deux murs sur la même intersection (ni croisés).
        if (walls.any { it.row == wall.row && it.col == wall.col }) return false
        // Pas de chevauchement avec un mur de même orientation.
        if (wall.orientation == Orientation.HORIZONTAL &&
            walls.any {
                it.orientation == Orientation.HORIZONTAL &&
                    it.row == wall.row && abs(it.col - wall.col) == 1
            }
        ) return false
        if (wall.orientation == Orientation.VERTICAL &&
            walls.any {
                it.orientation == Orientation.VERTICAL &&
                    it.col == wall.col && abs(it.row - wall.row) == 1
            }
        ) return false
        // Chaque joueur doit garder au moins un chemin vers son objectif.
        return pawns.indices.all { hasPath(walls, pawns[it], it, wall) }
    }

    /** Vrai si le joueur [player] peut encore atteindre son objectif (BFS). */
    fun hasPath(walls: List<Wall>, start: Position, player: Int, extra: Wall? = null): Boolean {
        val queue = ArrayDeque<Position>()
        val seen = mutableSetOf<Position>()
        queue.add(start)
        seen.add(start)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            if (isGoal(cur, player)) return true
            for (d in DIRS) {
                val next = Position(cur.row + d[0], cur.col + d[1])
                if (next.row !in 0 until SIZE || next.col !in 0 until SIZE) continue
                if (next in seen) continue
                if (isBlocked(walls, cur, next, extra)) continue
                seen.add(next)
                queue.add(next)
            }
        }
        return false
    }

    /** Plus courte distance (en cases) de [start] à l'objectif du joueur [player]. */
    fun distanceToGoal(walls: List<Wall>, start: Position, player: Int, extra: Wall? = null): Int {
        val queue = ArrayDeque<Pair<Position, Int>>()
        val seen = mutableSetOf<Position>()
        queue.add(start to 0)
        seen.add(start)
        while (queue.isNotEmpty()) {
            val (cur, dist) = queue.removeFirst()
            if (isGoal(cur, player)) return dist
            for (d in DIRS) {
                val next = Position(cur.row + d[0], cur.col + d[1])
                if (next.row !in 0 until SIZE || next.col !in 0 until SIZE) continue
                if (next in seen) continue
                if (isBlocked(walls, cur, next, extra)) continue
                seen.add(next)
                queue.add(next to dist + 1)
            }
        }
        return Int.MAX_VALUE
    }
}
