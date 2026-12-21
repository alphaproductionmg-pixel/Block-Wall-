package com.quoridor.futuriste.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.quoridor.futuriste.model.GameState
import com.quoridor.futuriste.model.Orientation
import com.quoridor.futuriste.model.Players
import com.quoridor.futuriste.model.Position
import com.quoridor.futuriste.model.Wall
import com.quoridor.futuriste.ui.theme.AccentGreen
import com.quoridor.futuriste.ui.theme.BoardFrame
import com.quoridor.futuriste.ui.theme.CellBorder
import com.quoridor.futuriste.ui.theme.CellBottom
import com.quoridor.futuriste.ui.theme.CellTop
import com.quoridor.futuriste.ui.theme.NeonBlue
import com.quoridor.futuriste.ui.theme.SpaceDeep
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.math.roundToInt

private fun cellCenter(pos: Position, pad: Float, cell: Float): Offset =
    Offset(pad + (pos.col + 0.5f) * cell, pad + (pos.row + 0.5f) * cell)

/**
 * Plateau 9x9 dessiné en Canvas natif : fond spatial, cases en relief,
 * halos d'arrivée, points de déplacement pulsants, murs néon en relief
 * et pions sphériques animés. Gère les touchers (cases et intersections).
 */
@Composable
fun BoardCanvas(
    state: GameState,
    reduceAnimations: Boolean,
    onCellTap: (Position) -> Unit,
    onWallSlotTap: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var sizePx by remember { mutableStateOf(IntSize.Zero) }
    val side = sizePx.width.toFloat()
    val pad = side * 0.028f
    val cell = if (side > 0f) (side - 2 * pad) / 9f else 0f

    // Pulsation des points de déplacement valides.
    val pulse: Float = if (reduceAnimations) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "validPulse")
        val p by transition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
            label = "validPulse"
        )
        p
    }

    // Animation de glissement des pions.
    val pawnAnims = remember(state.playerCount) {
        List(state.playerCount) { Animatable(Offset.Zero, Offset.VectorConverter) }
    }
    val pawnInit = remember { mutableStateOf(false) }
    LaunchedEffect(side, state.pawns) {
        if (side <= 0f) return@LaunchedEffect
        coroutineScope {
            state.pawns.forEachIndexed { i, pos ->
                launch {
                    val target = cellCenter(pos, pad, cell)
                    if (!pawnInit.value || reduceAnimations) {
                        pawnAnims[i].snapTo(target)
                    } else {
                        pawnAnims[i].animateTo(target, tween(330, easing = FastOutSlowInEasing))
                    }
                }
            }
        }
        pawnInit.value = true
    }

    // Animation d'apparition (pop) du dernier mur posé.
    val wallPop = remember { Animatable(1f) }
    val lastWall = state.walls.lastOrNull()
    LaunchedEffect(lastWall) {
        if (lastWall != null && !reduceAnimations) {
            wallPop.snapTo(0f)
            wallPop.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
        } else {
            wallPop.snapTo(1f)
        }
    }

    Canvas(
        modifier = modifier
            .onSizeChanged { sizePx = it }
            .pointerInput(state.wallMode, pad, cell) {
                detectTapGestures { offset ->
                    if (cell <= 0f) return@detectTapGestures
                    if (state.wallMode) {
                        val c = ((offset.x - pad) / cell).roundToInt() - 1
                        val r = ((offset.y - pad) / cell).roundToInt() - 1
                        if (r in 0..7 && c in 0..7) onWallSlotTap(r, c)
                    } else {
                        val c = floor((offset.x - pad) / cell).toInt()
                        val r = floor((offset.y - pad) / cell).toInt()
                        if (r in 0..8 && c in 0..8) onCellTap(Position(r, c))
                    }
                }
            }
    ) {
        // La taille observée peut encore être nulle au premier dessin : un
        // dégradé radial de rayon nul provoque une exception sur Android.
        if (side <= 0f || cell <= 0f) return@Canvas
        val board = side
        // Socle du plateau.
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(BoardFrame, SpaceDeep),
                Offset(0f, 0f),
                Offset(0f, board)
            ),
            topLeft = Offset.Zero,
            size = Size(board, board),
            cornerRadius = CornerRadius(board * 0.045f)
        )
        drawRoundRect(
            color = NeonBlue.copy(alpha = 0.55f),
            topLeft = Offset.Zero,
            size = Size(board, board),
            cornerRadius = CornerRadius(board * 0.045f),
            style = Stroke(width = board * 0.006f)
        )

        drawGoalLines(pad, cell)

        // Cases en relief.
        for (r in 0..8) {
            for (c in 0..8) {
                val tl = Offset(pad + c * cell, pad + r * cell)
                val inset = cell * 0.055f
                val rectTopLeft = tl + Offset(inset, inset)
                val rectSize = Size(cell - 2 * inset, cell - 2 * inset)
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(CellTop, CellBottom),
                        rectTopLeft,
                        rectTopLeft + Offset(cell, cell)
                    ),
                    topLeft = rectTopLeft,
                    size = rectSize,
                    cornerRadius = CornerRadius(cell * 0.16f)
                )
                drawRoundRect(
                    color = CellBorder.copy(alpha = 0.45f),
                    topLeft = rectTopLeft,
                    size = rectSize,
                    cornerRadius = CornerRadius(cell * 0.16f),
                    style = Stroke(width = cell * 0.028f)
                )
            }
        }

        // Points de déplacement possibles (verts holographiques pulsants).
        for (m in state.validMoves) {
            val center = cellCenter(m, pad, cell)
            val radius = cell * 0.13f * pulse
            drawCircle(AccentGreen.copy(alpha = 0.22f), radius * 2.3f, center)
            drawCircle(AccentGreen, radius, center)
        }

        // Murs posés.
        state.walls.forEachIndexed { idx, w ->
            val scale = if (idx == state.walls.lastIndex) wallPop.value else 1f
            drawWall(w, pad, cell, scale, preview = false)
        }
        // Mur en prévisualisation (fantôme pointillé).
        state.previewWall?.let { drawWall(it, pad, cell, 1f, preview = true) }

        // Pions sphériques.
        state.pawns.forEachIndexed { i, _ ->
            drawPawn(i, pawnAnims[i].value, cell, state.avatars.getOrElse(i) { "●" })
        }
    }
}

