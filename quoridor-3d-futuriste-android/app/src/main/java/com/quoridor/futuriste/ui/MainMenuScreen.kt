package com.quoridor.futuriste.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quoridor.futuriste.model.GameMode
import com.quoridor.futuriste.ui.theme.NeonBlue
import com.quoridor.futuriste.ui.theme.TextMuted
import com.quoridor.futuriste.ui.theme.TextPrimary

/** Menu principal : choix du mode de jeu (1 vs IA, 2 joueurs, 4 joueurs). */
@Composable
fun MainMenuScreen(onModeSelected: (GameMode) -> Unit) {
    SciFiBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xEF101D31), Color(0xF5090F1C))
                        )
                    )
                    .border(1.dp, NeonBlue.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "QUORIDOR 3D",
                    color = TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    letterSpacing = 3.sp
                )
                Text(
                    "STRATÉGIE · FUTURISTE · 3D",
                    color = NeonBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 2.sp
                )
                Text(
                    "Choisis ton mode",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Text(
                    "Trace ta route, anticipe les coups et atteins l'autre rive.",
                    color = TextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                ModeCard(
                    icon = Icons.Filled.Person,
                    title = "1 joueur vs ordinateur",
                    subtitle = "Affronte une IA stratégique",
                    highlighted = true,
                    onClick = { onModeSelected(GameMode.VS_AI) }
                )
                ModeCard(
                    icon = Icons.Filled.Group,
                    title = "2 joueurs",
                    subtitle = "Une partie en duel local",
                    highlighted = false,
                    onClick = { onModeSelected(GameMode.TWO_PLAYERS) }
                )
                ModeCard(
                    icon = Icons.Filled.Groups,
                    title = "4 joueurs",
                    subtitle = "Le chaos sur le plateau",
                    highlighted = false,
                    onClick = { onModeSelected(GameMode.FOUR_PLAYERS) }
                )

                Text(
                    "MURS ILLIMITÉS  ·  UN CHEMIN RESTE TOUJOURS OUVERT",
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ModeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    val border = if (highlighted) NeonBlue else Color(0xFF64748B).copy(alpha = 0.4f)
    val bg = if (highlighted) Color(0xFF12394A) else Color(0xFF14233A)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg, RoundedCornerShape(14.dp))
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .background(NeonBlue.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = NeonBlue)
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = TextMuted, fontSize = 11.sp)
        }
        Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = NeonBlue)
    }
}
