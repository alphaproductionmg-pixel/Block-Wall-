package com.quoridor.futuriste.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.quoridor.futuriste.ai.AiPlayer
import com.quoridor.futuriste.audio.SoundManager
import com.quoridor.futuriste.model.AiDifficulty
import com.quoridor.futuriste.model.GameStats
import com.quoridor.futuriste.model.GameMode
import com.quoridor.futuriste.model.GameState
import com.quoridor.futuriste.model.LastMove
import com.quoridor.futuriste.model.Orientation
import com.quoridor.futuriste.model.Position
import com.quoridor.futuriste.model.QuoridorRules
import com.quoridor.futuriste.model.Wall
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Chef d'orchestre de la partie : applique les coups, gère l'annulation,
 * déclenche l'ordinateur et les sons. Toute la logique métier reste dans
 * [QuoridorRules] / [AiPlayer] (testable sans Android).
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("wall_block_stats", 0)
    private fun loadStats() = GameStats(prefs.getInt("p1", 0), prefs.getInt("p2", 0),
        prefs.getInt("games", 0), prefs.getInt("walls", 0))
    private fun saveStats(stats: GameStats) {
        prefs.edit().putInt("p1", stats.p1Wins).putInt("p2", stats.p2Wins)
            .putInt("games", stats.games).putInt("walls", stats.wallsPlaced).apply()
    }
    private fun recordWall(stats: GameStats): GameStats = stats.copy(wallsPlaced = stats.wallsPlaced + 1).also(::saveStats)


    val sound = SoundManager()

    private val _state = MutableStateFlow(GameState.initial(GameMode.VS_AI).copy(stats = loadStats()))
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val undoStack = ArrayDeque<GameState>()
    private var aiJob: Job? = null

    fun newGame(mode: GameMode) {
        aiJob?.cancel()
        undoStack.clear()
        val old = _state.value
        _state.value = GameState.initial(mode).copy(wallLimit = old.wallLimit, difficulty = old.difficulty,
            avatars = old.avatars, stats = loadStats())
        maybeTriggerAi()
    }

    fun configure(mode: GameMode, difficulty: AiDifficulty, wallLimit: Int?, avatars: List<String>) {
        require(avatars.size == 4 && (wallLimit == null || wallLimit == 10))
        val old = _state.value
        _state.value = old.copy(difficulty = difficulty, wallLimit = wallLimit, avatars = avatars)
        if (mode != old.mode || wallLimit != old.wallLimit) newGame(mode)
    }

    private fun hasWallBudget(s: GameState, player: Int): Boolean =
        s.remainingWalls(player)?.let { it > 0 } ?: true

    private fun moveDescription(player: Int, pos: Position) =
        "J${player + 1} → ${('A'.code + pos.col).toChar()}${9 - pos.row}"
    private fun wallDescription(player: Int, wall: Wall) =
        "J${player + 1} · mur ${if (wall.orientation == Orientation.HORIZONTAL) "H" else "V"} ${('A'.code + wall.col).toChar()}${9 - wall.row}"

    /** Vrai si le joueur humain (et non l'ordinateur) doit jouer. */
    private fun isHumanTurn(): Boolean {
        val s = _state.value
        return s.winner == null && !(s.mode == GameMode.VS_AI && s.currentPlayer == 1)
    }

    /** Toucher une case : déplace le pion si le coup est légal. */
    fun onCellTapped(pos: Position) {
        val s = _state.value
        if (s.winner != null || s.wallMode || s.previewWall != null) return
        if (!isHumanTurn()) return
        if (pos !in s.validMoves) return
        pushUndo()
        sound.playMove()
        val from = s.pawns[s.currentPlayer]
        val newPawns = s.pawns.toMutableList().apply { this[s.currentPlayer] = pos }
        advance(
            s.copy(
                pawns = newPawns,
                toast = null,
                history = s.history + moveDescription(s.currentPlayer, pos),
                lastMove = LastMove(s.currentPlayer, from, pos, null)
            )
        )
    }

    /** Choisit l'orientation du mur et entre en mode pose de mur. */
    fun setOrientation(o: Orientation) {
        val s = _state.value
        if (s.winner != null || !isHumanTurn()) return
        if (!hasWallBudget(s, s.currentPlayer)) {
            _state.value = s.copy(toast = "Plus de murs disponibles.")
            return
        }
        var preview = s.previewWall
        if (preview != null) {
            val rotated = preview.copy(orientation = o)
            preview = if (QuoridorRules.canPlaceWall(s.pawns, s.walls, rotated)) rotated else null
        }
        _state.value = s.copy(
            orientation = o,
            wallMode = true,
            previewWall = preview,
            validMoves = emptyList(),
            toast = null
        )
    }

    /** Toucher une intersection : prévisualise le mur (sans le placer). */
    fun onWallSlotTapped(row: Int, col: Int) {
        val s = _state.value
        if (s.winner != null || !s.wallMode || !isHumanTurn()) return
        val w = Wall(row, col, s.orientation, s.currentPlayer)
        if (!QuoridorRules.canPlaceWall(s.pawns, s.walls, w)) {
            _state.value = s.copy(
                previewWall = null,
                toast = "Placement impossible : chaque joueur doit garder un chemin libre."
            )
            return
        }
        _state.value = s.copy(previewWall = w, toast = null)
    }

    /** Confirme le mur prévisualisé et termine le tour. */
    fun confirmWall() {
        val s = _state.value
        val preview = s.previewWall ?: return
        if (s.winner != null || !isHumanTurn() || !hasWallBudget(s, s.currentPlayer) ||
            preview.owner != s.currentPlayer || !QuoridorRules.canPlaceWall(s.pawns, s.walls, preview)) return
        pushUndo()
        sound.playWall()
        advance(
            s.copy(
                walls = s.walls + preview,
                history = s.history + wallDescription(s.currentPlayer, preview),
                stats = recordWall(s.stats),
                previewWall = null,
                wallMode = false,
                toast = null,
                lastMove = LastMove(s.currentPlayer, s.pawns[s.currentPlayer], s.pawns[s.currentPlayer], preview)
            )
        )
    }

    /** Annule la pose de mur en cours. */
    fun cancelWall() {
        val s = _state.value
        if (s.winner != null || !isHumanTurn()) return
        _state.value = s.copy(
            previewWall = null,
            toast = null,
            wallMode = false,
            validMoves = QuoridorRules.legalMoves(s.pawns, s.walls, s.currentPlayer)
        )
    }

    /** Annule le dernier coup (en mode solo, annule aussi le coup de l'IA). */
    fun undo() {
        if (undoStack.isEmpty()) return
        aiJob?.cancel()
        var prev = undoStack.removeLast()
        if (prev.mode == GameMode.VS_AI && prev.currentPlayer == 1 && undoStack.isNotEmpty()) {
            prev = undoStack.removeLast()
        }
        _state.value = prev.copy(aiThinking = false, stats = loadStats())
        maybeTriggerAi()
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()

    private fun pushUndo() {
        val s = _state.value
        // Ne restaure pas une prévisualisation de mur déjà confirmée.
        undoStack.addLast(s.copy(
            wallMode = false,
            previewWall = null,
            validMoves = QuoridorRules.legalMoves(s.pawns, s.walls, s.currentPlayer),
            toast = null
        ))
    }

    /** Vérifie la victoire, sinon passe au joueur suivant et lance l'IA si besoin. */
    private fun advance(s: GameState) {
        if (QuoridorRules.isGoal(s.pawns[s.currentPlayer], s.currentPlayer)) {
            sound.playWin()
            val updated = s.stats.copy(games = s.stats.games + 1,
                p1Wins = s.stats.p1Wins + if (s.currentPlayer == 0) 1 else 0,
                p2Wins = s.stats.p2Wins + if (s.currentPlayer == 1) 1 else 0)
            saveStats(updated)
            _state.value = s.copy(winner = s.currentPlayer, validMoves = emptyList(), aiThinking = false, stats = updated)
            return
        }
        val next = (s.currentPlayer + 1) % s.playerCount
        _state.value = s.copy(
            currentPlayer = next,
            wallMode = s.wallMode,
            previewWall = null,
            validMoves = if (s.wallMode) emptyList() else QuoridorRules.legalMoves(s.pawns, s.walls, next)
        )
        maybeTriggerAi()
    }

    private fun maybeTriggerAi() {
        val s = _state.value
        if (s.mode != GameMode.VS_AI || s.currentPlayer != 1 || s.winner != null) return
        aiJob?.cancel()
        _state.value = s.copy(aiThinking = true)
        aiJob = viewModelScope.launch {
            delay(340)
            val cur = _state.value
            if (cur.mode != GameMode.VS_AI || cur.currentPlayer != 1 || cur.winner != null) return@launch
            when (val action = AiPlayer.chooseAction(cur.pawns, cur.walls, ai = 1, human = 0,
                difficulty = cur.difficulty, allowWalls = hasWallBudget(cur, 1))) {
                is AiPlayer.Action.Move -> {
                    pushUndo()
                    sound.playMove()
                    val from = cur.pawns[1]
                    val newPawns = cur.pawns.toMutableList().apply { this[1] = action.to }
                    advance(
                        cur.copy(
                            pawns = newPawns,
                            history = cur.history + moveDescription(1, action.to),
                            aiThinking = false,
                            lastMove = LastMove(1, from, action.to, null)
                        )
                    )
                }
                is AiPlayer.Action.PlaceWall -> {
                    pushUndo()
                    sound.playWall()
                    advance(
                        cur.copy(
                            walls = cur.walls + action.wall,
                            history = cur.history + wallDescription(1, action.wall),
                            stats = recordWall(cur.stats),
                            aiThinking = false,
                            lastMove = LastMove(1, cur.pawns[1], cur.pawns[1], action.wall)
                        )
                    )
                }
                null -> _state.value = cur.copy(aiThinking = false)
            }
        }
    }
}
