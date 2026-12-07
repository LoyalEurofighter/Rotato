# Rotato

**Rotato** is a Kotlin + Jetpack Compose + Material 3 Android task-rotation app backed by Firebase (Firestore rules, composite indexes, and Cloud Functions v2) featuring:

- **Fair Weighted Shuffling** — Assigns tasks using inverse-workload probability weighting (`1 / (1 + workloadDelta)^1.5`) with a repeat-assignee penalty and accountability boost so chores balance fairly over time without predictable gaming.
- **Flexible Recurrence** — Supports `ONCE`, `DAILY`, `WEEKLY`, `BIWEEKLY`, `MONTHLY`, and `CUSTOM_DAYS` schedules; completing or missing a recurring task automatically advances the due date and rotates it to the next fair member.
- **Unlimited Members via Invite Code** — Members are stored in `groups/{groupId}/members/{uid}` subcollections (avoiding Firestore's 1 MB document array limit) and join via unique shareable `ROT-XXXXXX` invite codes resolved server-side.
- **Punishments & Accountability** — Configurable per-group punishment pool, task-specific punishment overrides, hourly overdue detection (`checkOverdueTasks`), and serve/verify tracking.
- **Out-of-the-Box Interactive Demo Mode** — The prebuilt debug APK detects when `app/google-services.json` is the placeholder config and offers a full interactive local demo mode powered by the exact same `FairnessEngine`.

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
│       │   ├── data/repository/      # FirebaseRotatoRepository + LocalDemoRotatoRepository
│       │   ├── domain/               # FairnessEngine (weighted shuffle & recurrence)
│       │   └── ui/                   # Material 3 theme, ViewModel, Compose screens
│       └── test/                     # JUnit tests for FairnessEngine
└── firebase/                         # Firebase backend
    ├── firebase.json
    ├── firestore.rules               # Membership & role-based security rules
    ├── firestore.indexes.json        # Composite indexes for tasks, members, punishments
    └── functions/                    # Cloud Functions v2 (TypeScript)
        └── src/
            ├── fairness.ts           # Server-side fair weighted shuffle algorithm
            ├── recurrence.ts         # Recurrence scheduler
            ├── fairness.test.ts      # Node test suite
            └── index.ts              # Callable & scheduled Cloud Functions
```

---

## Building the Android Debug APK

Gradle is configured in `settings.gradle.kts` to resolve Maven Central artifacts via **Google's Maven Central mirror** (`https://maven-central.storage-download.googleapis.com/maven2/`).

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Deploying the Firebase Backend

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
