package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom vector rendering of the official "REUSE" brand wordmark logo
 * matching the user's reference image:
 * - Warm off-white background (#F9F9F6)
 * - Bold geometric uppercase "R", "E", "U", "S", "E" in dark charcoal navy (#1F2933)
 * - The right stem of "U" transitions seamlessly into an organic emerald-green leaf swoosh
 *   curving up and over toward the top of "S".
 */
@Composable
fun ReUseBrandLogo(
    modifier: Modifier = Modifier,
    width: Dp = 220.dp,
    height: Dp = 74.dp,
    showCardContainer: Boolean = true
) {
    val containerModifier = if (showCardContainer) {
        modifier
            .width(width)
            .height(height)
            .shadow(4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFF9F9F6))
            .border(1.dp, Color(0xFFEAEAE4), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    } else {
        modifier
            .width(width)
            .height(height)
    }

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val darkNavy = Color(0xFF1F2B37)
            val strokeW = h * 0.145f

            // Baseline and top for standard letters R, E, S, E
            val topY = h * 0.30f
            val bottomY = h * 0.80f
            val midY = (topY + bottomY) / 2f
            val letterH = bottomY - topY

            // --- 1. Letter 'R' (x: 0.04w .. 0.19w) ---
            val rLeft = w * 0.04f
            val rRight = w * 0.185f
            val rPath = Path().apply {
                moveTo(rLeft, bottomY)
                lineTo(rLeft, topY)
                lineTo(rRight - strokeW * 0.5f, topY)
                cubicTo(
                    rRight + strokeW * 0.4f, topY,
                    rRight + strokeW * 0.4f, midY,
                    rRight - strokeW * 0.5f, midY
                )
                lineTo(rLeft, midY)
                moveTo(rLeft + (rRight - rLeft) * 0.48f, midY)
                lineTo(rRight + strokeW * 0.15f, bottomY)
            }
            drawPath(
                path = rPath,
                color = darkNavy,
                style = Stroke(width = strokeW, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
            )

            // --- 2. First Letter 'E' (x: 0.24w .. 0.37w) ---
            val e1Left = w * 0.245f
            val e1Right = w * 0.375f
            val e1Path = Path().apply {
                moveTo(e1Right, topY)
                lineTo(e1Left, topY)
                lineTo(e1Left, bottomY)
                lineTo(e1Right, bottomY)
                moveTo(e1Left, midY)
                lineTo(e1Right - (e1Right - e1Left) * 0.12f, midY)
            }
            drawPath(
                path = e1Path,
                color = darkNavy,
                style = Stroke(width = strokeW, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
            )

            // --- 3. Center Stylized 'U' with Top Serif & Green Leaf Swoosh ---
            val uTopSerifX = w * 0.395f
            val uLeftStemX = w * 0.435f
            val uRightStemX = w * 0.495f
            val uTopY = h * 0.25f
            val uBottomY = h * 0.82f

            // Dark Navy part of 'U' (top-left serif, left vertical stem, bottom curve, lower right stem)
            val uNavyPath = Path().apply {
                moveTo(uTopSerifX, uTopY)
                lineTo(uLeftStemX, uTopY)
                lineTo(uLeftStemX, uBottomY - letterH * 0.28f)
                cubicTo(
                    uLeftStemX, uBottomY + letterH * 0.05f,
                    uRightStemX, uBottomY + letterH * 0.05f,
                    uRightStemX, uBottomY - letterH * 0.28f
                )
                lineTo(uRightStemX, midY + letterH * 0.04f)
            }
            drawPath(
                path = uNavyPath,
                color = darkNavy,
                style = Stroke(width = strokeW, cap = StrokeCap.Butt, join = StrokeJoin.Round)
            )

            // Emerald Green Leaf Swoosh rising from the right stem of 'U' up over 'S'
            val leafBrush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF1F5E4B),
                    Color(0xFF2E9E6B),
                    Color(0xFF5CE08A)
                ),
                start = Offset(uRightStemX, midY),
                end = Offset(w * 0.72f, h * 0.14f)
            )

            // Stem transition into leaf
            val swooshStemPath = Path().apply {
                moveTo(uRightStemX, midY + letterH * 0.08f)
                cubicTo(
                    uRightStemX, topY - letterH * 0.05f,
                    w * 0.55f, topY - letterH * 0.08f,
                    w * 0.62f, topY - letterH * 0.18f
                )
            }
            drawPath(
                path = swooshStemPath,
                brush = leafBrush,
                style = Stroke(width = strokeW * 0.92f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Filled organic leaf blade at the tip of the swoosh (reaching toward top of 'S')
            val leafBladePath = Path().apply {
                moveTo(w * 0.56f, topY - letterH * 0.04f)
                cubicTo(
                    w * 0.61f, h * 0.13f,
                    w * 0.68f, h * 0.11f,
                    w * 0.735f, h * 0.18f
                )
                cubicTo(
                    w * 0.685f, h * 0.28f,
                    w * 0.62f, h * 0.31f,
                    w * 0.56f, topY - letterH * 0.04f
                )
                close()
            }
            drawPath(
                path = leafBladePath,
                brush = leafBrush
            )

            // --- 4. Letter 'S' (x: 0.63w .. 0.77w) ---
            val sLeft = w * 0.635f
            val sRight = w * 0.775f
            val sCenterX = (sLeft + sRight) / 2f
            val sPath = Path().apply {
                moveTo(sRight, topY + letterH * 0.16f)
                cubicTo(
                    sRight - (sRight - sLeft) * 0.1f, topY - letterH * 0.06f,
                    sLeft, topY - letterH * 0.04f,
                    sLeft, topY + letterH * 0.22f
                )
                cubicTo(
                    sLeft, midY - letterH * 0.02f,
                    sRight, midY - letterH * 0.02f,
                    sRight, bottomY - letterH * 0.22f
                )
                cubicTo(
                    sRight, bottomY + letterH * 0.05f,
                    sLeft + (sRight - sLeft) * 0.08f, bottomY + letterH * 0.05f,
                    sLeft, bottomY - letterH * 0.16f
                )
            }
            drawPath(
                path = sPath,
                color = darkNavy,
                style = Stroke(width = strokeW, cap = StrokeCap.Butt, join = StrokeJoin.Round)
            )

            // --- 5. Second Letter 'E' (x: 0.83w .. 0.96w) ---
            val e2Left = w * 0.83f
            val e2Right = w * 0.96f
            val e2Path = Path().apply {
                moveTo(e2Right, topY)
                lineTo(e2Left, topY)
                lineTo(e2Left, bottomY)
                lineTo(e2Right, bottomY)
                moveTo(e2Left, midY)
                lineTo(e2Right - (e2Right - e2Left) * 0.12f, midY)
            }
            drawPath(
                path = e2Path,
                color = darkNavy,
                style = Stroke(width = strokeW, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
            )
        }
    }
}
