package com.muzrc.caturmy.dam

object DamEngine {

    private val allDiagDirs = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)

    fun initialSnapshot(boardSize: Int): DamSnapshot {
        val size = if (boardSize in listOf(8, 10, 12)) boardSize else 8
        val board = MutableList(size) { MutableList<DamPiece?>(size) { null } }
        val rowsPerPlayer = (size / 2) - 1 // 8->3 (12 buah), 10->4 (20 buah), 12->5 (30 buah)

        for (r in 0 until rowsPerPlayer) {
            for (c in 0 until size) {
                if ((r + c) % 2 == 1) {
                    board[r][c] = DamPiece(DamColor.BLACK, isKing = false)
                }
            }
        }

        for (r in (size - rowsPerPlayer) until size) {
            for (c in 0 until size) {
                if ((r + c) % 2 == 1) {
                    board[r][c] = DamPiece(DamColor.RED, isKing = false)
                }
            }
        }

        return DamSnapshot(
            boardSize = size,
            board = board.map { it.toList() },
            turn = DamColor.RED,
            lockedJumpSquare = null,
            lastMove = null,
            capturedByRed = 0,
            capturedByBlack = 0,
            moveCount = 0,
            noProgressMoves = 0,
            status = DamStatus.PLAYING
        )
    }

    /**
     * Senarai semua langkah sah bagi giliran semasa (hukum WAJIB MAKAN aktif).
     */
    fun getAllLegalMoves(state: DamSnapshot, flyingKing: Boolean): List<DamMove> {
        if (state.status.isGameOver()) return emptyList()

        // Jika sedang dalam rantaian makan berantai, hanya buah yang terkunci boleh terus makan
        state.lockedJumpSquare?.let { lockedSq ->
            val piece = state.board[lockedSq.row][lockedSq.col]
            if (piece != null && piece.color == state.turn) {
                return getCapturesForSquare(state.board, state.boardSize, lockedSq, piece, flyingKing)
            }
            return emptyList()
        }

        val allCaptures = mutableListOf<DamMove>()
        val allNormal = mutableListOf<DamMove>()

        for (r in 0 until state.boardSize) {
            for (c in 0 until state.boardSize) {
                val piece = state.board[r][c]
                if (piece != null && piece.color == state.turn) {
                    val sq = DamSquare(r, c)
                    val caps = getCapturesForSquare(state.board, state.boardSize, sq, piece, flyingKing)
                    if (caps.isNotEmpty()) {
                        allCaptures.addAll(caps)
                    } else if (allCaptures.isEmpty()) {
                        allNormal.addAll(getNormalMovesForSquare(state.board, state.boardSize, sq, piece, flyingKing))
                    }
                }
            }
        }

        // Hukum Wajib Makan: jika ada peluang makan, langkah biasa tidak dibenarkan
        return if (allCaptures.isNotEmpty()) allCaptures else allNormal
    }

    fun getLegalMovesForSquare(state: DamSnapshot, from: DamSquare, flyingKing: Boolean): List<DamMove> {
        return getAllLegalMoves(state, flyingKing).filter { it.from == from }
    }

    fun hasMandatoryCapture(state: DamSnapshot, flyingKing: Boolean): Boolean {
        return getAllLegalMoves(state, flyingKing).any { it.isCapture }
    }

    fun applyMove(
        state: DamSnapshot,
        move: DamMove,
        flyingKing: Boolean
    ): Pair<DamSnapshot, Boolean> { // Pair(nextSnapshot, promotedToKing)
        val size = state.boardSize
        val nextBoard = state.board.map { it.toMutableList() }.toMutableList()
        val movingPiece = nextBoard[move.from.row][move.from.col] ?: return state to false

        nextBoard[move.from.row][move.from.col] = null
        move.capturedSquare?.let { capSq ->
            nextBoard[capSq.row][capSq.col] = null
        }

        val reachedBackRank = (movingPiece.color == DamColor.RED && move.to.row == 0) ||
            (movingPiece.color == DamColor.BLACK && move.to.row == size - 1)
        val promoted = !movingPiece.isKing && reachedBackRank
        val finalPiece = if (promoted) movingPiece.copy(isKing = true) else movingPiece
        nextBoard[move.to.row][move.to.col] = finalPiece

        val immutableBoard = nextBoard.map { it.toList() }
        val nextCapRed = state.capturedByRed + if (move.isCapture && state.turn == DamColor.RED) 1 else 0
        val nextCapBlack = state.capturedByBlack + if (move.isCapture && state.turn == DamColor.BLACK) 1 else 0
        val nextNoProgress = if (move.isCapture || promoted) 0 else state.noProgressMoves + 1

        // Semak makan berantai (hanya jika tidak baru naik Haji pada langkah ini)
        if (move.isCapture && !promoted) {
            val followUpCaps = getCapturesForSquare(immutableBoard, size, move.to, finalPiece, flyingKing)
            if (followUpCaps.isNotEmpty()) {
                val chainSnap = state.copy(
                    board = immutableBoard,
                    turn = state.turn,
                    lockedJumpSquare = move.to,
                    lastMove = move,
                    capturedByRed = nextCapRed,
                    capturedByBlack = nextCapBlack,
                    moveCount = state.moveCount + 1,
                    noProgressMoves = 0,
                    status = DamStatus.PLAYING
                )
                return chainSnap to false
            }
        }

        // Tukar giliran ke pihak lawan
        val nextTurn = state.turn.opposite()
        val candidateNext = state.copy(
            board = immutableBoard,
            turn = nextTurn,
            lockedJumpSquare = null,
            lastMove = move,
            capturedByRed = nextCapRed,
            capturedByBlack = nextCapBlack,
            moveCount = state.moveCount + 1,
            noProgressMoves = nextNoProgress,
            status = DamStatus.PLAYING
        )

        val opponentMoves = getAllLegalMoves(candidateNext, flyingKing)
        val nextStatus = when {
            opponentMoves.isEmpty() -> {
                if (state.turn == DamColor.RED) DamStatus.RED_WINS else DamStatus.BLACK_WINS
            }
            nextNoProgress >= 60 -> DamStatus.DRAW_NO_PROGRESS
            else -> DamStatus.PLAYING
        }

        return candidateNext.copy(status = nextStatus) to promoted
    }

    private fun getCapturesForSquare(
        board: List<List<DamPiece?>>,
        size: Int,
        from: DamSquare,
        piece: DamPiece,
        flyingKing: Boolean
    ): List<DamMove> {
        val moves = mutableListOf<DamMove>()

        if (!piece.isKing) {
            // Buah biasa: makan serong ke hadapan
            val forwardDr = if (piece.color == DamColor.RED) -1 else 1
            for (dc in listOf(-1, 1)) {
                val mid = DamSquare(from.row + forwardDr, from.col + dc)
                val land = DamSquare(from.row + forwardDr * 2, from.col + dc * 2)
                if (land.isValid(size)) {
                    val midPiece = board[mid.row][mid.col]
                    if (midPiece != null && midPiece.color != piece.color && board[land.row][land.col] == null) {
                        moves.add(DamMove(from = from, to = land, capturedSquare = mid))
                    }
                }
            }
        } else if (!flyingKing) {
            // Haji 1 Petak: makan serong 4 arah (jarak lompat 2 petak)
            for ((dr, dc) in allDiagDirs) {
                val mid = DamSquare(from.row + dr, from.col + dc)
                val land = DamSquare(from.row + dr * 2, from.col + dc * 2)
                if (land.isValid(size)) {
                    val midPiece = board[mid.row][mid.col]
                    if (midPiece != null && midPiece.color != piece.color && board[land.row][land.col] == null) {
                        moves.add(DamMove(from = from, to = land, capturedSquare = mid))
                    }
                }
            }
        } else {
            // Haji Terbang / Meluncur Jauh (gaya Dam Haji Malaysia)
            for ((dr, dc) in allDiagDirs) {
                var r = from.row + dr
                var c = from.col + dc
                var enemySq: DamSquare? = null

                while (r in 0 until size && c in 0 until size) {
                    val p = board[r][c]
                    if (enemySq == null) {
                        if (p == null) {
                            r += dr
                            c += dc
                        } else if (p.color != piece.color) {
                            enemySq = DamSquare(r, c)
                            r += dr
                            c += dc
                        } else {
                            break // Disekat buah sendiri
                        }
                    } else {
                        if (p == null) {
                            moves.add(DamMove(from = from, to = DamSquare(r, c), capturedSquare = enemySq))
                            r += dr
                            c += dc
                        } else {
                            break // Disekat buah kedua
                        }
                    }
                }
            }
        }

        return moves
    }

    private fun getNormalMovesForSquare(
        board: List<List<DamPiece?>>,
        size: Int,
        from: DamSquare,
        piece: DamPiece,
        flyingKing: Boolean
    ): List<DamMove> {
        val moves = mutableListOf<DamMove>()

        if (!piece.isKing) {
            val forwardDr = if (piece.color == DamColor.RED) -1 else 1
            for (dc in listOf(-1, 1)) {
                val to = DamSquare(from.row + forwardDr, from.col + dc)
                if (to.isValid(size) && board[to.row][to.col] == null) {
                    moves.add(DamMove(from = from, to = to))
                }
            }
        } else if (!flyingKing) {
            for ((dr, dc) in allDiagDirs) {
                val to = DamSquare(from.row + dr, from.col + dc)
                if (to.isValid(size) && board[to.row][to.col] == null) {
                    moves.add(DamMove(from = from, to = to))
                }
            }
        } else {
            for ((dr, dc) in allDiagDirs) {
                var r = from.row + dr
                var c = from.col + dc
                while (r in 0 until size && c in 0 until size && board[r][c] == null) {
                    moves.add(DamMove(from = from, to = DamSquare(r, c)))
                    r += dr
                    c += dc
                }
            }
        }

        return moves
    }

    fun countPieces(board: List<List<DamPiece?>>, color: DamColor): Int {
        var total = 0
        for (row in board) {
            for (p in row) {
                if (p?.color == color) total++
            }
        }
        return total
    }
}
