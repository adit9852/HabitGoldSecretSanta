package com.aditya.habitgoldsanta.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// ------------------------------------------------------------------ snow

private class Flake(
    val x: Float,
    val y0: Float,
    val radiusDp: Float,
    val speed: Float,
    val drift: Float,
    val phase: Float,
    val alpha: Float,
)

/** Slow, gentle snowfall. Positions are a pure function of time, so only the draw phase runs each frame. */
@Composable
fun Snowfall(modifier: Modifier = Modifier, count: Int = 70) {
    val flakes = remember(count) {
        val rnd = Random(7)
        List(count) {
            Flake(
                x = rnd.nextFloat(),
                y0 = rnd.nextFloat(),
                radiusDp = 1.2f + rnd.nextFloat() * 2.6f,
                speed = 0.025f + rnd.nextFloat() * 0.05f,
                drift = 0.008f + rnd.nextFloat() * 0.025f,
                phase = rnd.nextFloat() * 6.28f,
                alpha = 0.35f + rnd.nextFloat() * 0.55f,
            )
        }
    }
    var nanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame -> nanos = frame - start }
        }
    }
    Canvas(modifier) {
        val t = nanos / 1_000_000_000f
        flakes.forEach { f ->
            val y = ((f.y0 + t * f.speed) % 1.08f) - 0.04f
            val x = f.x + sin(t * 0.7f + f.phase) * f.drift
            drawCircle(
                color = Color.White.copy(alpha = f.alpha),
                radius = f.radiusDp.dp.toPx(),
                center = Offset(x * size.width, y * size.height),
            )
        }
    }
}

// ------------------------------------------------------------------ night sky: twinkling stars and a moon glow

private class Twinkle(val x: Float, val y: Float, val r: Float, val speed: Float, val phase: Float)

@Composable
fun StarField(modifier: Modifier = Modifier, count: Int = 46) {
    val stars = remember(count) {
        val rnd = Random(23)
        List(count) {
            Twinkle(
                x = rnd.nextFloat(),
                y = rnd.nextFloat() * 0.65f,
                r = 0.6f + rnd.nextFloat() * 1.3f,
                speed = 0.6f + rnd.nextFloat() * 1.6f,
                phase = rnd.nextFloat() * 6.28f,
            )
        }
    }
    var nanos by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame -> nanos = frame - start }
        }
    }
    Canvas(modifier) {
        // Warm moonlight from just above the top-right corner. The moon itself stays off-screen,
        // so it never sits on top of a headline.
        val moon = Offset(size.width * 0.92f, -size.height * 0.02f)
        drawCircle(
            Brush.radialGradient(listOf(HG.Gold200.copy(alpha = 0.32f), HG.Gold200.copy(alpha = 0.08f), Color.Transparent), center = moon, radius = size.width * 0.55f),
            radius = size.width * 0.55f,
            center = moon,
        )
        val t = nanos / 1_000_000_000f
        stars.forEach { st ->
            val a = 0.25f + 0.75f * kotlin.math.abs(sin(t * st.speed + st.phase))
            val c = Offset(st.x * size.width, st.y * size.height)
            drawCircle(Color.White.copy(alpha = a), radius = st.r.dp.toPx(), center = c)
        }
    }
}

// ------------------------------------------------------------------ light rays behind reward reveals

