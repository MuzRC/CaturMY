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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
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
import com.muzrc.caturmy.ui.theme.BoardDarkSquareBottom
import com.muzrc.caturmy.ui.theme.BoardLastMoveDark
import com.muzrc.caturmy.ui.theme.BoardLastMoveLight
import com.muzrc.caturmy.ui.theme.BoardLightSquare
import com.muzrc.caturmy.ui.theme.BoardLightSquareBottom
import com.muzrc.caturmy.ui.theme.BoardSelectedDarkSquare
import com.muzrc.caturmy.ui.theme.BoardSelectedSquare
import com.muzrc.caturmy.ui.theme.CheckHighlight
import com.muzrc.caturmy.ui.theme.CheckHighlightDark
import com.muzrc.caturmy.ui.theme.GlossySilverBorder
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

    val outerShape = RoundedCornerShape(12.dp)
    val innerShape = RoundedCornerShape(6.dp)

    // Bingkai papan glossy gelap dengan kemasan perak halus
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(outerShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF343942),
                        Color(0xFF101216),
                        Color(0xFF22262E)
                    )
                )
            )
            .border(1.5.dp, GlossySilverBorder, outerShape)
            .padding(5.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerShape)
                .border(1.dp, Color(0x66FFFFFF), innerShape)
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

                            val squareBrush = when {
                                isCheckKing -> Brush.radialGradient(
                                    colors = listOf(CheckHighlight, CheckHighlightDark)
                                )
                                isSelected -> Brush.linearGradient(
                                    colors = if (isLight) {
                                        listOf(Color(0xFFDDE7F2), BoardSelectedSquare)
                                    } else {
                                        listOf(Color(0xFF64748B), BoardSelectedDarkSquare)
                                    }
                                )
                                isLastMove -> Brush.linearGradient(
                                    colors = if (isLight) {
                                        listOf(Color(0xFFEAF1FA), BoardLastMoveLight)
                                    } else {
                                        listOf(Color(0xFF3E4A5C), BoardLastMoveDark)
                                    }
                                )
                                isLight -> Brush.linearGradient(
                                    colors = listOf(PureWhite, BoardLightSquare, BoardLightSquareBottom)
                                )
                                else -> Brush.linearGradient(
                                    colors = listOf(Color(0xFF30353E), BoardDarkSquare, BoardDarkSquareBottom)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(squareSize)
                                    .background(squareBrush)
                                    .clickable { onSquareClick(sq) },
                                contentAlignment = Alignment.Center
                            ) {
                                // Lapisan kilauan kaca (glossy sheen) + garisan halus petak
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // Kilauan kaca atas
                                    val glossHeight = size.height * 0.46f
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors = if (isLight) {
                                                listOf(Color(0x66FFFFFF), Color(0x00FFFFFF))
                                            } else {
                                                listOf(Color(0x2AFFFFFF), Color(0x00FFFFFF))
                                            },
                                            startY = 0f,
                                            endY = glossHeight
                                        ),
                                        size = Size(size.width, glossHeight)
                                    )

                                    // Bayang bevel nipis bawah
                                    drawLine(
                                        color = if (isLight) Color(0x1C000000) else Color(0x38000000),
                                        start = Offset(0f, size.height - 0.8f),
                                        end = Offset(size.width, size.height - 0.8f),
                                        strokeWidth = 1.2f
                                    )

                                    // Bingkai terang bila petak dipilih
                                    if (isSelected) {
                                        drawRect(
                                            color = Color(0xDDFFFFFF),
                                            style = Stroke(width = size.minDimension * 0.06f)
                                        )
                                    } else if (isLastMove && !isCheckKing) {
                                        drawRect(
                                            color = if (isLight) Color(0x441E293B) else Color(0x44E2E8F0),
                                            style = Stroke(width = size.minDimension * 0.035f)
                                        )
                                    }
                                }

                                // Koordinat papan
                                if (showCoordinates) {
                                    val coordColor = if (isLight) Color(0xFF2F3540) else Color(0xFFD0D6E0)
                                    if (col == 0) {
                                        Text(
                                            text = "${8 - row}",
                                            color = coordColor,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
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
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(end = 2.dp, bottom = 1.dp)
                                        )
                                    }
                                }

                                // Petunjuk langkah sah berkilat
                                if (isLegalTarget) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val dotFill = if (isLight) Color(0x70111827) else Color(0x88F8FAFC)
                                        val dotRing = if (isLight) Color(0x99FFFFFF) else Color(0x99000000)
                                        if (piece == null) {
                                            drawCircle(
                                                color = dotFill,
                                                radius = size.minDimension * 0.16f
                                            )
                                            drawCircle(
                                                color = dotRing,
                                                radius = size.minDimension * 0.16f,
                                                style = Stroke(width = size.minDimension * 0.03f)
                                            )
                                        } else {
                                            drawCircle(
                                                color = if (isLight) Color(0xAA111827) else Color(0xBBFFFFFF),
                                                radius = size.minDimension * 0.44f,
                                                style = Stroke(width = size.minDimension * 0.085f)
                                            )
                                        }
                                    }
                                }

                                // Buah catur Staunton vektor berkilat
                                if (piece != null) {
                                    val rotation = if (tabletopMode && piece.color == PieceColor.BLACK) 180f else 0f
                                    ChessPieceVector(
                                        piece = piece,
                                        modifier = Modifier
                                            .fillMaxSize(0.86f)
                                            .rotate(rotation)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Kilauan pepenjuru kaca halus merentasi keseluruhan papan
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sheenPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.62f, 0f)
                    lineTo(0f, size.height * 0.62f)
                    close()
                }
                drawPath(
                    path = sheenPath,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0x16FFFFFF),
                            Color(0x04FFFFFF),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.45f, size.height * 0.45f)
                    )
                )
            }
        }
    }
}

