package com.muzrc.caturmy.chess

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: String, val value: Int) {
    KING("K", 0),
    QUEEN("Q", 9),
    ROOK("R", 5),
    BISHOP("B", 3),
    KNIGHT("N", 3),
    PAWN("", 1)
}

data class ChessPiece(
    val type: PieceType,
    val color: PieceColor
)

data class Square(val row: Int, val col: Int) {
    fun isValid(): Boolean = row in 0..7 && col in 0..7

    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = (8 - row)
        return "$file$rank"
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
)

data class ChessMove(
    val from: Square,
    val to: Square,
    val piece: ChessPiece,
    val captured: ChessPiece? = null,
    val promotion: PieceType? = null,
    val isCastlingKingSide: Boolean = false,
    val isCastlingQueenSide: Boolean = false,
    val isEnPassant: Boolean = false,
    val notation: String = ""
)

enum class GameStatus {
    PLAYING,
    CHECK,
    CHECKMATE_WHITE_WINS,
    CHECKMATE_BLACK_WINS,
    STALEMATE,
    DRAW_INSUFFICIENT_MATERIAL,
    DRAW_FIFTY_MOVE,
    DRAW_AGREEMENT,
    TIMEOUT_WHITE_WINS,
    TIMEOUT_BLACK_WINS,
    RESIGN_WHITE_WINS,
    RESIGN_BLACK_WINS;

    fun isGameOver(): Boolean = this != PLAYING && this != CHECK
}

data class ChessSnapshot(
    val board: List<List<ChessPiece?>>,
    val turn: PieceColor,
    val castlingRights: CastlingRights,
    val enPassantTarget: Square?,
    val halfMoveClock: Int,
    val fullMoveNumber: Int,
    val lastMove: ChessMove?,
    val capturedByWhite: List<ChessPiece>,
    val capturedByBlack: List<ChessPiece>,
    val moveHistory: List<ChessMove>,
    val status: GameStatus
)
