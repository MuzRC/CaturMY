package com.muzrc.caturmy.snakes

import androidx.compose.ui.graphics.Color

data class SnakesPlayer(
    val index: Int,
    val name: String,
    val color: Color,
    val position: Int = 1 // Bermula di petak 1
)

data class BoardLink(
    val start: Int,
    val end: Int,
    val color: Color
)

data class SnakesUiState(
    val playerCount: Int = 2,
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