@Composable
fun ChessPieceVector(
    piece: ChessPiece,
    modifier: Modifier = Modifier
) {
    val isWhite = piece.color == PieceColor.WHITE

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = (w * 0.044f).coerceAtLeast(1.4f)
        val detailW = (w * 0.028f).coerceAtLeast(1.0f)

        val bodyBrush = if (isWhite) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFF3F6FA),
                    Color(0xFFC9D2DE)
                ),
                start = Offset(w * 0.18f, h * 0.10f),
                end = Offset(w * 0.85f, h * 0.90f)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4B525E),
                    Color(0xFF1D2026),
                    Color(0xFF07080B)
                ),
                start = Offset(w * 0.18f, h * 0.10f),
                end = Offset(w * 0.85f, h * 0.90f)
            )
        }

        val outlineColor = if (isWhite) Color(0xFF111318) else Color(0xFFE6ECF5)
        val detailColor = if (isWhite) Color(0xFF2B313C) else Color(0xFFB8C3D4)
        val glossColor = if (isWhite) Color(0x99FFFFFF) else Color(0x45FFFFFF)
        val shadowColor = Color(0x52000000)

        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val detailStroke = Stroke(width = detailW, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Bayang tapak lembut
        drawOval(
            color = shadowColor,
            topLeft = Offset(w * 0.17f, h * 0.84f),
            size = Size(w * 0.66f, h * 0.11f)
        )

        when (piece.type) {
            PieceType.PAWN -> drawStauntonPawn(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
            PieceType.ROOK -> drawStauntonRook(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
            PieceType.KNIGHT -> drawStauntonKnight(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
            PieceType.BISHOP -> drawStauntonBishop(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
            PieceType.QUEEN -> drawStauntonQueen(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
            PieceType.KING -> drawStauntonKing(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
        }
    }
}

private fun DrawScope.drawSculptedBase(
    w: Float,
    h: Float,
    bodyBrush: Brush,
    outlineColor: Color,
    detailColor: Color,
    glossColor: Color,
    stroke: Stroke,
    detailStroke: Stroke
) {
    // Tapak bawah melengkung kemas
    val lowerBase = Path().apply {
        moveTo(w * 0.18f, h * 0.89f)
        lineTo(w * 0.82f, h * 0.89f)
        cubicTo(w * 0.82f, h * 0.82f, w * 0.77f, h * 0.80f, w * 0.74f, h * 0.80f)
        lineTo(w * 0.26f, h * 0.80f)
        cubicTo(w * 0.23f, h * 0.80f, w * 0.18f, h * 0.82f, w * 0.18f, h * 0.89f)
        close()
    }
    drawPath(lowerBase, bodyBrush, style = Fill)
    drawPath(lowerBase, outlineColor, style = stroke)

    // Garisan kilauan tapak
    drawLine(
        color = glossColor,
        start = Offset(w * 0.25f, h * 0.835f),
        end = Offset(w * 0.56f, h * 0.835f),
        strokeWidth = detailStroke.width * 1.1f,
        cap = StrokeCap.Round
    )

    // Lapisan rim atas tapak
    drawLine(
        color = detailColor,
        start = Offset(w * 0.24f, h * 0.86f),
        end = Offset(w * 0.76f, h * 0.86f),
        strokeWidth = detailStroke.width * 0.9f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawStauntonPawn(
    w: Float,
    h: Float,
    bodyBrush: Brush,
    outlineColor: Color,
    detailColor: Color,
    glossColor: Color,
    stroke: Stroke,
    detailStroke: Stroke
) {
    // Badan melengkung elegan
    val body = Path().apply {
        moveTo(w * 0.27f, h * 0.80f)
        cubicTo(w * 0.30f, h * 0.66f, w * 0.39f, h * 0.57f, w * 0.41f, h * 0.46f)
        lineTo(w * 0.59f, h * 0.46f)
        cubicTo(w * 0.61f, h * 0.57f, w * 0.70f, h * 0.66f, w * 0.73f, h * 0.80f)
        close()
    }
    drawPath(body, bodyBrush, style = Fill)
    drawPath(body, outlineColor, style = stroke)

    // Kolar leher
    drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(w * 0.34f, h * 0.41f),
        size = Size(w * 0.32f, h * 0.07f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(w * 0.34f, h * 0.41f),
        size = Size(w * 0.32f, h * 0.07f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        style = stroke
    )

    // Kepala bulat + kilauan
    val headCenter = Offset(w * 0.50f, h * 0.29f)
    val headRadius = w * 0.145f
    drawCircle(bodyBrush, radius = headRadius, center = headCenter)
    drawCircle(outlineColor, radius = headRadius, center = headCenter, style = stroke)
    drawCircle(
        color = glossColor,
        radius = headRadius * 0.36f,
        center = Offset(w * 0.445f, h * 0.245f)
    )

    // Kilauan batang
    drawLine(
        color = glossColor,
        start = Offset(w * 0.43f, h * 0.52f),
        end = Offset(w * 0.36f, h * 0.74f),
        strokeWidth = detailStroke.width * 1.1f,
        cap = StrokeCap.Round
    )

    drawSculptedBase(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
}

private fun DrawScope.drawStauntonRook(
    w: Float,
    h: Float,
    bodyBrush: Brush,
    outlineColor: Color,
    detailColor: Color,
    glossColor: Color,
    stroke: Stroke,
    detailStroke: Stroke
) {
    val tower = Path().apply {
        moveTo(w * 0.27f, h * 0.80f)
        cubicTo(w * 0.30f, h * 0.68f, w * 0.32f, h * 0.54f, w * 0.33f, h * 0.40f)
        lineTo(w * 0.25f, h * 0.34f)
        lineTo(w * 0.25f, h * 0.17f)
        lineTo(w * 0.37f, h * 0.17f)
        lineTo(w * 0.37f, h * 0.25f)
        lineTo(w * 0.44f, h * 0.25f)
        lineTo(w * 0.44f, h * 0.17f)
        lineTo(w * 0.56f, h * 0.17f)
        lineTo(w * 0.56f, h * 0.25f)
        lineTo(w * 0.63f, h * 0.25f)
        lineTo(w * 0.63f, h * 0.17f)
        lineTo(w * 0.75f, h * 0.17f)
        lineTo(w * 0.75f, h * 0.34f)
        lineTo(w * 0.67f, h * 0.40f)
        cubicTo(w * 0.68f, h * 0.54f, w * 0.70f, h * 0.68f, w * 0.73f, h * 0.80f)
        close()
    }
    drawPath(tower, bodyBrush, style = Fill)
    drawPath(tower, outlineColor, style = stroke)

    // Garisan seni bina kubu
    drawLine(detailColor, Offset(w * 0.27f, h * 0.34f), Offset(w * 0.73f, h * 0.34f), strokeWidth = detailStroke.width)
    drawLine(detailColor, Offset(w * 0.33f, h * 0.40f), Offset(w * 0.67f, h * 0.40f), strokeWidth = detailStroke.width)
    drawLine(detailColor, Offset(w * 0.31f, h * 0.72f), Offset(w * 0.69f, h * 0.72f), strokeWidth = detailStroke.width)

    // Kilauan menegak menara
    drawLine(
        color = glossColor,
        start = Offset(w * 0.39f, h * 0.44f),
        end = Offset(w * 0.36f, h * 0.70f),
        strokeWidth = detailStroke.width * 1.2f,
        cap = StrokeCap.Round
    )

    drawSculptedBase(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
}

private fun DrawScope.drawStauntonKnight(
    w: Float,
    h: Float,
    bodyBrush: Brush,
    outlineColor: Color,
    detailColor: Color,
    glossColor: Color,
    stroke: Stroke,
    detailStroke: Stroke
) {
    val horse = Path().apply {
        moveTo(w * 0.26f, h * 0.80f)
        // Dada kuda melengkung tegap
        cubicTo(w * 0.27f, h * 0.67f, w * 0.35f, h * 0.58f, w * 0.39f, h * 0.48f)
        // Rahang & muncung
        cubicTo(w * 0.34f, h * 0.49f, w * 0.25f, h * 0.52f, w * 0.21f, h * 0.48f)
        cubicTo(w * 0.17f, h * 0.44f, w * 0.19f, h * 0.38f, w * 0.24f, h * 0.34f)
        // Batang hidung naik ke dahi
        cubicTo(w * 0.30f, h * 0.28f, w * 0.35f, h * 0.22f, w * 0.40f, h * 0.18f)
        // Telinga tajam
        lineTo(w * 0.42f, h * 0.11f)
        lineTo(w * 0.50f, h * 0.17f)
        // Lengkungan tengkuk & surai penuh gaya Staunton
        cubicTo(w * 0.66f, h * 0.20f, w * 0.76f, h * 0.34f, w * 0.76f, h * 0.54f)
        cubicTo(w * 0.76f, h * 0.66f, w * 0.73f, h * 0.74f, w * 0.72f, h * 0.80f)
        close()
    }
    drawPath(horse, bodyBrush, style = Fill)
    drawPath(horse, outlineColor, style = stroke)

    // Lengkungan surai dalam
    val mane = Path().apply {
        moveTo(w * 0.51f, h * 0.23f)
        cubicTo(w * 0.63f, h * 0.28f, w * 0.69f, h * 0.42f, w * 0.67f, h * 0.66f)
    }
    drawPath(mane, detailColor, style = detailStroke)

    // Mata & lubang hidung halus
    drawCircle(outlineColor, radius = w * 0.032f, center = Offset(w * 0.38f, h * 0.30f))
    drawCircle(detailColor, radius = w * 0.018f, center = Offset(w * 0.25f, h * 0.43f))

    // Kilauan dahi kuda
    drawLine(
        color = glossColor,
        start = Offset(w * 0.42f, h * 0.21f),
        end = Offset(w * 0.27f, h * 0.35f),
        strokeWidth = detailStroke.width * 1.1f,
        cap = StrokeCap.Round
    )

    drawSculptedBase(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
}

private fun DrawScope.drawStauntonBishop(
    w: Float,
    h: Float,
    bodyBrush: Brush,
    outlineColor: Color,
    detailColor: Color,
    glossColor: Color,
    stroke: Stroke,
    detailStroke: Stroke
) {
    // Badan ramping
    val body = Path().apply {
        moveTo(w * 0.27f, h * 0.80f)
        cubicTo(w * 0.31f, h * 0.68f, w * 0.37f, h * 0.59f, w * 0.39f, h * 0.50f)
        lineTo(w * 0.61f, h * 0.50f)
        cubicTo(w * 0.63f, h * 0.59f, w * 0.69f, h * 0.68f, w * 0.73f, h * 0.80f)
        close()
    }
    drawPath(body, bodyBrush, style = Fill)
    drawPath(body, outlineColor, style = stroke)

    // Kolar
    drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(w * 0.34f, h * 0.46f),
        size = Size(w * 0.32f, h * 0.06f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
    )
    drawRoundRect(
        color = outlineColor,
        topLeft = Offset(w * 0.34f, h * 0.46f),
        size = Size(w * 0.32f, h * 0.06f),
        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        style = stroke
    )

    // Kepala mitre titisan elegan
    val mitre = Path().apply {
        moveTo(w * 0.50f, h * 0.17f)
        cubicTo(w * 0.68f, h * 0.26f, w * 0.69f, h * 0.40f, w * 0.60f, h * 0.46f)
        lineTo(w * 0.40f, h * 0.46f)
        cubicTo(w * 0.31f, h * 0.40f, w * 0.32f, h * 0.26f, w * 0.50f, h * 0.17f)
        close()
    }
    drawPath(mitre, bodyBrush, style = Fill)
    drawPath(mitre, outlineColor, style = stroke)

    // Hujung bulat atas
    val tipCenter = Offset(w * 0.50f, h * 0.135f)
    drawCircle(bodyBrush, radius = w * 0.052f, center = tipCenter)
    drawCircle(outlineColor, radius = w * 0.052f, center = tipCenter, style = stroke)

    // Belahan klasik mitre
    drawLine(
        color = detailColor,
        start = Offset(w * 0.45f, h * 0.27f),
        end = Offset(w * 0.59f, h * 0.39f),
        strokeWidth = detailStroke.width * 1.25f,
        cap = StrokeCap.Round
    )

    // Kilauan mitre
    drawLine(
        color = glossColor,
        start = Offset(w * 0.43f, h * 0.24f),
        end = Offset(w * 0.39f, h * 0.38f),
        strokeWidth = detailStroke.width * 1.1f,
        cap = StrokeCap.Round
    )

    drawSculptedBase(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
}

private fun DrawScope.drawStauntonQueen(
    w: Float,
    h: Float,
    bodyBrush: Brush,
    outlineColor: Color,
    detailColor: Color,
    glossColor: Color,
    stroke: Stroke,
    detailStroke: Stroke
) {
    // Mahkota 5 penjuru Ratu
    val crown = Path().apply {
        moveTo(w * 0.26f, h * 0.80f)
        cubicTo(w * 0.29f, h * 0.66f, w * 0.31f, h * 0.56f, w * 0.28f, h * 0.49f)
        lineTo(w * 0.17f, h * 0.29f)
        lineTo(w * 0.33f, h * 0.43f)
        lineTo(w * 0.34f, h * 0.22f)
        lineTo(w * 0.45f, h * 0.41f)
        lineTo(w * 0.50f, h * 0.19f)
        lineTo(w * 0.55f, h * 0.41f)
        lineTo(w * 0.66f, h * 0.22f)
        lineTo(w * 0.67f, h * 0.43f)
        lineTo(w * 0.83f, h * 0.29f)
        lineTo(w * 0.72f, h * 0.49f)
        cubicTo(w * 0.69f, h * 0.56f, w * 0.71f, h * 0.66f, w * 0.74f, h * 0.80f)
        close()
    }
    drawPath(crown, bodyBrush, style = Fill)
    drawPath(crown, outlineColor, style = stroke)

    // 5 mutiara hujung mahkota
    val pearls = listOf(
        Offset(w * 0.17f, h * 0.26f),
        Offset(w * 0.34f, h * 0.19f),
        Offset(w * 0.50f, h * 0.155f),
        Offset(w * 0.66f, h * 0.19f),
        Offset(w * 0.83f, h * 0.26f)
    )
    pearls.forEach { pt ->
        drawCircle(bodyBrush, radius = w * 0.044f, center = pt)
        drawCircle(outlineColor, radius = w * 0.044f, center = pt, style = stroke)
    }

    // Lingkaran pinggang diraja
    drawLine(detailColor, Offset(w * 0.30f, h * 0.54f), Offset(w * 0.70f, h * 0.54f), strokeWidth = detailStroke.width)
    drawLine(detailColor, Offset(w * 0.29f, h * 0.66f), Offset(w * 0.71f, h * 0.66f), strokeWidth = detailStroke.width)

    // Kilauan mahkota
    drawLine(
        color = glossColor,
        start = Offset(w * 0.37f, h * 0.58f),
        end = Offset(w * 0.35f, h * 0.74f),
        strokeWidth = detailStroke.width * 1.15f,
        cap = StrokeCap.Round
    )

    drawSculptedBase(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
}

private fun DrawScope.drawStauntonKing(
    w: Float,
    h: Float,
    bodyBrush: Brush,
    outlineColor: Color,
    detailColor: Color,
    glossColor: Color,
    stroke: Stroke,
    detailStroke: Stroke
) {
    // Salib diraja atas
    val crossW = (stroke.width * 1.25f)
    drawLine(
        color = outlineColor,
        start = Offset(w * 0.50f, h * 0.08f),
        end = Offset(w * 0.50f, h * 0.26f),
        strokeWidth = crossW,
        cap = StrokeCap.Round
    )
    drawLine(
        color = outlineColor,
        start = Offset(w * 0.41f, h * 0.145f),
        end = Offset(w * 0.59f, h * 0.145f),
        strokeWidth = crossW,
        cap = StrokeCap.Round
    )

    // Mahkota lengkung Raja
    val body = Path().apply {
        moveTo(w * 0.26f, h * 0.80f)
        cubicTo(w * 0.28f, h * 0.66f, w * 0.30f, h * 0.56f, w * 0.26f, h * 0.48f)
        cubicTo(w * 0.18f, h * 0.38f, w * 0.23f, h * 0.26f, w * 0.38f, h * 0.27f)
        cubicTo(w * 0.44f, h * 0.27f, w * 0.47f, h * 0.23f, w * 0.50f, h * 0.23f)
        cubicTo(w * 0.53f, h * 0.23f, w * 0.56f, h * 0.27f, w * 0.62f, h * 0.27f)
        cubicTo(w * 0.77f, h * 0.26f, w * 0.82f, h * 0.38f, w * 0.74f, h * 0.48f)
        cubicTo(w * 0.70f, h * 0.56f, w * 0.72f, h * 0.66f, w * 0.74f, h * 0.80f)
        close()
    }
    drawPath(body, bodyBrush, style = Fill)
    drawPath(body, outlineColor, style = stroke)

    // Garisan tengah mahkota & jalur pinggang
    drawLine(detailColor, Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.52f), strokeWidth = detailStroke.width)
    drawLine(detailColor, Offset(w * 0.29f, h * 0.54f), Offset(w * 0.71f, h * 0.54f), strokeWidth = detailStroke.width)
    drawLine(detailColor, Offset(w * 0.29f, h * 0.66f), Offset(w * 0.71f, h * 0.66f), strokeWidth = detailStroke.width)

    // Kilauan mahkota Raja
    drawLine(
        color = glossColor,
        start = Offset(w * 0.31f, h * 0.33f),
        end = Offset(w * 0.33f, h * 0.46f),
        strokeWidth = detailStroke.width * 1.15f,
        cap = StrokeCap.Round
    )

    drawSculptedBase(w, h, bodyBrush, outlineColor, detailColor, glossColor, stroke, detailStroke)
}
