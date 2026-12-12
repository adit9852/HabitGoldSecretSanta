package com.aditya.habitgoldsanta.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.habitgoldsanta.data.AppState
import com.aditya.habitgoldsanta.data.AppViewModel
import com.aditya.habitgoldsanta.data.DemoData
import com.aditya.habitgoldsanta.data.Fmt
import com.aditya.habitgoldsanta.data.Rules
import com.aditya.habitgoldsanta.data.Screen
import com.aditya.habitgoldsanta.data.Wallet
import com.aditya.habitgoldsanta.data.WrapStyle
import com.aditya.habitgoldsanta.ui.components.Avatar
import com.aditya.habitgoldsanta.ui.components.ChipButton
import com.aditya.habitgoldsanta.ui.components.GhostButton
import com.aditya.habitgoldsanta.ui.components.GiftBox
import com.aditya.habitgoldsanta.ui.components.HgIcon
import com.aditya.habitgoldsanta.ui.components.Label
import com.aditya.habitgoldsanta.ui.components.LineIcon
import com.aditya.habitgoldsanta.ui.components.PurpleButton
import com.aditya.habitgoldsanta.ui.components.SectionHeader
import com.aditya.habitgoldsanta.ui.components.Snowfall
import com.aditya.habitgoldsanta.ui.components.Sparkline
import com.aditya.habitgoldsanta.ui.components.StarField
import com.aditya.habitgoldsanta.ui.components.SunburstRays
import com.aditya.habitgoldsanta.ui.components.StatusPill
import com.aditya.habitgoldsanta.ui.components.TrellisBackground
import com.aditya.habitgoldsanta.ui.components.drawGoldCoin
import com.aditya.habitgoldsanta.ui.theme.Fraunces
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta

private val priceTrend = listOf(12_980f, 13_020f, 12_960f, 13_110f, 13_180f, 13_140f, 13_260f, 13_310f, 13_280f, 13_395f, 13_452f)

@Composable
fun HomeScreen(state: AppState, vm: AppViewModel) {
    val wallet = state.currentWallet
    val receiver = state.receiver
    val notInDemo = { vm.toast("Not part of this concept demo. Try Secret Santa 🎅") }

    Box(
        Modifier
            .fillMaxSize()
            .background(HG.White),
    ) {
        TrellisBackground(
            Modifier
                .fillMaxWidth()
                .height(300.dp),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                HomeToolbar(
                    name = state.currentUserName,
                    isSender = state.isSender,
                    onSanta = { if (state.isSender) vm.navigate(Screen.SantaHub) else notInDemo() },
                    onOther = notInDemo,
                )
            }
            item { BalanceCard(wallet = wallet, onBuy = notInDemo, onWithdraw = notInDemo) }
            item { GoldPriceCard() }

            if (state.isSender) {
                item { FeaturedSantaBanner(litCount = state.litCount, onClick = { vm.navigate(Screen.SantaHub) }) }
            } else if (receiver != null) {
                item {
                    when {
                        !receiver.opened -> ActionCard(
                            emoji = "🎁",
                            title = "A Secret Santa sent you a gift",
                            subtitle = "Tap to unwrap it. Who could it be?",
                            cta = "Open",
                            onClick = { vm.navigate(Screen.GiftReceived) },
                        )
                        !receiver.saved -> ActionCard(
                            emoji = "🔒",
                            title = "${Fmt.coins(receiver.wallet.lockedCoins)} waiting",
                            subtitle = "Save ₹10 to turn them into real gold",
                            cta = "Unlock",
                            onClick = { vm.navigate(Screen.SaveTen) },
                        )
                        receiver.streakDays < Rules.STREAK_DAYS -> ActionCard(
                            emoji = "🔥",
                            title = if (receiver.planActive) "Santa streak · Day ${receiver.streakDays} of 7" else "7-day Santa streak",
                            subtitle = "Finish it for +1,000 coins. Your Santa gets 1,000 too.",
                            cta = if (receiver.planActive) "View" else "Start",
                            onClick = { vm.navigate(Screen.Streak) },
                        )
                        else -> ActionCard(
                            emoji = "🎅",
                            title = "Pass the magic on",
                            subtitle = "Now be someone else's Secret Santa",
                            cta = "Gift",
                            onClick = { vm.toast("In the real app, ${state.currentUserName} would now gift a friend too 🎁") },
                        )
                    }
                }
            }

            item { SectionHeader("Your Habits") }
            item { HabitCard(state = state, onClick = { if (state.isSender) notInDemo() else vm.navigate(Screen.Streak) }) }

            item { SectionHeader("Explore HabitGold") }
            item {
                ExploreGrid(
                    onSanta = { if (state.isSender) vm.navigate(Screen.SantaHub) else vm.toast("Switch to Aditya's phone to send gifts in this demo") },
                    onOther = notInDemo,
                )
            }

            item { SectionHeader("24K Gold Coins", actionText = "View all →", onAction = notInDemo) }
            item { CoinsRow(onClick = notInDemo) }

            item { TrustFooter() }
            item {
                Label(
                    "Unofficial concept prototype for the HabitGold Growth Hiring Challenge. Dummy data: no real money or gold moves.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    size = 11.sp,
                    color = HG.Ink300,
                    align = TextAlign.Center,
                )
            }
        }
    }
}

