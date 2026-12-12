<p align="center">
  <img src="docs/banner.jpg" alt="HabitGold Secret Santa: gift friends free gold, light a star when they save, scratch to win" width="100%">
</p>

<h1 align="center">🎅 HabitGold · Secret Santa</h1>

<p align="center">
  <b>A festive referral concept: gift friends free gold, light up a Christmas tree together, scratch to win.</b>
</p>

<p align="center">
  <img alt="Kotlin 2.2" src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <img alt="100% offline demo" src="https://img.shields.io/badge/Demo-100%25_offline-F5C61A?style=for-the-badge">
</p>

<p align="center">
  <a href="https://github.com/adit9852/HabitGoldSecretSanta/releases/latest/download/HabitGold-SecretSanta.apk">
    <img alt="Download the APK" src="https://img.shields.io/github/v/release/adit9852/HabitGoldSecretSanta?label=%E2%AC%87%20Download%20APK&style=for-the-badge&logo=android&logoColor=white&labelColor=4A1577&color=7B2CBF">
  </a>
</p>

<p align="center">
  <a href="#-download">Download</a> ·
  <a href="#-see-it-in-action">See it in action</a> ·
  <a href="#-the-idea">The idea</a> ·
  <a href="#-screens">Screens</a> ·
  <a href="#-run-it">Run it</a> ·
  <a href="#-90-second-demo-script">Demo script</a> ·
  <a href="DESIGN.md">Design doc</a>
</p>

> [!NOTE]
> An **unofficial** concept prototype of a referral program for HabitGold, made for the HabitGold Growth Hiring Challenge.
> Everything runs offline on dummy data: no network, no real payments, no real gold.

---

## 📥 Download

<table>
  <tr>
    <td align="center" width="210">
      <a href="https://github.com/adit9852/HabitGoldSecretSanta/releases/latest/download/HabitGold-SecretSanta.apk">
        <img src="docs/download-qr.png" width="180" alt="QR code linking to the APK download">
      </a>
    </td>
    <td valign="middle">
      <h3><a href="https://github.com/adit9852/HabitGoldSecretSanta/releases/latest/download/HabitGold-SecretSanta.apk">⬇️ HabitGold-SecretSanta.apk</a></h3>
      <sub>About 9 MB · Android 8.0 or newer · no sign-in, works offline</sub>
      <ol>
        <li>Open the link on your Android phone, or scan the QR code with its camera.</li>
        <li>When Android asks, allow your browser to install apps, then tap <b>Install</b>.</li>
        <li>Open <b>HG Secret Santa</b> and follow the <a href="#-90-second-demo-script">demo script</a>.</li>
      </ol>
      <sub>Google Play Protect may offer to scan it, as it does for any app from outside the Play Store.
      Every version is on the <a href="https://github.com/adit9852/HabitGoldSecretSanta/releases">Releases page</a>.</sub>
    </td>
  </tr>
</table>

## ✨ See it in action

<table>
  <tr>
    <td align="center"><img src="docs/gifs/tour.gif" width="200" alt="Tour: Home to Secret Santa to wrapping a gift"></td>
    <td align="center"><img src="docs/gifs/unwrap.gif" width="200" alt="The friend taps the gift three times and it bursts open with 700 coins"></td>
    <td align="center"><img src="docs/gifs/star.gif" width="200" alt="Lighting a friend's star on the Christmas tree"></td>
    <td align="center"><img src="docs/gifs/scratch.gif" width="200" alt="Scratching the gold foil card to win coins"></td>
  </tr>
  <tr>
    <td align="center"><b>🎁 Pick & wrap</b><br><sub>Home → Secret Santa → choose a friend</sub></td>
    <td align="center"><b>🎉 Unwrap</b><br><sub>Tap 3 times, 700 coins burst out</sub></td>
    <td align="center"><b>⭐ Light a star</b><br><sub>Both on the page, one tap</sub></td>
    <td align="center"><b>🎟️ Scratch & win</b><br><sub>Up to ₹25 per star</sub></td>
  </tr>
</table>

## 💡 The idea

**Gift a friend free HabitGold coins as their *Secret Santa*.** The friend unwraps the gift, guesses who sent it, and turns
the coins into real gold by saving just ₹10. You light a star on your Christmas tree for every friend who saves, and each
star gives you a scratch card worth up to ₹25.

