package com.muzrc.caturmy.chess

import com.muzrc.caturmy.bot.BotDifficulty
import kotlin.random.Random

object ChessBot {

    private fun pieceValue(type: PieceType): Int = when (type) {
        PieceType.PAWN -> 100
        PieceType.KNIGHT -> 320
        PieceType.BISHOP -> 330
        PieceType.ROOK -> 500
        PieceType.QUEEN -> 900
        PieceType.KING -> 20000
    }

    fun chooseMove(state: ChessSnapshot, difficulty: BotDifficulty): ChessMove? {
        val legalMoves = ChessEngine.getAllLegalMoves(state, state.turn)
        if (legalMoves.isEmpty()) return null
        if (legalMoves.size == 1) return legalMoves.first()

        // Tahap Senang: kadang pilih langkah rawak munasabah supaya mesra pemain baru
        if (difficulty == BotDifficulty.EASY && Random.nextFloat() < 0.35f) {
            return legalMoves.random()
        }

        val depth = when (difficulty) {
            BotDifficulty.EASY -> 1
            BotDifficulty.MEDIUM -> 2
            BotDifficulty.HARD -> 3
        }

        val botColor = state.turn
        val ordered = orderMoves(legalMoves).shuffled().sortedByDescending { moveHeuristic(it) }

        var bestScore = Int.MIN_VALUE / 2
        val bestMoves = mutableListOf<ChessMove>()
        var alpha = Int.MIN_VALUE / 2
        val beta = Int.MAX_VALUE / 2

        for (move in ordered) {
            val next = ChessEngine.applyMove(state, move, PieceType.QUEEN)
            val score = -negamax(next, depth - 1, -beta, -alpha, botColor.opposite())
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

    private fun negamax(
        state: ChessSnapshot,
        depth: Int,
        alphaInit: Int,
        beta: Int,
        currentColor: PieceColor
    ): Int {
        if (state.status.isGameOver()) {
            return when (state.status) {
                GameStatus.CHECKMATE_WHITE_WINS -> if (currentColor == PieceColor.WHITE) 100000 + depth else -100000 - depth
                GameStatus.CHECKMATE_BLACK_WINS -> if (currentColor == PieceColor.BLACK) 100000 + depth else -100000 - depth
                else -> 0
            }
        }
        if (depth <= 0) {
            return evaluateBoard(state, currentColor)
        }

        val moves = orderMoves(ChessEngine.getAllLegalMoves(state, currentColor))
        if (moves.isEmpty()) return 0

        var alpha = alphaInit
        var best = Int.MIN_VALUE / 2

        for (move in moves) {
            val next = ChessEngine.applyMove(state, move, PieceType.QUEEN)
            val score = -negamax(next, depth - 1, -beta, -alpha, currentColor.opposite())
            if (score > best) best = score
            if (score > alpha) alpha = score
            if (alpha >= beta) break
        }
        return best
    }

    private fun orderMoves(moves: List<ChessMove>): List<ChessMove> {
        return moves.sortedByDescending { moveHeuristic(it) }
    }

    private fun moveHeuristic(move: ChessMove): Int {
        var score = 0
        if (move.captured != null) {
            score += pieceValue(move.captured.type) * 10 - pieceValue(move.piece.type)
        }
        if (ChessEngine.needsPromotion(move)) score += 800
        if (move.isCastlingKingSide || move.isCastlingQueenSide) score += 60
        if (move.to.row in 3..4 && move.to.col in 3..4) score += 20
        return score
    }

    private fun evaluateBoard(state: ChessSnapshot, perspective: PieceColor): Int {
        var score = 0
        val board = state.board

        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c] ?: continue
                var v = pieceValue(p.type)

                // Bonus kawalan petak tengah & kemajuan pawn
                val centerBonus = if (r in 2..5 && c in 2..5) {
                    if (r in 3..4 && c in 3..4) 24 else 10
                } else 0

                val advanceBonus = when (p.type) {
                    PieceType.PAWN -> if (p.color == PieceColor.WHITE) (6 - r) * 12 else (r - 1) * 12
                    PieceType.KNIGHT, PieceType.BISHOP -> centerBonus
                    else -> centerBonus / 2
                }

                v += advanceBonus
                if (p.color == perspective) score += v else score -= v
            }
        }

        if (state.status == GameStatus.CHECK) {
            score -= 35
        }
        return score
    }
}
