package com.aditya.habitgoldsanta.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.habitgoldsanta.data.AppState
import com.aditya.habitgoldsanta.data.AppViewModel
import com.aditya.habitgoldsanta.data.Fmt
import com.aditya.habitgoldsanta.data.Friend
import com.aditya.habitgoldsanta.data.FriendStatus
import com.aditya.habitgoldsanta.data.Rules
import com.aditya.habitgoldsanta.data.Screen
import com.aditya.habitgoldsanta.ui.ShareHelper
import com.aditya.habitgoldsanta.ui.components.Avatar
import com.aditya.habitgoldsanta.ui.components.BottomCta
import com.aditya.habitgoldsanta.ui.components.ChipButton
import com.aditya.habitgoldsanta.ui.components.ChristmasTree
import com.aditya.habitgoldsanta.ui.components.CoinDot
import com.aditya.habitgoldsanta.ui.components.FrostCard
import com.aditya.habitgoldsanta.ui.components.GhostButton
import com.aditya.habitgoldsanta.ui.components.GoldButton
import com.aditya.habitgoldsanta.ui.components.Label
import com.aditya.habitgoldsanta.ui.components.NightBackdrop
import com.aditya.habitgoldsanta.ui.components.OrnamentState
import com.aditya.habitgoldsanta.ui.components.OrnamentUi
import com.aditya.habitgoldsanta.ui.components.ProgressBar
import com.aditya.habitgoldsanta.ui.components.StatusPill
import com.aditya.habitgoldsanta.ui.components.TopBar
import com.aditya.habitgoldsanta.ui.theme.DisplayStyle
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta

