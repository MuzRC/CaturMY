package com.muzrc.caturmy.chess

import kotlin.math.abs

object ChessEngine {

    fun initialSnapshot(): ChessSnapshot {
        val board = MutableList(8) { MutableList<ChessPiece?>(8) { null } }

        val backRank = listOf(
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        )

        for (c in 0..7) {
            board[0][c] = ChessPiece(backRank[c], PieceColor.BLACK)
            board[1][c] = ChessPiece(PieceType.PAWN, PieceColor.BLACK)
            board[6][c] = ChessPiece(PieceType.PAWN, PieceColor.WHITE)
            board[7][c] = ChessPiece(backRank[c], PieceColor.WHITE)
        }

        return ChessSnapshot(
            board = board.map { it.toList() },
            turn = PieceColor.WHITE,
            castlingRights = CastlingRights(),
            enPassantTarget = null,
            halfMoveClock = 0,
            fullMoveNumber = 1,
            lastMove = null,
            capturedByWhite = emptyList(),
            capturedByBlack = emptyList(),
            moveHistory = emptyList(),
            status = GameStatus.PLAYING
        )
    }

    fun getLegalMovesForSquare(state: ChessSnapshot, from: Square): List<ChessMove> {
        if (state.status.isGameOver()) return emptyList()
        val piece = state.board[from.row][from.col] ?: return emptyList()
        if (piece.color != state.turn) return emptyList()

        val pseudoMoves = generatePseudoLegalMoves(state, from, piece)
        return pseudoMoves.filter { move ->
            val nextBoard = applyMoveToBoard(state.board, move)
            !isKingInCheck(nextBoard, piece.color)
        }
    }

    fun getAllLegalMoves(state: ChessSnapshot, color: PieceColor = state.turn): List<ChessMove> {
        val all = mutableListOf<ChessMove>()
        for (r in 0..7) {
            for (c in 0..7) {
                val p = state.board[r][c]
                if (p != null && p.color == color) {
                    val pseudo = generatePseudoLegalMoves(state, Square(r, c), p)
                    for (m in pseudo) {
                        val nextBoard = applyMoveToBoard(state.board, m)
                        if (!isKingInCheck(nextBoard, color)) {
                            all.add(m)
                        }
                    }
                }
            }
        }
        return all
    }

    fun needsPromotion(move: ChessMove): Boolean {
        return move.piece.type == PieceType.PAWN && (move.to.row == 0 || move.to.row == 7)
    }

    fun applyMove(state: ChessSnapshot, rawMove: ChessMove, promotionChoice: PieceType? = null): ChessSnapshot {
        val finalPromo = if (needsPromotion(rawMove)) (promotionChoice ?: PieceType.QUEEN) else null
        val move = rawMove.copy(promotion = finalPromo)

        val nextBoard = applyMoveToBoard(state.board, move)
        val nextTurn = state.turn.opposite()

        // Update castling rights
        var cr = state.castlingRights
        if (move.piece.type == PieceType.KING) {
            cr = if (move.piece.color == PieceColor.WHITE) {
                cr.copy(whiteKingSide = false, whiteQueenSide = false)
            } else {
                cr.copy(blackKingSide = false, blackQueenSide = false)
            }
        }
        if (move.from == Square(7, 0) || move.to == Square(7, 0)) cr = cr.copy(whiteQueenSide = false)
        if (move.from == Square(7, 7) || move.to == Square(7, 7)) cr = cr.copy(whiteKingSide = false)
        if (move.from == Square(0, 0) || move.to == Square(0, 0)) cr = cr.copy(blackQueenSide = false)
        if (move.from == Square(0, 7) || move.to == Square(0, 7)) cr = cr.copy(blackKingSide = false)

        // Update en passant target
        val nextEnPassant = if (move.piece.type == PieceType.PAWN && abs(move.to.row - move.from.row) == 2) {
            Square((move.from.row + move.to.row) / 2, move.from.col)
        } else {
            null
        }

        val nextHalfMove = if (move.piece.type == PieceType.PAWN || move.captured != null) 0 else state.halfMoveClock + 1
        val nextFullMove = if (state.turn == PieceColor.BLACK) state.fullMoveNumber + 1 else state.fullMoveNumber

        val capWhite = state.capturedByWhite.toMutableList()
        val capBlack = state.capturedByBlack.toMutableList()
        if (move.captured != null) {
            if (state.turn == PieceColor.WHITE) capWhite.add(move.captured)
            else capBlack.add(move.captured)
        }

        val tempState = ChessSnapshot(
            board = nextBoard,
            turn = nextTurn,
            castlingRights = cr,
            enPassantTarget = nextEnPassant,
            halfMoveClock = nextHalfMove,
            fullMoveNumber = nextFullMove,
            lastMove = move,
            capturedByWhite = capWhite.sortedByDescending { it.type.value },
            capturedByBlack = capBlack.sortedByDescending { it.type.value },
            moveHistory = state.moveHistory,
            status = GameStatus.PLAYING
        )

        val opponentInCheck = isKingInCheck(nextBoard, nextTurn)
        val opponentLegalMoves = getAllLegalMoves(tempState, nextTurn)

        val nextStatus = when {
            opponentLegalMoves.isEmpty() && opponentInCheck -> {
                if (state.turn == PieceColor.WHITE) GameStatus.CHECKMATE_WHITE_WINS
                else GameStatus.CHECKMATE_BLACK_WINS
            }
            opponentLegalMoves.isEmpty() -> GameStatus.STALEMATE
            isInsufficientMaterial(nextBoard) -> GameStatus.DRAW_INSUFFICIENT_MATERIAL
            nextHalfMove >= 100 -> GameStatus.DRAW_FIFTY_MOVE
            opponentInCheck -> GameStatus.CHECK
            else -> GameStatus.PLAYING
        }

        val notation = buildNotation(move, opponentInCheck, nextStatus)
        val finalMove = move.copy(notation = notation)

        return tempState.copy(
            lastMove = finalMove,
            moveHistory = state.moveHistory + finalMove,
            status = nextStatus
        )
    }