// ------------------------------------------------------------------ toolbar

@Composable
private fun HomeToolbar(name: String, isSender: Boolean, onSanta: () -> Unit, onOther: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(
            initials = name.take(1).uppercase(),
            colorArgb = if (isSender) 0xFFE2CFF6 else 0xFFFFE1B3,
            size = 40.dp,
            santaHat = true,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Hi $name 👋", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = HG.Ink900)
            Label("Merry Christmas from HabitGold", size = 12.sp)
        }
        // Campaign chip, in the slot HabitGold uses for its welcome-bonus gift.
        Row(
            Modifier
                .clip(CircleShape)
                .background(HG.Berry100)
                .clickable(onClick = onSanta)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("🎅", fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text("₹25", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = HG.Berry500)
        }
        Spacer(Modifier.width(8.dp))
        ToolbarIcon(LineIcon.SUPPORT, onOther)
        Spacer(Modifier.width(6.dp))
        ToolbarIcon(LineIcon.BELL, onOther)
    }
}

@Composable
private fun ToolbarIcon(icon: LineIcon, onClick: () -> Unit) {
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(HG.White)
            .border(1.dp, HG.Line, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        HgIcon(icon, size = 20.dp)
    }
}

// ------------------------------------------------------------------ balance

@Composable
private fun BalanceCard(wallet: Wallet, onBuy: () -> Unit, onWithdraw: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .shadow(10.dp, shape, ambientColor = HG.Purple600.copy(alpha = 0.25f), spotColor = HG.Purple600.copy(alpha = 0.25f))
            .clip(shape)
            .background(HG.White)
            .border(1.dp, HG.Line, shape)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label("Total Gold Balance", color = HG.Ink500, weight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        String.format(java.util.Locale.ENGLISH, "%.4f", wallet.goldGrams),
                        fontFamily = Jakarta,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 34.sp,
                        color = HG.Ink900,
                    )
                    Text(
                        " gm",
                        modifier = Modifier.padding(bottom = 6.dp),
                        fontFamily = Jakarta,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = HG.Gold700,
                    )
                }
                Spacer(Modifier.height(4.dp))
                StatusPill("Current value ${Fmt.rupees(wallet.goldValue)}", background = HG.Lavender100, content = HG.Purple700)
            }
            GoldBars(Modifier.size(width = 96.dp, height = 72.dp))
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(HG.Line),
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Label("Total Invested", size = 12.sp)
                Label(Fmt.rupeesShort(wallet.investedRupees), color = HG.Ink900, weight = FontWeight.ExtraBold, size = 15.sp)
            }
            Column(Modifier.weight(1f)) {
                Label("Rewards", size = 12.sp)
                Label(
                    "${Fmt.int(wallet.coins)} coins · ${Fmt.rupeesShort(Rules.coinsToRupees(wallet.coins))}",
                    color = HG.Gold700,
                    weight = FontWeight.ExtraBold,
                    size = 15.sp,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PurpleButton("Buy Now!", onClick = onBuy, modifier = Modifier.weight(1f))
            GhostButton("Withdraw", onClick = onWithdraw, modifier = Modifier.weight(1f).height(56.dp))
        }
    }
}

/** Stack of gold bars, drawn in code. */
@Composable
private fun GoldBars(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        fun bar(left: Float, top: Float, bw: Float, bh: Float) {
            val inset = bw * 0.14f
            val face = Path().apply {
                moveTo(left + inset, top)
                lineTo(left + bw - inset, top)
                lineTo(left + bw, top + bh)
                lineTo(left, top + bh)
                close()
            }
            drawPath(face, Brush.verticalGradient(listOf(HG.Gold200, HG.Gold400, HG.Gold500), startY = top, endY = top + bh))
            drawLine(HG.Gold700.copy(alpha = 0.5f), Offset(left, top + bh), Offset(left + bw, top + bh), strokeWidth = 2f)
            drawLine(Color.White.copy(alpha = 0.7f), Offset(left + inset + 4f, top + 3f), Offset(left + bw - inset - 4f, top + 3f), strokeWidth = 2f)
        }
        val bw = w * 0.46f
        val bh = h * 0.34f
        bar(w * 0.02f, h * 0.62f, bw, bh)
        bar(w * 0.52f, h * 0.62f, bw, bh)
        bar(w * 0.27f, h * 0.28f, bw, bh)
        drawCircle(Color.White, radius = 3f, center = Offset(w * 0.78f, h * 0.18f))
        drawCircle(HG.Gold200, radius = 2.5f, center = Offset(w * 0.15f, h * 0.36f))
    }
}