@Composable
fun SantaHubScreen(state: AppState, vm: AppViewModel) {
    val context = LocalContext.current
    val slots = (0 until Rules.TREE_SLOTS).map { i ->
        val f = state.friends.firstOrNull { it.treeSlot == i }
        when {
            f == null -> OrnamentUi(OrnamentState.EMPTY)
            f.starLit -> OrnamentUi(OrnamentState.LIT, f.initials, f.firstName)
            f.status == FriendStatus.SAVED && f.onPageNow -> OrnamentUi(OrnamentState.READY, f.initials, f.firstName)
            f.status == FriendStatus.SAVED -> OrnamentUi(OrnamentState.WAITING, f.initials, f.firstName)
            else -> OrnamentUi(OrnamentState.INVITED, f.initials, f.firstName)
        }
    }
    val lit = state.litCount
    val nextGoal = when {
        lit < 3 -> "Light ${3 - lit} more ${if (3 - lit == 1) "star" else "stars"} for +1,000 bonus coins 🔒"
        lit < Rules.TREE_SLOTS -> "Light ${Rules.TREE_SLOTS - lit} more for the top star: +2,500 coins 🔒"
        else -> "Tree complete! Top star unlocked 🌟"
    }

    Box(Modifier.fillMaxSize()) {
        NightBackdrop(Modifier.matchParentSize())
        Column(Modifier.fillMaxSize()) {
            TopBar(
                title = "",
                onBack = { vm.back() },
                dark = true,
                actionText = "How it works",
                onAction = { vm.navigate(Screen.HowItWorks) },
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 170.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        StatusPill("🎄 Valid till 31 Dec", background = HG.White.copy(alpha = 0.12f), content = HG.Gold200)
                        Spacer(Modifier.height(8.dp))
                        Text("Secret Santa", style = DisplayStyle.copy(color = HG.Gold300, fontSize = 38.sp))
                        Spacer(Modifier.height(4.dp))
                        Label(
                            "Gift friends 700 free coins. Light a star when they save, win up to ₹25 per star.",
                            color = HG.White.copy(alpha = 0.8f),
                            align = TextAlign.Center,
                        )
                    }
                }
                item { WinningsCard(earned = state.santaCoinsEarned, lit = lit, nextGoal = nextGoal) }
                item {
                    ChristmasTree(
                        slots = slots,
                        topStarLit = lit >= Rules.TREE_SLOTS,
                        onSlotClick = { index ->
                            val f = state.friends.firstOrNull { it.treeSlot == index }
                            when {
                                f == null -> vm.navigate(Screen.PickFriend)
                                f.starLit -> vm.toast("${f.firstName}'s star is shining ⭐")
                                f.status == FriendStatus.SAVED -> vm.lightStar(f.id)
                                else -> vm.toast("Waiting for ${f.firstName} to save ₹10 🎁")
                            }
                        },
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Label(
                            "✨ Both of you need this page open to light a star",
                            color = HG.Gold200,
                            weight = FontWeight.SemiBold,
                            align = TextAlign.Center,
                        )
                        Spacer(Modifier.height(10.dp))
                        ChipButton(
                            "⚡ Demo: 2 friends join",
                            onClick = { vm.demoFriendsJoin() },
                            background = HG.White.copy(alpha = 0.12f),
                            content = HG.White,
                        )
                    }
                }
                val invited = state.invitedFriends
                if (invited.isNotEmpty()) {
                    item {
                        Text(
                            "Your Secret Santa list",
                            modifier = Modifier.padding(top = 6.dp),
                            fontFamily = Jakarta,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = HG.White,
                        )
                    }
                    items(invited, key = { it.id }) { friend ->
                        val card = state.scratchCards.lastOrNull { it.friendId == friend.id }
                        FriendRow(
                            friend = friend,
                            hasUnscratchedCard = card != null && !card.scratched,
                            wonCoins = card?.takeIf { it.scratched }?.coins,
                            onLight = { vm.lightStar(friend.id) },
                            onNudge = {
                                ShareHelper.shareToWhatsApp(
                                    context,
                                    "🎅 Psst ${friend.firstName}! Your Secret Santa gift is waiting on HabitGold. " +
                                        "Save just ₹10 and the 700 coins turn into real gold. Then open the Secret Santa page so we can light our star ⭐",
                                )
                                vm.toast("Nudge sent to ${friend.firstName}")
                            },
                            onScratch = { if (card != null) vm.navigate(Screen.Scratch(card.id)) },
                        )
                    }
                }
            }
        }
        BottomCta(dark = true) {
            GoldButton("🎁 Gift a friend", onClick = { vm.navigate(Screen.PickFriend) })
            GhostButton("👥 Drop 5 gifts in a WhatsApp group", onClick = { vm.navigate(Screen.PickGroup) }, dark = true)
        }
    }
}