/** Slowly rotating sunburst, faded at the edges. [alpha] lets callers fade it in on a reveal. */
@Composable
fun SunburstRays(modifier: Modifier = Modifier, color: Color = HG.Gold300, alpha: Float = 1f, rays: Int = 14) {
    val transition = rememberInfiniteTransition(label = "rays")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(26_000, easing = LinearEasing), RepeatMode.Restart),
        label = "angle",
    )
    Canvas(modifier) {
        if (alpha <= 0.01f) return@Canvas
        val c = center
        val r = size.maxDimension * 0.62f
        val half = 360f / rays / 2f
        val brush = Brush.radialGradient(
            listOf(color.copy(alpha = 0.55f * alpha), color.copy(alpha = 0.18f * alpha), Color.Transparent),
            center = c,
            radius = r,
        )
        rotate(angle, pivot = c) {
            for (i in 0 until rays) {
                val a1 = (i * 360f / rays) * (PI / 180.0)
                val a2 = (i * 360f / rays + half) * (PI / 180.0)
                val wedge = Path().apply {
                    moveTo(c.x, c.y)
                    lineTo(c.x + (r * cos(a1)).toFloat(), c.y + (r * sin(a1)).toFloat())
                    lineTo(c.x + (r * cos(a2)).toFloat(), c.y + (r * sin(a2)).toFloat())
                    close()
                }
                drawPath(wedge, brush)
            }
        }
        drawCircle(
            Brush.radialGradient(listOf(color.copy(alpha = 0.45f * alpha), Color.Transparent), center = c, radius = r * 0.45f),
            radius = r * 0.45f,
            center = c,
        )
    }
}

// ------------------------------------------------------------------ confetti and coin bursts

private class Piece(
    val vx: Float,
    val vy: Float,
    val spin: Float,
    val w: Float,
    val h: Float,
    val color: Color,
)

/** One burst of confetti every time [trigger] changes (0 = nothing). Set [coins] for a shower of gold coins. */
@Composable
fun ConfettiBurst(trigger: Long, modifier: Modifier = Modifier, coins: Boolean = false, originY: Float = 0.38f) {
    if (trigger == 0L) return
    val progress = remember(trigger) { Animatable(0f) }
    val pieces = remember(trigger) {
        val rnd = Random(trigger)
        val palette = if (coins) {
            listOf(HG.Gold400, HG.Gold300, HG.Gold500, HG.Gold200)
        } else {
            listOf(HG.Gold400, HG.Berry500, HG.Evergreen500, HG.White, HG.Purple600, HG.Gold200)
        }
        List(if (coins) 40 else 90) {
            Piece(
                vx = (rnd.nextFloat() - 0.5f) * 1.3f,
                vy = -0.35f - rnd.nextFloat() * 0.75f,
                spin = (rnd.nextFloat() - 0.5f) * 4f,
                w = 6f + rnd.nextFloat() * 6f,
                h = 3f + rnd.nextFloat() * 5f,
                color = palette[rnd.nextInt(palette.size)],
            )
        }
    }
    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = if (coins) 1600 else 2400, easing = LinearEasing))
    }
    Canvas(modifier) {
        val t = progress.value
        if (t <= 0f || t >= 1f) return@Canvas
        val alpha = (1f - t * t * t).coerceIn(0f, 1f)
        pieces.forEach { p ->
            val x = (0.5f + p.vx * t) * size.width
            val y = (originY + p.vy * t + 1.25f * t * t) * size.height
            if (coins) {
                val r = p.w.dp.toPx() * 0.9f
                drawCircle(HG.Gold700.copy(alpha = alpha), radius = r, center = Offset(x, y))
                drawCircle(p.color.copy(alpha = alpha), radius = r * 0.78f, center = Offset(x, y))
            } else {
                rotate(degrees = p.spin * t * 360f, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x, y),
                        size = Size(p.w.dp.toPx(), p.h.dp.toPx()),
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------------------ Santa hat

@Composable
fun SantaHat(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val hat = Path().apply {
            moveTo(w * 0.10f, h * 0.78f)
            cubicTo(w * 0.18f, h * 0.30f, w * 0.55f, h * 0.05f, w * 0.80f, h * 0.22f)
            lineTo(w * 0.90f, h * 0.40f)
            cubicTo(w * 0.70f, h * 0.36f, w * 0.72f, h * 0.60f, w * 0.88f, h * 0.78f)
            close()
        }
        drawPath(hat, HG.Berry500)
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.04f, h * 0.70f),
            size = Size(w * 0.90f, h * 0.22f),
            cornerRadius = CornerRadius(h * 0.11f, h * 0.11f),
        )
        drawCircle(Color.White, radius = w * 0.11f, center = Offset(w * 0.90f, h * 0.36f))
    }
}

