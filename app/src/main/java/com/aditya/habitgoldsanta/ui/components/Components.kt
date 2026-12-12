package com.aditya.habitgoldsanta.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta

// ------------------------------------------------------------------ buttons

/** Springy shrink while a button is held down, so every tap feels physical. */
@Composable
private fun Modifier.pressScale(interaction: MutableInteractionSource, enabled: Boolean = true): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
        label = "press",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Gold foil CTA with a slow light sweep every few seconds and a warm glow underneath. */
@Composable
fun GoldButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(16.dp)
    val shimmer = rememberInfiniteTransition(label = "goldShimmer")
    val sweep by shimmer.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(1500, delayMillis = 2600, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .pressScale(interaction, enabled)
            .alpha(if (enabled) 1f else 0.45f)
            .shadow(if (enabled) 12.dp else 0.dp, shape, ambientColor = HG.Gold500, spotColor = HG.Gold500)
            .clip(shape)
            .background(HG.goldFoil)
            .drawBehind {
                if (!enabled) return@drawBehind
                val x = sweep * size.width
                val band = size.width * 0.22f
                drawRect(
                    Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.55f), Color.Transparent),
                        start = Offset(x - band, 0f),
                        end = Offset(x + band * 0.3f, size.height),
                    ),
                )
                // Thin bright edge along the top, like light catching foil
                drawRect(Color.White.copy(alpha = 0.35f), size = Size(size.width, 1.5.dp.toPx()))
            }
            .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = HG.Ink900)
    }
}

@Composable
fun PurpleButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .pressScale(interaction, enabled)
            .alpha(if (enabled) 1f else 0.45f)
            .shadow(if (enabled) 10.dp else 0.dp, shape, ambientColor = HG.Purple600, spotColor = HG.Purple600)
            .clip(shape)
            .background(Brush.linearGradient(listOf(HG.Purple600, HG.Purple700, HG.Purple800)))
            .drawBehind { drawRect(Color.White.copy(alpha = 0.18f), size = Size(size.width, 1.5.dp.toPx())) }
            .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HG.White)
    }
}

@Composable
fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, dark: Boolean = false) {
    val interaction = remember { MutableInteractionSource() }
    val color = if (dark) HG.White else HG.Purple600
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .pressScale(interaction)
            .clip(shape)
            .background(if (dark) HG.White.copy(alpha = 0.08f) else HG.White)
            .border(1.5.dp, color.copy(alpha = if (dark) 0.45f else 0.8f), shape)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = color)
    }
}

/** Small pill-shaped button, used for row actions such as "Light ✨" or "Nudge". */
@Composable
fun ChipButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = HG.Gold400,
    content: Color = HG.Ink900,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .pressScale(interaction)
            .clip(CircleShape)
            .background(if (background == HG.Gold400) HG.goldFoil else SolidColor(background))
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = content, maxLines = 1)
    }
}

// ------------------------------------------------------------------ cards

/** Frosted card for the night-sky screens. */
@Composable
fun FrostCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            // Glass: a touch brighter at the top, with a light-catching top edge that fades down the sides.
            .background(Brush.verticalGradient(listOf(HG.White.copy(alpha = 0.13f), HG.White.copy(alpha = 0.07f))))
            .border(
                1.dp,
                Brush.verticalGradient(listOf(HG.White.copy(alpha = 0.30f), HG.White.copy(alpha = 0.08f))),
                RoundedCornerShape(20.dp),
            )
            .padding(16.dp),
        content = content,
    )
}

/** White card for light screens. */
@Composable
fun LightCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val base = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(HG.White)
        .border(1.dp, HG.Line, RoundedCornerShape(20.dp))
    Column(
        modifier = (if (onClick != null) base.clickable(onClick = onClick) else base).padding(16.dp),
        content = content,
    )
}

// ------------------------------------------------------------------ small pieces

@Composable
fun CoinDot(size: Dp = 16.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f
        drawCircle(HG.Gold700, radius = r)
        drawCircle(HG.Gold400, radius = r * 0.80f)
        drawCircle(HG.Gold200, radius = r * 0.28f, center = Offset(center.x - r * 0.25f, center.y - r * 0.25f))
    }
}

@Composable
fun CoinPill(coins: String, modifier: Modifier = Modifier, dark: Boolean = false) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(if (dark) HG.White.copy(alpha = 0.12f) else HG.Gold200.copy(alpha = 0.6f))
            .padding(start = 6.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoinDot(14.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            coins,
            fontFamily = Jakarta,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (dark) HG.Gold200 else HG.Ink900,
        )
    }
}

@Composable
fun StatusPill(text: String, background: Color, content: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text, fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = content, maxLines = 1)
    }
}

@Composable
fun Avatar(
    initials: String,
    colorArgb: Long,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    santaHat: Boolean = false,
) {
    Box(modifier.size(size)) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color(colorArgb)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                initials,
                fontFamily = Jakarta,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.36f).sp,
                color = HG.Ink900,
            )
        }
        if (santaHat) {
            SantaHat(
                Modifier
                    .size(size * 0.62f)
                    .align(Alignment.TopEnd)
                    .offset(x = size * 0.14f, y = -size * 0.22f),
            )
        }
    }
}

/** Emoji inside a soft circle; used instead of an icon library to keep the demo dependency-free. */
@Composable
fun EmojiBadge(emoji: String, modifier: Modifier = Modifier, size: Dp = 40.dp, background: Color = HG.Purple50) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = (size.value * 0.48f).sp)
    }
}