@Composable
private fun WinningsCard(earned: Int, lit: Int, nextGoal: String) {
    // Rolls up to the new total after a scratch card or a ladder bonus.
    val shown by animateIntAsState(earned, tween(1100, easing = FastOutSlowInEasing), label = "earned")
    val progress by animateFloatAsState(lit / Rules.TREE_SLOTS.toFloat(), tween(900, easing = FastOutSlowInEasing), label = "lit")
    FrostCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label("Your winnings", color = HG.White.copy(alpha = 0.7f), size = 12.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CoinDot(22.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(Fmt.int(shown), fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = HG.White)
                    Spacer(Modifier.width(6.dp))
                    Label("coins", color = HG.White.copy(alpha = 0.7f))
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Label("Worth", color = HG.White.copy(alpha = 0.7f), size = 12.sp)
                Text(Fmt.rupees(Rules.coinsToRupees(shown)), fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = HG.Gold300)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label("⭐ $lit of ${Rules.TREE_SLOTS} stars lit", color = HG.White, weight = FontWeight.Bold, size = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        ProgressBar(progress = progress)
        Spacer(Modifier.height(8.dp))
        Label(nextGoal, color = HG.White.copy(alpha = 0.8f), size = 12.sp)
    }
}

@Composable
private fun FriendRow(
    friend: Friend,
    hasUnscratchedCard: Boolean,
    wonCoins: Int?,
    onLight: () -> Unit,
    onNudge: () -> Unit,
    onScratch: () -> Unit,
) {
    FrostCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(friend.initials, friend.colorArgb, size = 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(friend.name, fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HG.White)
                Spacer(Modifier.height(4.dp))
                val (pillText, pillBg) = when {
                    friend.streakDone -> "🔥 Streak done" to HG.Evergreen600
                    friend.starLit -> "⭐ Star lit" to HG.Gold500
                    friend.status == FriendStatus.SAVED && friend.onPageNow -> "● On this page now" to HG.Evergreen600
                    friend.status == FriendStatus.SAVED -> "✓ Saved ₹10" to HG.Evergreen600
                    friend.status == FriendStatus.OPENED -> "🎁 Opened gift" to HG.Purple600
                    else -> "📨 Gift sent" to HG.White.copy(alpha = 0.18f)
                }
                StatusPill(pillText, background = pillBg, content = HG.White)
            }
            Spacer(Modifier.width(8.dp))
            when {
                hasUnscratchedCard -> ChipButton("Scratch 🎟️", onClick = onScratch)
                wonCoins != null -> Label("+${Fmt.int(wonCoins)}", color = HG.Gold300, weight = FontWeight.ExtraBold, size = 15.sp)
                friend.status == FriendStatus.SAVED && !friend.starLit -> ChipButton(
                    if (friend.onPageNow) "Light ✨" else "Ask to open",
                    onClick = if (friend.onPageNow) onLight else onNudge,
                    background = if (friend.onPageNow) HG.Gold400 else HG.White.copy(alpha = 0.14f),
                    content = if (friend.onPageNow) HG.Ink900 else HG.White,
                )
                !friend.starLit -> ChipButton("Nudge", onClick = onNudge, background = HG.White.copy(alpha = 0.14f), content = HG.White)
                else -> {}
            }
        }
    }
}

@Composable
fun HowItWorksScreen(vm: AppViewModel) {
    Box(Modifier.fillMaxSize()) {
        NightBackdrop(Modifier.matchParentSize(), flakes = 40)
        Column(Modifier.fillMaxSize()) {
            TopBar("How Secret Santa works", onBack = { vm.back() }, dark = true)
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val steps = listOf(
                    "🎁" to "Gift a friend 700 HabitGold coins (₹7). It's free for you; HabitGold pays.",
                    "🤫" to "They unwrap it and guess who their Secret Santa is. A right guess adds 100 coins.",
                    "💰" to "They save ₹10 or more, and the coins turn into real 24K gold with it (₹10 → ₹17).",
                    "⭐" to "Open the Secret Santa page together to light their star. Each star gives you a scratch card worth up to ₹25.",
                    "🎄" to "3 stars: +1,000 coins. All 5 stars: the top star and +2,500 coins.",
                    "🔥" to "If they save daily for 7 days, you both get +1,000 coins.",
                )
                items(steps) { (emoji, text) ->
                    FrostCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(emoji, fontSize = 26.sp)
                            Spacer(Modifier.width(12.dp))
                            Label(text, color = HG.White, size = 14.sp)
                        }
                    }
                }
                item {
                    FrostCard {
                        Text("Fair play", fontFamily = Jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = HG.Gold300)
                        Spacer(Modifier.height(6.dp))
                        listOf(
                            "100 coins = ₹1. Redeem to gold from 1,000 coins (₹10).",
                            "Coins become gold only after a payment from a bank account or UPI ID that's new to HabitGold.",
                            "One gift per friend, up to 5 stars a day. Coins expire after 30 days.",
                            "Scratch card odds: 70% win 300–600 coins, 25% win 700–1,200, 4.5% win 1,500–2,000, 0.5% win 2,500.",
                            "Free to play: no purchase needed to receive or open a gift.",
                        ).forEach {
                            Label("• $it", color = HG.White.copy(alpha = 0.8f), size = 12.sp, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }
        }
    }
}
