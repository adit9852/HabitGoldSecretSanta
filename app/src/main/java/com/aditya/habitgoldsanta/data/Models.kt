package com.aditya.habitgoldsanta.data

import java.util.Locale
import kotlin.random.Random

/** Every number the Secret Santa program runs on. Kept in one place so the deck and the app agree. */
object Rules {
    const val COINS_PER_RUPEE = 100
    const val GIFT_COINS = 700            // ₹7, locked until the friend saves
    const val MIN_SAVE_RUPEES = 10        // friend's first save that unlocks the gift
    const val GUESS_BONUS = 100           // guessing your Santa right grows the gift
    const val STREAK_DAYS = 7
    const val STREAK_BONUS = 1_000        // to the friend and to the sender
    const val LADDER_THREE_BONUS = 1_000  // 3 stars lit
    const val LADDER_FIVE_BONUS = 2_500   // all 5 stars lit: top star
    const val TREE_SLOTS = 5
    const val MIN_REDEEM_COINS = 1_000    // same as HabitGold's "Redeem to Gold (Min ₹10)"
    const val MAX_SCRATCH_COINS = 2_500   // "win up to ₹25"
    const val MIN_DAILY_RUPEES = 10        // any amount from ₹10/day (₹23 is fine)
    const val GOLD_PRICE_PER_GRAM = 13_452.18 // dummy price
    const val GST = 0.03

    /** 70%: 300–600 · 25%: 700–1,200 · 4.5%: 1,500–2,000 · 0.5%: 2,500. Average ≈ 640 coins (₹6.40). */
    fun rollScratchCoins(random: Random): Int {
        val r = random.nextDouble()
        val coins = when {
            r < 0.70 -> random.nextInt(300, 601)
            r < 0.95 -> random.nextInt(700, 1201)
            r < 0.995 -> random.nextInt(1500, 2001)
            else -> MAX_SCRATCH_COINS
        }
        return coins / 10 * 10
    }

    fun coinsToRupees(coins: Int): Double = coins / COINS_PER_RUPEE.toDouble()

    /** Gold bought for an amount that already includes 3% GST. */
    fun rupeesToGrams(rupeesInclGst: Double): Double = rupeesInclGst / (1 + GST) / GOLD_PRICE_PER_GRAM
}

enum class Persona { SENDER, RECEIVER }

enum class FriendStatus(val label: String) {
    NONE("Not invited"),
    INVITED("Gift sent"),
    OPENED("Opened gift"),
    SAVED("Saved ₹10"),
}

data class Friend(
    val id: Int,
    val name: String,
    val relation: String,
    val colorArgb: Long,
    val status: FriendStatus = FriendStatus.NONE,
    val onPageNow: Boolean = false,
    val starLit: Boolean = false,
    val streakDays: Int = 0,
    val streakDone: Boolean = false,
    val treeSlot: Int = -1,
) {
    val firstName: String get() = name.substringBefore(' ')
    val initials: String
        get() = name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
}

enum class WrapStyle(val title: String, val baseArgb: Long, val ribbonArgb: Long, val patternArgb: Long) {
    BERRY("Berry stripes", 0xFFD7263D, 0xFFF5C61A, 0xFFFFFFFF),
    EVERGREEN("Evergreen", 0xFF1E7A4C, 0xFFD7263D, 0xFFFBE499),
    ROYAL("Royal gold", 0xFF7B2CBF, 0xFFF5C61A, 0xFFFBE499),
}

/** A WhatsApp group the sender can drop gifts into. [claimerId] is the member who opens it in the demo. */
data class SantaGroup(
    val id: Int,
    val name: String,
    val emoji: String,
    val members: Int,
    val claimerId: Int,
    val guessNames: List<String>,
)

data class Gift(
    val code: String,
    val friendId: Int,
    val wrap: WrapStyle,
    val message: String,
    val coins: Int = Rules.GIFT_COINS,
    val groupId: Int = -1,
    val claims: Int = 1,
) {
    val isGroup: Boolean get() = groupId >= 0
}

data class ScratchCardItem(
    val id: Int,
    val friendId: Int,
    val friendName: String,
    val coins: Int,
    val reason: String,
    val scratched: Boolean = false,
)

