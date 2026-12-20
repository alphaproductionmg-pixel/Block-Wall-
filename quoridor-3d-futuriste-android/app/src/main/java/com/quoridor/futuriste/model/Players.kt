package com.quoridor.futuriste.model

import androidx.compose.ui.graphics.Color

/** Définition statique d'un joueur : nom, couleur, case de départ, objectif. */
data class PlayerInfo(
    val index: Int,
    val name: String,
    val color: Color,
    val glow: Color,
    val start: Position,
    val goalLabel: String
)

/** Les quatre joueurs possibles, repris du prototype (noms et couleurs). */
object Players {

    val BLUE = Color(0xFF00D4FF)
    val RED = Color(0xFFFF3B5C)
    val GOLD = Color(0xFFF59E0B)
    val VIOLET = Color(0xFFA855F7)

    val ALL: List<PlayerInfo> = listOf(
        PlayerInfo(0, "Blue Pulse", BLUE, Color(0xFF38BDF8), Position(8, 4), "le haut"),
        PlayerInfo(1, "Red Magma", RED, Color(0xFFFB7185), Position(0, 4), "le bas"),
        PlayerInfo(2, "Solar Flare", GOLD, Color(0xFFFBBF24), Position(4, 0), "la droite"),
        PlayerInfo(3, "Violet Nova", VIOLET, Color(0xFFC084FC), Position(4, 8), "la gauche")
    )

    fun info(index: Int): PlayerInfo = ALL[index]

    /** Positions de départ pour une partie à [count] joueurs. */
    fun startPositions(count: Int): List<Position> =
        (0 until count).map { ALL[it].start }
}
