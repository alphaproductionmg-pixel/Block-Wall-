package com.quoridor.futuriste.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quoridor.futuriste.model.AiDifficulty
import com.quoridor.futuriste.model.GameMode
import com.quoridor.futuriste.model.GameState

private val avatars = listOf("♟️", "👑", "🔥", "⚡", "💀", "🐺", "🛡️", "🎯", "💣", "🚀", "🐉", "🦁")

/** Réglages locaux : pas de réseau, les changements de mode et de budget recommencent la partie. */
@Composable
fun GameSettingsDialog(
    state: GameState,
    onDismiss: () -> Unit,
    onApply: (GameMode, AiDifficulty, Int?, List<String>) -> Unit
) {
    var mode by remember { mutableStateOf(state.mode) }
    var difficulty by remember { mutableStateOf(state.difficulty) }
    var wallLimit by remember { mutableStateOf(state.wallLimit) }
    var avatar1 by remember { mutableStateOf(state.avatars[0]) }
    var avatar2 by remember { mutableStateOf(state.avatars[1]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("RÉGLAGES WALL BLOCK") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 240.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Mode", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = mode == GameMode.VS_AI, onClick = { mode = GameMode.VS_AI }, label = { Text("1J vs IA") })
                    FilterChip(selected = mode == GameMode.TWO_PLAYERS, onClick = { mode = GameMode.TWO_PLAYERS }, label = { Text("2 Joueurs") })
                }
                Text("Difficulté IA", fontWeight = FontWeight.Bold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AiDifficulty.entries.forEach { choice ->
                        FilterChip(selected = difficulty == choice, onClick = { difficulty = choice }, label = { Text(choice.label) })
                    }
                }
                Text("Murs", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = wallLimit == null, onClick = { wallLimit = null }, label = { Text("Murs ∞") })
                    FilterChip(selected = wallLimit == 10, onClick = { wallLimit = 10 }, label = { Text("10 Murs") })
                }
                Text("Changer le mode ou les murs recommence la partie.", fontSize = 11.sp)
                Text("Pion Joueur 1", fontWeight = FontWeight.Bold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    avatars.forEach { avatar ->
                        FilterChip(selected = avatar1 == avatar, onClick = { avatar1 = avatar },
                            modifier = Modifier.semantics { contentDescription = "Pion 1 $avatar" }, label = { Text(avatar, fontSize = 20.sp) })
                    }
                }
                Text("Pion Joueur 2 / IA", fontWeight = FontWeight.Bold)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    avatars.forEach { avatar ->
                        FilterChip(selected = avatar2 == avatar, onClick = { avatar2 = avatar },
                            modifier = Modifier.semantics { contentDescription = "Pion 2 $avatar" }, label = { Text(avatar, fontSize = 20.sp) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onApply(mode, difficulty, wallLimit, listOf(avatar1, avatar2, state.avatars[2], state.avatars[3])) }) { Text("APPLIQUER") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("ANNULER") } }
    )
}

@Composable
fun GameStatsDialog(state: GameState, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("HISTORIQUE & SCORES") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 240.dp).verticalScroll(rememberScrollState())) {
                Text("Joueur 1 : ${state.stats.p1Wins} victoires")
                Text("Joueur 2 / IA : ${state.stats.p2Wins} victoires")
                Text("Parties : ${state.stats.games} · Murs placés : ${state.stats.wallsPlaced}")
                Text("Historique (${state.history.size} coups)", modifier = Modifier.padding(top = 10.dp), fontWeight = FontWeight.Bold)
                if (state.history.isEmpty()) Text("La partie commence. À toi de jouer !")
                else state.history.asReversed().forEach { Text(it, modifier = Modifier.padding(vertical = 2.dp)) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("FERMER") } }
    )
}

@Composable
fun GameRulesDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("RÈGLES") },
        text = { Text("Atteins la ligne opposée avant ton adversaire. À chaque tour, avance sur une case lumineuse ou place un mur. Un saut est possible par-dessus un adversaire ; s'il est bloqué, passe en diagonale. Un mur ne peut jamais couper tous les chemins.") },
        confirmButton = { TextButton(onClick = onDismiss) { Text("COMPRIS") } }
    )
}
