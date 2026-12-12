package com.aditya.habitgoldsanta.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isUnspecified
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta
import kotlin.random.Random

private const val COLS = 8
private const val ROWS = 8
private const val REVEAL_SHARE = 0.42f

/**
 * Gold foil over [content]. Scratching about 40% of the card reveals everything and calls [onRevealed] once.
 * When [revealed] is already true (a card scratched earlier) the foil is not drawn at all.
 */
@Composable
fun ScratchCard(
    revealed: Boolean,
    onRevealed: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val points = remember { mutableStateListOf<Offset>() }
    val touched = remember { HashSet<Int>() }
    val fired = remember { booleanArrayOf(false) }
    val latestOnRevealed by rememberUpdatedState(onRevealed)
    val foilAlpha by animateFloatAsState(
        targetValue = if (revealed) 0f else 1f,
        animationSpec = tween(450),
        label = "foil",
    )
    val measurer = rememberTextMeasurer()
    val sparkles = remember {
        val rnd = Random(11)
        List(26) { Offset(rnd.nextFloat(), rnd.nextFloat()) }
    }

    Box(modifier.clip(RoundedCornerShape(24.dp))) {
        content()
        if (foilAlpha > 0f) {
            Canvas(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        compositingStrategy = CompositingStrategy.Offscreen
                        alpha = foilAlpha
                    }
                    .pointerInput(revealed) {
                        if (revealed) return@pointerInput
                        fun mark(o: Offset) {
                            val brush = 3 // cells around the finger count as scratched
                            val cx = (o.x / size.width * COLS).toInt()
                            val cy = (o.y / size.height * ROWS).toInt()
                            for (dx in -brush / 2..brush / 2) for (dy in -brush / 2..brush / 2) {
                                val x = (cx + dx).coerceIn(0, COLS - 1)
                                val y = (cy + dy).coerceIn(0, ROWS - 1)
                                touched.add(y * COLS + x)
                            }
                            if (!fired[0] && touched.size >= COLS * ROWS * REVEAL_SHARE) {
                                fired[0] = true
                                latestOnRevealed()
                            }
                        }
                        detectDragGestures(
                            onDragStart = { start ->
                                points.add(Offset.Unspecified)
                                points.add(start)
                                mark(start)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                points.add(change.position)
                                mark(change.position)
                            },
                        )
                    },
            ) {
                // Foil
                drawRect(
                    Brush.linearGradient(
                        listOf(HG.Gold200, HG.Gold400, HG.Gold300, HG.Gold500, HG.Gold300),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                )
                sparkles.forEachIndexed { i, s ->
                    val c = Offset(s.x * size.width, s.y * size.height)
                    val r = (if (i % 3 == 0) 7f else 4f).dp.toPx()
                    drawPath(starPath(c, r, r * 0.4f), Color.White.copy(alpha = 0.55f))
                }
                val label = measurer.measure(
                    AnnotatedString("Scratch here 🎅"),
                    style = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = HG.Gold700),
                )
                drawText(
                    label,
                    topLeft = Offset(
                        (size.width - label.size.width) / 2f,
                        (size.height - label.size.height) / 2f,
                    ),
                )
                // Scratched trail
                val path = Path()
                var newStroke = true
                for (p in points) {
                    if (p.isUnspecified) {
                        newStroke = true
                        continue
                    }
                    if (newStroke) {
                        path.moveTo(p.x, p.y)
                        path.lineTo(p.x + 0.1f, p.y + 0.1f)
                        newStroke = false
                    } else {
                        path.lineTo(p.x, p.y)
                    }
                }
                drawPath(
                    path,
                    color = Color.Black,
                    style = Stroke(width = 46.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    blendMode = BlendMode.Clear,
                )
            }
        }
    }
}
