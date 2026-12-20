package com.quoridor.futuriste.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quoridor.futuriste.model.Orientation
import com.quoridor.futuriste.model.PlayerInfo
import com.quoridor.futuriste.ui.theme.AccentGreenDark
import com.quoridor.futuriste.ui.theme.AccentGreenShadow
import com.quoridor.futuriste.ui.theme.TextMuted
import com.quoridor.futuriste.ui.theme.TextPrimary

/**
 * Panneau d'un joueur : badge couleur, nom, indicateur « À JOUER »,
 * ses propres boutons Confirmer / Annuler et le choix d'orientation du mur.
 * Les contrôles ne sont actifs que pendant le tour de ce joueur.
 */
@Composable
fun PlayerPanel(
    info: PlayerInfo,
    isActive: Boolean,
    canConfirm: Boolean,
    canCancel: Boolean,
    orientation: Orientation,
    onOrientation: (Orientation) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val borderColor = if (isActive) info.color else info.color.copy(alpha = 0.32f)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        info.color.copy(alpha = if (isActive) 0.16f else 0.07f),
                        Color(0xFF0B1220).copy(alpha = 0.92f)
                    )
                )
            )
            .border(1.5.dp, borderColor, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        Modifier
                            .size(30.dp)
                            .background(info.color, RoundedCornerShape(9.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${info.index + 1}",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        info.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    if (isActive) {
                        Box(
                            Modifier
                                .background(info.color.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
                                .border(0.5.dp, info.color, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "À JOUER",
                                color = info.color,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
                Text("∞", color = info.color, fontWeight = FontWeight.Black, fontSize = 16.sp)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                NeonButton(
                    text = "✓ CONFIRMER",
                    onClick = onConfirm,
                    enabled = canConfirm,
                    fill = AccentGreenDark,
                    edge = AccentGreenShadow,
                    content = Color(0xFFECFDF5),
                    modifier = Modifier.weight(1.1f),
                    fontSize = 11.sp
                )
                NeonButton(
                    text = "✕ ANNULER",
                    onClick = onCancel,
                    enabled = canCancel,
                    fill = Color(0xFF1E293B),
                    edge = Color(0xFF020617),
                    content = TextMuted,
                    modifier = Modifier.weight(0.9f),
                    fontSize = 11.sp
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OrientationButton(
                    text = "—  Horizontal",
                    selected = isActive && orientation == Orientation.HORIZONTAL,
                    color = info.color,
                    enabled = isActive,
                    onClick = { onOrientation(Orientation.HORIZONTAL) },
                    modifier = Modifier.weight(1f)
                )
                OrientationButton(
                    text = "│  Vertical",
                    selected = isActive && orientation == Orientation.VERTICAL,
                    color = info.color,
                    enabled = isActive,
                    onClick = { onOrientation(Orientation.VERTICAL) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun OrientationButton(
    text: String,
    selected: Boolean,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fill = if (selected) color.copy(alpha = 0.22f) else Color(0xFF0F192C)
    val border = if (selected) color else Color(0xFF64748B).copy(alpha = 0.4f)
    Box(
        modifier = modifier
            .height(34.dp)
            .background(fill, RoundedCornerShape(11.dp))
            .border(1.dp, border, RoundedCornerShape(11.dp))
            .clip(RoundedCornerShape(11.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (enabled) TextPrimary else TextMuted.copy(alpha = 0.4f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
