package com.muzrc.caturmy.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.chess.ChessEngine
import com.muzrc.caturmy.chess.ChessMove
import com.muzrc.caturmy.chess.ChessPiece
import com.muzrc.caturmy.chess.ChessSnapshot
import com.muzrc.caturmy.chess.GameStatus
import com.muzrc.caturmy.chess.PieceColor
import com.muzrc.caturmy.chess.PieceType
import com.muzrc.caturmy.chess.Square
import com.muzrc.caturmy.ui.theme.BoardDarkSquare
import com.muzrc.caturmy.ui.theme.BoardLastMoveDark
import com.muzrc.caturmy.ui.theme.BoardLastMoveLight
import com.muzrc.caturmy.ui.theme.BoardLightSquare
import com.muzrc.caturmy.ui.theme.BoardSelectedSquare
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CheckHighlight
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite

@Composable
fun ChessBoardView(
    snapshot: ChessSnapshot,
    selectedSquare: Square?,
    legalMoves: List<ChessMove>,
    tabletopMode: Boolean,
    showLegalHints: Boolean,
    showCoordinates: Boolean,
    onSquareClick: (Square) -> Unit,
    modifier: Modifier = Modifier
) {
    val legalTargets = legalMoves.map { it.to }.toSet()
    val kingInCheckSquare = if (snapshot.status == GameStatus.CHECK ||
        snapshot.status == GameStatus.CHECKMATE_WHITE_WINS ||
        snapshot.status == GameStatus.CHECKMATE_BLACK_WINS
    ) {
        ChessEngine.findKing(snapshot.board, snapshot.turn)
    } else {
        null
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .border(2.dp, BorderGray)
            .background(PureBlack)
    ) {
        val squareSize = maxWidth / 8

        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0..7) {
                Row(modifier = Modifier.weight(1f)) {
                    for (col in 0..7) {
                        val sq = Square(row, col)
                        val isLight = (row + col) % 2 == 0
                        val isSelected = selectedSquare == sq
                        val isLastMove = snapshot.lastMove?.from == sq || snapshot.lastMove?.to == sq
                        val isLegalTarget = showLegalHints && legalTargets.contains(sq)
                        val isCheckKing = kingInCheckSquare == sq
                        val piece = snapshot.board[row][col]

                        val bgColor = when {
                            isCheckKing -> CheckHighlight
                            isSelected -> BoardSelectedSquare
                            isLastMove -> if (isLight) BoardLastMoveLight else BoardLastMoveDark
                            isLight -> BoardLightSquare
                            else -> BoardDarkSquare
                        }

                        Box(
                            modifier = Modifier
                                .size(squareSize)
                                .background(bgColor)
                                .clickable { onSquareClick(sq) },
                            contentAlignment = Alignment.Center
                        ) {
                            // Koordinat papan
                            if (showCoordinates) {
                                val coordColor = if (isLight) Color(0xFF444444) else Color(0xFFBBBBBB)
                                if (col == 0) {
                                    Text(
                                        text = "${8 - row}",
                                        color = coordColor,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 2.dp, top = 1.dp)
                                    )
                                }
                                if (row == 7) {
                                    Text(
                                        text = "${'a' + col}",
                                        color = coordColor,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 2.dp, bottom = 1.dp)
                                    )
                                }
                            }

                            // Petunjuk langkah sah (titik kosong atau bulatan makan buah)
                            if (isLegalTarget) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val hintColor = if (isLight) Color(0x66000000) else Color(0x77FFFFFF)
                                    if (piece == null) {
                                        drawCircle(
                                            color = hintColor,
                                            radius = size.minDimension * 0.16f
                                        )
                                    } else {
                                        drawCircle(
                                            color = hintColor,
                                            radius = size.minDimension * 0.44f,
                                            style = Stroke(width = size.minDimension * 0.08f)
                                        )
                                    }
                                }
                            }

                            // Buah catur vektor tajam
                            if (piece != null) {
                                val rotation = if (tabletopMode && piece.color == PieceColor.BLACK) 180f else 0f
                                ChessPieceVector(
                                    piece = piece,
                                    modifier = Modifier
                                        .fillMaxSize(0.82f)
                                        .rotate(rotation)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChessPieceVector(
    piece: ChessPiece,
    modifier: Modifier = Modifier
) {
    val fillColor = if (piece.color == PieceColor.WHITE) PureWhite else Color(0xFF121212)
    val strokeColor = if (piece.color == PieceColor.WHITE) PureBlack else PureWhite

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = (w * 0.055f).coerceAtLeast(1.6f)
        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (piece.type) {
            PieceType.PAWN -> drawPawn(w, h, fillColor, strokeColor, stroke)
            PieceType.ROOK -> drawRook(w, h, fillColor, strokeColor, stroke)
            PieceType.KNIGHT -> drawKnight(w, h, fillColor, strokeColor, stroke)
            PieceType.BISHOP -> drawBishop(w, h, fillColor, strokeColor, stroke)
            PieceType.QUEEN -> drawQueen(w, h, fillColor, strokeColor, stroke)
            PieceType.KING -> drawKing(w, h, fillColor, strokeColor, stroke)
        }
    }
}

private fun DrawScope.drawBase(w: Float, h: Float, fill: Color, strokeColor: Color, stroke: Stroke) {
    val basePath = Path().apply {
        moveTo(w * 0.20f, h * 0.88f)
        lineTo(w * 0.80f, h * 0.88f)
        lineTo(w * 0.76f, h * 0.78f)
        lineTo(w * 0.24f, h * 0.78f)
        close()
    }
    drawPath(basePath, fill, style = Fill)
    drawPath(basePath, strokeColor, style = stroke)
}

private fun DrawScope.drawPawn(w: Float, h: Float, fill: Color, strokeColor: Color, stroke: Stroke) {
    val body = Path().apply {
        moveTo(w * 0.30f, h * 0.78f)
        lineTo(w * 0.42f, h * 0.48f)
        lineTo(w * 0.58f, h * 0.48f)
        lineTo(w * 0.70f, h * 0.78f)
        close()
    }
    drawPath(body, fill, style = Fill)
    drawPath(body, strokeColor, style = stroke)
    drawCircle(fill, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.33f))
    drawCircle(strokeColor, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.33f), style = stroke)
    drawBase(w, h, fill, strokeColor, stroke)
}