<table>
  <tr>
    <td width="33%" valign="top"><h3>🤝 Trust</h3>The gift is <b>certain</b> for the new user: 700 coins, no strings, before they spend a rupee.</td>
    <td width="33%" valign="top"><h3>🎰 Thrill</h3>The reward is a <b>surprise</b> for the existing user: a scratch card per star, plus a tree to complete.</td>
    <td width="33%" valign="top"><h3>🔁 Habit</h3>The <b>₹10 gap</b> turns a free reward into a first purchase, and a 7-day streak turns that into a habit.</td>
  </tr>
</table>

<details>
<summary><b>🎁 Reward rules</b> (all built into the app)</summary>

| Rule | Value |
|---|---|
| HabitGold Coins | 100 coins = ₹1 |
| Gift a friend receives | 700 coins (₹7), locked |
| Unlocking the gift | Friend saves ₹10 or more; the 700 coins become gold with it (₹10 → ₹17 of gold) |
| Guess your Santa correctly | +100 coins |
| Sender: friend saves | A star lights up when both are on the Secret Santa page, and gives a scratch card |
| Scratch card odds | 70%: 300–600 · 25%: 700–1,200 · 4.5%: 1,500–2,000 · 0.5%: 2,500 coins (₹25) |
| Tree ladder | 3 stars lit: +1,000 coins · all 5 lit: top star, +2,500 coins |
| 7-day savings streak (friend) | +1,000 coins to the friend and +1,000 to the sender |
| Redeem coins to gold | Minimum 1,000 coins (₹10) |

</details>

## 📱 Screens

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-home.jpg" width="190" alt="Home"><br><sub><b>Home</b></sub></td>
    <td align="center"><img src="docs/screenshots/02-santa-hub.jpg" width="190" alt="Secret Santa hub with the Christmas tree"><br><sub><b>Secret Santa hub</b></sub></td>
    <td align="center"><img src="docs/screenshots/03-pick-friend.jpg" width="190" alt="Choose a friend"><br><sub><b>Choose a friend</b></sub></td>
    <td align="center"><img src="docs/screenshots/04-wrap-gift.jpg" width="190" alt="Wrap the gift"><br><sub><b>Wrap the gift</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/05-gift-sent.jpg" width="190" alt="Gift sent"><br><sub><b>Gift sent</b></sub></td>
    <td align="center"><img src="docs/screenshots/06-gift-received.jpg" width="190" alt="Gift received on the friend's phone"><br><sub><b>Friend: gift received</b></sub></td>
    <td align="center"><img src="docs/screenshots/07-gift-opened.jpg" width="190" alt="Gift opened, 700 coins"><br><sub><b>Friend: 700 coins!</b></sub></td>
    <td align="center"><img src="docs/screenshots/08-guess-santa.jpg" width="190" alt="Guess your Secret Santa"><br><sub><b>Friend: guess your Santa</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/09-save-ten.jpg" width="190" alt="Save ₹10 to unlock the gift"><br><sub><b>Friend: save ₹10</b></sub></td>
    <td align="center"><img src="docs/screenshots/10-gold-added.jpg" width="190" alt="Gold added"><br><sub><b>Friend: gold added</b></sub></td>
    <td align="center"><img src="docs/screenshots/11-streak.jpg" width="190" alt="7-day savings streak"><br><sub><b>Friend: 7-day streak</b></sub></td>
    <td align="center"><img src="docs/screenshots/12-star-ready.jpg" width="190" alt="Star ready to light on the tree"><br><sub><b>Star ready to light</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/13-scratch.jpg" width="190" alt="Scratch card"><br><sub><b>Scratch card</b></sub></td>
    <td align="center"><img src="docs/screenshots/14-scratch-won.jpg" width="190" alt="Scratch card won"><br><sub><b>You won!</b></sub></td>
    <td align="center"><img src="docs/screenshots/15-rewards.jpg" width="190" alt="Rewards tab"><br><sub><b>Rewards</b></sub></td>
    <td align="center"><img src="docs/screenshots/16-history.jpg" width="190" alt="History tab"><br><sub><b>History</b></sub></td>
  </tr>
</table>

## 🎨 Look & feel

**"HabitGold at Christmas":** HabitGold's royal purple and gold on warm cream stay in charge, and Christmas comes in as a
layer on top: snow, evergreen, berry red and twinkling light. The everyday screens follow HabitGold's own app (white base,
champagne-gold trellis header, purple outline icons), and the Secret Santa pages switch to a purple night sky with snow.

