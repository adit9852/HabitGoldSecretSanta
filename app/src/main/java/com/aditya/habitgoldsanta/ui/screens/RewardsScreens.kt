package com.aditya.habitgoldsanta.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.habitgoldsanta.data.AppState
import com.aditya.habitgoldsanta.data.AppViewModel
import com.aditya.habitgoldsanta.data.Fmt
import com.aditya.habitgoldsanta.data.Rules
import com.aditya.habitgoldsanta.data.ScratchCardItem
import com.aditya.habitgoldsanta.data.Screen
import com.aditya.habitgoldsanta.ui.components.BottomCta
import com.aditya.habitgoldsanta.ui.components.ChipButton
import com.aditya.habitgoldsanta.ui.components.CoinDot
import com.aditya.habitgoldsanta.ui.components.EmojiBadge
import com.aditya.habitgoldsanta.ui.components.GoldButton
import com.aditya.habitgoldsanta.ui.components.Label
import com.aditya.habitgoldsanta.ui.components.LightCard
import com.aditya.habitgoldsanta.ui.components.NightBackdrop
import com.aditya.habitgoldsanta.ui.components.PurpleButton
import com.aditya.habitgoldsanta.ui.components.ScratchCard
import com.aditya.habitgoldsanta.ui.components.SectionHeader
import com.aditya.habitgoldsanta.ui.components.SelectChip
import com.aditya.habitgoldsanta.ui.components.Snowfall
import com.aditya.habitgoldsanta.ui.components.SunburstRays
import com.aditya.habitgoldsanta.ui.components.TopBar
import com.aditya.habitgoldsanta.ui.components.TxnRow
import com.aditya.habitgoldsanta.ui.theme.DisplayStyle
import com.aditya.habitgoldsanta.ui.theme.Fraunces
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta

// ------------------------------------------------------------------ Rewards tab

@Composable
fun RewardsScreen(state: AppState, vm: AppViewModel) {
    val wallet = state.currentWallet
    val receiver = state.receiver
    var filter by remember { mutableStateOf("All") }
    val rewardTxns = state.currentTxns.filter { it.amount.contains("coins") || it.emoji == "✨" || it.emoji == "🪙" }
    val shown = rewardTxns.filter {
        when (filter) {
            "Referral" -> it.subtitle.contains("Secret Santa") || it.title.contains("Santa") || it.title.contains("streak")
            "Purchase" -> it.title.contains("Purchase")
            "Redeemed" -> it.title.startsWith("Redeemed") || it.emoji == "✨"
            else -> true
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(HG.White),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Rewards", modifier = Modifier.weight(1f), fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = HG.Ink900)
                Label("T&C apply", size = 12.sp, color = HG.Ink300)
            }
        }
        item {
            LifetimeRewardsCard(
                wallet = wallet,
                onRedeem = { vm.navigate(Screen.Redeem) },
            )
        }
        if (state.isSender) {
            item {
                SantaRewardsCard(
                    lit = state.litCount,
                    earned = state.santaCoinsEarned,
                    onClick = { vm.navigate(Screen.SantaHub) },
                )
            }
            if (state.scratchCards.isNotEmpty()) {
                item { SectionHeader("Scratch cards") }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.scratchCards.reversed(), key = { it.id }) { card ->
                            ScratchTile(card = card, onClick = { vm.navigate(Screen.Scratch(card.id)) })
                        }
                    }
                }
            }
        } else if (receiver != null && receiver.opened && !receiver.saved) {
            item {
                LightCard(modifier = Modifier.padding(horizontal = 20.dp), onClick = { vm.navigate(Screen.SaveTen) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EmojiBadge("🔒", size = 46.dp, background = HG.Gold200)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${Fmt.coins(wallet.lockedCoins)} locked", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = HG.Ink900)
                            Label("Save ₹10 to turn them into gold", size = 12.sp)
                        }
                        ChipButton("Unlock", onClick = { vm.navigate(Screen.SaveTen) }, background = HG.Purple600, content = HG.White)
                    }
                }
            }
        }
        item { SectionHeader("Rewards History") }
        item {
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("All", "Referral", "Purchase", "Redeemed").forEach { f ->
                    SelectChip(f, selected = filter == f, onClick = { filter = f })
                }
            }
        }
        if (shown.isEmpty()) {
            item { Label("No rewards yet? Open Secret Santa to start 🎅", modifier = Modifier.padding(horizontal = 20.dp)) }
        }
        items(shown, key = { it.id }) { txn -> TxnRow(txn) }
    }
}

