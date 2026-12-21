package com.quoridor.futuriste.model


enum class DuelKind { BOMB, PORTAL }
enum class DuelAction { MOVE, WALL, BOMB }
data class Bomb(val pos: Position, val owner: Int, val timer: Int = 2)
data class DuelState(
    val kind: DuelKind,
    val pawns: List<Position> = listOf(Position(8, 4), Position(0, 4)),
    val turn: Int = 0,
    val walls: List<Wall> = emptyList(),
    val blocks: Set<Position> = emptySet(),
    val bombs: List<Bomb> = emptyList(),
    val winner: Int? = null,
    val message: String = ""
)

object DuelRules {
    private val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    private val portals = mapOf(Position(2,2) to Position(6,6), Position(6,6) to Position(2,2), Position(2,6) to Position(6,2), Position(6,2) to Position(2,6))
    fun portalAt(p: Position): Position? = portals[p]
    private fun inside(p: Position) = p.row in 0..8 && p.col in 0..8
    fun moves(s: DuelState): List<Position> {
        if (s.winner != null) return emptyList()
        if (s.kind == DuelKind.PORTAL) return QuoridorRules.legalMoves(s.pawns, s.walls, s.turn)
        val p = s.pawns[s.turn]
        return dirs.map { (r,c) -> Position(p.row+r,p.col+c) }.filter { inside(it) && it !in s.blocks && s.bombs.none { b -> b.pos == it } && it != s.pawns[1-s.turn] }
    }
    fun move(s: DuelState, dest: Position): DuelState {
        if (dest !in moves(s)) return s.copy(message = "Déplacement invalide")
        val target = if (s.kind == DuelKind.PORTAL) portalAt(dest)?.takeIf { it != s.pawns[1-s.turn] } ?: dest else dest
        val pawns = s.pawns.toMutableList().apply { this[s.turn] = target }
        if (QuoridorRules.isGoal(target, s.turn)) return s.copy(pawns = pawns, winner = s.turn, message = "Ligne adverse atteinte !")
        return finish(s.copy(pawns = pawns, message = if (target != dest) "Téléportation !" else ""))
    }
    fun wall(s: DuelState, pos: Position, orientation: Orientation = Orientation.HORIZONTAL): DuelState {
        if (s.winner != null) return s
        if (s.kind == DuelKind.BOMB) {
            if (!inside(pos) || pos in s.blocks || pos in s.pawns || s.bombs.any { it.pos == pos }) return s.copy(message = "Case indisponible")
            return finish(s.copy(blocks = s.blocks + pos, message = ""))
        }
        val wall = Wall(pos.row, pos.col, orientation, s.turn)
        if (!QuoridorRules.canPlaceWall(s.pawns, s.walls, wall)) return s.copy(message = "Mur invalide ou chemin bloqué")
        return finish(s.copy(walls = s.walls + wall, message = ""))
    }
    fun bomb(s: DuelState, pos: Position): DuelState {
        if (s.winner != null || s.kind != DuelKind.BOMB) return s
        if (!inside(pos) || pos in s.blocks || s.bombs.any { it.pos == pos } || s.bombs.count { it.owner == s.turn } >= 2) return s.copy(message = "Bombe impossible (maximum 2)")
        return finish(s.copy(bombs = s.bombs + Bomb(pos, s.turn), message = ""))
    }
    private fun finish(s: DuelState): DuelState {
        if (s.kind == DuelKind.PORTAL) return s.copy(turn = 1-s.turn)
        val bombs = s.bombs.map { it.copy(timer = it.timer - 1) }.toMutableList()
        val queue = ArrayDeque(bombs.filter { it.timer <= 0 })
        val exploded = mutableSetOf<Position>()
        val blocks = s.blocks.toMutableSet()
        var winner: Int? = null
        while (queue.isNotEmpty()) {
            val bomb = queue.removeFirst()
            if (!exploded.add(bomb.pos)) continue
            bombs.removeAll { it.pos == bomb.pos }
            val cells = mutableListOf(bomb.pos)
            for ((dr,dc) in dirs) for (step in 1..2) {
                val p = Position(bomb.pos.row + dr*step, bomb.pos.col + dc*step)
                if (!inside(p)) break
                cells.add(p)
                if (blocks.remove(p)) break
                bombs.firstOrNull { it.pos == p }?.let { queue.add(it) }
            }
            for (p in cells) for (i in s.pawns.indices) if (s.pawns[i] == p && winner == null) winner = 1-i
        }
        return s.copy(turn = if (winner == null) 1-s.turn else s.turn, blocks = blocks, bombs = bombs, winner = winner, message = if (winner != null) "Explosion !" else s.message)
    }
}
