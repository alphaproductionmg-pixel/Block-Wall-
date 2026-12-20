package com.quoridor.futuriste.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quoridor.futuriste.ai.AiPlayer
import com.quoridor.futuriste.audio.SoundManager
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
class GameViewModel : ViewModel() {

    val sound = SoundManager()

    private val _state = MutableStateFlow(GameState.initial(GameMode.TWO_PLAYERS))
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val undoStack = ArrayDeque<GameState>()
    private var aiJob: Job? = null

    fun newGame(mode: GameMode) {
        aiJob?.cancel()
        undoStack.clear()
        _state.value = GameState.initial(mode)
        maybeTriggerAi()
    }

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
                lastMove = LastMove(s.currentPlayer, from, pos, null)
            )
        )
    }

    /** Choisit l'orientation du mur et entre en mode pose de mur. */
    fun setOrientation(o: Orientation) {
        val s = _state.value
        if (s.winner != null || !isHumanTurn()) return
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
        if (s.winner != null || !isHumanTurn()) return
        pushUndo()
        sound.playWall()
        advance(
            s.copy(
                walls = s.walls + preview,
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
        if (s.winner != null) return
        _state.value = s.copy(
            previewWall = null,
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
        _state.value = prev.copy(aiThinking = false)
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
            _state.value = s.copy(winner = s.currentPlayer, validMoves = emptyList(), aiThinking = false)
            return
        }
        val next = (s.currentPlayer + 1) % s.playerCount
        _state.value = s.copy(
            currentPlayer = next,
            wallMode = false,
            previewWall = null,
            validMoves = QuoridorRules.legalMoves(s.pawns, s.walls, next)
        )
        maybeTriggerAi()
    }

    private fun maybeTriggerAi() {
        val s = _state.value
        if (s.mode != GameMode.VS_AI || s.currentPlayer != 1 || s.winner != null) return
        aiJob?.cancel()
        _state.value = s.copy(aiThinking = true)
        aiJob = viewModelScope.launch {
            delay(650)
            val cur = _state.value
            if (cur.mode != GameMode.VS_AI || cur.currentPlayer != 1 || cur.winner != null) return@launch
            when (val action = AiPlayer.chooseAction(cur.pawns, cur.walls, ai = 1, human = 0)) {
                is AiPlayer.Action.Move -> {
                    pushUndo()
                    sound.playMove()
                    val from = cur.pawns[1]
                    val newPawns = cur.pawns.toMutableList().apply { this[1] = action.to }
                    advance(
                        cur.copy(
                            pawns = newPawns,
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
