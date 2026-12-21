package com.quoridor.futuriste.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quoridor.futuriste.model.*

@Composable
fun DuelScreen(kind: DuelKind, onMenu: () -> Unit) {
    var state by remember(kind) { mutableStateOf(DuelState(kind)) }
    var action by remember(kind) { mutableStateOf(DuelAction.MOVE) }
    var orientation by remember(kind) { mutableStateOf(Orientation.HORIZONTAL) }
    Row(Modifier.fillMaxSize().background(Color(0xFF091321)).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxHeight().aspectRatio(1f).testTag("duel-plateau").pointerInput(state, action, orientation) {
                detectTapGestures { tap ->
                    val cell = size.width / 9f
                    val col = (tap.x / cell).toInt().coerceIn(0, 8)
                    val row = (tap.y / cell).toInt().coerceIn(0, 8)
                    val pos = Position(row, col)
                    state = when(action) {
                        DuelAction.MOVE -> DuelRules.move(state, pos)
                        DuelAction.WALL -> DuelRules.wall(state, pos, orientation)
                        DuelAction.BOMB -> DuelRules.bomb(state, pos)
                    }
                }
            }) {
                val cell = size.width / 9f
                for (r in 0..8) for (c in 0..8) {
                    val p = Position(r,c)
                    val portal = DuelRules.portalAt(p)
                    val color = when {
                        p in state.blocks -> Color(0xFFB97839)
                        portal != null && kind == DuelKind.PORTAL -> if (p == Position(2,2) || p == Position(6,6)) Color(0xFF176B99) else Color(0xFF693B92)
                        p in DuelRules.moves(state) && action == DuelAction.MOVE -> Color(0xFF205568)
                        else -> Color(0xFF1D3041)
                    }
                    drawRect(color, Offset(c*cell+2, r*cell+2), Size(cell-4, cell-4))
                    if (portal != null && kind == DuelKind.PORTAL) drawCircle(Color(0xFFA5B4FC), cell*.3f, Offset((c+.5f)*cell,(r+.5f)*cell), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                }
                state.walls.forEach { w ->
                    val color = Color(0xFFFBBF24)
                    if (w.orientation == Orientation.HORIZONTAL) drawRect(color, Offset(w.col*cell, (w.row+1)*cell-3), Size(2*cell, 6f))
                    else drawRect(color, Offset((w.col+1)*cell-3, w.row*cell), Size(6f, 2*cell))
                }
                state.bombs.forEach { b -> drawCircle(Color(0xFFF43F5E), cell*.24f, Offset((b.pos.col+.5f)*cell,(b.pos.row+.5f)*cell)) }
                state.pawns.forEachIndexed { i, p -> drawCircle(if (i == 0) Color(0xFF22D3EE) else Color(0xFFFBBF24), cell*.3f, Offset((p.col+.5f)*cell,(p.row+.5f)*cell)) }
            }
        }
        Column(Modifier.weight(0.8f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(if (kind == DuelKind.BOMB) "💣 BOMB WALL" else "🌀 PORTAL QUORIDOR", color = Color(0xFF67E8F9), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(state.winner?.let { "Victoire Joueur ${it+1} !" } ?: "Tour du Joueur ${state.turn+1}", color = Color.White, fontWeight = FontWeight.Bold)
            if (state.message.isNotEmpty()) Text(state.message, color = Color(0xFFFBBF24))
            Text("Action : " + when(action) { DuelAction.MOVE -> "Déplacement"; DuelAction.WALL -> "Mur"; DuelAction.BOMB -> "Bombe" }, color = Color.LightGray)
            Button(onClick = { action = DuelAction.MOVE }) { Text("Déplacer") }
            Button(onClick = { action = DuelAction.WALL }) { Text("Poser un mur") }
            if (kind == DuelKind.BOMB) {
                Button(onClick = { action = DuelAction.BOMB }) { Text("Poser une bombe") }
                Text("Explosion après deux actions · portée 2 cases", color = Color.LightGray, fontSize = 11.sp)
            } else {
                Button(onClick = { orientation = if (orientation == Orientation.HORIZONTAL) Orientation.VERTICAL else Orientation.HORIZONTAL }) { Text(if (orientation == Orientation.HORIZONTAL) "Mur horizontal ↻" else "Mur vertical ↻") }
                Text("Entre dans un portail pour rejoindre son jumeau.", color = Color.LightGray, fontSize = 11.sp)
            }
            Button(onClick = { state = DuelState(kind); action = DuelAction.MOVE }) { Text("Recommencer") }
            Button(onClick = onMenu) { Text("← Menu des jeux") }
        }
    }
}