// ------------------------------------------------------------------ stars

fun starPath(center: Offset, outer: Float, inner: Float, points: Int = 5): Path = Path().apply {
    val step = PI / points
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outer else inner
        val angle = -PI / 2 + i * step
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

// ------------------------------------------------------------------ Christmas tree with friend ornaments

enum class OrnamentState { EMPTY, INVITED, WAITING, READY, LIT }

data class OrnamentUi(val state: OrnamentState, val initials: String = "", val name: String = "")

/** Ornament centres as fractions of the tree box, top to bottom. */
private val SlotPositions = listOf(
    Offset(0.42f, 0.30f),
    Offset(0.36f, 0.52f),
    Offset(0.63f, 0.47f),
    Offset(0.30f, 0.76f),
    Offset(0.69f, 0.74f),
)

private val BaubleColors = listOf(HG.Berry500, HG.Gold400, HG.Purple600, HG.Berry500, HG.Gold400)

@Composable
fun ChristmasTree(
    slots: List<OrnamentUi>,
    topStarLit: Boolean,
    onSlotClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "tree")
    val twinkle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "twinkle",
    )
    val starSpin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing), RepeatMode.Restart),
        label = "starSpin",
    )
    BoxWithConstraints(modifier.fillMaxWidth().aspectRatio(0.84f)) {
        Canvas(Modifier.fillMaxSize()) {
            // Warm glow behind the tree
            drawCircle(
                Brush.radialGradient(
                    listOf(HG.Gold200.copy(alpha = 0.22f + 0.08f * twinkle), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.55f),
                    radius = size.width * 0.62f,
                ),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.5f, size.height * 0.55f),
            )
            drawTree(twinkle)
            // Top star
            val starCenter = Offset(size.width * 0.5f, size.height * 0.075f)
            val outer = size.width * 0.075f
            if (topStarLit) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(HG.Gold200.copy(alpha = 0.75f), Color.Transparent),
                        center = starCenter,
                        radius = outer * 2.6f,
                    ),
                    radius = outer * 2.6f,
                    center = starCenter,
                )
                rotate(starSpin * 0.15f, pivot = starCenter) {
                    drawPath(starPath(starCenter, outer, outer * 0.45f), HG.Gold400)
                }
            } else {
                drawPath(
                    starPath(starCenter, outer, outer * 0.45f),
                    HG.Gold200.copy(alpha = 0.55f),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }
        slots.forEachIndexed { index, slot ->
            if (index < SlotPositions.size) {
                val pos = SlotPositions[index]
                Ornament(
                    ui = slot,
                    color = BaubleColors[index],
                    twinkle = twinkle,
                    onClick = { onSlotClick(index) },
                    modifier = Modifier.offset(x = maxWidth * pos.x - 27.dp, y = maxHeight * pos.y - 27.dp),
                )
            }
        }
    }
}

private class Tier(val apex: Float, val base: Float, val half: Float)

