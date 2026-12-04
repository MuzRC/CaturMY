package com.muzrc.caturmy.dam

enum class DamColor {
    RED, BLACK;

    fun opposite(): DamColor = if (this == RED) BLACK else RED
}

data class DamPiece(
    val color: DamColor,
    val isKing: Boolean = false
)

data class DamSquare(val row: Int, val col: Int) {
    fun isValid(size: Int): Boolean = row in 0 until size && col in 0 until size
}

data class DamMove(
    val from: DamSquare,
    val to: DamSquare,
    val capturedSquare: DamSquare? = null
) {
    val isCapture: Boolean get() = capturedSquare != null
}

enum class DamStatus {
    PLAYING,
    RED_WINS,
    BLACK_WINS,
    RESIGN_RED_WINS,
    RESIGN_BLACK_WINS,
    DRAW_AGREEMENT,
    DRAW_NO_PROGRESS;

    fun isGameOver(): Boolean = this != PLAYING
}

data class DamSnapshot(
    val boardSize: Int,
    val board: List<List<DamPiece?>>,
    val turn: DamColor,
    val lockedJumpSquare: DamSquare? = null,
    val lastMove: DamMove? = null,
    val capturedByRed: Int = 0,
    val capturedByBlack: Int = 0,
    val moveCount: Int = 0,
    val noProgressMoves: Int = 0,
    val status: DamStatus = DamStatus.PLAYING
)