    private fun buildNotation(move: ChessMove, isCheck: Boolean, status: GameStatus): String {
        val base = when {
            move.isCastlingKingSide -> "O-O"
            move.isCastlingQueenSide -> "O-O-O"
            else -> {
                val sb = StringBuilder()
                if (move.piece.type == PieceType.PAWN) {
                    if (move.captured != null) {
                        sb.append('a' + move.from.col)
                        sb.append("x")
                    }
                    sb.append(move.to.toAlgebraic())
                    if (move.promotion != null) {
                        sb.append("=").append(move.promotion.symbol)
                    }
                } else {
                    sb.append(move.piece.type.symbol)
                    if (move.captured != null) sb.append("x")
                    sb.append(move.to.toAlgebraic())
                }
                sb.toString()
            }
        }
        val suffix = when {
            status == GameStatus.CHECKMATE_WHITE_WINS || status == GameStatus.CHECKMATE_BLACK_WINS -> "#"
            isCheck -> "+"
            else -> ""
        }
        return base + suffix
    }

    private fun applyMoveToBoard(board: List<List<ChessPiece?>>, move: ChessMove): List<List<ChessPiece?>> {
        val next = board.map { it.toMutableList() }.toMutableList()
        val movedPiece = if (move.promotion != null) {
            ChessPiece(move.promotion, move.piece.color)
        } else {
            move.piece
        }

        next[move.from.row][move.from.col] = null
        next[move.to.row][move.to.col] = movedPiece

        if (move.isEnPassant) {
            next[move.from.row][move.to.col] = null
        }

        if (move.isCastlingKingSide) {
            val r = move.from.row
            next[r][5] = next[r][7]
            next[r][7] = null
        } else if (move.isCastlingQueenSide) {
            val r = move.from.row
            next[r][3] = next[r][0]
            next[r][0] = null
        }

        return next.map { it.toList() }
    }

    fun isKingInCheck(board: List<List<ChessPiece?>>, color: PieceColor): Boolean {
        val kingSq = findKing(board, color) ?: return false
        return isSquareAttacked(board, kingSq, color.opposite())
    }

