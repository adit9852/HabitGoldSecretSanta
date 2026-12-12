package com.aditya.habitgoldsanta.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aditya.habitgoldsanta.ui.theme.HG

/** Outline icons in HabitGold's style (purple strokes), drawn in code so the demo needs no icon library. */
enum class LineIcon { HOME, GIFT, HISTORY, BELL, SUPPORT, USER, CHEVRON, CALENDAR, SHIELD, COIN, USERS, ARROW_UP }

@Composable
fun HgIcon(icon: LineIcon, modifier: Modifier = Modifier, size: Dp = 24.dp, color: Color = HG.Purple600, strokeDp: Float = 1.8f) {
    Canvas(modifier.size(size)) {
        val s = Stroke(width = strokeDp.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = this.size.width
        val h = this.size.height
        when (icon) {
            LineIcon.HOME -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.46f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.86f, h * 0.46f)
                    moveTo(w * 0.24f, h * 0.38f)
                    lineTo(w * 0.24f, h * 0.84f)
                    lineTo(w * 0.76f, h * 0.84f)
                    lineTo(w * 0.76f, h * 0.38f)
                    moveTo(w * 0.42f, h * 0.84f)
                    lineTo(w * 0.42f, h * 0.62f)
                    lineTo(w * 0.58f, h * 0.62f)
                    lineTo(w * 0.58f, h * 0.84f)
                }
                drawPath(p, color, style = s)
            }
            LineIcon.GIFT -> {
                drawRoundRect(color, Offset(w * 0.18f, h * 0.44f), Size(w * 0.64f, h * 0.40f), CornerRadius(3f, 3f), style = s)
                drawRoundRect(color, Offset(w * 0.12f, h * 0.30f), Size(w * 0.76f, h * 0.14f), CornerRadius(3f, 3f), style = s)
                drawLine(color, Offset(w * 0.5f, h * 0.30f), Offset(w * 0.5f, h * 0.84f), s.width, StrokeCap.Round)
                val bow = Path().apply {
                    moveTo(w * 0.5f, h * 0.30f)
                    cubicTo(w * 0.30f, h * 0.06f, w * 0.18f, h * 0.26f, w * 0.5f, h * 0.30f)
                    moveTo(w * 0.5f, h * 0.30f)
                    cubicTo(w * 0.70f, h * 0.06f, w * 0.82f, h * 0.26f, w * 0.5f, h * 0.30f)
                }
                drawPath(bow, color, style = s)
            }
            LineIcon.HISTORY -> {
                drawCircle(color, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.52f), style = s)
                val hands = Path().apply {
                    moveTo(w * 0.5f, h * 0.34f)
                    lineTo(w * 0.5f, h * 0.53f)
                    lineTo(w * 0.63f, h * 0.62f)
                }
                drawPath(hands, color, style = s)
            }
            LineIcon.BELL -> {
                val p = Path().apply {
                    moveTo(w * 0.24f, h * 0.70f)
                    lineTo(w * 0.76f, h * 0.70f)
                    cubicTo(w * 0.68f, h * 0.60f, w * 0.70f, h * 0.52f, w * 0.70f, h * 0.44f)
                    cubicTo(w * 0.70f, h * 0.20f, w * 0.30f, h * 0.20f, w * 0.30f, h * 0.44f)
                    cubicTo(w * 0.30f, h * 0.52f, w * 0.32f, h * 0.60f, w * 0.24f, h * 0.70f)
                    moveTo(w * 0.43f, h * 0.80f)
                    lineTo(w * 0.57f, h * 0.80f)
                }
                drawPath(p, color, style = s)
            }
            LineIcon.SUPPORT -> {
                val p = Path().apply {
                    moveTo(w * 0.22f, h * 0.58f)
                    lineTo(w * 0.22f, h * 0.48f)
                    cubicTo(w * 0.22f, h * 0.14f, w * 0.78f, h * 0.14f, w * 0.78f, h * 0.48f)
                    lineTo(w * 0.78f, h * 0.58f)
                }
                drawPath(p, color, style = s)
                drawRoundRect(color, Offset(w * 0.16f, h * 0.50f), Size(w * 0.14f, h * 0.20f), CornerRadius(4f, 4f), style = s)
                drawRoundRect(color, Offset(w * 0.70f, h * 0.50f), Size(w * 0.14f, h * 0.20f), CornerRadius(4f, 4f), style = s)
                val mic = Path().apply {
                    moveTo(w * 0.77f, h * 0.70f)
                    cubicTo(w * 0.74f, h * 0.82f, w * 0.64f, h * 0.84f, w * 0.54f, h * 0.84f)
                }
                drawPath(mic, color, style = s)
            }
            LineIcon.USER -> {
                drawCircle(color, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.36f), style = s)
                val p = Path().apply {
                    moveTo(w * 0.20f, h * 0.84f)
                    cubicTo(w * 0.24f, h * 0.58f, w * 0.76f, h * 0.58f, w * 0.80f, h * 0.84f)
                }
                drawPath(p, color, style = s)
            }
            LineIcon.USERS -> {
                drawCircle(color, radius = w * 0.13f, center = Offset(w * 0.38f, h * 0.38f), style = s)
                drawCircle(color, radius = w * 0.11f, center = Offset(w * 0.68f, h * 0.34f), style = s)
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.82f)
                    cubicTo(w * 0.18f, h * 0.60f, w * 0.58f, h * 0.60f, w * 0.62f, h * 0.82f)
                    moveTo(w * 0.62f, h * 0.56f)
                    cubicTo(w * 0.76f, h * 0.54f, w * 0.86f, h * 0.62f, w * 0.88f, h * 0.76f)
                }
                drawPath(p, color, style = s)
            }
            LineIcon.CHEVRON -> {
                val p = Path().apply {
                    moveTo(w * 0.40f, h * 0.24f)
                    lineTo(w * 0.64f, h * 0.50f)
                    lineTo(w * 0.40f, h * 0.76f)
                }
                drawPath(p, color, style = s)
            }
            LineIcon.CALENDAR -> {
                drawRoundRect(color, Offset(w * 0.16f, h * 0.22f), Size(w * 0.68f, h * 0.62f), CornerRadius(5f, 5f), style = s)
                drawLine(color, Offset(w * 0.16f, h * 0.40f), Offset(w * 0.84f, h * 0.40f), s.width)
                drawLine(color, Offset(w * 0.34f, h * 0.14f), Offset(w * 0.34f, h * 0.28f), s.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.66f, h * 0.14f), Offset(w * 0.66f, h * 0.28f), s.width, StrokeCap.Round)
                val tick = Path().apply {
                    moveTo(w * 0.38f, h * 0.60f)
                    lineTo(w * 0.47f, h * 0.69f)
                    lineTo(w * 0.63f, h * 0.53f)
                }
                drawPath(tick, color, style = s)
            }
            LineIcon.SHIELD -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.14f)
                    lineTo(w * 0.80f, h * 0.26f)
                    cubicTo(w * 0.80f, h * 0.56f, w * 0.68f, h * 0.76f, w * 0.5f, h * 0.86f)
                    cubicTo(w * 0.32f, h * 0.76f, w * 0.20f, h * 0.56f, w * 0.20f, h * 0.26f)
                    close()
                    moveTo(w * 0.38f, h * 0.50f)
                    lineTo(w * 0.47f, h * 0.59f)
                    lineTo(w * 0.63f, h * 0.43f)
                }
                drawPath(p, color, style = s)
            }
            LineIcon.COIN -> {
                drawCircle(color, radius = w * 0.34f, style = s)
                drawCircle(color, radius = w * 0.22f, style = s)
            }
            LineIcon.ARROW_UP -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.80f)
                    lineTo(w * 0.5f, h * 0.22f)
                    moveTo(w * 0.28f, h * 0.42f)
                    lineTo(w * 0.5f, h * 0.20f)
                    lineTo(w * 0.72f, h * 0.42f)
                }
                drawPath(p, color, style = s)
            }
        }
    }
}

/** Small 3D-ish gold coin used for the "24K Gold Coins" row and reward chips. */
fun DrawScope.drawGoldCoin(center: Offset, radius: Float) {
    drawCircle(HG.Gold700, radius = radius, center = Offset(center.x + radius * 0.06f, center.y + radius * 0.08f))
    drawCircle(
        androidx.compose.ui.graphics.Brush.radialGradient(
            listOf(HG.Gold200, HG.Gold400, HG.Gold500),
            center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
            radius = radius * 1.6f,
        ),
        radius = radius,
        center = center,
    )
    drawCircle(HG.Gold700.copy(alpha = 0.55f), radius = radius * 0.80f, center = center, style = Stroke(radius * 0.06f))
}