@Composable
private fun LifetimeRewardsCard(wallet: com.aditya.habitgoldsanta.data.Wallet, onRedeem: () -> Unit) {
    val lifetime = wallet.coins + wallet.lockedCoins + wallet.redeemedCoins
    Box(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(HG.lavenderCard),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Label("Lifetime Rewards", color = HG.Purple800, weight = FontWeight.SemiBold)
                    Text(Fmt.rupees(Rules.coinsToRupees(lifetime)), fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, color = HG.Ink900)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinDot(14.dp)
                        Spacer(Modifier.width(6.dp))
                        Label("${Fmt.int(lifetime)} HabitGold coins · 100 coins = ₹1", size = 12.sp, color = HG.Purple700, weight = FontWeight.SemiBold)
                    }
                }
                Text("🎁", fontSize = 44.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(HG.White)
                    .padding(vertical = 12.dp),
            ) {
                RewardStat("Redeemable", Fmt.rupees(Rules.coinsToRupees(wallet.coins)), Modifier.weight(1f))
                RewardStat("Locked", Fmt.rupees(Rules.coinsToRupees(wallet.lockedCoins)), Modifier.weight(1f))
                RewardStat("Redeemed", Fmt.rupees(Rules.coinsToRupees(wallet.redeemedCoins)), Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            PurpleButton("Redeem to Gold (Min ₹10)", onClick = onRedeem, enabled = wallet.coins >= Rules.MIN_REDEEM_COINS)
            if (wallet.coins < Rules.MIN_REDEEM_COINS) {
                Spacer(Modifier.height(8.dp))
                Label(
                    "Collect ${Fmt.int(Rules.MIN_REDEEM_COINS - wallet.coins)} more coins to redeem",
                    modifier = Modifier.fillMaxWidth(),
                    color = HG.Purple800,
                    size = 12.sp,
                    align = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun RewardStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Label(label, size = 11.sp)
        Label(value, color = HG.Ink900, weight = FontWeight.ExtraBold, size = 14.sp)
    }
}

@Composable
private fun SantaRewardsCard(lit: Int, earned: Int, onClick: () -> Unit) {
    Box(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(HG.nightSky)
            .clickable(onClick = onClick),
    ) {
        Snowfall(Modifier.matchParentSize(), count = 22)
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🎅", fontSize = 34.sp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Secret Santa", fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = HG.Gold300)
                Label("Refer & Earn, festive edition · $lit/5 stars · ${Fmt.coins(earned)} won", color = HG.White.copy(alpha = 0.85f), size = 12.sp)
            }
            ChipButton("Play", onClick = onClick)
        }
    }
}

@Composable
private fun ScratchTile(card: ScratchCardItem, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .width(130.dp)
            .height(150.dp)
            .clip(shape)
            .background(if (card.scratched) HG.White else HG.Gold300)
            .border(1.dp, if (card.scratched) HG.Cream100 else HG.Gold500, shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(if (card.scratched) "🪙" else "🎟️", fontSize = 28.sp)
        Column {
            if (card.scratched) {
                Text(Fmt.int(card.coins), fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = HG.Ink900)
                Label("coins · ${card.friendName}", size = 12.sp)
            } else {
                Text("Scratch!", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = HG.Ink900)
                Label("from ${card.friendName}'s star", color = HG.Ink900.copy(alpha = 0.7f), size = 12.sp)
            }
        }
    }
}

// ------------------------------------------------------------------ redeem coins to gold

