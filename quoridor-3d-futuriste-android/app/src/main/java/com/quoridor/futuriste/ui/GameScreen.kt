package com.quoridor.futuriste.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.quoridor.futuriste.model.AiDifficulty
import com.quoridor.futuriste.model.GameMode
import com.quoridor.futuriste.model.GameState
import com.quoridor.futuriste.model.Orientation
import com.quoridor.futuriste.model.Players
import com.quoridor.futuriste.model.QuoridorRules
import com.quoridor.futuriste.ui.theme.ChakraPetch
import com.quoridor.futuriste.viewmodel.GameViewModel

private val Cyan = Color(0xFF00E5FF)
private val Amber = Color(0xFFF59E0B)
private val Lime = Color(0xFF84CC16)
private val Surface = Color(0xFF111827)
private val Muted = Color(0xFF94A3B8)
private val emojiChoices = listOf("♟️", "👑", "🔥", "⚡", "💀", "🐺", "🛡️", "🎯", "💣", "🚀", "🐉", "🦁")

/** Adaptation native de la page Wall Block : mêmes commandes et même organisation. */
@Composable
fun GameScreen(viewModel: GameViewModel, reduceAnimations: Boolean, onMenu: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showRules by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(viewModel.sound.enabled) }
    var showDifficulty by remember { mutableStateOf(false) }

    fun configure(mode: GameMode = state.mode, difficulty: AiDifficulty = state.difficulty,
                  limit: Int? = state.wallLimit, avatars: List<String> = state.avatars) {
        viewModel.configure(mode, difficulty, limit, avatars)
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF090D16), Color(0xFF111827), Color(0xFF090D16))))) {
        Column(Modifier.fillMaxSize().padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // En-tête défilant sur les petits téléphones : toutes les options du site restent accessibles.
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Surface)
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
                .horizontalScroll(rememberScrollState()).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                SiteButton("← Menu", onClick = onMenu)
                Text("WB", color = Cyan, fontFamily = ChakraPetch, fontWeight = FontWeight.Bold,
                    fontSize = 16.sp, modifier = Modifier.padding(horizontal = 4.dp))
                Column(Modifier.padding(end = 4.dp)) {
                    Text("WALL BLOCK // QUORIDOR", color = Color.White, fontFamily = ChakraPetch, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                    Text("STRATÉGIE 9×9 · MURS & SAUTS", color = Muted, fontSize = 8.sp, maxLines = 1)
                }
                SiteButton("1J vs IA", selected = state.mode == GameMode.VS_AI, onClick = { configure(mode = GameMode.VS_AI) })
                SiteButton("2 Joueurs", selected = state.mode == GameMode.TWO_PLAYERS, onClick = { configure(mode = GameMode.TWO_PLAYERS) }, accent = Amber)
                Box {
                    SiteButton("IA : ${state.difficulty.label}", onClick = { showDifficulty = true })
                    DropdownMenu(expanded = showDifficulty, onDismissRequest = { showDifficulty = false }) {
                        AiDifficulty.entries.forEach { difficulty ->
                            DropdownMenuItem(text = { Text("IA : ${difficulty.label}") }, onClick = {
                                configure(difficulty = difficulty); showDifficulty = false
                            })
                        }
                    }
                }
                SiteButton("Murs ∞", selected = state.wallLimit == null, accent = Amber, onClick = { configure(limit = null) })
                SiteButton("10 Murs", selected = state.wallLimit == 10, onClick = { configure(limit = 10) })
                SiteButton("Règles", onClick = { showRules = true })
                SiteButton(if (soundOn) "🔊 Son" else "🔇 Muet", onClick = {
                    soundOn = !soundOn; viewModel.sound.enabled = soundOn
                    if (soundOn) viewModel.sound.playMove()
                })
            }

            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val availableHeight = maxHeight
                val boardSide = minOf((maxHeight - 32.dp).coerceAtLeast(0.dp), maxWidth * 0.48f,
                    (maxWidth - 260.dp).coerceAtLeast(0.dp))
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f).fillMaxHeight().testTag("joueur-gauche")
                        .verticalScroll(rememberScrollState()).padding(end = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        PlayerActions(state, 0, viewModel)
                        PlayerCard(state, 0, onAvatar = { avatar ->
                            configure(avatars = state.avatars.toMutableList().apply { this[0] = avatar })
                        })
                        SiteCard {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                SiteButton("↶ Annuler", enabled = viewModel.canUndo(), modifier = Modifier.weight(1f), onClick = viewModel::undo)
                                SiteButton("⟳ Reset", modifier = Modifier.weight(1f), onClick = { viewModel.newGame(state.mode) })
                            }
                        }
                        StatsCard(state)
                    }
                    Column(Modifier.size(width = boardSide, height = availableHeight),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(7.dp))
                            .background(Surface).border(1.dp, Color(0xFF334155), RoundedCornerShape(7.dp)).padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("● ", color = if (state.currentPlayer == 0) Cyan else Amber, fontSize = 11.sp)
                            Text(turnLabel(state), color = if (state.currentPlayer == 0) Cyan else Amber,
                                fontFamily = ChakraPetch, fontWeight = FontWeight.Bold, fontSize = 11.sp,
                                maxLines = 1, modifier = Modifier.weight(1f))
                        }
                        BoardCanvas(state = state, reduceAnimations = reduceAnimations,
                            onCellTap = viewModel::onCellTapped,
                            onWallSlotTap = viewModel::onWallSlotTapped, modifier = Modifier.size(boardSide).testTag("plateau"))
                    }
                    Column(Modifier.weight(1f).fillMaxHeight().testTag("joueur-droite")
                        .verticalScroll(rememberScrollState()).padding(start = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        PlayerActions(state, 1, viewModel)
                        PlayerCard(state, 1, onAvatar = { avatar ->
                            configure(avatars = state.avatars.toMutableList().apply { this[1] = avatar })
                        })
                        HistoryCard(state)
                    }
                }
            }
        }
        if (showRules) GameRulesDialog { showRules = false }
        state.winner?.let { winner ->
            AlertDialog(onDismissRequest = {}, title = { Text(if (winner == 0) "Victoire Joueur 1 !" else if (state.mode == GameMode.VS_AI) "L’IA remporte la manche" else "Victoire Joueur 2 !") },
                text = { Text("${state.avatars[winner]}  Partie terminée en ${state.history.size} coups.") },
                confirmButton = { TextButton(onClick = { viewModel.newGame(state.mode) }) { Text("NOUVELLE MANCHE") } })
        }
    }
}