private fun DrawScope.drawGoalLines(pad: Float, cell: Float) {
    val h = cell * 0.10f
    val span = 9 * cell
    drawRect(Players.BLUE.copy(alpha = 0.10f), Offset(pad, pad), Size(span, h))
    drawRect(Players.RED.copy(alpha = 0.10f), Offset(pad, pad + span - h), Size(span, h))
    drawRect(Players.GOLD.copy(alpha = 0.10f), Offset(pad + span - h, pad), Size(h, span))
    drawRect(Players.VIOLET.copy(alpha = 0.10f), Offset(pad, pad), Size(h, span))
}

private fun DrawScope.drawWall(w: Wall, pad: Float, cell: Float, scale: Float, preview: Boolean) {
    val info = Players.info(w.owner)
    val color = info.color
    val light = info.glow
    val thickness = cell * 0.24f

    val rect: Pair<Offset, Size> = if (w.orientation == Orientation.HORIZONTAL) {
        val x = pad + w.col * cell
        val y = pad + (w.row + 1) * cell
        Offset(x, y - thickness / 2) to Size(2 * cell, thickness)
    } else {
        val x = pad + (w.col + 1) * cell
        val y = pad + w.row * cell
        Offset(x - thickness / 2, y) to Size(thickness, 2 * cell)
    }

    val cx = rect.first.x + rect.second.width / 2
    val cy = rect.first.y + rect.second.height / 2
    val scaledSize = Size(rect.second.width * scale, rect.second.height * scale)
    val topLeft = Offset(cx - scaledSize.width / 2, cy - scaledSize.height / 2)
    val corner = CornerRadius(thickness * 0.35f)
    val alpha = if (preview) 0.78f else 1f

    // Halo lumineux.
    val glowPad = thickness * 0.28f
    drawRoundRect(
        color = color.copy(alpha = 0.20f * alpha),
        topLeft = topLeft - Offset(glowPad, glowPad),
        size = Size(scaledSize.width + glowPad * 2, scaledSize.height + glowPad * 2),
        cornerRadius = CornerRadius(thickness * 0.35f + glowPad)
    )
    // Ombre portée (relief 3D).
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f * alpha),
        topLeft = topLeft + Offset(0f, thickness * 0.20f),
        size = scaledSize,
        cornerRadius = corner
    )
    // Corps du mur avec dégradé néon.
    val brush = if (w.orientation == Orientation.HORIZONTAL) {
        Brush.linearGradient(
            listOf(color, light, color),
            topLeft,
            topLeft + Offset(scaledSize.width, 0f)
        )
    } else {
        Brush.linearGradient(
            listOf(color, light, color),
            topLeft,
            topLeft + Offset(0f, scaledSize.height)
        )
    }
    drawRoundRect(brush, topLeft, scaledSize, corner, alpha = alpha)

    if (preview) {
        drawRoundRect(
            color = Color.White.copy(alpha = 0.95f),
            topLeft = topLeft,
            size = scaledSize,
            cornerRadius = corner,
            style = Stroke(
                width = thickness * 0.12f,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(thickness * 0.32f, thickness * 0.22f)
                )
            )
        )
    }
}

private fun DrawScope.drawPawn(index: Int, center: Offset, cell: Float, avatar: String) {
    val info = Players.info(index)
    val radius = cell * 0.36f
    val dark = info.color.copy(
        red = info.color.red * 0.30f,
        green = info.color.green * 0.30f,
        blue = info.color.blue * 0.30f
    )

    // Ombre au sol.
    drawOval(
        color = Color.Black.copy(alpha = 0.40f),
        topLeft = center + Offset(-radius * 0.95f, radius * 0.55f),
        size = Size(radius * 1.9f, radius * 0.72f)
    )
    // Halo.
    drawCircle(info.color.copy(alpha = 0.16f), radius * 1.4f, center)
    // Sphère avec reflet en haut à gauche.
    val brush = Brush.radialGradient(
        colors = listOf(info.glow, info.color, dark),
        center = center + Offset(-radius * 0.38f, -radius * 0.38f),
        radius = radius * 1.6f
    )
    drawCircle(brush, radius, center)
    // Anneau blanc.
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius,
        center = center,
        style = Stroke(width = cell * 0.045f)
    )
    // Numéro du joueur.
    drawContext.canvas.nativeCanvas.apply {
        val paint = Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = radius * 0.95f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        drawText(avatar, center.x, center.y + paint.textSize * 0.35f, paint)
    }
}