@Composable
fun RedeemScreen(state: AppState, vm: AppViewModel) {
    val wallet = state.currentWallet
    val allRounded = wallet.coins / 100 * 100
    val options = listOf(Rules.MIN_REDEEM_COINS, allRounded).distinct().filter { it >= Rules.MIN_REDEEM_COINS && it <= wallet.coins }
    var selected by remember { mutableIntStateOf(options.lastOrNull() ?: 0) }
    val rupees = Rules.coinsToRupees(selected)

    Box(
        Modifier
            .fillMaxSize()
            .background(HG.White),
    ) {
        Column(Modifier.fillMaxSize()) {
            TopBar("Redeem to gold", onBack = { vm.back() }, dark = false)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LightCard {
                    Label("Available", size = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinDot(24.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(Fmt.coins(wallet.coins), fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = HG.Ink900)
                    }
                    Label("= ${Fmt.rupees(Rules.coinsToRupees(wallet.coins))}", size = 13.sp)
                }
                if (options.isEmpty()) {
                    Label("You need at least 1,000 coins (₹10) to redeem.", color = HG.Berry500, weight = FontWeight.SemiBold)
                } else {
                    Label("How many coins?", color = HG.Ink900, weight = FontWeight.ExtraBold, size = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        options.forEach { o ->
                            SelectChip(
                                if (o == allRounded && options.size > 1) "All · ${Fmt.int(o)}" else Fmt.int(o),
                                selected = selected == o,
                                onClick = { selected = o },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    LightCard {
                        Label("You get", size = 12.sp)
                        Text(Fmt.rupees(rupees) + " of gold", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = HG.Ink900)
                        Label("≈ ${Fmt.grams(Rules.rupeesToGrams(rupees))} · amount includes 3% GST", size = 12.sp)
                    }
                }
            }
        }
        BottomCta {
            PurpleButton(
                if (selected > 0) "Redeem ${Fmt.int(selected)} coins" else "Redeem",
                onClick = { vm.redeem(selected) },
                enabled = selected >= Rules.MIN_REDEEM_COINS,
            )
        }
    }
}

// ------------------------------------------------------------------ scratch a card

@Composable
fun ScratchScreen(cardId: Int, state: AppState, vm: AppViewModel) {
    val card = state.scratchCards.firstOrNull { it.id == cardId } ?: return

    Box(Modifier.fillMaxSize()) {
        NightBackdrop(Modifier.matchParentSize())
        Column(Modifier.fillMaxSize()) {
            TopBar("Scratch card", onBack = { vm.back() }, dark = true)
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(12.dp))
                Text("${card.friendName} lit a star with you ⭐", style = DisplayStyle.copy(color = HG.White, fontSize = 26.sp), textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Label("Scratch to see what you won. Up to ₹25!", color = HG.White.copy(alpha = 0.8f), align = TextAlign.Center)
                Spacer(Modifier.height(28.dp))
                val raysAlpha by animateFloatAsState(if (card.scratched) 1f else 0.25f, tween(900), label = "rays")
                Box(contentAlignment = Alignment.Center) {
                SunburstRays(Modifier.matchParentSize(), alpha = raysAlpha)
                ScratchCard(
                    revealed = card.scratched,
                    onRevealed = { vm.scratchReveal(card.id) },
                    modifier = Modifier.size(280.dp),
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .background(HG.White),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("🎅", fontSize = 44.sp)
                        Spacer(Modifier.height(6.dp))
                        Label("You won", color = HG.Ink500)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CoinDot(28.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(Fmt.int(card.coins), fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 48.sp, color = HG.Purple600)
                        }
                        Label("coins · ${Fmt.rupees(Rules.coinsToRupees(card.coins))}", color = HG.Ink900, weight = FontWeight.Bold)
                    }
                }
                }
                Spacer(Modifier.height(16.dp))
                if (!card.scratched) {
                    Label(
                        "Tap to reveal instead",
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { vm.scratchReveal(card.id) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        color = HG.Gold200,
                        weight = FontWeight.SemiBold,
                    )
                } else {
                    Label("Added to your HabitGold Coins 🪙", color = HG.Gold200, weight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(140.dp))
            }
        }
        if (card.scratched) {
            BottomCta(dark = true) {
                GoldButton("Back to Secret Santa", onClick = { vm.popTo(Screen.SantaHub) })
            }
        }
    }
}

// ------------------------------------------------------------------ History tab

@Composable
fun HistoryScreen(state: AppState) {
    var filter by remember { mutableStateOf("All") }
    val txns = state.currentTxns.filter {
        when (filter) {
            "Gold purchase" -> !it.amount.contains("coins") && !it.title.startsWith("Withdraw")
            "Withdrawal" -> it.title.startsWith("Withdraw")
            "Rewards" -> it.amount.contains("coins") || it.emoji == "✨"
            else -> true
        }
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(HG.White),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Text(
                "History",
                modifier = Modifier.padding(start = 20.dp, top = 16.dp),
                fontFamily = Jakarta,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = HG.Ink900,
            )
        }
        item { Label("Transactions", modifier = Modifier.padding(start = 20.dp, bottom = 8.dp), size = 13.sp) }
        item {
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("All", "Gold purchase", "Withdrawal", "Rewards").forEach { f ->
                    SelectChip(f, selected = filter == f, onClick = { filter = f })
                }
            }
        }
        if (txns.isEmpty()) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("🧾", fontSize = 36.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Nothing here yet", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = HG.Ink900)
                    Label("Make your first move to start building wealth.", align = TextAlign.Center)
                }
            }
        }
        items(txns, key = { it.id }) { txn -> TxnRow(txn, showStatus = true) }
    }
}