/** Chaque côté contrôle uniquement le joueur humain dont c'est le tour. */
@Composable
private fun PlayerActions(state: GameState, player: Int, viewModel: GameViewModel) {
    val active = state.currentPlayer == player && state.winner == null && !state.aiThinking &&
        !(state.mode == GameMode.VS_AI && player == 1)
    SiteCard {
        Caption("ACTIONS JOUEUR ${player + 1}", if (player == 0) Cyan else Amber)
        Caption(if (active) "À TOI DE JOUER" else if (state.mode == GameMode.VS_AI && player == 1) "ORDINATEUR" else "EN ATTENTE")
        SiteButton("♟ Déplacer", selected = active && !state.wallMode, enabled = active,
            modifier = Modifier.fillMaxWidth().testTag("deplacer-j${player + 1}"), onClick = viewModel::cancelWall)
        SiteButton("🧱 Poser Mur", selected = active && state.wallMode, enabled = active, accent = Amber,
            modifier = Modifier.fillMaxWidth().testTag("mur-j${player + 1}"), onClick = { viewModel.setOrientation(state.orientation) })
        if (active && state.wallMode) {
            Caption(if (state.orientation == Orientation.HORIZONTAL) "MUR HORIZONTAL" else "MUR VERTICAL", Amber)
            SiteButton("↻ Pivoter", accent = Amber, modifier = Modifier.fillMaxWidth().testTag("pivoter-mur"), onClick = {
                viewModel.setOrientation(if (state.orientation == Orientation.HORIZONTAL) Orientation.VERTICAL else Orientation.HORIZONTAL)
            })
            val preview = state.previewWall
            if (preview != null) {
                Caption("APERÇU ${('A'.code + preview.col).toChar()}${9 - preview.row}", Cyan)
                SiteButton("✓ Confirmer", accent = Cyan, selected = true, modifier = Modifier.fillMaxWidth().testTag("confirmer-mur"), onClick = viewModel::confirmWall)
                SiteButton("✕ Annuler pose", modifier = Modifier.fillMaxWidth().testTag("annuler-mur"), onClick = viewModel::cancelWall)
            } else {
                Text("Touche une intersection du plateau", color = Muted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun SiteButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier,
                       selected: Boolean = false, enabled: Boolean = true, accent: Color = Cyan) {
    val shape = RoundedCornerShape(8.dp)
    Box(modifier.height(30.dp).clip(shape)
        .background(if (selected) accent.copy(alpha = .20f) else Color(0xFF0F172A))
        .border(1.dp, if (selected) accent.copy(alpha = .85f) else Color(0xFF334155), shape)
        .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
        Text(text, color = if (!enabled) Muted.copy(alpha = .5f) else if (selected) accent else Color(0xFFE2E8F0),
            fontFamily = ChakraPetch, fontWeight = FontWeight.Bold, fontSize = 10.sp, maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SiteCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Surface)
        .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp)).padding(7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp), content = content)
}

@Composable
private fun Caption(text: String, color: Color = Muted) {
    Text(text, color = color, fontFamily = ChakraPetch, fontWeight = FontWeight.Bold, fontSize = 9.sp, maxLines = 1)
}

@Composable
private fun PlayerCard(state: GameState, player: Int, onAvatar: (String) -> Unit) {
    val color = if (player == 0) Cyan else Amber
    val name = if (player == 0) "JOUEUR 1" else if (state.mode == GameMode.VS_AI) "IA ${state.difficulty.label.uppercase()}" else "JOUEUR 2"
    val distance = QuoridorRules.distanceToGoal(state.walls, state.pawns[player], player)
    SiteCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(7.dp)).background(color.copy(alpha = .15f))
                .border(1.dp, color.copy(alpha = .6f), RoundedCornerShape(7.dp)), contentAlignment = Alignment.Center) {
                Text(state.avatars[player], fontSize = 17.sp)
            }
            Column(Modifier.weight(1f)) {
                Caption(name, color)
                Text(if (player == 0) "Objectif : haut ↑" else "Objectif : bas ↓", color = Muted, fontSize = 8.sp, maxLines = 1)
            }
            Caption("$distance pas", color)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Caption("MURS RESTANTS")
            Caption(state.remainingWalls(player)?.toString() ?: "∞", color)
        }
        Caption(if (player == 0) "ÉMOJI PION J1" else "ÉMOJI PION J2 / IA")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            emojiChoices.forEach { emoji ->
                val selected = state.avatars[player] == emoji
                Box(Modifier.size(32.dp).clip(RoundedCornerShape(7.dp)).background(if (selected) color.copy(alpha = .22f) else Color(0xFF020617))
                    .border(1.dp, if (selected) color else Color(0xFF334155), RoundedCornerShape(7.dp))
                    .semantics { contentDescription = "Pion ${player + 1} $emoji"; this.selected = selected }.clickable { onAvatar(emoji) },
                    contentAlignment = Alignment.Center) { Text(emoji, fontSize = 18.sp) }
            }
        }
    }
}