// ------------------------------------------------------------------ gold price

@Composable
private fun GoldPriceCard() {
    Row(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(HG.White)
            .border(1.dp, HG.Line, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text("Gold Price Trend", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = HG.Ink900)
            Spacer(Modifier.height(2.dp))
            Label("24K • ${Fmt.rupees(Rules.GOLD_PRICE_PER_GRAM)}/gm", color = HG.Ink900, weight = FontWeight.SemiBold)
            Label("▲ 3.6% this month · live price (demo)", color = HG.Evergreen600, weight = FontWeight.Bold, size = 12.sp)
        }
        Sparkline(priceTrend, Modifier.size(width = 110.dp, height = 48.dp))
    }
}

// ------------------------------------------------------------------ featured offer

@Composable
private fun FeaturedSantaBanner(litCount: Int, onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "banner")
    val wiggle by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "wiggle",
    )
    Box(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(HG.nightSky)
            .clickable(onClick = onClick),
    ) {
        StarField(Modifier.matchParentSize(), count = 20)
        Snowfall(Modifier.matchParentSize(), count = 34)
        // Sized by its content (no fixed height), so the "View offer" button can never be cut off.
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 12.dp, top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                StatusPill("✨ Featured offer", background = HG.White.copy(alpha = 0.14f), content = HG.Gold200)
                Spacer(Modifier.height(8.dp))
                Text("Secret Santa", fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, color = HG.Gold300)
                Label("Gift friends free gold. Win up to ₹25 for every friend who saves.", color = HG.White.copy(alpha = 0.85f), size = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChipButton("View offer", onClick = onClick)
                    Spacer(Modifier.width(10.dp))
                    Label("⭐ $litCount/5 lit", color = HG.Gold200, weight = FontWeight.Bold, size = 12.sp)
                }
            }
            Box(Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                SunburstRays(Modifier.matchParentSize(), alpha = 0.7f, rays = 10)
                GiftBox(
                    base = Color(WrapStyle.BERRY.baseArgb),
                    ribbon = Color(WrapStyle.BERRY.ribbonArgb),
                    pattern = Color(WrapStyle.BERRY.patternArgb),
                    modifier = Modifier.size(96.dp),
                    wiggle = wiggle,
                )
            }
        }
    }
}

@Composable
private fun ActionCard(emoji: String, title: String, subtitle: String, cta: String, onClick: () -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(HG.lavenderCard)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(HG.White),
            contentAlignment = Alignment.Center,
        ) {
            Text(emoji, fontSize = 24.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = HG.Ink900)
            Label(subtitle, size = 12.sp, color = HG.Purple800)
        }
        Spacer(Modifier.width(8.dp))
        ChipButton(cta, onClick = onClick, background = HG.Purple600, content = HG.White)
    }
}

// ------------------------------------------------------------------ habits

private class Habit(val title: String, val active: Boolean, val line: String, val saved: String?, val cta: String)

@Composable
private fun HabitCard(state: AppState, onClick: () -> Unit) {
    val receiver = state.receiver
    val habit = when {
        state.isSender -> Habit("₹100 Daily Savings", true, "Current Savings ₹100/day", "✨ You saved ₹4,600 in 46 days with this plan", "Upgrade")
        receiver != null && receiver.planActive -> Habit(
            "₹${receiver.planPerDay} Daily Savings",
            true,
            "Current Savings ₹${receiver.planPerDay}/day",
            "✨ You saved ₹${receiver.planPerDay * receiver.streakDays} in ${receiver.streakDays} ${if (receiver.streakDays == 1) "day" else "days"} with this plan",
            "View",
        )
        else -> Habit("Gold Savings Habit", false, "Starts from just ₹${Rules.MIN_DAILY_RUPEES}/day", null, "Start")
    }
    Column(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(HG.White)
            .border(1.dp, HG.Line, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(HG.Lavender100),
                contentAlignment = Alignment.Center,
            ) {
                HgIcon(LineIcon.CALENDAR, size = 26.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(habit.title, fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = HG.Ink900)
                    if (habit.active) {
                        Spacer(Modifier.width(8.dp))
                        StatusPill("Active", background = Color(0xFFE3F5EA), content = HG.Evergreen600)
                    }
                }
                Label(habit.line, size = 12.sp)
            }
            Text(
                habit.cta,
                fontFamily = Jakarta,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = HG.Purple600,
            )
        }
        if (habit.saved != null) {
            Spacer(Modifier.height(12.dp))
            Label(
                habit.saved,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(HG.Lavender50)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                color = HG.Purple800,
                weight = FontWeight.SemiBold,
                size = 12.sp,
            )
        }
    }
}