private fun DrawScope.drawTree(twinkle: Float) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f

    // Snow mound
    drawOval(
        color = Color.White.copy(alpha = 0.9f),
        topLeft = Offset(w * 0.08f, h * 0.90f),
        size = Size(w * 0.84f, h * 0.09f),
    )
    // Trunk
    drawRoundRect(
        color = Color(0xFF6B3E26),
        topLeft = Offset(cx - w * 0.05f, h * 0.84f),
        size = Size(w * 0.10f, h * 0.10f),
        cornerRadius = CornerRadius(6f, 6f),
    )

    val tiers = listOf(Tier(0.42f, 0.87f, 0.42f), Tier(0.22f, 0.61f, 0.31f), Tier(0.09f, 0.37f, 0.20f))
    tiers.forEach { tier ->
        val apexY = h * tier.apex
        val baseY = h * tier.base
        val half = w * tier.half
        val path = Path().apply {
            moveTo(cx, apexY)
            lineTo(cx + half, baseY)
            cubicTo(cx + half * 0.5f, baseY + h * 0.035f, cx - half * 0.5f, baseY + h * 0.035f, cx - half, baseY)
            close()
        }
        drawPath(path, Brush.verticalGradient(listOf(HG.Evergreen500, HG.Evergreen800), startY = apexY, endY = baseY))
        // Shaded right side for depth
        val shade = Path().apply {
            moveTo(cx, apexY)
            lineTo(cx + half, baseY)
            cubicTo(cx + half * 0.6f, baseY + h * 0.03f, cx + half * 0.2f, baseY + h * 0.035f, cx, baseY + h * 0.035f)
            close()
        }
        drawPath(shade, Color.Black.copy(alpha = 0.12f))
        // Garland of lights
        val garland = Path().apply {
            moveTo(cx - half * 0.78f, baseY - (baseY - apexY) * 0.18f)
            cubicTo(
                cx - half * 0.2f, baseY - (baseY - apexY) * 0.02f,
                cx + half * 0.3f, baseY - (baseY - apexY) * 0.30f,
                cx + half * 0.72f, baseY - (baseY - apexY) * 0.42f,
            )
        }
        drawPath(
            garland,
            color = HG.Gold200.copy(alpha = 0.35f + 0.55f * twinkle),
            style = Stroke(
                width = 5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 16.dp.toPx()), 0f),
            ),
        )
        drawPath(
            garland,
            color = HG.Berry500.copy(alpha = 0.9f - 0.6f * twinkle),
            style = Stroke(
                width = 5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 16.dp.toPx()), 8.dp.toPx()),
            ),
        )
    }

    // Presents under the tree
    drawPresent(Offset(w * 0.16f, h * 0.86f), Size(w * 0.15f, h * 0.09f), HG.Berry500, HG.Gold400)
    drawPresent(Offset(w * 0.70f, h * 0.85f), Size(w * 0.14f, h * 0.10f), HG.Purple600, HG.Gold400)
    drawPresent(Offset(w * 0.60f, h * 0.89f), Size(w * 0.10f, h * 0.06f), HG.Gold400, HG.Berry500)
}

private fun DrawScope.drawPresent(topLeft: Offset, boxSize: Size, base: Color, ribbon: Color) {
    drawRoundRect(base, topLeft, boxSize, CornerRadius(6f, 6f))
    drawRect(ribbon, Offset(topLeft.x + boxSize.width * 0.43f, topLeft.y), Size(boxSize.width * 0.14f, boxSize.height))
    drawRect(ribbon, Offset(topLeft.x, topLeft.y + boxSize.height * 0.40f), Size(boxSize.width, boxSize.height * 0.16f))
}