@Composable
private fun StatsCard(state: GameState) {
    SiteCard {
        Caption("STATISTIQUES LOCALES")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Caption("VICTOIRES J1"); Text("${state.stats.p1Wins}", color = Cyan, fontSize = 14.sp) }
            Column { Caption("VICTOIRES J2"); Text("${state.stats.p2Wins}", color = Amber, fontSize = 14.sp) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Caption("PARTIES"); Text("${state.stats.games}", color = Color.White, fontSize = 14.sp) }
            Column { Caption("MURS POSÉS"); Text("${state.stats.wallsPlaced}", color = Lime, fontSize = 14.sp) }
        }
    }
}

@Composable
private fun HistoryCard(state: GameState) {
    SiteCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Caption("JOURNAL TACTIQUE")
            Caption("${state.history.size} coups")
        }
        if (state.history.isEmpty()) Text("La partie commence. À toi de jouer !", color = Muted, fontSize = 10.sp)
        else state.history.asReversed().take(20).forEach { Text(it, color = Color(0xFFE2E8F0), fontSize = 10.sp) }
    }
}

private fun turnLabel(state: GameState): String = when {
    state.winner != null -> "Partie terminée"
    state.aiThinking -> "L’IA calcule son coup..."
    state.toast != null -> state.toast
    state.currentPlayer == 0 -> "Tour du Joueur 1"
    state.mode == GameMode.VS_AI -> "Tour de l’IA"
    else -> "Tour du Joueur 2"
}