// ------------------------------------------------------------------ explore

@Composable
private fun ExploreGrid(onSanta: () -> Unit, onOther: () -> Unit) {
    Column(
        Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ExploreTile(
                title = "Save Daily",
                subtitle = "₹100/day",
                badge = "Popular",
                onClick = onOther,
                modifier = Modifier.weight(1f),
            ) { HgIcon(LineIcon.CALENDAR, size = 24.dp) }
            ExploreTile(
                title = "Save Monthly",
                subtitle = "₹1500/month",
                onClick = onOther,
                modifier = Modifier.weight(1f),
            ) { HgIcon(LineIcon.CALENDAR, size = 24.dp, color = HG.Purple800) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ExploreTile(
                title = "Secret Santa",
                subtitle = "Win up to ₹25",
                badge = "NEW 🎄",
                highlight = true,
                onClick = onSanta,
                modifier = Modifier.weight(1f),
            ) { Text("🎅", fontSize = 22.sp) }
            ExploreTile(
                title = "Jewellery for less",
                subtitle = "Top jeweller deals",
                onClick = onOther,
                modifier = Modifier.weight(1f),
            ) { Text("💍", fontSize = 20.sp) }
        }
    }
}

@Composable
private fun ExploreTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    highlight: Boolean = false,
    icon: @Composable () -> Unit,
) {
    Box(
        modifier
            .height(124.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (highlight) Brush.linearGradient(listOf(Color(0xFFFDE3E6), Color(0xFFF1E7FB))) else HG.lavenderCard)
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) {
        Column {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(HG.White),
                contentAlignment = Alignment.Center,
            ) { icon() }
            Spacer(Modifier.weight(1f))
            Text(title, fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = HG.Ink900, maxLines = 1)
            Label(subtitle, size = 12.sp, color = if (highlight) HG.Berry500 else HG.Purple700, weight = FontWeight.SemiBold)
        }
        if (badge != null) {
            StatusPill(
                badge,
                background = if (highlight) HG.Berry500 else HG.Purple600,
                content = HG.White,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

// ------------------------------------------------------------------ gold coins

private data class CoinProduct(val grams: String, val gramsValue: Double)

private val coinProducts = listOf(
    CoinProduct("0.5", 0.5),
    CoinProduct("1", 1.0),
    CoinProduct("2", 2.0),
    CoinProduct("5", 5.0),
)

@Composable
private fun CoinsRow(onClick: () -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(coinProducts) { coin ->
            Column(
                Modifier
                    .width(136.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(HG.White)
                    .border(1.dp, HG.Line, RoundedCornerShape(20.dp))
                    .clickable(onClick = onClick)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(HG.Lavender50),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(64.dp)) { drawGoldCoin(center, size.minDimension / 2.2f) }
                    Text("${coin.grams}g", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = HG.Gold700)
                }
                Spacer(Modifier.height(8.dp))
                Text("${coin.grams} gm SafeGold Coin", fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HG.Ink900, maxLines = 1)
                Label(Fmt.rupeesShort(Math.round(coin.gramsValue * Rules.GOLD_PRICE_PER_GRAM * 1.03).toDouble()), color = HG.Ink900, weight = FontWeight.ExtraBold, size = 13.sp)
                Label("Free coin delivery", color = HG.Evergreen600, weight = FontWeight.SemiBold, size = 11.sp)
            }
        }
    }
}

// ------------------------------------------------------------------ trust footer

@Composable
private fun TrustFooter() {
    Box(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(HG.Cream50, Color(0xFFFFF6DF)))),
    ) {
        TrellisBackground(Modifier.matchParentSize(), fadeTo = HG.Cream50)
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Label("Gold trusted by", color = HG.Ink500, weight = FontWeight.SemiBold)
            Text("8+ crore", fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, color = HG.Gold700)
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TrustItem("Stored at", "BRINKS")
                TrustItem("Trustee", "Vistra")
                TrustItem("24K • 999", "PUREST GOLD")
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HgIcon(LineIcon.SHIELD, size = 18.dp, color = HG.Evergreen600)
                Spacer(Modifier.width(6.dp))
                Label("100% Insured & Secure · SafeGold", color = HG.Ink900, weight = FontWeight.SemiBold, size = 12.sp)
            }
        }
    }
}

@Composable
private fun TrustItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Label(label, size = 11.sp)
        Text(value, fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = HG.Purple800, letterSpacing = 0.5.sp)
    }
}

/** Shown on the receiver's phone so the guess screen can name the sender. */
internal val SenderName: String get() = DemoData.SENDER_FULL_NAME
