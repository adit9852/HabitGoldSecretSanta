package com.aditya.habitgoldsanta.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import com.aditya.habitgoldsanta.data.Persona
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.aditya.habitgoldsanta.ui.components.HgIcon
import com.aditya.habitgoldsanta.ui.components.LineIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aditya.habitgoldsanta.data.AppState
import com.aditya.habitgoldsanta.data.AppViewModel
import com.aditya.habitgoldsanta.data.Screen
import com.aditya.habitgoldsanta.data.isTab
import com.aditya.habitgoldsanta.ui.components.ConfettiBurst
import com.aditya.habitgoldsanta.ui.screens.GiftReceivedScreen
import com.aditya.habitgoldsanta.ui.screens.GiftSentScreen
import com.aditya.habitgoldsanta.ui.screens.GuessSantaScreen
import com.aditya.habitgoldsanta.ui.screens.HistoryScreen
import com.aditya.habitgoldsanta.ui.screens.HomeScreen
import com.aditya.habitgoldsanta.ui.screens.HowItWorksScreen
import com.aditya.habitgoldsanta.ui.screens.PaymentScreen
import com.aditya.habitgoldsanta.ui.screens.PickFriendScreen
import com.aditya.habitgoldsanta.ui.screens.PickGroupScreen
import com.aditya.habitgoldsanta.ui.screens.RedeemScreen
import com.aditya.habitgoldsanta.ui.screens.RewardsScreen
import com.aditya.habitgoldsanta.ui.screens.SantaHubScreen
import com.aditya.habitgoldsanta.ui.screens.SaveTenScreen
import com.aditya.habitgoldsanta.ui.screens.ScratchScreen
import com.aditya.habitgoldsanta.ui.screens.StreakScreen
import com.aditya.habitgoldsanta.ui.screens.WrapGiftScreen
import com.aditya.habitgoldsanta.ui.theme.HG
import com.aditya.habitgoldsanta.ui.theme.Jakarta

@Composable
fun HabitGoldApp(vm: AppViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.message?.id) {
        val message = state.message ?: return@LaunchedEffect
        Toast.makeText(context, message.text, Toast.LENGTH_SHORT).show()
        vm.consumeMessage()
    }

    val stack = state.currentStack
    val screen = stack.last()
    // Back on the friend's first screen returns to the sender's phone instead of closing the demo.
    BackHandler(enabled = stack.size > 1 || !state.isSender) {
        if (stack.size > 1) vm.back() else vm.switchPersona()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(HG.White),
    ) {
        Column(Modifier.fillMaxSize()) {
            DemoStrip(state = state, onSwitch = { vm.switchPersona() })
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                // Going deeper slides in from the right, going back slides the other way; tabs and switching
                // phones crossfade. Keyed by persona too, so switching phones animates even when both show Home.
                AnimatedContent(
                    targetState = NavKey(state.persona, screen, stack.size),
                    transitionSpec = {
                        val samePhone = initialState.persona == targetState.persona
                        val slide = tween<IntOffset>(340, easing = FastOutSlowInEasing)
                        when {
                            samePhone && targetState.depth > initialState.depth ->
                                (slideInHorizontally(slide) { it / 4 } + fadeIn(tween(280))) togetherWith
                                    (slideOutHorizontally(slide) { -it / 12 } + fadeOut(tween(220)))
                            samePhone && targetState.depth < initialState.depth ->
                                (slideInHorizontally(slide) { -it / 12 } + fadeIn(tween(280))) togetherWith
                                    (slideOutHorizontally(slide) { it / 4 } + fadeOut(tween(220)))
                            else -> fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                        }
                    },
                    contentKey = { it.persona to it.screen },
                    label = "screen",
                ) { key ->
                    ScreenHost(screen = key.screen, state = state, vm = vm)
                }
            }
            if (screen.isTab) {
                BottomBar(
                    selected = screen,
                    rewardsBadge = state.isSender && state.scratchCards.any { !it.scratched },
                    onSelect = { vm.selectTab(it) },
                )
            }
        }
        ConfettiBurst(trigger = state.celebrateId, modifier = Modifier.fillMaxSize())
    }
}

/** What the screen host animates between: which phone, which screen, and how deep in the back stack. */
private data class NavKey(val persona: Persona, val screen: Screen, val depth: Int)

@Composable
private fun ScreenHost(screen: Screen, state: AppState, vm: AppViewModel) {
    when (screen) {
        Screen.Home -> HomeScreen(state, vm)
        Screen.Rewards -> RewardsScreen(state, vm)
        Screen.History -> HistoryScreen(state)
        Screen.SantaHub -> SantaHubScreen(state, vm)
        Screen.HowItWorks -> HowItWorksScreen(vm)
        Screen.PickFriend -> PickFriendScreen(state, vm)
        Screen.PickGroup -> PickGroupScreen(state, vm)
        is Screen.Wrap -> WrapGiftScreen(screen.friendId, screen.groupId, state, vm)
        is Screen.Sent -> GiftSentScreen(screen.friendId, screen.groupId, state, vm)
        Screen.GiftReceived -> GiftReceivedScreen(state, vm)
        Screen.Guess -> GuessSantaScreen(state, vm)
        Screen.SaveTen -> SaveTenScreen(state, vm)
        is Screen.Payment -> PaymentScreen(screen.rupees, state, vm)
        Screen.Streak -> StreakScreen(state, vm)
        is Screen.Scratch -> ScratchScreen(screen.cardId, state, vm)
        Screen.Redeem -> RedeemScreen(state, vm)
    }
}

/** Thin strip at the very top that makes the two-phone demo obvious in a screen recording. */
@Composable
private fun DemoStrip(state: AppState, onSwitch: () -> Unit) {
    val who = if (state.isSender) {
        "📱 ${state.userName}'s phone"
    } else {
        "📱 ${state.receiverFriend?.firstName ?: "Friend"}'s phone"
    }
    val other = if (state.isSender) state.receiverFriend?.firstName else state.userName
    Row(
        Modifier
            .fillMaxWidth()
            .background(HG.Night900)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "DEMO",
            modifier = Modifier
                .clip(CircleShape)
                .background(HG.Gold400)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            fontFamily = Jakarta,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            color = HG.Ink900,
        )
        Spacer(Modifier.width(10.dp))
        Text(who, fontFamily = Jakarta, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = HG.White)
        Spacer(Modifier.weight(1f))
        Text(
            if (other != null) "Switch to $other ⇄" else "Send a gift to switch",
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onSwitch)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            fontFamily = Jakarta,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = HG.Gold300,
        )
    }
}

@Composable
private fun BottomBar(selected: Screen, rewardsBadge: Boolean, onSelect: (Screen) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(HG.White),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(HG.Line),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                Triple(Screen.Home, LineIcon.HOME, "Home"),
                Triple(Screen.Rewards, LineIcon.GIFT, "Rewards"),
                Triple(Screen.History, LineIcon.HISTORY, "History"),
            ).forEach { (tab, icon, label) ->
                val active = tab == selected
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(tab) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .width(52.dp)
                            .height(28.dp)
                            .clip(CircleShape)
                            .background(if (active) HG.Lavender100 else Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        HgIcon(icon, size = 22.dp, color = if (active) HG.Purple600 else HG.Ink300)
                        if (tab == Screen.Rewards && rewardsBadge) {
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 2.dp, end = 12.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(HG.Berry500),
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        label,
                        fontFamily = Jakarta,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = 12.sp,
                        color = if (active) HG.Purple600 else HG.Ink500,
                    )
                }
            }
        }
    }
}