@Composable
private fun Ornament(
    ui: OrnamentUi,
    color: Color,
    twinkle: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pulse = if (ui.state == OrnamentState.READY) 1f + 0.10f * twinkle else 1f
    Box(
        modifier
            .size(54.dp)
            .scale(pulse)
            .clip(CircleShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.36f
            val c = Offset(center.x, center.y + size.height * 0.04f)
            when (ui.state) {
                OrnamentState.EMPTY -> {
                    drawCircle(
                        Color.White.copy(alpha = 0.55f),
                        radius = r,
                        center = c,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
                        ),
                    )
                }
                OrnamentState.INVITED -> {
                    drawCircle(Color.White.copy(alpha = 0.16f), radius = r, center = c)
                    drawCircle(Color.White.copy(alpha = 0.45f), radius = r, center = c, style = Stroke(1.5.dp.toPx()))
                }
                OrnamentState.WAITING -> {
                    drawCircle(color.copy(alpha = 0.45f), radius = r, center = c)
                    drawCircle(HG.Gold200, radius = r, center = c, style = Stroke(1.5.dp.toPx()))
                }
                OrnamentState.READY -> {
                    drawCircle(
                        Brush.radialGradient(listOf(HG.Gold200.copy(alpha = 0.9f), Color.Transparent), center = c, radius = r * 1.5f),
                        radius = r * 1.5f,
                        center = c,
                    )
                    drawCircle(color.copy(alpha = 0.6f), radius = r, center = c)
                    drawCircle(HG.Gold400, radius = r, center = c, style = Stroke(2.5.dp.toPx()))
                }
                OrnamentState.LIT -> {
                    drawCircle(
                        Brush.radialGradient(listOf(HG.Gold200.copy(alpha = 0.35f + 0.35f * twinkle), Color.Transparent), center = c, radius = r * 1.55f),
                        radius = r * 1.55f,
                        center = c,
                    )
                    drawCircle(
                        Brush.radialGradient(listOf(Color.White.copy(alpha = 0.9f), color, color.copy(alpha = 0.85f)), center = Offset(c.x - r * 0.35f, c.y - r * 0.35f), radius = r * 1.4f),
                        radius = r,
                        center = c,
                    )
                }
            }
            // Cap and hook
            if (ui.state == OrnamentState.LIT || ui.state == OrnamentState.WAITING || ui.state == OrnamentState.READY) {
                drawRoundRect(
                    HG.Gold500,
                    topLeft = Offset(c.x - r * 0.28f, c.y - r - r * 0.22f),
                    size = Size(r * 0.56f, r * 0.30f),
                    cornerRadius = CornerRadius(3f, 3f),
                )
            }
        }
        val label = when (ui.state) {
            OrnamentState.EMPTY -> "+"
            OrnamentState.INVITED -> "🎁"
            OrnamentState.READY -> "✨"
            else -> ui.initials
        }
        Text(
            label,
            modifier = Modifier.offset(y = 2.dp),
            fontFamily = Jakarta,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (ui.state == OrnamentState.EMPTY) 22.sp else 14.sp,
            color = when (ui.state) {
                OrnamentState.LIT -> Color.White
                OrnamentState.WAITING -> HG.Gold200
                else -> Color.White.copy(alpha = 0.85f)
            },
        )
    }
}

// ------------------------------------------------------------------ gift box

/**
 * A wrapped gift drawn in code. [open] goes 0 → 1 as the lid lifts off; [wiggle] is a rotation in degrees.
 */
