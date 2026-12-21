package com.quoridor.futuriste.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.quoridor.futuriste.model.DuelKind
import com.quoridor.futuriste.viewmodel.GameViewModel

@Composable
fun QuoridorApp(reduceAnimations: Boolean, viewModel: GameViewModel = viewModel()) {
    var selected by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = selected != null) { selected = null }
    when (selected) {
        "wall" -> Box(Modifier.fillMaxSize()) {
            GameScreen(viewModel = viewModel, reduceAnimations = reduceAnimations)
            Button(onClick = { selected = null }, modifier = Modifier.align(Alignment.BottomStart).padding(4.dp)) { Text("← Menu") }
        }
        "bomb" -> DuelScreen(DuelKind.BOMB) { selected = null }
        "portal" -> DuelScreen(DuelKind.PORTAL) { selected = null }
        else -> Column(
            modifier = Modifier.fillMaxSize().background(Color(0xFF091423)).verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("WALL GAMES", color = Color(0xFF67E8F9), fontSize = 26.sp, fontWeight = FontWeight.Black)
            Text("Choisis ton jeu", color = Color.White)
            Button(onClick = { selected = "wall" }, modifier = Modifier.widthIn(min = 260.dp)) { Text("♟️  Wall Block · Solo ou 2 joueurs") }
            Button(onClick = { selected = "bomb" }, modifier = Modifier.widthIn(min = 260.dp)) { Text("💣  Bomb Wall · 2 joueurs") }
            Button(onClick = { selected = "portal" }, modifier = Modifier.widthIn(min = 260.dp)) { Text("🌀  Portal Quoridor · 2 joueurs") }
        }
    }
}
