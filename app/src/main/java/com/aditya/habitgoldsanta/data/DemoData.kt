package com.aditya.habitgoldsanta.data

/** Dummy starting point: Aditya already saves daily, Priya has saved and lit a star, Karan has a gift pending. */
object DemoData {
    const val RAHUL_ID = 1
    const val PRIYA_ID = 2
    const val KARAN_ID = 3

    val guessOptions = listOf("Aditya Kumar", "Vikram Singh", "Meera Joshi")
    const val SENDER_FULL_NAME = "Aditya Kumar"

    fun initialState(): AppState {
        val friends = listOf(
            Friend(RAHUL_ID, "Rahul Sharma", "College friend", 0xFFFFE1B3),
            Friend(
                PRIYA_ID, "Priya Nair", "Office", 0xFFD9F2E6,
                status = FriendStatus.SAVED, starLit = true, streakDays = 4, treeSlot = 0,
            ),
            Friend(KARAN_ID, "Karan Mehta", "Flatmate", 0xFFE8DAFF, status = FriendStatus.INVITED, treeSlot = 1),
            Friend(4, "Ananya Iyer", "School friend", 0xFFFFD6DC),
            Friend(5, "Mom", "Family", 0xFFD6ECFF),
            Friend(6, "Sneha Reddy", "Office", 0xFFFFF0B3),
            Friend(7, "Arjun Verma", "Cousin", 0xFFE0F7FA),
            Friend(8, "Neha Gupta", "Gym buddy", 0xFFF3E5F5),
        )
        val groups = listOf(
            SantaGroup(1, "College Gang", "🎓", members = 12, claimerId = RAHUL_ID, guessNames = guessOptions),
            SantaGroup(2, "Office Lunch Club", "🍱", members = 8, claimerId = 6, guessNames = listOf(SENDER_FULL_NAME, "Priya Nair", "Rohit Das")),
            SantaGroup(3, "Family", "🏠", members = 6, claimerId = 7, guessNames = listOf(SENDER_FULL_NAME, "Mom", "Kavya Kumar")),
        )
        return AppState(
            userName = "Aditya",
            wallet = Wallet(goldGrams = 1.2468, investedRupees = 15_800.0, coins = 1_090),
            friends = friends,
            groups = groups,
            gifts = listOf(
                Gift("PRIYA7", PRIYA_ID, WrapStyle.EVERGREEN, "Merry Christmas! 🎄"),
                Gift("KARAN3", KARAN_ID, WrapStyle.ROYAL, "Let's save together this year ✨"),
            ),
            scratchCards = listOf(
                ScratchCardItem(1, PRIYA_ID, "Priya", coins = 640, reason = "Priya lit a star with you", scratched = true),
            ),
            santaCoinsEarned = 640,
            txns = listOf(
                Txn(1, "🎟️", "Scratch card won", "Secret Santa · Priya", "+640 coins"),
                Txn(2, "📅", "Daily gold savings", "Yesterday · UPI Autopay", "₹100"),
                Txn(3, "📅", "Daily gold savings", "11 Dec · UPI Autopay", "₹100"),
                Txn(4, "🪙", "Purchase reward", "10 Dec", "+450 coins"),
                Txn(5, "🛒", "Instant Gold purchase", "10 Dec · 0.1113 g", "₹1,500"),
                Txn(6, "📅", "Daily gold savings", "9 Dec · UPI Autopay", "₹100"),
            ),
        )
    }
}