private fun DrawScope.drawRook(w: Float, h: Float, fill: Color, strokeColor: Color, stroke: Stroke) {
    val tower = Path().apply {
        moveTo(w * 0.28f, h * 0.78f)
        lineTo(w * 0.32f, h * 0.38f)
        lineTo(w * 0.25f, h * 0.38f)
        lineTo(w * 0.25f, h * 0.20f)
        lineTo(w * 0.36f, h * 0.20f)
        lineTo(w * 0.36f, h * 0.28f)
        lineTo(w * 0.44f, h * 0.28f)
        lineTo(w * 0.44f, h * 0.20f)
        lineTo(w * 0.56f, h * 0.20f)
        lineTo(w * 0.56f, h * 0.28f)
        lineTo(w * 0.64f, h * 0.28f)
        lineTo(w * 0.64f, h * 0.20f)
        lineTo(w * 0.75f, h * 0.20f)
        lineTo(w * 0.75f, h * 0.38f)
        lineTo(w * 0.68f, h * 0.38f)
        lineTo(w * 0.72f, h * 0.78f)
        close()
    }
    drawPath(tower, fill, style = Fill)
    drawPath(tower, strokeColor, style = stroke)
    drawBase(w, h, fill, strokeColor, stroke)
}

private fun DrawScope.drawKnight(w: Float, h: Float, fill: Color, strokeColor: Color, stroke: Stroke) {
    val horse = Path().apply {
        moveTo(w * 0.28f, h * 0.78f)
        lineTo(w * 0.34f, h * 0.52f)
        lineTo(w * 0.24f, h * 0.46f)
        lineTo(w * 0.26f, h * 0.34f)
        lineTo(w * 0.42f, h * 0.22f)
        lineTo(w * 0.46f, h * 0.14f)
        lineTo(w * 0.56f, h * 0.20f)
        lineTo(w * 0.70f, h * 0.32f)
        lineTo(w * 0.74f, h * 0.56f)
        lineTo(w * 0.68f, h * 0.78f)
        close()
    }
    drawPath(horse, fill, style = Fill)
    drawPath(horse, strokeColor, style = stroke)
    drawCircle(strokeColor, radius = w * 0.035f, center = Offset(w * 0.42f, h * 0.32f))
    drawBase(w, h, fill, strokeColor, stroke)
}

