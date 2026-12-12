package com.aditya.habitgoldsanta.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta

/**
 * Champagne-gold quatrefoil trellis that fades into white, like the top of HabitGold's Home.
 * Drawn procedurally (an original take on a classic lattice motif, not the app's asset).
 */
@Composable
fun TrellisBackground(modifier: Modifier = Modifier, fadeTo: Color = HG.White) {
    // Clipped: the lattice starts above its own top edge, and without a clip it bleeds into the demo strip.
    Canvas(modifier.clipToBounds()) {
        val d = 13.dp.toPx()          // lobe radius
        val step = d * 3.4f           // spacing so neighbouring motifs interlock
        val stroke = Stroke(width = 1.4.dp.toPx())
        val brush = Brush.linearGradient(
            listOf(HG.ChampagneDeep, HG.Champagne, Color(0xFFF9E7B6), HG.Champagne, HG.ChampagneDeep),
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        )
        var row = 0
        var cy = -step / 2f
        while (cy < size.height + step) {
            var cx = if (row % 2 == 0) 0f else step / 2f
            while (cx < size.width + step) {
                drawPath(quatrefoil(Offset(cx, cy), d * 0.92f), brush, style = stroke)
                cx += step
            }
            cy += step / 2f
            row++
        }
        // Fade the pattern out towards the content below
        drawRect(
            Brush.verticalGradient(
                0f to fadeTo.copy(alpha = 0.15f),
                0.55f to fadeTo.copy(alpha = 0.75f),
                1f to fadeTo,
            ),
        )
    }
}

private fun quatrefoil(c: Offset, d: Float): Path = Path().apply {
    arcTo(Rect(Offset(c.x + d, c.y), d), -90f, 180f, true)
    arcTo(Rect(Offset(c.x, c.y + d), d), 0f, 180f, false)
    arcTo(Rect(Offset(c.x - d, c.y), d), 90f, 180f, false)
    arcTo(Rect(Offset(c.x, c.y - d), d), 180f, 180f, false)
    close()
}

/** Small gold sprig placed beside section headings. */
@Composable
fun LeafOrnament(modifier: Modifier = Modifier, mirrored: Boolean = false) {
    Canvas(modifier.size(width = 14.dp, height = 12.dp)) {
        val w = size.width
        val h = size.height
        val s = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
        val sx = if (mirrored) -1f else 1f
        fun x(v: Float) = if (mirrored) w - v * w else v * w
        val stem = Path().apply {
            moveTo(x(0.05f), h * 0.85f)
            cubicTo(x(0.35f), h * 0.80f, x(0.65f), h * 0.55f, x(0.95f), h * 0.20f)
        }
        drawPath(stem, HG.LeafGold, style = s)
        rotate(degrees = -35f * sx, pivot = Offset(x(0.45f), h * 0.55f)) {
            drawOval(HG.LeafGold, topLeft = Offset(x(0.45f) - w * 0.13f, h * 0.20f), size = androidx.compose.ui.geometry.Size(w * 0.26f, h * 0.36f), style = s)
        }
        rotate(degrees = 55f * sx, pivot = Offset(x(0.70f), h * 0.45f)) {
            drawOval(HG.LeafGold, topLeft = Offset(x(0.70f) - w * 0.11f, h * 0.45f), size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.30f), style = s)
        }
    }
}

/** HabitGold-style section header: gold sprig, bold title, optional purple action on the right. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    dark: Boolean = false,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LeafOrnament()
        Spacer(Modifier.width(6.dp))
        Text(title, fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = if (dark) HG.White else HG.Ink900)
        Spacer(Modifier.width(6.dp))
        LeafOrnament(mirrored = true)
        Spacer(Modifier.weight(1f))
        if (actionText != null && onAction != null) {
            Text(
                actionText,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                fontFamily = Jakarta,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (dark) HG.Gold300 else HG.Purple600,
            )
        }
    }
}

/** Tiny line chart for the gold price card. */
@Composable
fun Sparkline(points: List<Float>, modifier: Modifier = Modifier, color: Color = HG.Evergreen600) {
    Canvas(modifier) {
        if (points.size < 2) return@Canvas
        val min = points.min()
        val max = points.max()
        val range = (max - min).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (points.size - 1)
        val line = Path()
        val area = Path()
        points.forEachIndexed { i, v ->
            val x = i * stepX
            val y = size.height - (v - min) / range * size.height * 0.85f - size.height * 0.05f
            if (i == 0) {
                line.moveTo(x, y)
                area.moveTo(x, size.height)
                area.lineTo(x, y)
            } else {
                line.lineTo(x, y)
                area.lineTo(x, y)
            }
        }
        area.lineTo(size.width, size.height)
        area.close()
        drawPath(area, Brush.verticalGradient(listOf(color.copy(alpha = 0.22f), Color.Transparent)))
        drawPath(line, color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
    }
}