<p>
  <img alt="Purple 600" src="https://img.shields.io/badge/Purple_600-%237B2CBF-7B2CBF?style=flat-square">
  <img alt="Night 900" src="https://img.shields.io/badge/Night_900-%231E0B33-1E0B33?style=flat-square">
  <img alt="Gold 400" src="https://img.shields.io/badge/Gold_400-%23F5C61A-F5C61A?style=flat-square">
  <img alt="Cream 50" src="https://img.shields.io/badge/Cream_50-%23FFFBF2-FFFBF2?style=flat-square">
  <img alt="Evergreen 600" src="https://img.shields.io/badge/Evergreen_600-%231E7A4C-1E7A4C?style=flat-square">
  <img alt="Berry 500" src="https://img.shields.io/badge/Berry_500-%23D7263D-D7263D?style=flat-square">
</p>

- **Type:** Fraunces for festive headlines and big reveal amounts, Plus Jakarta Sans for everything else
- **Drawn in code:** the tree, gift box, Santa hat, gold bars, snow, confetti and scratch foil are all Compose `Canvas`, with no image assets
- **Motion:** snow drifts, lit stars breathe, the gift wiggles and bursts open, coins count up, gold buttons catch a slow
  light sweep, buttons squish on press, and screens slide in and out. Nothing loops fast or flashes.

The full palette, type scale, components and screen flow are in **[DESIGN.md](DESIGN.md)**.

## 🚀 Run it

1. Open this folder in **Android Studio** and let Gradle sync.
   Versions: AGP 9.5.3 · Kotlin 2.2.10 · Compose BOM 2026.09.00 · Gradle 9.6.0 · compileSdk 37 · minSdk 26.
2. Run the `app` configuration on a phone or emulator.

There are no extra libraries beyond Compose, Material 3, Activity and Lifecycle.

Deep-link test:

```bash
adb shell am start -a android.intent.action.VIEW -d "habitgold://santa/DEMO01"
```

## 🎬 90-second demo script

The strip at the top of the app switches between **Aditya's phone** (the sender) and **Rahul's phone** (the friend), so the
whole two-person flow runs on one device.

**📱 Aditya's phone (the Secret Santa)**
1. Home → tap the **Secret Santa** banner.
2. On the tree, tap an empty ornament (or **Gift a friend**) → choose **Rahul** → pick a wrap and a note →
   **Send on WhatsApp** (a real share intent; it falls back to the share sheet).
3. Come back to the app → **Open on Rahul's phone (demo)**.

**📱 Rahul's phone (the friend)**

4. Tap the gift 3 times → coins burst out → **700 coins**.
5. **Guess your Secret Santa** → pick Aditya → +100 coins.
6. **Turn coins into gold** → choose ₹10 → see "₹10 → ₹18 of gold" → **Pay** → pick a UPI app → success.
7. **7-day streak** → start ₹50/day → tap **Next day (demo)** until day 7 → both get +1,000 coins.

**📱 Back on Aditya's phone**

8. Tap **Switch to Aditya ⇄** in the top strip → you land on the tree, and Rahul shows as "On this page now".
9. Tap Rahul's glowing ornament → the star lights up → **Scratch** the card (up to ₹25).
10. Group drop: on the hub tap **👥 Drop 5 gifts in a WhatsApp group** → College Gang → post. Then
    **Rahul opens it first (demo)**: he grabbed 1 of 5 and has to guess which of the 12 members sent it.
11. Tap **⚡ Demo: 2 friends join** → light their stars → the 3-star bonus unlocks. Join and light more to finish
    the tree for the top star (+2,500).
12. **Rewards** tab → Lifetime Rewards → **Redeem to Gold (Min ₹10)**.

## 🗺️ Code map

```
data/Models.kt        Rules (all reward numbers), state classes, screens, formatting
data/DemoData.kt      Starting state: Aditya's wallet, 8 contacts, Priya already lit
data/AppViewModel.kt  Every action: send, unwrap, guess, pay, streak, light star, scratch, redeem
ui/App.kt             Root: two-phone demo strip, animated screen host, tabs, back, toasts, confetti
ui/components/        Buttons and cards, Festive.kt (snow, confetti, tree, gift, hat), ScratchCard.kt
ui/screens/           Home, Santa hub, send flow, receive flow, rewards, history
```

## 🏗️ What a production build would add

- Server-side gift codes and reward vesting, with an idempotent ledger
- Verified Android App Links (`assetlinks.json`) and the Play Install Referrer API for deferred deep links
  (Firebase Dynamic Links shut down in August 2025)
- Real-time presence for "both on this page" (for example, a WebSocket or Firebase Realtime Database)
- Fraud checks when a reward is granted: Play Integrity, one reward per PAN, bank account or device,
  velocity caps, and coins that only convert after a payment from a new account

---

<p align="center">
  <sub>🎄 Unofficial concept prototype · dummy data only · not affiliated with or endorsed by HabitGold 🎄</sub>
</p>
