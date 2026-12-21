package com.quoridor.futuriste.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quoridor.futuriste.model.GameMode
import com.quoridor.futuriste.model.GameState
import com.quoridor.futuriste.model.PlayerInfo
import com.quoridor.futuriste.model.Players
import com.quoridor.futuriste.model.QuoridorRules
import com.quoridor.futuriste.ui.theme.AccentGreenDark
import com.quoridor.futuriste.ui.theme.AccentGreenShadow
import com.quoridor.futuriste.ui.theme.NeonBlue
import com.quoridor.futuriste.ui.theme.PanelDark
import com.quoridor.futuriste.ui.theme.TextMuted
import com.quoridor.futuriste.ui.theme.TextPrimary
import com.quoridor.futuriste.viewmodel.GameViewModel

/** Écran de jeu : HUD, panneaux joueurs, plateau 9x9, contrôles et victoire. */
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    reduceAnimations: Boolean
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var soundOn by remember { mutableStateOf(viewModel.sound.enabled) }
    var showSettings by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showRules by remember { mutableStateOf(false) }

    SciFiBackground {
        Column(Modifier.fillMaxSize().padding(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HudButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = TextPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center) {
                    if (state.aiThinking) CircularProgressIndicator(color = NeonBlue, strokeWidth = 2.dp,
                        modifier = Modifier.size(14.dp))
                    Text(noticeText(state), color = if (state.toast != null) Color(0xFFFB7185) else TextMuted,
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                        maxLines = 2, modifier = Modifier.padding(horizontal = 4.dp))
                }
                HudButton(onClick = { showSettings = true }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Réglages", tint = TextPrimary)
                }
                HudButton(onClick = {
                    soundOn = !soundOn
                    viewModel.sound.enabled = soundOn
                    if (soundOn) viewModel.sound.playMove()
                }) {
                    Icon(if (soundOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        contentDescription = "Son", tint = TextPrimary)
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                // Réserver la même place aux joueurs afin de centrer le plateau.
                val boardSize = minOf(maxHeight, maxWidth * 0.46f, (maxWidth - 260.dp).coerceAtLeast(0.dp))
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("joueur-gauche")
                            .verticalScroll(rememberScrollState()).padding(end = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlayerPanelFor(0, state, viewModel, Modifier.fillMaxWidth())
                        if (state.playerCount == 4) PlayerPanelFor(2, state, viewModel, Modifier.fillMaxWidth())
                        NeonButton(text = "⟲  ANNULER LE COUP", onClick = viewModel::undo,
                            enabled = viewModel.canUndo(), fill = Color(0xFF1E293B), edge = Color(0xFF020617),
                            content = TextMuted, modifier = Modifier.fillMaxWidth(), fontSize = 10.sp)
                        NeonButton(text = "✦  NOUVELLE PARTIE", onClick = { viewModel.newGame(state.mode) },
                            enabled = true, fill = AccentGreenDark, edge = AccentGreenShadow,
                            content = Color(0xFFECFDF5), modifier = Modifier.fillMaxWidth(), fontSize = 10.sp)
                    }
                    BoardCanvas(state = state, reduceAnimations = reduceAnimations,
                        onCellTap = viewModel::onCellTapped, onWallSlotTap = viewModel::onWallSlotTapped,
                        modifier = Modifier.size(boardSize).testTag("plateau"))
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("joueur-droite")
                            .verticalScroll(rememberScrollState()).padding(start = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlayerPanelFor(1, state, viewModel, Modifier.fillMaxWidth())
                        if (state.playerCount == 4) PlayerPanelFor(3, state, viewModel, Modifier.fillMaxWidth())
                        NeonButton(text = "HISTORIQUE & SCORES", onClick = { showStats = true },
                            enabled = true, fill = Color(0xFF1E293B), edge = Color(0xFF020617),
                            content = TextPrimary, modifier = Modifier.fillMaxWidth(), fontSize = 9.sp)
                        NeonButton(text = "RÈGLES", onClick = { showRules = true },
                            enabled = true, fill = Color(0xFF1E293B), edge = Color(0xFF020617),
                            content = TextPrimary, modifier = Modifier.fillMaxWidth(), fontSize = 10.sp)
                    }
                }
            }
        }
        if (showSettings) GameSettingsDialog(state, onDismiss = { showSettings = false },
            onApply = { mode, difficulty, limit, avatars ->
                viewModel.configure(mode, difficulty, limit, avatars)
                showSettings = false
            })
        if (showStats) GameStatsDialog(state, onDismiss = { showStats = false })
        if (showRules) GameRulesDialog(onDismiss = { showRules = false })
        state.winner?.let { winnerIndex ->
            VictoryOverlay(winner = Players.info(winnerIndex).copy(name = playerDisplayName(state, winnerIndex)), reduceAnimations = reduceAnimations,
                onNewGame = { viewModel.newGame(state.mode) })
        }
    }
}