@Composable
fun TopBar(
    title: String,
    onBack: (() -> Unit)?,
    dark: Boolean,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val fg = if (dark) HG.White else HG.Ink900
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                BackArrow(color = fg)
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }
        Text(
            title,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
            fontFamily = Jakarta,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (actionText != null && onAction != null) {
            Text(
                actionText,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                fontFamily = Jakarta,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (dark) HG.Gold300 else HG.Purple600,
            )
        }
    }
}

@Composable
fun BackArrow(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 2.4.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.85f, h * 0.5f)
            lineTo(w * 0.15f, h * 0.5f)
            moveTo(w * 0.45f, h * 0.18f)
            lineTo(w * 0.15f, h * 0.5f)
            lineTo(w * 0.45f, h * 0.82f)
        }
        drawPath(path, color, style = stroke)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, dark: Boolean = false) {
    Text(
        text,
        modifier = modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        fontFamily = Jakarta,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 17.sp,
        color = if (dark) HG.White else HG.Ink900,
    )
}

@Composable
fun Label(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = HG.Ink500,
    size: TextUnit = 13.sp,
    weight: FontWeight = FontWeight.Medium,
    align: TextAlign = TextAlign.Start,
) {
    Text(text, modifier = modifier, fontFamily = Jakarta, fontWeight = weight, fontSize = size, color = color, textAlign = align, lineHeight = (size.value * 1.4f).sp)
}

/** Simple rounded progress bar (no Material dependency on indicator APIs). */
@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, track: Color = HG.White.copy(alpha = 0.15f), fill: Brush = HG.goldFoil) {
    Box(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(track),
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(8.dp)
                .clip(CircleShape)
                .background(fill),
        )
    }
}

/** Night-sky backdrop with drifting snow, used behind every Secret Santa screen. */
@Composable
fun NightBackdrop(modifier: Modifier = Modifier, flakes: Int = 70) {
    Box(modifier.background(HG.nightSky)) {
        StarField(Modifier.fillMaxSize())
        Snowfall(Modifier.fillMaxSize(), count = flakes)
    }
}

@Composable
fun TrustStrip(modifier: Modifier = Modifier, dark: Boolean = false) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        listOf("🔒 SafeGold custody", "🏦 Brink's vault", "✨ 24K · 99.99%").forEach {
            Label(it, color = if (dark) HG.White.copy(alpha = 0.7f) else HG.Ink500, size = 11.sp, weight = FontWeight.SemiBold)
        }
    }
}

/**
 * Buttons pinned to the bottom of a screen. A soft scrim in the screen's own colour fades the content out behind them,
 * so scrolled cards never collide with the buttons. Pass [dark] on night-sky screens.
 */
@Composable
fun BoxScope.BottomCta(dark: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val base = if (dark) HG.Purple800 else HG.White
    Column(
        Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to base.copy(alpha = 0f),
                    0.35f to base.copy(alpha = 0.92f),
                    1f to base,
                ),
            )
            .navigationBarsPadding()
            .imePadding()
            .padding(start = 20.dp, end = 20.dp, top = 36.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

/** Selectable pill used for amounts, wrap styles and filters. */
@Composable
fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, dark: Boolean = false) {
    val bg = when {
        selected && dark -> HG.Gold400
        selected -> HG.Lavender100
        dark -> HG.White.copy(alpha = 0.10f)
        else -> HG.White
    }
    val border = when {
        selected && dark -> HG.Gold500
        selected -> HG.Purple600
        dark -> HG.White.copy(alpha = 0.2f)
        else -> HG.Line
    }
    val fg = when {
        selected && dark -> HG.Ink900
        selected -> HG.Purple800
        dark -> HG.White
        else -> HG.Ink900
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = fg, maxLines = 1)
    }
}

@Composable
fun TxnRow(txn: com.aditya.habitgoldsanta.data.Txn, modifier: Modifier = Modifier, showStatus: Boolean = false) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmojiBadge(txn.emoji, size = 42.dp, background = HG.Lavender100)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(txn.title, fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = HG.Ink900, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Label(txn.subtitle, size = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                txn.amount,
                fontFamily = Jakarta,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (txn.amount.startsWith("+")) HG.Evergreen600 else HG.Ink900,
            )
            if (showStatus) {
                Label("Success", color = HG.Evergreen600, size = 11.sp, weight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Free amount entry: digits only, any value from [min] upwards (₹23 is fine).
 * Shows a gentle hint instead of blocking while the person types.
 */
@Composable
fun AmountField(
    value: String,
    onValueChange: (String) -> Unit,
    min: Int,
    modifier: Modifier = Modifier,
    suffix: String = "",
) {
    val amount = value.toIntOrNull()
    val tooLow = value.isNotEmpty() && (amount == null || amount < min)
    OutlinedTextField(
        value = value,
        onValueChange = { new -> onValueChange(new.filter { it.isDigit() }.take(6)) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = TextStyle(fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = HG.Ink900),
        prefix = { Text("₹ ", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = HG.Purple600) },
        suffix = { Text(suffix, fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HG.Ink500) },
        placeholder = { Text("Enter any amount", fontFamily = Jakarta, color = HG.Ink300) },
        isError = tooLow,
        supportingText = {
            Text(
                if (tooLow) "Minimum ₹$min" else "Type any amount from ₹$min",
                fontFamily = Jakarta,
                fontSize = 12.sp,
                color = if (tooLow) HG.Berry500 else HG.Ink500,
            )
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = HG.Lavender50,
            unfocusedContainerColor = HG.Lavender50,
            focusedBorderColor = HG.Purple600,
            unfocusedBorderColor = HG.Line,
            errorContainerColor = HG.Lavender50,
        ),
    )
}