private fun DrawScope.drawBishop(w: Float, h: Float, fill: Color, strokeColor: Color, stroke: Stroke) {
    val mitre = Path().apply {
        moveTo(w * 0.30f, h * 0.78f)
        lineTo(w * 0.38f, h * 0.50f)
        lineTo(w * 0.32f, h * 0.38f)
        lineTo(w * 0.50f, h * 0.18f)
        lineTo(w * 0.68f, h * 0.38f)
        lineTo(w * 0.62f, h * 0.50f)
        lineTo(w * 0.70f, h * 0.78f)
        close()
    }
    drawPath(mitre, fill, style = Fill)
    drawPath(mitre, strokeColor, style = stroke)
    drawCircle(fill, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.14f))
    drawCircle(strokeColor, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.14f), style = stroke)
    drawLine(strokeColor, Offset(w * 0.44f, h * 0.34f), Offset(w * 0.56f, h * 0.46f), strokeWidth = stroke.width)
    drawBase(w, h, fill, strokeColor, stroke)
}

private fun DrawScope.drawQueen(w: Float, h: Float, fill: Color, strokeColor: Color, stroke: Stroke) {
    val crown = Path().apply {
        moveTo(w * 0.28f, h * 0.78f)
        lineTo(w * 0.20f, h * 0.30f)
        lineTo(w * 0.36f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.64f, h * 0.50f)
        lineTo(w * 0.80f, h * 0.30f)
        lineTo(w * 0.72f, h * 0.78f)
        close()
    }
    drawPath(crown, fill, style = Fill)
    drawPath(crown, strokeColor, style = stroke)
    val tips = listOf(Offset(w * 0.20f, h * 0.26f), Offset(w * 0.50f, h * 0.18f), Offset(w * 0.80f, h * 0.26f))
    tips.forEach {
        drawCircle(fill, radius = w * 0.055f, center = it)
        drawCircle(strokeColor, radius = w * 0.055f, center = it, style = stroke)
    }
    drawBase(w, h, fill, strokeColor, stroke)
}

private fun DrawScope.drawKing(w: Float, h: Float, fill: Color, strokeColor: Color, stroke: Stroke) {
    // Salib / Mahkota atas Raja
    drawLine(strokeColor, Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.28f), strokeWidth = stroke.width * 1.4f)
    drawLine(strokeColor, Offset(w * 0.41f, h * 0.17f), Offset(w * 0.59f, h * 0.17f), strokeWidth = stroke.width * 1.4f)

    val body = Path().apply {
        moveTo(w * 0.28f, h * 0.78f)
        lineTo(w * 0.24f, h * 0.42f)
        lineTo(w * 0.38f, h * 0.28f)
        lineTo(w * 0.62f, h * 0.28f)
        lineTo(w * 0.76f, h * 0.42f)
        lineTo(w * 0.72f, h * 0.78f)
        close()
    }
    drawPath(body, fill, style = Fill)
    drawPath(body, strokeColor, style = stroke)
    drawRect(
        color = strokeColor,
        topLeft = Offset(w * 0.33f, h * 0.64f),
        size = Size(w * 0.34f, h * 0.04f)
    )
    drawBase(w, h, fill, strokeColor, stroke)
}
