# HabitGold Secret Santa — design

An unofficial concept prototype for the HabitGold Growth Hiring Challenge (referral program).
Everything is dummy: no network, no real payments, no real gold.

## 1. The idea in one line

Gift a friend free HabitGold coins as their *Secret Santa*. The friend unwraps the gift, guesses who sent it,
and turns the coins into real gold by saving just ₹10. You light a star on your Christmas tree for every friend who
saves, and each star gives you a scratch card worth up to ₹25.

## 2. Reward rules (built into the app)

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
| Redeem coins to gold | Minimum 1,000 coins (₹10), the same rule as HabitGold's current "Redeem to Gold (Min ₹10)" |

Why it works: the gift is certain for the new user (trust), the scratch card is a surprise for the existing user (thrill),
and the ₹10 gap turns a free reward into a first purchase. The streak bonus turns a first purchase into a habit.

## 3. Visual language: "HabitGold at Christmas"

HabitGold's own identity stays in charge: royal purple and gold on warm cream, Plus Jakarta Sans, a Fraunces serif
for headlines. Christmas comes in as a layer on top: snow, evergreen, berry red and twinkling light. Nothing should look
like a generic red-and-green template.

### Palette

| Token | Hex | Use |
|---|---|---|
| Purple 600 (brand) | `#7B2CBF` | Primary buttons, brand text, balance card |
| Purple 800 | `#4A1577` | Gradient end, headers |
| Night 900 | `#1E0B33` | Secret Santa night sky (top) |
| Night 700 | `#3A1462` | Secret Santa night sky (bottom) |
| Gold 400 (brand) | `#F5C61A` | Gold CTAs, coins, stars |
| Gold 200 | `#FBE499` | Glows, soft highlights |
| Gold 700 | `#B8860B` | Text on gold, coin rims |
| Cream 50 | `#FFFBF2` | App background |
| Cream 100 | `#F6EDD9` | Cards on cream, dividers |
| Evergreen 600 | `#1E7A4C` | Tree, success states |
| Evergreen 800 | `#0F4D2E` | Tree shadow side |
| Berry 500 | `#D7263D` | Ribbons, Santa hat, "new" badges |
| Snow | `#FFFFFF` at 70–95% | Snowflakes, frosted cards |
| Ink 900 | `#1F1430` | Body text |
| Ink 500 | `#6E6480` | Secondary text |

### Type

- **Display:** Fraunces 72pt Soft SemiBold, 28–40sp: "Secret Santa", big reveal amounts
- **Headings:** Plus Jakarta Sans ExtraBold/Bold, 18–22sp
- **Body:** Plus Jakarta Sans Medium/Regular, 13–16sp
- **Numbers:** Plus Jakarta Sans ExtraBold with tabular feel; ₹ always attached ("₹17")

### Shape, depth and motion

- Cards 20dp radius, buttons 16dp, chips pill-shaped
- Light screens: white cards, a 1dp Cream 100 border and no heavy shadows
- Night screens: frosted cards (white at 8–12%) with a 1dp white-12% border
- Motion: snow always drifts slowly; lit stars breathe (scale 1.0 to 1.08, glow pulse); a gift wiggles on tap and
  bursts open on the third tap (the lid pops off and light spills out); coins count up; confetti on big moments.
  Gold buttons catch a slow light sweep every few seconds; every button squishes slightly on press; screens slide in
  when you go deeper and slide back on back. Nothing loops fast or flashes.
- Bottom buttons sit on a scrim in the screen's own colour (night purple or white), so content fades out behind them.

### Components

- `GoldButton`: gold gradient, Ink text, 56dp tall, full width
- `PurpleButton`: brand purple, white text
- `GhostButton`: outline for secondary actions
- `FrostCard`: frosted card for night screens
- `CoinPill`: gold coin dot plus a count ("700 coins")
- `Avatar`: initials on a soft colour, with an optional Santa hat
- `StatusPill`: Invited / Opened / Saved ₹10 / Star lit / Streak done
- `ChristmasTree`: drawn tree, 5 ornament slots and a top star
- `GiftBox`: drawn gift with ribbon; wiggle, open and burst states
- `ScratchCard`: frosted-gold foil you scratch with a finger
- `Snowfall` and `Confetti`: particle layers

## 4. Screens and flow

```
Aditya's phone (sender)                                    Rahul's phone (receiver, demo switch)
Home ─ Secret Santa banner ─▶ Santa Hub (tree + winnings)
                              ├─ Be a Secret Santa ─▶ Pick friend ─▶ Wrap gift ─▶ WhatsApp ─▶ Gift sent
                              │                                                        │
                              │                                        "Open on Rahul's phone" (demo)
                              │                                                        ▼
                              │                                        Gift received (wiggle and open)
                              │                                        ─▶ Guess your Santa ─▶ Reveal
                              │                                        ─▶ Save ₹10 ─▶ Pay (UPI dummy)
                              │                                        ─▶ Success: ₹17 of gold
                              │                                        ─▶ 7-day streak (simulate days)
                              ◀──────────── switch back ───────────────┘
                              ├─ Rahul "on this page now" ─▶ tap to light star ─▶ Scratch card
                              └─ How it works
Rewards tab: coin wallet, locked coins, scratch cards, Redeem to Gold (min ₹10), history
History tab: every dummy transaction
```

### Secret Santa hub (night screen)
Night-sky gradient with snow. A "Your winnings" frosted card at the top shows coins earned and ₹ value, plus a progress line
("Light 1 more star for +1,000 coins"). The tree sits in the middle; each ornament is a friend: empty (+), wrapped (invited),
glowing "tap to light" (saved and on the page), or lit (bauble with initials). The friend list sits below with status pills.
The footer note: "Both of you need this page open to light a star".

### Gift received (night screen)
"A Secret Santa sent you a gift". The gift box sits centre stage; tap it 3 times to open. Coins burst out and count up to
700. Then the explanation: "Coins turn into gold when you save ₹10". CTA: "Guess your Santa".

### Save ₹10 (light screen)
Locked coin card (700 coins = ₹7), amount chips (₹10 / ₹21 / ₹51 / ₹101), a live summary ("You pay ₹10 → you get ₹17
of gold · 0.00123 g"), and a trust strip (SafeGold · Brink's · 24K 99.99%).

## 5. Demo controls (for the video)

- The top strip switches between **Aditya's phone** and **Rahul's phone**
- **"⚡ Friends join"** on the hub makes two more friends save, so the ladder bonus can be shown
- **"⏩ Next day"** on the streak screen moves the streak forward
- Deep link for testing: `adb shell am start -a android.intent.action.VIEW -d "habitgold://santa/DEMO01"`
