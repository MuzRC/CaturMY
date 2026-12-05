package com.muzrc.caturmy.snakes

import androidx.compose.ui.graphics.Color

data class SnakesPlayer(
    val index: Int,
    val name: String,
    val color: Color,
    val position: Int = 1,
    val isBot: Boolean = false
)

data class BoardLink(
    val start: Int,
    val end: Int,
    val color: Color
)

data class SnakesUiState(
    val playerCount: Int = 2,
    val botMask: Int = 0, // Bitmask untuk pemain 1..3 (bit 1=P2, bit 2=P3, bit 3=P4)
    val players: List<SnakesPlayer> = emptyList(),
    val currentTurnIndex: Int = 0,
    val diceValue: Int = 1,
    val isRolling: Boolean = false,
    val isMoving: Boolean = false,
    val consecutiveSixes: Int = 0,
    val totalTurns: Int = 0,
    val winnerIndex: Int? = null,
    val statusLog: String = "Tekan Dadu untuk mula!"
)
