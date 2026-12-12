package com.aditya.habitgoldsanta.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.habitgoldsanta.data.AppState
import com.aditya.habitgoldsanta.data.AppViewModel
import com.aditya.habitgoldsanta.data.Friend
import com.aditya.habitgoldsanta.data.FriendStatus
import com.aditya.habitgoldsanta.data.SantaGroup
import com.aditya.habitgoldsanta.data.Screen
import com.aditya.habitgoldsanta.data.WrapStyle
import com.aditya.habitgoldsanta.ui.ShareHelper
import com.aditya.habitgoldsanta.ui.components.Avatar
import com.aditya.habitgoldsanta.ui.components.BottomCta
import com.aditya.habitgoldsanta.ui.components.ChipButton
import com.aditya.habitgoldsanta.ui.components.CoinDot
import com.aditya.habitgoldsanta.ui.components.ConfettiBurst
import com.aditya.habitgoldsanta.ui.components.FrostCard
import com.aditya.habitgoldsanta.ui.components.GhostButton
import com.aditya.habitgoldsanta.ui.components.GiftBox
import com.aditya.habitgoldsanta.ui.components.GoldButton
import com.aditya.habitgoldsanta.ui.components.HgIcon
import com.aditya.habitgoldsanta.ui.components.Label
import com.aditya.habitgoldsanta.ui.components.LineIcon
import com.aditya.habitgoldsanta.ui.components.NightBackdrop
import com.aditya.habitgoldsanta.ui.components.SelectChip
import com.aditya.habitgoldsanta.ui.components.StatusPill
import com.aditya.habitgoldsanta.ui.components.SunburstRays
import com.aditya.habitgoldsanta.ui.components.TopBar
import com.aditya.habitgoldsanta.ui.theme.DisplayStyle
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta

// ------------------------------------------------------------------ pick a friend