    fun findKing(board: List<List<ChessPiece?>>, color: PieceColor): Square? {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == color && p.type == PieceType.KING) {
                    return Square(r, c)
                }
            }
        }
        return null
    }

    fun isSquareAttacked(board: List<List<ChessPiece?>>, target: Square, byColor: PieceColor): Boolean {
        // Pawn attacks
        val pawnRow = if (byColor == PieceColor.WHITE) target.row + 1 else target.row - 1
        if (pawnRow in 0..7) {
            for (dc in listOf(-1, 1)) {
                val c = target.col + dc
                if (c in 0..7) {
                    val p = board[pawnRow][c]
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }

        // Knight attacks
        val knightOffsets = listOf(
            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
            1 to -2, 1 to 2, 2 to -1, 2 to 1
        )
        for ((dr, dc) in knightOffsets) {
            val r = target.row + dr
            val c = target.col + dc
            if (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = target.row + dr
                val c = target.col + dc
                if (r in 0..7 && c in 0..7) {
                    val p = board[r][c]
                    if (p != null && p.color == byColor && p.type == PieceType.KING) return true
                }
            }
        }

        // Rook / Queen straight lines
        val straightDirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in straightDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) return true
                    break
                }
                r += dr
                c += dc
            }
        }

        // Bishop / Queen diagonals
        val diagDirs = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        for ((dr, dc) in diagDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (r in 0..7 && c in 0..7) {
                val p = board[r][c]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) return true
                    break
                }
                r += dr
                c += dc
            }
        }

        return false
    }

    private fun generatePseudoLegalMoves(
        state: ChessSnapshot,
        from: Square,
        piece: ChessPiece
    ): List<ChessMove> {
        val moves = mutableListOf<ChessMove>()
        val board = state.board

        when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (piece.color == PieceColor.WHITE) -1 else 1
                val startRow = if (piece.color == PieceColor.WHITE) 6 else 1

                val oneStep = Square(from.row + dir, from.col)
                if (oneStep.isValid() && board[oneStep.row][oneStep.col] == null) {
                    moves.add(ChessMove(from, oneStep, piece))
                    val twoStep = Square(from.row + 2 * dir, from.col)
                    if (from.row == startRow && board[twoStep.row][twoStep.col] == null) {
                        moves.add(ChessMove(from, twoStep, piece))
                    }
                }

                for (dc in listOf(-1, 1)) {
                    val capSq = Square(from.row + dir, from.col + dc)
                    if (!capSq.isValid()) continue
                    val targetPiece = board[capSq.row][capSq.col]
                    if (targetPiece != null && targetPiece.color != piece.color) {
                        moves.add(ChessMove(from, capSq, piece, captured = targetPiece))
                    } else if (state.enPassantTarget != null && capSq == state.enPassantTarget) {
                        val epCaptured = board[from.row][capSq.col]
                        if (epCaptured != null && epCaptured.color != piece.color) {
                            moves.add(ChessMove(from, capSq, piece, captured = epCaptured, isEnPassant = true))
                        }
                    }
                }
            }

            PieceType.KNIGHT -> {
                val offsets = listOf(
                    -2 to -1, -2 to 1, -1 to -2, -1 to 2,
                    1 to -2, 1 to 2, 2 to -1, 2 to 1
                )
                for ((dr, dc) in offsets) {
                    val to = Square(from.row + dr, from.col + dc)
                    if (!to.isValid()) continue
                    val target = board[to.row][to.col]
                    if (target == null || target.color != piece.color) {
                        moves.add(ChessMove(from, to, piece, captured = target))
                    }
                }
            }

            PieceType.BISHOP -> addSlidingMoves(board, from, piece, listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1), moves)
            PieceType.ROOK -> addSlidingMoves(board, from, piece, listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1), moves)
            PieceType.QUEEN -> addSlidingMoves(
                board, from, piece,
                listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1, -1 to 0, 1 to 0, 0 to -1, 0 to 1),
                moves
            )

            PieceType.KING -> {
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        if (dr == 0 && dc == 0) continue
                        val to = Square(from.row + dr, from.col + dc)
                        if (!to.isValid()) continue
                        val target = board[to.row][to.col]
                        if (target == null || target.color != piece.color) {
                            moves.add(ChessMove(from, to, piece, captured = target))
                        }
                    }
                }

                // Castling
                val homeRow = if (piece.color == PieceColor.WHITE) 7 else 0
                val enemy = piece.color.opposite()
                if (from == Square(homeRow, 4) && !isSquareAttacked(board, from, enemy)) {
                    val canKingSide = if (piece.color == PieceColor.WHITE) state.castlingRights.whiteKingSide else state.castlingRights.blackKingSide
                    val canQueenSide = if (piece.color == PieceColor.WHITE) state.castlingRights.whiteQueenSide else state.castlingRights.blackQueenSide

                    if (canKingSide &&
                        board[homeRow][5] == null &&
                        board[homeRow][6] == null &&
                        board[homeRow][7]?.type == PieceType.ROOK &&
                        board[homeRow][7]?.color == piece.color &&
                        !isSquareAttacked(board, Square(homeRow, 5), enemy) &&
                        !isSquareAttacked(board, Square(homeRow, 6), enemy)
                    ) {
                        moves.add(ChessMove(from, Square(homeRow, 6), piece, isCastlingKingSide = true))
                    }

                    if (canQueenSide &&
                        board[homeRow][1] == null &&
                        board[homeRow][2] == null &&
                        board[homeRow][3] == null &&
                        board[homeRow][0]?.type == PieceType.ROOK &&
                        board[homeRow][0]?.color == piece.color &&
                        !isSquareAttacked(board, Square(homeRow, 3), enemy) &&
                        !isSquareAttacked(board, Square(homeRow, 2), enemy)
                    ) {
                        moves.add(ChessMove(from, Square(homeRow, 2), piece, isCastlingQueenSide = true))
                    }
                }
            }
        }

        return moves
    }

    private fun addSlidingMoves(
        board: List<List<ChessPiece?>>,
        from: Square,
        piece: ChessPiece,
        dirs: List<Pair<Int, Int>>,
        out: MutableList<ChessMove>
    ) {
        for ((dr, dc) in dirs) {
            var r = from.row + dr
            var c = from.col + dc
            while (r in 0..7 && c in 0..7) {
                val target = board[r][c]
                if (target == null) {
                    out.add(ChessMove(from, Square(r, c), piece))
                } else {
                    if (target.color != piece.color) {
                        out.add(ChessMove(from, Square(r, c), piece, captured = target))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }

    private fun isInsufficientMaterial(board: List<List<ChessPiece?>>): Boolean {
        val pieces = mutableListOf<ChessPiece>()
        for (r in 0..7) {
            for (c in 0..7) {
                board[r][c]?.let { pieces.add(it) }
            }
        }
        if (pieces.size == 2) return true // King vs King
        if (pieces.size == 3) {
            val nonKing = pieces.firstOrNull { it.type != PieceType.KING }
            if (nonKing?.type == PieceType.BISHOP || nonKing?.type == PieceType.KNIGHT) return true
        }
        return false
    }
}