@Composable
fun GiftBox(
    base: Color,
    ribbon: Color,
    pattern: Color,
    modifier: Modifier = Modifier,
    open: Float = 0f,
    wiggle: Float = 0f,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        withTransform({ rotate(wiggle, pivot = Offset(w * 0.5f, h * 0.95f)) }) {
            // Glow while opening
            if (open > 0f) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(HG.Gold200.copy(alpha = 0.85f * open), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.45f),
                        radius = w * 0.6f,
                    ),
                    radius = w * 0.6f,
                    center = Offset(w * 0.5f, h * 0.45f),
                )
            }
            // Body
            val bodyLeft = w * 0.14f
            val bodyTop = h * 0.42f
            val bodyW = w * 0.72f
            val bodyH = h * 0.52f
            drawRoundRect(base, Offset(bodyLeft, bodyTop), Size(bodyW, bodyH), CornerRadius(14f, 14f))
            clipRect(bodyLeft, bodyTop, bodyLeft + bodyW, bodyTop + bodyH) {
                var x = bodyLeft - bodyH
                while (x < bodyLeft + bodyW) {
                    drawLine(
                        pattern.copy(alpha = 0.28f),
                        start = Offset(x, bodyTop + bodyH),
                        end = Offset(x + bodyH, bodyTop),
                        strokeWidth = w * 0.035f,
                    )
                    x += w * 0.11f
                }
            }
            drawRect(Color.Black.copy(alpha = 0.10f), Offset(bodyLeft, bodyTop), Size(bodyW, h * 0.035f))
            drawRect(ribbon, Offset(w * 0.5f - w * 0.06f, bodyTop), Size(w * 0.12f, bodyH))

            // Light spilling out of the open box
            if (open > 0f) {
                drawOval(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.95f * open), HG.Gold200.copy(alpha = 0.8f * open), Color.Transparent),
                        center = Offset(w * 0.5f, bodyTop),
                        radius = bodyW * 0.55f,
                    ),
                    topLeft = Offset(bodyLeft - w * 0.04f, bodyTop - h * 0.05f),
                    size = Size(bodyW + w * 0.08f, h * 0.10f),
                )
            }

            // Lid: pops up and away, spinning, and fades out, so it never ends up covering the text above the box.
            val lidAlpha = (1f - open * 1.25f).coerceIn(0f, 1f)
            if (lidAlpha > 0f) withTransform({
                translate(left = w * 0.30f * open, top = -h * 0.30f * open)
                rotate(degrees = 40f * open, pivot = Offset(w * 0.5f, h * 0.37f))
            }) {
                fun Color.faded() = copy(alpha = alpha * lidAlpha)
                drawRoundRect(base.faded(), Offset(w * 0.08f, h * 0.30f), Size(w * 0.84f, h * 0.14f), CornerRadius(12f, 12f))
                drawRect(Color.White.copy(alpha = 0.12f).faded(), Offset(w * 0.08f, h * 0.30f), Size(w * 0.84f, h * 0.035f))
                drawRect(ribbon.faded(), Offset(w * 0.5f - w * 0.06f, h * 0.30f), Size(w * 0.12f, h * 0.14f))
                // Bow
                drawOval(ribbon.faded(), Offset(w * 0.30f, h * 0.15f), Size(w * 0.20f, h * 0.15f))
                drawOval(ribbon.faded(), Offset(w * 0.50f, h * 0.15f), Size(w * 0.20f, h * 0.15f))
                drawOval(base.copy(alpha = 0.55f).faded(), Offset(w * 0.355f, h * 0.19f), Size(w * 0.10f, h * 0.07f))
                drawOval(base.copy(alpha = 0.55f).faded(), Offset(w * 0.545f, h * 0.19f), Size(w * 0.10f, h * 0.07f))
                drawCircle(ribbon.faded(), radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.27f))
            }
        }
    }
}

// ------------------------------------------------------------------ success tick

/** Green tick that pops in with a little overshoot, then draws its check mark. */
@Composable
fun SuccessTick(modifier: Modifier = Modifier) {
    val pop = remember { Animatable(0f) }
    val draw = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow))
    }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(180)
        draw.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
    }
    Canvas(modifier.scale(pop.value)) {
        val r = size.minDimension / 2f
        drawCircle(HG.Evergreen600.copy(alpha = 0.15f), radius = r)
        drawCircle(HG.Evergreen600, radius = r * 0.74f)
        // Check mark drawn in two strokes, A → B → C, as [draw] goes 0 → 1
        val a = Offset(center.x - r * 0.32f, center.y + r * 0.02f)
        val b = Offset(center.x - r * 0.08f, center.y + r * 0.26f)
        val c = Offset(center.x + r * 0.36f, center.y - r * 0.22f)
        val p = draw.value
        val split = 0.35f
        val tick = Path().apply {
            moveTo(a.x, a.y)
            if (p < split) {
                val t = p / split
                lineTo(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
            } else {
                val t = (p - split) / (1f - split)
                lineTo(b.x, b.y)
                lineTo(b.x + (c.x - b.x) * t, b.y + (c.y - b.y) * t)
            }
        }
        if (p > 0f) drawPath(tick, Color.White, style = Stroke(width = r * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
