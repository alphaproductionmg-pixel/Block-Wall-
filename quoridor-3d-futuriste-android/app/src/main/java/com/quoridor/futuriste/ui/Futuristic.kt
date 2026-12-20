package com.quoridor.futuriste.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quoridor.futuriste.ui.theme.NeonBlue
import com.quoridor.futuriste.ui.theme.NeonRed
import com.quoridor.futuriste.ui.theme.SpaceDeep
import com.quoridor.futuriste.ui.theme.SpaceMid

/** Fond spatial : dégradé sombre, halos rouge (haut) et bleu (bas), grille cyber. */
@Composable
fun SciFiBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(SpaceDeep, SpaceMid, SpaceDeep)))
            drawRect(
                Brush.radialGradient(
                    listOf(NeonRed.copy(alpha = 0.14f), Color.Transparent),
                    center = center.copy(y = 0f),
                    radius = size.width * 0.95f
                )
            )
            drawRect(
                Brush.radialGradient(
                    listOf(NeonBlue.copy(alpha = 0.16f), Color.Transparent),
                    center = center.copy(y = size.height),
                    radius = size.width * 0.95f
                )
            )
            // Grille holographique subtile.
            val step = with(density) { 26.dp.toPx() }
            val gridColor = NeonBlue.copy(alpha = 0.045f)
            var x = 0f
            while (x <= size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }
        content()
    }
}

/** Bouton 3D néon avec tranche inférieure (comme dans le prototype). */
@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    fill: Color,
    edge: Color,
    content: Color,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 12.sp
) {
    val shape = RoundedCornerShape(12.dp)
    Box(modifier = modifier.height(42.dp)) {
        Box(
            Modifier
                .fillMaxSize()
                .offset(y = 3.dp)
                .background(if (enabled) edge else edge.copy(alpha = 0.3f), shape)
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(if (enabled) fill else fill.copy(alpha = 0.22f), shape)
                .border(1.dp, content.copy(alpha = if (enabled) 0.55f else 0.18f), shape)
                .clip(shape)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text,
                color = if (enabled) content else content.copy(alpha = 0.35f),
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                maxLines = 1
            )
        }
    }
}

/** Petit bouton carré du HUD (icônes). */
@Composable
fun HudButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .background(Color(0xFF121C30).copy(alpha = 0.85f), RoundedCornerShape(11.dp))
            .border(1.dp, Color(0xFF94A3B8).copy(alpha = 0.26f), RoundedCornerShape(11.dp))
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}