@Composable
fun PickFriendScreen(state: AppState, vm: AppViewModel) {
    var query by remember { mutableStateOf("") }
    val list = state.friends
        .filter { it.name.contains(query.trim(), ignoreCase = true) }
        .sortedBy { it.status != FriendStatus.NONE }

    Column(
        Modifier
            .fillMaxSize()
            .background(HG.White)
            .navigationBarsPadding(),
    ) {
        TopBar("Choose a friend", onBack = { vm.back() }, dark = false)
        Column(Modifier.padding(horizontal = 20.dp)) {
            InfoBanner(
                emoji = "🤫",
                text = "They won't know it's you until they guess. You win a scratch card when they save ₹10.",
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search contacts", fontFamily = Jakarta, color = HG.Ink300) },
                leadingIcon = { Text("🔍", fontSize = 16.sp) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = HG.Lavender50,
                    unfocusedContainerColor = HG.Lavender50,
                    focusedBorderColor = HG.Purple600,
                    unfocusedBorderColor = HG.Line,
                ),
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(list, key = { it.id }) { friend ->
                ContactRow(
                    friend = friend,
                    onClick = {
                        if (friend.status == FriendStatus.NONE) {
                            vm.navigate(Screen.Wrap(friend.id))
                        } else {
                            vm.toast("You've already sent ${friend.firstName} a gift 🎁")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun InfoBanner(emoji: String, text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(HG.lavenderCard)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 26.sp)
        Spacer(Modifier.width(12.dp))
        Label(text, color = HG.Purple800, size = 13.sp, weight = FontWeight.SemiBold)
    }
}

@Composable
private fun ContactRow(friend: Friend, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(friend.initials, friend.colorArgb, size = 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(friend.name, fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HG.Ink900)
            Label(friend.relation, size = 12.sp)
        }
        if (friend.status == FriendStatus.NONE) {
            ChipButton("Gift 🎁", onClick = onClick, background = HG.Purple600, content = HG.White)
        } else {
            StatusPill(friend.status.label, background = HG.Lavender100, content = HG.Purple700)
        }
    }
}

// ------------------------------------------------------------------ pick a WhatsApp group

@Composable
fun PickGroupScreen(state: AppState, vm: AppViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .background(HG.White)
            .navigationBarsPadding(),
    ) {
        TopBar("Drop gifts in a group", onBack = { vm.back() }, dark = false)
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoBanner(
                emoji = "👀",
                text = "Post 5 gifts in a WhatsApp group. The first 5 to open each get 700 coins, and then they guess which of you sent them.",
            )
            Label("Your groups", color = HG.Ink900, weight = FontWeight.ExtraBold, size = 15.sp)
            state.groups.forEach { group ->
                GroupRow(group = group, onClick = { vm.navigate(Screen.Wrap(group.claimerId, group.id)) })
            }
            Label(
                "Fair play: one gift per person, and each gift needs a new HabitGold account to claim.",
                color = HG.Ink300,
                size = 11.sp,
            )
        }
    }
}

@Composable
private fun GroupRow(group: SantaGroup, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, HG.Line, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(HG.Lavender100),
            contentAlignment = Alignment.Center,
        ) {
            Text(group.emoji, fontSize = 22.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(group.name, fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HG.Ink900)
            Row(verticalAlignment = Alignment.CenterVertically) {
                HgIcon(LineIcon.USERS, size = 14.dp, color = HG.Ink500, strokeDp = 1.4f)
                Spacer(Modifier.width(4.dp))
                Label("${group.members} members · WhatsApp group", size = 12.sp)
            }
        }
        ChipButton("Drop 5 🎁", onClick = onClick, background = HG.Purple600, content = HG.White)
    }
}

// ------------------------------------------------------------------ wrap the gift

private val Notes = listOf(
    "Merry Christmas! 🎄",
    "Let's save together this year ✨",
    "A little gold for a golden friend 💛",
)

@Composable
fun WrapGiftScreen(friendId: Int, groupId: Int, state: AppState, vm: AppViewModel) {
    val friend = state.friends.firstOrNull { it.id == friendId } ?: return
    val group = state.groups.firstOrNull { it.id == groupId }
    val context = LocalContext.current
    var wrap by remember { mutableStateOf(WrapStyle.BERRY) }
    var note by remember { mutableStateOf(Notes[0]) }
    val transition = rememberInfiniteTransition(label = "wrap")
    val bob by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )

    Box(Modifier.fillMaxSize()) {
        NightBackdrop(Modifier.matchParentSize())
        Column(Modifier.fillMaxSize()) {
            TopBar(if (group != null) "Wrap 5 gifts" else "Wrap your gift", onBack = { vm.back() }, dark = true)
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
                        .height(210.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    SunburstRays(Modifier.size(260.dp), alpha = 0.35f)
                    GiftBox(
                        base = Color(wrap.baseArgb),
                        ribbon = Color(wrap.ribbonArgb),
                        pattern = Color(wrap.patternArgb),
                        modifier = Modifier
                            .size(180.dp)
                            .offset(y = bob.dp),
                        wiggle = bob * 0.5f,
                    )
                    if (group != null) {
                        StatusPill(
                            "× 5",
                            background = HG.Gold400,
                            content = HG.Ink900,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 24.dp, end = 40.dp),
                        )
                    }
                }
                FrostCard {
                    if (group != null) {
                        InfoLine("To", "${group.emoji} ${group.name} (${group.members})")
                        Spacer(Modifier.height(6.dp))
                        InfoLine("From", "🤫 Someone in the group")
                    } else {
                        InfoLine("To", friend.name)
                        Spacer(Modifier.height(6.dp))
                        InfoLine("From", "🤫 Secret Santa")
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CoinDot(20.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (group != null) "5 × 700 coins" else "700 HabitGold coins",
                            fontFamily = Jakarta,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = HG.White,
                        )
                        Spacer(Modifier.weight(1f))
                        Label(if (group != null) "first 5 to open" else "₹7 · on HabitGold", color = HG.Gold300, weight = FontWeight.Bold)
                    }
                }
                Label("Wrapping paper", color = HG.White, weight = FontWeight.Bold, size = 14.sp)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WrapStyle.entries.forEach { style ->
                        SelectChip(style.title, selected = wrap == style, onClick = { wrap = style }, dark = true)
                    }
                }
                Label("Add a note", color = HG.White, weight = FontWeight.Bold, size = 14.sp)
                Notes.forEach { n ->
                    SelectChip(n, selected = note == n, onClick = { note = n }, dark = true, modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(130.dp))
            }
        }
        BottomCta(dark = true) {
            GoldButton(
                if (group != null) "Post in ${group.name} 💬" else "Send on WhatsApp 💬",
                onClick = {
                    if (group != null) {
                        val gift = vm.sendGroupGift(group.id, wrap, note)
                        if (gift != null) ShareHelper.shareToWhatsApp(context, ShareHelper.groupMessage(group.name, note, gift.code))
                    } else {
                        val gift = vm.sendGift(friend.id, wrap, note)
                        ShareHelper.shareToWhatsApp(context, ShareHelper.giftMessage(friend.firstName, note, gift.code))
                    }
                },
            )
            Label(
                "No WhatsApp? The share sheet opens instead.",
                modifier = Modifier.fillMaxWidth(),
                color = HG.White.copy(alpha = 0.6f),
                size = 11.sp,
                align = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Label(label, color = HG.White.copy(alpha = 0.6f), modifier = Modifier.width(56.dp))
        Text(value, fontFamily = Jakarta, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = HG.White)
    }
}

// ------------------------------------------------------------------ gift sent

@Composable
fun GiftSentScreen(friendId: Int, groupId: Int, state: AppState, vm: AppViewModel) {
    val friend = state.friends.firstOrNull { it.id == friendId } ?: return
    val group = state.groups.firstOrNull { it.id == groupId }
    val gift = state.gifts.lastOrNull { it.friendId == friendId && it.groupId == groupId }
    val wrap = gift?.wrap ?: WrapStyle.BERRY
    val trigger = remember { System.nanoTime() }
    val fly = remember { Animatable(0f) }
    LaunchedEffect(Unit) { fly.animateTo(1f, tween(1100, easing = FastOutSlowInEasing)) }
    val transition = rememberInfiniteTransition(label = "sent")
    val float by transition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "float",
    )

    BackHandler { vm.popTo(Screen.SantaHub) }

    val title = if (group != null) "5 gifts dropped in ${group.name}!" else "Gift sent to ${friend.firstName}!"
    val steps = if (group != null) {
        listOf(
            "🏃  The first 5 people in ${group.name} to open the link each get 700 coins",
            "🤔  Each of them guesses which of the ${group.members} members is their Santa",
            "⭐  When they save ₹10, open Secret Santa together to light their star and win up to ₹25",
        )
    } else {
        listOf(
            "🎁  ${friend.firstName} unwraps 700 coins and guesses who sent them",
            "💰  They save ₹10, and the coins turn into real gold",
            "⭐  You both open Secret Santa, light their star and you win a scratch card worth up to ₹25",
        )
    }

    Box(Modifier.fillMaxSize()) {
        NightBackdrop(Modifier.matchParentSize())
        ConfettiBurst(trigger = trigger, modifier = Modifier.matchParentSize())
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(20.dp))
            Box(Modifier.size(220.dp), contentAlignment = Alignment.Center) {
            SunburstRays(Modifier.matchParentSize(), alpha = fly.value)
            GiftBox(
                base = Color(wrap.baseArgb),
                ribbon = Color(wrap.ribbonArgb),
                pattern = Color(wrap.patternArgb),
                modifier = Modifier
                    .size(150.dp)
                    .graphicsLayer {
                        val p = fly.value
                        translationY = (1f - p) * 160f + float * 2f
                        scaleX = 0.6f + 0.4f * p
                        scaleY = 0.6f + 0.4f * p
                        alpha = p
                    },
                wiggle = float,
            )
            }
            Spacer(Modifier.height(8.dp))
            Text(title, style = DisplayStyle.copy(color = HG.White, fontSize = 30.sp), textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Label(
                "Your name stays secret until they guess 🤫",
                color = HG.White.copy(alpha = 0.75f),
                align = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            FrostCard {
                Label("What happens next", color = HG.Gold300, weight = FontWeight.ExtraBold, size = 14.sp)
                Spacer(Modifier.height(8.dp))
                steps.forEach {
                    Label(it, color = HG.White, size = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
                }
            }
            Spacer(Modifier.height(160.dp))
        }
        BottomCta(dark = true) {
            val cta = if (group != null) "📱 ${friend.firstName} opens it first (demo)" else "📱 Open on ${friend.firstName}'s phone (demo)"
            GoldButton(cta, onClick = { vm.openOnFriendsPhone() })
            GhostButton("Back to Secret Santa", onClick = { vm.popTo(Screen.SantaHub) }, dark = true)
        }
    }
}
