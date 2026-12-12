package com.aditya.habitgoldsanta.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.aditya.habitgoldsanta.data.WrapStyle
import com.aditya.habitgoldsanta.ui.ShareHelper
import com.aditya.habitgoldsanta.ui.components.AmountField
import com.aditya.habitgoldsanta.ui.components.Avatar
import com.aditya.habitgoldsanta.ui.components.BottomCta
import com.aditya.habitgoldsanta.ui.components.CoinDot
import com.aditya.habitgoldsanta.ui.components.ConfettiBurst
import com.aditya.habitgoldsanta.ui.components.FrostCard
import com.aditya.habitgoldsanta.ui.components.GhostButton
import com.aditya.habitgoldsanta.ui.components.GiftBox
import com.aditya.habitgoldsanta.ui.components.GoldButton
import com.aditya.habitgoldsanta.ui.components.Label
import com.aditya.habitgoldsanta.ui.components.LightCard
import com.aditya.habitgoldsanta.ui.components.NightBackdrop
import com.aditya.habitgoldsanta.ui.components.PurpleButton
import com.aditya.habitgoldsanta.ui.components.SelectChip
import com.aditya.habitgoldsanta.ui.components.Snowfall
import com.aditya.habitgoldsanta.ui.components.StatusPill
import com.aditya.habitgoldsanta.ui.components.SuccessTick
import com.aditya.habitgoldsanta.ui.components.SunburstRays
import com.aditya.habitgoldsanta.ui.components.TopBar
import com.aditya.habitgoldsanta.ui.components.TrustStrip
import com.aditya.habitgoldsanta.ui.theme.DisplayStyle
import com.aditya.habitgoldsanta.ui.theme.Fraunces
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val senderFirstName: String get() = DemoData.SENDER_FULL_NAME.substringBefore(' ')

// ------------------------------------------------------------------ unwrap

