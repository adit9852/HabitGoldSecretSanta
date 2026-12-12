package com.aditya.habitgoldsanta.data

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

/**
 * Holds the whole dummy app: Aditya's phone (sender) and, after a gift is sent, the friend's phone (receiver).
 * Every action is local and instant; nothing touches a network or real money.
 */
class AppViewModel : ViewModel() {

    private val _state = MutableStateFlow(DemoData.initialState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val random = Random(System.currentTimeMillis())
    private var nextId = 1_000

    private fun newId(): Int = nextId++

    // ---------------------------------------------------------------- navigation

    fun navigate(screen: Screen) = _state.update { it.withStack(it.currentStack + screen) }

    /** Returns true when a screen was popped (so the system back can close the app otherwise). */
    fun back(): Boolean {
        val stack = _state.value.currentStack
        if (stack.size <= 1) return false
        _state.update { it.withStack(it.currentStack.dropLast(1)) }
        return true
    }

    fun selectTab(tab: Screen) = _state.update { it.withStack(listOf(tab)) }

    fun popTo(screen: Screen) = _state.update { s ->
        val stack = s.currentStack
        val index = stack.lastIndexOf(screen)
        if (index >= 0) s.withStack(stack.take(index + 1)) else s.withStack(listOf(Screen.Home, screen))
    }

    fun toast(text: String) = _state.update { it.copy(message = message(text)) }

    fun consumeMessage() = _state.update { it.copy(message = null) }

    // ---------------------------------------------------------------- demo phone switch

    fun switchPersona() = _state.update { s ->
        val r = s.receiver
            ?: return@update s.copy(message = message("Send a Secret Santa gift first, then open it on your friend's phone."))
        when {
            s.isSender -> s.copy(persona = Persona.RECEIVER)
            else -> s.copy(
                persona = Persona.SENDER,
                // Coming back from the friend's phone lands on the tree, ready to light their star.
                senderStack = s.senderStack.let { stack ->
                    val hub = stack.lastIndexOf(Screen.SantaHub)
                    if (stack.last() is Screen.Sent && hub >= 0) stack.take(hub + 1) else stack
                },
                // The friend was just in the app, so they count as "on the Secret Santa page" right now.
                friends = s.friends.map { f ->
                    if (f.id == r.friendId && f.status == FriendStatus.SAVED && !f.starLit) f.copy(onPageNow = true) else f
                },
            )
        }
    }

    fun openOnFriendsPhone() = _state.update { s ->
        val r = s.receiver ?: return@update s
        s.copy(
            persona = Persona.RECEIVER,
            receiverStack = if (r.opened) listOf(Screen.Home) else listOf(Screen.GiftReceived),
        )
    }

    // ---------------------------------------------------------------- sender: send a gift

    fun sendGift(friendId: Int, wrap: WrapStyle, note: String): Gift {
        val gift = Gift(code = newCode(), friendId = friendId, wrap = wrap, message = note)
        _state.update { s ->
            val slot = s.freeTreeSlot()
            s.copy(
                gifts = s.gifts + gift,
                friends = s.friends.map { f ->
                    if (f.id == friendId) {
                        f.copy(status = FriendStatus.INVITED, treeSlot = if (f.treeSlot >= 0) f.treeSlot else slot)
                    } else f
                },
                receiver = ReceiverState(friendId = friendId, giftCode = gift.code),
                senderStack = s.senderStack + Screen.Sent(friendId),
            )
        }
        return gift
    }

    /**
     * Drops [Gift.claims] gifts into a WhatsApp group. The first members to open each get 700 coins.
     * In the demo the group's claimer (e.g. Rahul for College Gang) is the one who opens it.
     */
    fun sendGroupGift(groupId: Int, wrap: WrapStyle, note: String): Gift? {
        val group = _state.value.groups.firstOrNull { it.id == groupId } ?: return null
        val gift = Gift(
            code = newCode(),
            friendId = group.claimerId,
            wrap = wrap,
            message = note,
            groupId = group.id,
            claims = 5,
        )
        _state.update { s ->
            s.copy(
                gifts = s.gifts + gift,
                receiver = ReceiverState(friendId = group.claimerId, giftCode = gift.code, fromGroupId = group.id),
                senderStack = s.senderStack + Screen.Sent(group.claimerId, group.id),
            )
        }
        return gift
    }

    /** A gift link opened from outside (WhatsApp or adb). Unknown codes become a demo gift for Rahul. */
    fun openGiftLink(code: String) = _state.update { s ->
        val known = s.gifts.firstOrNull { it.code.equals(code, ignoreCase = true) }
        val gift = known ?: Gift(code.uppercase(), DemoData.RAHUL_ID, WrapStyle.BERRY, "Merry Christmas! 🎄")
        val slot = s.freeTreeSlot()
        val friends = s.friends.map { f ->
            if (f.id == gift.friendId && f.status == FriendStatus.NONE) {
                f.copy(status = FriendStatus.INVITED, treeSlot = if (f.treeSlot >= 0) f.treeSlot else slot)
            } else f
        }
        val existing = s.receiver
        val receiver = if (existing != null && existing.friendId == gift.friendId) existing
        else ReceiverState(friendId = gift.friendId, giftCode = gift.code)
        s.copy(
            gifts = if (known == null) s.gifts + gift else s.gifts,
            friends = friends,
            receiver = receiver,
            persona = Persona.RECEIVER,
            receiverStack = if (receiver.opened) listOf(Screen.Home) else listOf(Screen.GiftReceived),
        )
    }

    // ---------------------------------------------------------------- receiver: unwrap, guess, save

    fun receiverOpenGift() = _state.update { s ->
        val r = s.receiver ?: return@update s
        if (r.opened) return@update s
        s.copy(
            receiver = r.copy(
                opened = true,
                wallet = r.wallet.copy(lockedCoins = r.wallet.lockedCoins + Rules.GIFT_COINS),
                txns = listOf(Txn(newId(), "🎁", "Secret Santa gift", "Locked until you save ₹10", "+700 coins")) + r.txns,
            ),
            friends = s.friends.map { f ->
                when {
                    f.id != r.friendId -> f
                    f.status == FriendStatus.INVITED -> f.copy(status = FriendStatus.OPENED)
                    // Claimed from a group drop: they appear on the sender's tree now.
                    f.status == FriendStatus.NONE -> f.copy(
                        status = FriendStatus.OPENED,
                        treeSlot = if (f.treeSlot >= 0) f.treeSlot else s.freeTreeSlot(),
                    )
                    else -> f
                }
            },
        )
    }

    fun receiverGuess(correct: Boolean) = _state.update { s ->
        val r = s.receiver ?: return@update s
        if (r.guessedRight != null) return@update s
        val bonus = if (correct) Rules.GUESS_BONUS else 0
        s.copy(
            receiver = r.copy(
                guessedRight = correct,
                wallet = r.wallet.copy(lockedCoins = r.wallet.lockedCoins + bonus),
                txns = if (correct) {
                    listOf(Txn(newId(), "🕵️", "Guessed your Santa", "Added to your gift", "+100 coins")) + r.txns
                } else r.txns,
            ),
        )
    }

    fun receiverPay(rupees: Int) = _state.update { s ->
        val r = s.receiver ?: return@update s
        if (r.saved) return@update s
        val locked = r.wallet.lockedCoins
        val giftRupees = Rules.coinsToRupees(locked)
        val grams = Rules.rupeesToGrams(rupees + giftRupees)
        s.copy(
            receiver = r.copy(
                saved = true,
                paidRupees = rupees,
                wallet = r.wallet.copy(
                    goldGrams = r.wallet.goldGrams + grams,
                    investedRupees = r.wallet.investedRupees + rupees,
                    lockedCoins = 0,
                ),
                txns = listOf(
                    Txn(newId(), "✨", "Santa coins became gold", Fmt.coins(locked), "+" + Fmt.rupeesShort(giftRupees)),
                    Txn(newId(), "🛒", "Instant Gold purchase", "Just now · " + Fmt.grams(grams), Fmt.rupeesShort(rupees.toDouble())),
                ) + r.txns,
            ),
            friends = s.friends.map { f -> if (f.id == r.friendId) f.copy(status = FriendStatus.SAVED) else f },
            celebrateId = System.nanoTime(),
        )
    }

    fun receiverAfterPayment() = _state.update { it.copy(receiverStack = listOf(Screen.Home, Screen.Streak)) }

    fun receiverStartPlan(perDay: Int) = _state.update { s ->
        val r = s.receiver ?: return@update s
        if (r.planActive) return@update s
        val grams = Rules.rupeesToGrams(perDay.toDouble())
        s.copy(
            receiver = r.copy(
                planActive = true,
                planPerDay = perDay,
                streakDays = 1,
                wallet = r.wallet.copy(
                    goldGrams = r.wallet.goldGrams + grams,
                    investedRupees = r.wallet.investedRupees + perDay,
                ),
                txns = listOf(Txn(newId(), "📅", "Daily gold savings · Day 1", "UPI Autopay set up", "₹$perDay")) + r.txns,
            ),
            friends = s.friends.map { f -> if (f.id == r.friendId) f.copy(streakDays = 1) else f },
        )
    }

    /** Demo control: moves the friend's streak forward by one day. */
    fun receiverNextDay() = _state.update { s ->
        val r = s.receiver ?: return@update s
        if (!r.planActive || r.streakDays >= Rules.STREAK_DAYS) return@update s
        val day = r.streakDays + 1
        val grams = Rules.rupeesToGrams(r.planPerDay.toDouble())
        val done = day == Rules.STREAK_DAYS
        val friendName = s.receiverFriend?.firstName ?: "Your friend"
        var receiverTxns = listOf(Txn(newId(), "📅", "Daily gold savings · Day $day", "UPI Autopay", "₹${r.planPerDay}")) + r.txns
        if (done) receiverTxns = listOf(Txn(newId(), "🔥", "7-day streak bonus", "Secret Santa", "+1,000 coins")) + receiverTxns
        s.copy(
            receiver = r.copy(
                streakDays = day,
                wallet = r.wallet.copy(
                    goldGrams = r.wallet.goldGrams + grams,
                    investedRupees = r.wallet.investedRupees + r.planPerDay,
                    coins = r.wallet.coins + if (done) Rules.STREAK_BONUS else 0,
                ),
                txns = receiverTxns,
            ),
            friends = s.friends.map { f ->
                if (f.id == r.friendId) f.copy(streakDays = day, streakDone = done || f.streakDone) else f
            },
            wallet = if (done) s.wallet.copy(coins = s.wallet.coins + Rules.STREAK_BONUS) else s.wallet,
            santaCoinsEarned = s.santaCoinsEarned + if (done) Rules.STREAK_BONUS else 0,
            txns = if (done) {
                listOf(Txn(newId(), "🔥", "$friendName finished a 7-day streak", "Secret Santa bonus", "+1,000 coins")) + s.txns
            } else s.txns,
            celebrateId = if (done) System.nanoTime() else s.celebrateId,
            message = if (done) message("Streak complete! You and your Santa both got 1,000 coins 🎉") else s.message,
        )
    }

    // ---------------------------------------------------------------- sender: stars, scratch cards, ladder

    fun lightStar(friendId: Int) = _state.update { s ->
        val f = s.friends.firstOrNull { it.id == friendId } ?: return@update s
        when {
            f.starLit -> s.copy(message = message("${f.firstName}'s star is already shining ⭐"))
            f.status != FriendStatus.SAVED ->
                s.copy(message = message("${f.firstName} needs to save ₹10 first. Send a nudge on WhatsApp!"))
            !f.onPageNow ->
                s.copy(message = message("${f.firstName} isn't on this page right now. You both need it open to light a star."))
            else -> {
                val card = ScratchCardItem(
                    id = newId(),
                    friendId = f.id,
                    friendName = f.firstName,
                    coins = Rules.rollScratchCoins(random),
                    reason = "${f.firstName} lit a star with you",
                )
                val friends = s.friends.map { if (it.id == f.id) it.copy(starLit = true, onPageNow = false) else it }
                val lit = friends.count { it.starLit }
                var bonus = 0
                var three = s.ladderThreeClaimed
                var five = s.ladderFiveClaimed
                val bonusTxns = mutableListOf<Txn>()
                if (lit >= 3 && !three) {
                    three = true; bonus += Rules.LADDER_THREE_BONUS
                    bonusTxns += Txn(newId(), "🌟", "3 stars lit", "Secret Santa ladder", "+1,000 coins")
                }
                if (lit >= Rules.TREE_SLOTS && !five) {
                    five = true; bonus += Rules.LADDER_FIVE_BONUS
                    bonusTxns += Txn(newId(), "🎄", "Top star lit!", "Secret Santa ladder", "+2,500 coins")
                }
                val text = when {
                    bonus >= Rules.LADDER_FIVE_BONUS -> "Your tree is complete! +${Fmt.int(bonus)} bonus coins and a scratch card 🎄"
                    bonus > 0 -> "3 stars lit! +1,000 bonus coins and a scratch card 🌟"
                    else -> "Star lit with ${f.firstName}! You won a scratch card 🎟️"
                }
                s.copy(
                    friends = friends,
                    scratchCards = s.scratchCards + card,
                    ladderThreeClaimed = three,
                    ladderFiveClaimed = five,
                    wallet = s.wallet.copy(coins = s.wallet.coins + bonus),
                    santaCoinsEarned = s.santaCoinsEarned + bonus,
                    txns = bonusTxns.reversed() + s.txns,
                    celebrateId = System.nanoTime(),
                    message = message(text),
                )
            }
        }
    }

    fun scratchReveal(cardId: Int) = _state.update { s ->
        val card = s.scratchCards.firstOrNull { it.id == cardId } ?: return@update s
        if (card.scratched) return@update s
        s.copy(
            scratchCards = s.scratchCards.map { if (it.id == cardId) it.copy(scratched = true) else it },
            wallet = s.wallet.copy(coins = s.wallet.coins + card.coins),
            santaCoinsEarned = s.santaCoinsEarned + card.coins,
            txns = listOf(
                Txn(newId(), "🎟️", "Scratch card won", "Secret Santa · ${card.friendName}", "+${Fmt.int(card.coins)} coins"),
            ) + s.txns,
            celebrateId = System.nanoTime(),
        )
    }

    /** Demo control: two more friends receive a gift, save ₹10 and open the page, ready to be lit. */
    fun demoFriendsJoin() = _state.update { s ->
        var friends = s.friends
        val candidates = friends.filter { !it.starLit && it.status != FriendStatus.SAVED && it.id != s.receiver?.friendId }
            .sortedByDescending { it.status.ordinal }
            .take(2)
        if (candidates.isEmpty()) return@update s.copy(message = message("Everyone has joined already 🎄"))
        candidates.forEach { c ->
            val used = friends.map { it.treeSlot }.filter { it >= 0 }.toSet()
            val slot = (0 until Rules.TREE_SLOTS).firstOrNull { it !in used } ?: -1
            friends = friends.map { f ->
                if (f.id == c.id) {
                    f.copy(
                        status = FriendStatus.SAVED,
                        onPageNow = true,
                        treeSlot = if (f.treeSlot >= 0) f.treeSlot else slot,
                    )
                } else f
            }
        }
        val names = candidates.joinToString(" and ") { it.firstName }
        s.copy(friends = friends, message = message("$names saved ₹10 and are on the page. Tap their stars!"))
    }

    // ---------------------------------------------------------------- coins to gold

    fun redeem(coins: Int) = _state.update { s ->
        val w = s.currentWallet
        if (coins < Rules.MIN_REDEEM_COINS || coins > w.coins) {
            return@update s.copy(message = message("You need at least 1,000 coins (₹10) to redeem."))
        }
        val rupees = Rules.coinsToRupees(coins)
        val grams = Rules.rupeesToGrams(rupees)
        val updated = w.copy(coins = w.coins - coins, goldGrams = w.goldGrams + grams, redeemedCoins = w.redeemedCoins + coins)
        val txn = Txn(newId(), "🪙", "Redeemed coins to gold", Fmt.coins(coins) + " · " + Fmt.grams(grams), "+" + Fmt.rupeesShort(rupees))
        val base = if (s.isSender) {
            s.copy(wallet = updated, txns = listOf(txn) + s.txns)
        } else {
            val r = s.receiver ?: return@update s
            s.copy(receiver = r.copy(wallet = updated, txns = listOf(txn) + r.txns))
        }
        base.copy(
            celebrateId = System.nanoTime(),
            message = message("${Fmt.rupeesShort(rupees)} of gold added to your locker ✨"),
        ).withStack(base.currentStack.dropLast(1).ifEmpty { listOf(Screen.Rewards) })
    }

    // ---------------------------------------------------------------- helpers

    private fun message(text: String) = UiMessage(System.nanoTime(), text)

    private fun newCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { alphabet[random.nextInt(alphabet.length)] }.joinToString("")
    }

    private fun AppState.freeTreeSlot(): Int {
        val used = friends.map { it.treeSlot }.filter { it >= 0 }.toSet()
        return (0 until Rules.TREE_SLOTS).firstOrNull { it !in used } ?: -1
    }

    private fun AppState.withStack(stack: List<Screen>): AppState =
        if (isSender) copy(senderStack = stack) else copy(receiverStack = stack)
}
