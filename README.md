# Rotato

A fair task-rotation app for households, built with Kotlin, Jetpack Compose, and Firebase.

![Android](https://img.shields.io/badge/Android-API%2026%2B-2F6B50?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-5B4E8C?logo=kotlin&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-3E6373.svg)

---

## Features

- **Fair Weighted Shuffling** — Assigns chores using inverse-workload probability weighting with a transparent "Why this person?" reveal showing every member's odds and reasons.
- **Flexible Recurrence** — Supports `ONCE`, `DAILY`, `WEEKLY`, `BIWEEKLY`, `MONTHLY`, and `CUSTOM_DAYS` with a next-three-dates preview powered directly by `FairnessEngine`.
- **Unlimited Members via Invite Code** — Members live in scalable `groups/{groupId}/members/{uid}` subcollections and join with shareable `ROT-XXXXXX` codes.
- **Punishments & Accountability** — Configurable per-group punishment pool, soft-peach active punishment cards, overdue detection (`checkOverdueTasks`), and serve tracking.
- **Interactive Demo Mode** — Detects the placeholder `app/google-services.json` and launches a full offline demo household powered by the exact same `FairnessEngine`.

---

## How Fairness Works

Rotato balances chores over time without predictable gaming using:

```text
baseWeight          = 1 / (1 + workloadDelta)^1.5
accountabilityBoost = 1 + (missedCount * 0.15)
repeatPenalty       = 0.2 if member was immediate previous assignee (when >1 member), else 1.0
selectionWeight     = max(0.01, baseWeight * accountabilityBoost * repeatPenalty)
```

Whenever you tap **Shuffle** or **Odds** on Home, the **Shuffle Reveal** screen flips a draw card and displays each member's probability bar and plain-language reasons (lowest workload, repeat-assignee penalty, or accountability boost).

---

## Quick Start (Interactive Demo)

You can try the full Fresh Meadow UI, fair shuffling, insights, and light/dark themes immediately with zero Firebase setup:

1. Build the debug APK (see below) or install `app/build/outputs/apk/debug/app-debug.apk`.
2. Tap **Launch interactive demo** on the welcome screen to enter the seeded *Maple St. House* household.

---

## Build from Source

Gradle resolves Maven Central artifacts via Google's Maven Central mirror (`settings.gradle.kts`).

```bash
./gradlew checkNoHardcodedColors testDebugUnitTest assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Firebase Setup

1. Create a Firebase project and enable **Authentication** (Email/Password and Anonymous) and **Cloud Firestore**.
2. Download your Android `google-services.json` (package `com.rotato.app`) from the Firebase Console and replace `app/google-services.json`.
3. Install dependencies, run tests, and deploy from `firebase/`:

```bash
cd firebase/functions
npm install
npm test
cd ..
firebase deploy --only firestore,functions
```

---

## Design & Theming

Rotato ships with the **Fresh Meadow** design system in matching **Light** and **Dark** themes, bundled Plus Jakarta Sans typography, WCAG AA contrast verification, and adaptive two-pane layouts on tablets/foldables (`>= 600 dp`).

- Read the full token table, component inventory, and accessibility rules in [docs/DESIGN.md](docs/DESIGN.md).
- Switch between **System**, **Light**, and **Dark** anytime in the **Group** tab under **Appearance** (persisted per device via Jetpack DataStore).

---

## Project Structure

```text
.
├── app/                              # Android app (Kotlin, Jetpack Compose, Material 3)
│   ├── build.gradle.kts
│   ├── google-services.json          # Placeholder config (replace with your Firebase file)
│   └── src/
│       ├── main/java/com/rotato/app/
│       │   ├── data/model/           # Core models (Group, Member, Task, Punishment, Activity)
│       │   ├── data/repository/      # Firebase, LocalDemo, and DataStore Settings repositories
│       │   ├── domain/               # FairnessEngine (weighted shuffle & recurrence)
│       │   └── ui/
│       │       ├── theme/            # Fresh Meadow tokens (Color, Type, Shape, RotatoColors, Theme)
│       │       ├── components/       # Shared Compose components (WeekStrip, ChoreCard, Charts, DrawCard, FloatingNavPill)
│       │       └── screens/          # Home, ShuffleReveal, Insights, NewChore, Punishments, Group, Auth, Lobby
│       └── test/                     # JUnit tests (FairnessEngine, WCAG ContrastTest, UI helpers)
├── docs/
│   ├── DESIGN.md                     # Fresh Meadow design system specification
│   └── licenses/                     # Plus Jakarta Sans OFL license
└── firebase/                         # Firebase backend (rules, indexes, Cloud Functions v2)
```

---

## Contributing & Verification

Before opening a pull request, run the full verification suite:

```bash
./gradlew checkNoHardcodedColors testDebugUnitTest assembleDebug
```

- `checkNoHardcodedColors` fails if any hardcoded `Color(0x...)` or `Color.White/Black/Gray` appears outside `ui/theme/`.
- `testDebugUnitTest` runs `FairnessEngineTest`, `ContrastTest` (WCAG AA verification for every light & dark token pair), and UI helper tests.

## License

Released under the [MIT License](LICENSE). Bundled Plus Jakarta Sans font files are licensed under the [SIL Open Font License 1.1](docs/licenses/PLUS_JAKARTA_SANS_OFL.txt).