@Composable
fun GiftReceivedScreen(state: AppState, vm: AppViewModel) {
    val r = state.receiver ?: return
    val wrap = state.gifts.lastOrNull { it.code == r.giftCode }?.wrap ?: WrapStyle.BERRY
    val name = state.receiverFriend?.firstName ?: "Friend"
    val group = state.receiverGroup
    var taps by remember { mutableIntStateOf(if (r.opened) 3 else 0) }
    val opened = taps >= 3
    val wiggle = remember { Animatable(0f) }
    val lid = remember { Animatable(if (r.opened) 1f else 0f) }
    val count = remember { Animatable(if (r.opened) Rules.GIFT_COINS.toFloat() else 0f) }
    var burst by remember { mutableLongStateOf(0L) }
    val scope = rememberCoroutineScope()
    // Before opening, faint rays and a gentle bob make the gift look like it wants to be tapped.
    val raysAlpha by animateFloatAsState(if (opened) 1f else 0.32f, tween(900), label = "rays")
    val idle = rememberInfiniteTransition(label = "idle")
    val bob by idle.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )
    val hintAlpha by idle.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "hint",
    )

    LaunchedEffect(opened) {
        if (opened && lid.value < 1f) {
            vm.receiverOpenGift()
            burst = System.nanoTime()
            launch { lid.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
            count.animateTo(Rules.GIFT_COINS.toFloat(), tween(1400))
        }
    }

    Box(Modifier.fillMaxSize()) {
        NightBackdrop(Modifier.matchParentSize())
        ConfettiBurst(trigger = burst, modifier = Modifier.matchParentSize(), coins = true, originY = 0.42f)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(28.dp))
            Text(
                if (!opened) "Ho ho ho, $name! 🎅" else "You got 700 coins!",
                style = DisplayStyle.copy(color = HG.White, fontSize = 30.sp),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Label(
                when {
                    opened -> "From your Secret Santa · worth ₹7"
                    group != null -> "Someone in ${group.emoji} ${group.name} dropped Secret Santa gifts. You grabbed 1 of 5! 🏃"
                    else -> "A Secret Santa sent you a gift. It's someone in your contacts… 🤫"
                },
                color = HG.White.copy(alpha = 0.8f),
                align = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .size(250.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        if (!opened) {
                            taps += 1
                            scope.launch {
                                wiggle.animateTo(12f, tween(70))
                                wiggle.animateTo(-12f, tween(110))
                                wiggle.animateTo(7f, tween(90))
                                wiggle.animateTo(0f, tween(80))
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                SunburstRays(Modifier.size(340.dp), alpha = raysAlpha)
                GiftBox(
                    base = Color(wrap.baseArgb),
                    ribbon = Color(wrap.ribbonArgb),
                    pattern = Color(wrap.patternArgb),
                    modifier = Modifier
                        .size(230.dp)
                        .graphicsLayer { translationY = if (opened) 0f else bob.dp.toPx() },
                    open = lid.value,
                    wiggle = wiggle.value,
                )
            }
            if (!opened) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { i ->
                        Box(
                            Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (i < taps) HG.Gold400 else HG.White.copy(alpha = 0.25f)),
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Label("Tap the gift 3 times to open it", modifier = Modifier.graphicsLayer { alpha = hintAlpha }, color = HG.Gold200, weight = FontWeight.SemiBold)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CoinDot(30.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        Fmt.int(count.value.toInt()),
                        fontFamily = Fraunces,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 54.sp,
                        color = HG.Gold300,
                    )
                }
                Label("HabitGold Coins · 100 coins = ₹1", color = HG.White.copy(alpha = 0.7f))
                Spacer(Modifier.height(16.dp))
                FrostCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🔒", fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Turn them into real gold", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = HG.White)
                            Label("Save ₹10 or more and these coins become 24K gold with it: ₹10 → ₹17 of gold.", color = HG.White.copy(alpha = 0.8f), size = 12.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(170.dp))
        }
        if (opened) {
            BottomCta(dark = true) {
                when {
                    r.saved -> GoldButton("Go to my gold locker", onClick = { vm.selectTab(Screen.Home) })
                    r.guessedRight != null -> GoldButton("Unlock my gold →", onClick = { vm.navigate(Screen.SaveTen) })
                    else -> {
                        GoldButton("Guess your Secret Santa 🤔", onClick = { vm.navigate(Screen.Guess) })
                        GhostButton("Skip, unlock my gold", onClick = { vm.navigate(Screen.SaveTen) }, dark = true)
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ guess

private enum class GuessLook { NORMAL, CORRECT, WRONG, DIM }

@Composable
fun GuessSantaScreen(state: AppState, vm: AppViewModel) {
    val r = state.receiver ?: return
    val context = LocalContext.current
    val group = state.receiverGroup
    val options = remember(group) { (group?.guessNames ?: DemoData.guessOptions).shuffled() }
    var picked by remember { mutableStateOf<String?>(null) }
    val answered = r.guessedRight != null
    val name = state.receiverFriend?.firstName ?: "Friend"

    Box(Modifier.fillMaxSize()) {
        NightBackdrop(Modifier.matchParentSize(), flakes = 50)
        Column(Modifier.fillMaxSize()) {
            TopBar("Guess your Santa", onBack = { vm.back() }, dark = true)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    if (group != null) "Who in ${group.name} is your Santa?" else "Who's your Secret Santa?",
                    style = DisplayStyle.copy(color = HG.White, fontSize = 28.sp),
                )
                Label("Guess right and your gift grows by 100 coins.", color = HG.White.copy(alpha = 0.75f))
                FrostCard {
                    Label("Hints", color = HG.Gold300, weight = FontWeight.ExtraBold, size = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Label("🕯️  They've saved in gold every day for 46 days", color = HG.White, size = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Label(
                        if (group != null) "${group.emoji}  They're one of the ${group.members} people in ${group.name}" else "🎓  You were in the same college group",
                        color = HG.White,
                        size = 13.sp,
                    )
                }
                options.forEach { option ->
                    val look = when {
                        !answered -> GuessLook.NORMAL
                        option == DemoData.SENDER_FULL_NAME -> GuessLook.CORRECT
                        option == picked -> GuessLook.WRONG
                        else -> GuessLook.DIM
                    }
                    GuessOption(
                        name = option,
                        look = look,
                        onClick = {
                            if (!answered) {
                                picked = option
                                vm.receiverGuess(option == DemoData.SENDER_FULL_NAME)
                            }
                        },
                    )
                }
                if (answered) {
                    FrostCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar("AK", 0xFFFBE499, size = 52.dp, santaHat = true)
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(
                                    if (r.guessedRight == true) "You got it! +100 coins 🎉" else "So close! It was $senderFirstName 🎅",
                                    fontFamily = Jakarta,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = HG.White,
                                )
                                Label("$senderFirstName has been saving with HabitGold for 6 months", color = HG.White.copy(alpha = 0.75f), size = 12.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(150.dp))
            }
        }
        if (answered) {
            BottomCta(dark = true) {
                GoldButton("Turn ${Fmt.int(r.wallet.lockedCoins)} coins into gold →", onClick = { vm.navigate(Screen.SaveTen) })
                GhostButton(
                    "Say thanks to $senderFirstName 💬",
                    onClick = {
                        ShareHelper.shareToWhatsApp(
                            context,
                            "Caught you, Secret Santa 🎅😄 Thanks for the HabitGold coins, $senderFirstName! Turning them into gold now. – $name",
                        )
                    },
                    dark = true,
                )
            }
        }
    }
}

@Composable
private fun GuessOption(name: String, look: GuessLook, onClick: () -> Unit) {
    val borderColor = when (look) {
        GuessLook.CORRECT -> HG.Gold400
        GuessLook.WRONG -> HG.Berry500
        else -> HG.White.copy(alpha = 0.14f)
    }
    val alpha = if (look == GuessLook.DIM) 0.45f else 1f
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(HG.White.copy(alpha = 0.10f * alpha))
            .border(1.5.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val initials = name.split(' ').take(2).joinToString("") { it.take(1) }
        Avatar(initials, 0xFFE8DAFF, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Text(
            name,
            modifier = Modifier.weight(1f),
            fontFamily = Jakarta,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = HG.White.copy(alpha = alpha),
        )
        when (look) {
            GuessLook.CORRECT -> Text("✅", fontSize = 20.sp)
            GuessLook.WRONG -> Text("❌", fontSize = 20.sp)
            else -> {}
        }
    }
}

// ------------------------------------------------------------------ save ₹10

@Composable
fun SaveTenScreen(state: AppState, vm: AppViewModel) {
    val r = state.receiver ?: return
    val locked = r.wallet.lockedCoins
    val giftRupees = Rules.coinsToRupees(locked)
    val amounts = listOf(10, 21, 51, 101)
    var amountText by remember { mutableStateOf(Rules.MIN_SAVE_RUPEES.toString()) }
    val amount = amountText.toIntOrNull() ?: 0
    val valid = amount >= Rules.MIN_SAVE_RUPEES
    val total = amount + giftRupees
    val grams = Rules.rupeesToGrams(total)
    val extraPct = if (amount > 0) (giftRupees / amount * 100).toInt() else 0

    Box(
        Modifier
            .fillMaxSize()
            .background(HG.White),
    ) {
        Column(Modifier.fillMaxSize()) {
            TopBar("Unlock your gift", onBack = { vm.back() }, dark = false)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(HG.goldFoil)
                        .padding(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (r.saved) "✨" else "🔒", fontSize = 30.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                if (r.saved) "Unlocked!" else Fmt.coins(locked),
                                fontFamily = Jakarta,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                color = HG.Ink900,
                            )
                            Label(
                                if (r.saved) "Your Secret Santa coins are already gold" else "${Fmt.rupees(giftRupees)} waiting from your Secret Santa",
                                color = HG.Ink900,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Label("Coins turn into gold with your first save of ₹10 or more.", color = HG.Ink900.copy(alpha = 0.75f), size = 12.sp)
                }

                Label("How much do you want to save?", color = HG.Ink900, weight = FontWeight.ExtraBold, size = 15.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    amounts.forEach { a ->
                        SelectChip("₹$a", selected = amountText == a.toString(), onClick = { amountText = a.toString() }, modifier = Modifier.weight(1f))
                    }
                }
                AmountField(value = amountText, onValueChange = { amountText = it }, min = Rules.MIN_SAVE_RUPEES)
                Label("Sell anytime, money back to your bank in minutes", size = 12.sp)

                LightCard {
                    SummaryLine("You pay", Fmt.rupeesShort(amount.toDouble()))
                    SummaryLine("Secret Santa coins", "+" + Fmt.rupees(giftRupees), valueColor = HG.Evergreen600)
                    Box(
                        Modifier
                            .padding(vertical = 8.dp)
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(HG.Cream100),
                    )
                    SummaryLine("You get in gold", Fmt.rupees(total), big = true)
                    Label("≈ ${Fmt.grams(grams)} of 24K gold · incl. 3% GST", size = 12.sp)
                    if (extraPct > 0) {
                        Spacer(Modifier.height(8.dp))
                        StatusPill("🎁 $extraPct% extra gold on your first save", background = HG.Evergreen600, content = HG.White)
                    }
                }
                TrustStrip()
                Spacer(Modifier.height(120.dp))
            }
        }
        BottomCta {
            PurpleButton(
                if (valid) "Pay ₹$amount via UPI" else "Enter ₹${Rules.MIN_SAVE_RUPEES} or more",
                onClick = { vm.navigate(Screen.Payment(amount)) },
                enabled = valid && !r.saved,
            )
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String, valueColor: Color = HG.Ink900, big: Boolean = false) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Label(label, modifier = Modifier.weight(1f), color = if (big) HG.Ink900 else HG.Ink500, weight = if (big) FontWeight.Bold else FontWeight.Medium, size = if (big) 15.sp else 14.sp)
        Text(value, fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = if (big) 20.sp else 15.sp, color = valueColor)
    }
}

// ------------------------------------------------------------------ dummy UPI payment

private val UpiApps = listOf(
    "Google Pay" to Color(0xFF4285F4),
    "PhonePe" to Color(0xFF5F259F),
    "Paytm" to Color(0xFF00BAF2),
    "BHIM UPI" to Color(0xFFF47C20),
)

@Composable
fun PaymentScreen(rupees: Int, state: AppState, vm: AppViewModel) {
    val r = state.receiver ?: return
    var phase by remember { mutableIntStateOf(if (r.saved) 2 else 0) } // 0 choose · 1 processing · 2 success
    var selectedApp by remember { mutableIntStateOf(0) }
    val lockedAtStart = remember { r.wallet.lockedCoins }
    val giftRupees = Rules.coinsToRupees(lockedAtStart)
    val totalGold = rupees + giftRupees

    LaunchedEffect(phase) {
        if (phase == 1) {
            delay(1800)
            vm.receiverPay(rupees)
            phase = 2
        }
    }
    BackHandler(enabled = phase == 1) { /* wait for the bank */ }
    BackHandler(enabled = phase == 2) { vm.receiverAfterPayment() }

    Box(
        Modifier
            .fillMaxSize()
            .background(HG.White),
    ) {
        when (phase) {
            0 -> {
                Column(Modifier.fillMaxSize()) {
                    TopBar("Pay ₹$rupees", onBack = { vm.back() }, dark = false)
                    Column(
                        Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LightCard {
                            Label("Paying HabitGold · Secret Santa unlock", size = 12.sp)
                            Text("₹$rupees", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, color = HG.Ink900)
                            Label("UPI · instant · secured (demo)", size = 12.sp)
                        }
                        Label("Pay with", color = HG.Ink900, weight = FontWeight.ExtraBold, size = 15.sp)
                        UpiApps.forEachIndexed { index, (appName, color) ->
                            UpiRow(appName, color, selected = selectedApp == index, onClick = { selectedApp = index })
                        }
                        Label("Demo only: no money moves and no app is opened.", color = HG.Ink300, size = 11.sp)
                    }
                }
                BottomCta {
                    PurpleButton("Pay ₹$rupees with ${UpiApps[selectedApp].first}", onClick = { phase = 1 })
                }
            }
            1 -> {
                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(color = HG.Purple600, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(20.dp))
                    Text("Confirming with your bank…", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = HG.Ink900)
                    Spacer(Modifier.height(6.dp))
                    Label("Please don't press back")
                }
            }
            else -> {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(24.dp))
                    Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                        SunburstRays(Modifier.matchParentSize(), color = HG.Lavender400)
                        SuccessTick(Modifier.size(110.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "${Fmt.rupees(totalGold)} of gold added!",
                        style = DisplayStyle.copy(color = HG.Ink900, fontSize = 28.sp),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Label("≈ ${Fmt.grams(Rules.rupeesToGrams(totalGold))} of 24K gold in your locker", align = TextAlign.Center)
                    Spacer(Modifier.height(20.dp))
                    LightCard {
                        Text("Santa's coins are now real gold ✨", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = HG.Ink900)
                        Spacer(Modifier.height(8.dp))
                        SummaryLine("You paid", Fmt.rupeesShort(rupees.toDouble()))
                        SummaryLine("Santa's coins", "+" + Fmt.rupees(giftRupees), valueColor = HG.Evergreen600)
                        SummaryLine("Gold added", Fmt.rupees(totalGold), big = true)
                    }
                    Spacer(Modifier.height(160.dp))
                }
                BottomCta {
                    PurpleButton("Build the habit: 7-day streak →", onClick = { vm.receiverAfterPayment() })
                }
            }
        }
    }
}

@Composable
private fun UpiRow(name: String, color: Color, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(HG.White)
            .border(1.5.dp, if (selected) HG.Purple600 else HG.Cream100, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center,
        ) {
            Text(name.take(1), fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = HG.White)
        }
        Spacer(Modifier.width(12.dp))
        Text(name, modifier = Modifier.weight(1f), fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HG.Ink900)
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(2.dp, if (selected) HG.Purple600 else HG.Ink300, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(HG.Purple600),
                )
            }
        }
    }
}

// ------------------------------------------------------------------ 7-day streak

@Composable
fun StreakScreen(state: AppState, vm: AppViewModel) {
    val r = state.receiver ?: return
    var perDayText by remember { mutableStateOf("50") }
    val perDay = perDayText.toIntOrNull() ?: 0
    val perDayValid = perDay >= Rules.MIN_DAILY_RUPEES
    val done = r.streakDays >= Rules.STREAK_DAYS

    Box(
        Modifier
            .fillMaxSize()
            .background(HG.White),
    ) {
        Column(Modifier.fillMaxSize()) {
            TopBar("7-day Santa streak", onBack = { vm.back() }, dark = false)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(HG.nightSky),
                ) {
                    Snowfall(Modifier.matchParentSize(), count = 30)
                    Column(Modifier.padding(20.dp)) {
                        Text("Save 7 days in a row", style = DisplayStyle.copy(color = HG.White, fontSize = 26.sp))
                        Spacer(Modifier.height(4.dp))
                        Label("Get +1,000 coins (₹10). $senderFirstName gets 1,000 too 🎅", color = HG.White.copy(alpha = 0.85f))
                        Spacer(Modifier.height(16.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            repeat(Rules.STREAK_DAYS) { i -> DayDot(day = i + 1, filled = i < r.streakDays) }
                        }
                        Spacer(Modifier.height(12.dp))
                        Label(
                            if (r.planActive) "Day ${r.streakDays} of ${Rules.STREAK_DAYS}" else "Not started yet",
                            color = HG.Gold200,
                            weight = FontWeight.Bold,
                        )
                    }
                }

                when {
                    !r.planActive -> {
                        Label("Daily amount", color = HG.Ink900, weight = FontWeight.ExtraBold, size = 15.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(50, 100, 200).forEach { a ->
                                SelectChip("₹$a/day", selected = perDayText == a.toString(), onClick = { perDayText = a.toString() }, modifier = Modifier.weight(1f))
                            }
                        }
                        AmountField(value = perDayText, onValueChange = { perDayText = it }, min = Rules.MIN_DAILY_RUPEES, suffix = "/day")
                        LightCard {
                            Text("UPI Autopay", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = HG.Ink900)
                            Label(
                                if (perDayValid) "Debits ₹$perDay daily at 8 AM. Pause or stop anytime. First debit today." else "Choose any daily amount from ₹${Rules.MIN_DAILY_RUPEES}.",
                                size = 13.sp,
                            )
                        }
                    }
                    !done -> {
                        LightCard {
                            Text("🔥 ${r.streakDays}-day streak", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = HG.Ink900)
                            Label("₹${r.planPerDay} saved today · next debit tomorrow 8 AM", size = 13.sp)
                            Spacer(Modifier.height(6.dp))
                            Label("${Rules.STREAK_DAYS - r.streakDays} more days to unlock +1,000 coins", color = HG.Purple600, weight = FontWeight.Bold, size = 13.sp)
                        }
                    }
                    else -> {
                        LightCard {
                            Text("Streak complete! 🎉", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = HG.Ink900)
                            Label("+1,000 coins added. $senderFirstName got 1,000 too.", size = 13.sp)
                            Spacer(Modifier.height(6.dp))
                            Label("You have ${Fmt.coins(r.wallet.coins)}. Redeem to gold from 1,000 coins.", color = HG.Evergreen600, weight = FontWeight.Bold, size = 13.sp)
                        }
                    }
                }
                Label(
                    "Gold saved so far: ${Fmt.rupees(r.wallet.goldValue)} · ${Fmt.grams(r.wallet.goldGrams)}",
                    size = 12.sp,
                )
                TrustStrip()
                Spacer(Modifier.height(120.dp))
            }
        }
        BottomCta {
            when {
                !r.planActive -> PurpleButton(
                    if (perDayValid) "Start ₹$perDay/day with UPI Autopay" else "Enter ₹${Rules.MIN_DAILY_RUPEES}/day or more",
                    onClick = { vm.receiverStartPlan(perDay) },
                    enabled = perDayValid,
                )
                !done -> PurpleButton("⏩ Next day (demo)", onClick = { vm.receiverNextDay() })
                else -> PurpleButton("Redeem coins to gold", onClick = { vm.navigate(Screen.Redeem) })
            }
        }
    }
}

@Composable
private fun DayDot(day: Int, filled: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (filled) HG.Gold400 else HG.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (filled) "★" else "$day",
                fontFamily = Jakarta,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = if (filled) HG.Ink900 else HG.White,
            )
        }
        Spacer(Modifier.height(4.dp))
        Label("D$day", color = HG.White.copy(alpha = 0.6f), size = 10.sp)
    }
}
