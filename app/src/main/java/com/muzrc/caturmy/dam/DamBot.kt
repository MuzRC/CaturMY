package com.muzrc.caturmy.dam

import com.muzrc.caturmy.bot.BotDifficulty
import kotlin.random.Random

object DamBot {

    fun chooseMove(state: DamSnapshot, flyingKing: Boolean, difficulty: BotDifficulty): DamMove? {
        val legalMoves = DamEngine.getAllLegalMoves(state, flyingKing)
        if (legalMoves.isEmpty()) return null
        if (legalMoves.size == 1) return legalMoves.first()

        if (difficulty == BotDifficulty.EASY && Random.nextFloat() < 0.40f) {
            return legalMoves.random()
        }

        val depth = when (difficulty) {
            BotDifficulty.EASY -> 1
            BotDifficulty.MEDIUM -> 2
            BotDifficulty.HARD -> if (state.boardSize >= 12) 3 else 4
        }

        val botColor = state.turn
        val ordered = legalMoves.shuffled().sortedByDescending { if (it.isCapture) 100 else 0 }

        var bestScore = Int.MIN_VALUE / 2
        val bestMoves = mutableListOf<DamMove>()
        var alpha = Int.MIN_VALUE / 2
        val beta = Int.MAX_VALUE / 2

        for (move in ordered) {
            val (nextSnap, _) = DamEngine.applyMove(state, move, flyingKing)
            val score = minimax(nextSnap, depth - 1, alpha, beta, botColor, flyingKing)
            if (score > bestScore) {
                bestScore = score
                bestMoves.clear()
                bestMoves.add(move)
            } else if (score == bestScore) {
                bestMoves.add(move)
            }
            if (score > alpha) alpha = score
        }

        return bestMoves.randomOrNull() ?: ordered.first()
    }

    private fun minimax(
        state: DamSnapshot,
        depth: Int,
        alphaInit: Int,
        betaInit: Int,
        botColor: DamColor,
        flyingKing: Boolean
    ): Int {
        if (state.status.isGameOver()) {
            return when (state.status) {
                DamStatus.RED_WINS -> if (botColor == DamColor.RED) 50000 + depth else -50000 - depth
                DamStatus.BLACK_WINS -> if (botColor == DamColor.BLACK) 50000 + depth else -50000 - depth
                else -> 0
            }
        }
        if (depth <= 0) {
            return evaluate(state, botColor)
        }

        val moves = DamEngine.getAllLegalMoves(state, flyingKing)
        if (moves.isEmpty()) {
            return if (state.turn == botColor) -50000 - depth else 50000 + depth
        }

        val maximizing = state.turn == botColor
        var alpha = alphaInit
        var beta = betaInit

        if (maximizing) {
            var best = Int.MIN_VALUE / 2
            for (m in moves) {
                val (nextSnap, _) = DamEngine.applyMove(state, m, flyingKing)
                val nextDepth = if (nextSnap.turn == state.turn) depth else depth - 1
                val score = minimax(nextSnap, nextDepth, alpha, beta, botColor, flyingKing)
                if (score > best) best = score
                if (score > alpha) alpha = score
                if (alpha >= beta) break
            }
            return best
        } else {
            var best = Int.MAX_VALUE / 2
            for (m in moves) {
                val (nextSnap, _) = DamEngine.applyMove(state, m, flyingKing)
                val nextDepth = if (nextSnap.turn == state.turn) depth else depth - 1
                val score = minimax(nextSnap, nextDepth, alpha, beta, botColor, flyingKing)
                if (score < best) best = score
                if (score < beta) beta = score
                if (alpha >= beta) break
            }
            return best
        }
    }

    private fun evaluate(state: DamSnapshot, botColor: DamColor): Int {
        var score = 0
        val n = state.boardSize
        val board = state.board

        for (r in 0 until n) {
            for (c in 0 until n) {
                val p = board[r][c] ?: continue
                var value = if (p.isKing) 320 else 100

                // Bonus maju ke barisan hujung untuk buah biasa
                if (!p.isKing) {
                    val progress = if (p.color == DamColor.BLACK) r else (n - 1 - r)
                    value += progress * 8
                }
                // Bonus keselamatan tepi & kawalan tengah
                if (c == 0 || c == n - 1) value += 10
                if (r in (n / 4) until (3 * n / 4) && c in (n / 4) until (3 * n / 4)) value += 12

                if (p.color == botColor) score += value else score -= value
            }
        }
        return score
    }
}