data class Wallet(
    val goldGrams: Double,
    val investedRupees: Double,
    val coins: Int,
    val lockedCoins: Int = 0,
    val redeemedCoins: Int = 0,
) {
    val goldValue: Double get() = goldGrams * Rules.GOLD_PRICE_PER_GRAM
}

data class Txn(
    val id: Int,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val positive: Boolean = true,
)

/** The friend's phone in the demo (the person who received the gift). */
data class ReceiverState(
    val friendId: Int,
    val giftCode: String,
    val fromGroupId: Int = -1,
    val wallet: Wallet = Wallet(goldGrams = 0.0, investedRupees = 0.0, coins = 0, lockedCoins = 0),
    val opened: Boolean = false,
    val guessedRight: Boolean? = null,
    val saved: Boolean = false,
    val paidRupees: Int = 0,
    val planActive: Boolean = false,
    val planPerDay: Int = 0,
    val streakDays: Int = 0,
    val txns: List<Txn> = emptyList(),
)

sealed interface Screen {
    data object Home : Screen
    data object Rewards : Screen
    data object History : Screen
    data object SantaHub : Screen
    data object HowItWorks : Screen
    data object PickFriend : Screen
    data object PickGroup : Screen
    /** [friendId] is the recipient, or the demo claimer when [groupId] ≥ 0 (a group drop). */
    data class Wrap(val friendId: Int, val groupId: Int = -1) : Screen
    data class Sent(val friendId: Int, val groupId: Int = -1) : Screen
    data object GiftReceived : Screen
    data object Guess : Screen
    data object SaveTen : Screen
    data class Payment(val rupees: Int) : Screen
    data object Streak : Screen
    data class Scratch(val cardId: Int) : Screen
    data object Redeem : Screen
}

val Screen.isTab: Boolean get() = this == Screen.Home || this == Screen.Rewards || this == Screen.History

data class UiMessage(val id: Long, val text: String)

data class AppState(
    val persona: Persona = Persona.SENDER,
    val senderStack: List<Screen> = listOf(Screen.Home),
    val receiverStack: List<Screen> = listOf(Screen.GiftReceived),
    val userName: String,
    val wallet: Wallet,
    val friends: List<Friend>,
    val groups: List<SantaGroup>,
    val gifts: List<Gift>,
    val scratchCards: List<ScratchCardItem>,
    val santaCoinsEarned: Int,
    val ladderThreeClaimed: Boolean = false,
    val ladderFiveClaimed: Boolean = false,
    val txns: List<Txn>,
    val receiver: ReceiverState? = null,
    val message: UiMessage? = null,
    val celebrateId: Long = 0L,
) {
    val isSender: Boolean get() = persona == Persona.SENDER
    val currentStack: List<Screen> get() = if (isSender) senderStack else receiverStack
    val receiverFriend: Friend? get() = receiver?.let { r -> friends.firstOrNull { it.id == r.friendId } }
    val receiverGroup: SantaGroup? get() = receiver?.let { r -> groups.firstOrNull { it.id == r.fromGroupId } }
    val currentWallet: Wallet get() = if (isSender) wallet else receiver?.wallet ?: Wallet(0.0, 0.0, 0)
    val currentUserName: String get() = if (isSender) userName else receiverFriend?.firstName ?: "Friend"
    val currentTxns: List<Txn> get() = if (isSender) txns else receiver?.txns ?: emptyList()
    val litCount: Int get() = friends.count { it.starLit }
    val invitedFriends: List<Friend> get() = friends.filter { it.status != FriendStatus.NONE }
}

object Fmt {
    fun int(value: Int): String = String.format(Locale.ENGLISH, "%,d", value)
    fun rupees(value: Double): String = "₹" + String.format(Locale.ENGLISH, "%,.2f", value)
    fun rupeesShort(value: Double): String =
        if (value % 1.0 == 0.0) "₹" + String.format(Locale.ENGLISH, "%,d", value.toLong()) else rupees(value)
    fun grams(value: Double): String = String.format(Locale.ENGLISH, "%.4f g", value)
    fun coins(value: Int): String = int(value) + " coins"
}
