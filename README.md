# HabitGold · Secret Santa (concept prototype)

An **unofficial** Jetpack Compose prototype of a referral program for HabitGold, made for the
HabitGold Growth Hiring Challenge. Everything runs offline on dummy data: no network, no real payments, no real gold.

See **DESIGN.md** for the reward rules, palette, typography and screen flow.

The everyday screens follow HabitGold's own app: a white base with a champagne-gold trellis header, Total Gold Balance,
Gold Price Trend, Your Habits, Explore HabitGold, 24K Gold Coins, a "trusted by 8+ crore" footer, purple outline icons,
and Home / Rewards / History tabs. The Secret Santa campaign pages switch to a purple night sky with snow.

## Build

1. Open this folder in Android Studio and let Gradle sync. It uses the same versions as QuickCapture
   (AGP 9.5.3, Kotlin 2.2.10, Compose BOM 2026.09.00, Gradle 9.6.0, compileSdk 37, minSdk 26).
2. Run the `app` configuration on a phone or emulator.

There are no extra libraries beyond Compose, Material 3, Activity and Lifecycle. Icons are emoji, and the
tree, gift box, Santa hat, snow and scratch foil are drawn in Canvas.

## Demo script (about 90 seconds)

**Aditya's phone (the sender)**
1. Home → tap the **Secret Santa** banner.
2. On the tree, tap an empty ornament (or **Be someone's Secret Santa**) → choose **Rahul** → pick a wrap and a note →
   **Send on WhatsApp** (a real share intent; it falls back to the share sheet).
3. Come back to the app → **Open on Rahul's phone (demo)**.

**Rahul's phone (the friend)**
4. Tap the gift 3 times → coins burst out → **700 coins**.
5. **Guess your Secret Santa** → pick Aditya → +100 coins.
6. **Turn coins into gold** → choose ₹10 → see "₹10 → ₹18 of gold" → **Pay** → pick a UPI app → success.
7. **7-day streak** → start ₹50/day → tap **Next day (demo)** until day 7 → both get +1,000 coins.

**Back to Aditya's phone**
8. Tap **Switch to Aditya ⇄** in the top strip → you land on the tree, and Rahul shows as "On this page now".
9. Tap Rahul's glowing ornament → the star lights up → **Scratch** the card (up to ₹25).
10. Group drop: on the hub tap **👥 Drop 5 gifts in a WhatsApp group** → College Gang → post. Then
    **Rahul opens it first (demo)**: he grabbed 1 of 5 and has to guess which of the 12 members sent it.
11. Tap **⚡ Demo: 2 friends join** → light their stars → the 3-star bonus unlocks. Join and light more to finish
    the tree for the top star (+2,500).
12. **Rewards** tab → Lifetime Rewards → **Redeem to Gold (Min ₹10)**.

Deep-link test: `adb shell am start -a android.intent.action.VIEW -d "habitgold://santa/DEMO01"`

## Code map

```
data/Models.kt        Rules (all reward numbers), state classes, screens, formatting
data/DemoData.kt      Starting state: Aditya's wallet, 8 contacts, Priya already lit
data/AppViewModel.kt  Every action: send, unwrap, guess, pay, streak, light star, scratch, redeem
ui/App.kt             Root: two-phone demo strip, screen host, tabs, back, toasts, confetti
ui/components/        Buttons/cards, Festive.kt (snow, confetti, tree, gift, hat), ScratchCard.kt
ui/screens/           Home, Santa hub, send flow, receive flow, rewards, history
```

## What a production build would add

- Server-side gift codes and reward vesting, with an idempotent ledger
- Verified Android App Links (`assetlinks.json`) and the Play Install Referrer API for deferred deep links
  (Firebase Dynamic Links shut down in August 2025)
- Real-time presence for "both on this page" (for example, a WebSocket or Firebase Realtime Database)
- Fraud checks when a reward is granted: Play Integrity, one reward per PAN, bank account or device,
  velocity caps, and coins that only convert after a payment from a new account
