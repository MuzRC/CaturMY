package com.muzrc.caturmy.snakes

import androidx.compose.ui.graphics.Color

object SnakesEngine {

    val playerColors = listOf(
        Color(0xFFE53935), // Merah
        Color(0xFF1E88E5), // Biru
        Color(0xFF43A047), // Hijau
        Color(0xFFFFB300)  // Kuning Emas
    )

    // Tangga (naik dari bawah ke atas)
    val ladders = listOf(
        BoardLink(4, 25, Color(0xFF8D6E63)),
        BoardLink(13, 46, Color(0xFFA1887F)),
        BoardLink(33, 49, Color(0xFF795548)),
        BoardLink(42, 63, Color(0xFF8D6E63)),
        BoardLink(50, 69, Color(0xFF6D4C41)),
        BoardLink(62, 81, Color(0xFFA1887F)),
        BoardLink(74, 92, Color(0xFF795548))
    )

    // Ular (turun dari kepala ke ekor)
    val snakes = listOf(
        BoardLink(27, 5, Color(0xFF2E7D32)),   // Hijau
        BoardLink(40, 3, Color(0xFFC62828)),   // Merah
        BoardLink(43, 18, Color(0xFF6A1B9A)),  // Ungu
        BoardLink(54, 31, Color(0xFFEF6C00)),  // Oren
        BoardLink(66, 45, Color(0xFF00838F)),  // Cyan Gelap
        BoardLink(76, 58, Color(0xFFAD1457)),  // Magenta
        BoardLink(89, 53, Color(0xFF2E7D32)),  // Hijau
        BoardLink(99, 41, Color(0xFFB71C1C))   // Merah Gelap (Raja Ular)
    )

    fun ladderAt(square: Int): BoardLink? = ladders.firstOrNull { it.start == square }
    fun snakeAt(square: Int): BoardLink? = snakes.firstOrNull { it.start == square }

    /**
     * Tukar nombor petak (1..100) kepada koordinat grid (row 0..9 dari atas, col 0..9 dari kiri)
     * mengikut susunan zig-zag klasik (1 di bawah kiri, 100 di atas kiri).
     */
    fun squareToGrid(square: Int): Pair<Int, Int> {
        val clamped = square.coerceIn(1, 100)
        val zeroBased = clamped - 1
        val rowFromBottom = zeroBased / 10
        val colInRow = zeroBased % 10
        val row = 9 - rowFromBottom
        val col = if (rowFromBottom % 2 == 0) colInRow else 9 - colInRow
        return row to col
    }

    /**
     * Kira laluan langkah satu demi satu termasuk lantunan balik jika terlebih 100.
     */
    fun calculateStepPath(startPos: Int, steps: Int): List<Int> {
        val path = mutableListOf<Int>()
        var current = startPos
        var dir = 1
        repeat(steps) {
            if (current == 100) dir = -1
            current += dir
            path.add(current)
        }
        return path
    }
}