@Composable
private fun PlayerPanelFor(
    index: Int,
    state: GameState,
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val info = Players.info(index)
    val isActive = state.winner == null && state.currentPlayer == index
    val wallsText = state.wallLimit?.let { (it - state.walls.count { wall -> wall.owner == index }).coerceAtLeast(0).toString() } ?: "∞"
    val distance = QuoridorRules.distanceToGoal(state.walls, state.pawns[index], index)
    val humanTurn = isActive && !(state.mode == GameMode.VS_AI && index == 1)
    if (!isActive) {
        Row(
            modifier = modifier.background(PanelDark, RoundedCornerShape(10.dp))
                .border(1.dp, info.color.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("${state.avatars[index]} ${playerDisplayName(state, index)}", color = info.color, fontSize = 12.sp, maxLines = 1)
                Text("$distance pas", color = TextMuted, fontSize = 10.sp)
            }
            Text(wallsText, color = info.color)
        }
        return
    }
    PlayerPanel(
        info = info.copy(name = playerDisplayName(state, index)),
        isActive = isActive,
        canConfirm = humanTurn && state.previewWall?.owner == index,
        canCancel = humanTurn && (state.previewWall != null || state.wallMode),
        orientation = state.orientation,
        avatar = state.avatars[index], wallsText = wallsText, distance = distance,
        onOrientation = viewModel::setOrientation,
        onConfirm = viewModel::confirmWall,
        onCancel = viewModel::cancelWall,
        modifier = modifier
    )
}

private fun modeLabel(mode: GameMode): String = when (mode) {
    GameMode.VS_AI -> "1 JOUEUR VS ORDINATEUR"
    GameMode.TWO_PLAYERS -> "2 JOUEURS"
    GameMode.FOUR_PLAYERS -> "4 JOUEURS"
}

private fun playerDisplayName(state: GameState, index: Int): String =
    if (state.mode == GameMode.VS_AI && index == 1) "IA ${state.difficulty.label}" else Players.info(index).name

private fun noticeText(state: GameState): String = when {
    state.winner != null -> "Partie terminée"
    state.aiThinking -> "Ordinateur réfléchit…"
    state.toast != null -> state.toast
    state.previewWall != null -> "Mur prêt — confirmez ou annulez"
    state.wallMode -> "Mode mur : choisissez une intersection"
    else -> "Tour de ${playerDisplayName(state, state.currentPlayer)} · Murs ${state.wallLimit ?: "illimités"}"
}

/** Overlay de victoire avec halo pulsant aux couleurs du gagnant. */
@Composable
private fun VictoryOverlay(
    winner: PlayerInfo,
    reduceAnimations: Boolean,
    onNewGame: () -> Unit
) {
    val pulse: Float = if (reduceAnimations) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "victoryPulse")
        val p by transition.animateFloat(
            initialValue = 0.75f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "victoryPulse"
        )
        p
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(22.dp))
                .background(PanelDark.copy(alpha = 0.95f))
                .border(1.5.dp, winner.color, RoundedCornerShape(22.dp))
                .padding(horizontal = 28.dp, vertical = 26.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size((120 * pulse).dp)
                        .background(
                            Brush.radialGradient(
                                listOf(winner.color.copy(alpha = 0.35f), Color.Transparent)
                            ),
                            RoundedCornerShape(60.dp)
                        )
                )
                Icon(
                    Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = winner.color,
                    modifier = Modifier.size(56.dp)
                )
            }
            Text(
                "${winner.name.uppercase()} GAGNE !",
                color = winner.color,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
            Text(
                "${winner.name} a atteint ${winner.goalLabel}.",
                color = TextMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            NeonButton(
                text = "NOUVELLE PARTIE",
                onClick = onNewGame,
                enabled = true,
                fill = AccentGreenDark,
                edge = AccentGreenShadow,
                content = Color(0xFFECFDF5),
                modifier = Modifier.fillMaxWidth(),
                fontSize = 13.sp
            )
        }
    }
}
