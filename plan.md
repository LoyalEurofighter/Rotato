# Rotato Redesign Plan: Fresh Meadow + Dark Mode

7 Dec 2026 · @LoyalEurofighter · Status: draft v2 (refined after repo audit and contrast check)

## 1. Goals and scope

Move every Rotato screen to the **Fresh Meadow** look with matching light and dark themes. Leave the fairness engine and Firebase backend untouched.

**In scope**
- Theme and design tokens, shared components, all screens (Home, Shuffle reveal, Insights, Group, Join/onboarding, New chore, Punishments, empty/error states).
- Theme setting (System / Light / Dark), accessibility checks, tablet/foldable layout, rewritten README with screenshots, `docs/DESIGN.md`.

**Out of scope**
- Changes to `FairnessEngine`, Firestore rules, Cloud Functions or data models.
- iOS; the Spud Sunrise, Midnight Orbit and Neo Pop directions.

**Definition of done**
- Every screen renders correctly in light and dark, at font scale 1.0 and 1.3.
- Text meets WCAG AA (4.5:1; 3:1 for large text, icons and meaningful borders).
- Icon-only controls have TalkBack labels; touch targets are at least 48 dp (Material/Android guideline; the earlier 44 dp is the iOS figure).
- Information never relies on color alone.
- README matches the shipped app.
- `./gradlew testDebugUnitTest assembleDebug` is green.

## 2. Current-state audit (done)

The app code was read at planning time, so the earlier "unknown" risk is mostly closed.

| Area | Finding | Implication |
|---|---|---|
| `ui/theme/` | Only `Theme.kt` | Add `Color.kt`, `Type.kt`, `Shape.kt`, `RotatoColors.kt`; keep `Theme.kt` as `RotatoTheme` |
| `ui/screens/` | `AuthScreen`, `TasksScreen`, `MembersScreen`, `PunishmentsScreen`, `ActivityScreen`, `GroupLobbyScreen` | Maps to the new screens (see mapping below) |
| `ui/` | `RotatoApp.kt` (navigation), `RotatoViewModel.kt` | Navigation host becomes the floating nav pill; theme state goes in the ViewModel layer |
| `data/repository/` | `FirebaseRotatoRepository`, `LocalDemoRotatoRepository` | Demo repo must cover every new screen |
| `test/` | JUnit for `FairnessEngine` only | Add contrast and screenshot test source sets |

Screen mapping (old → new): `TasksScreen` → Home + Shuffle reveal + New chore; `MembersScreen` + `GroupLobbyScreen` → Group; `ActivityScreen` → Insights (workload and activity); `AuthScreen` → Join and onboarding; `PunishmentsScreen` → Punishments.

**Phase 1 starts by checking these assumptions** (a 1-hour pass over each file for hardcoded colors, string resources and navigation) and by confirming the following, which this plan could not verify:
- The Shuffle reveal and Insights data (odds, reasons, per-member workload) are already exposed by the `FairnessEngine` outputs and the ViewModel. If a view needs data the engine does not return, **derive it in the UI layer or ViewModel and do not touch the engine**; flag it as a scope question.
- There is no existing theme preference store.

## 3. Design principles

1. **Calm first.** Soft pastels, large radii, generous spacing; color carries meaning only for urgency, ownership and odds.
2. **Week-first.** Home starts from a week strip.
3. **Fairness is explained.** The shuffle always shows who was picked, their odds and the reasons in plain language.
4. **One idea per card.** Each chore, stat or punishment lives in its own tinted rounded card.
5. **Accessible by default.** Never color alone (pair with icon/text/pattern), 48 dp targets, labels on every icon-only control.

## 4. Design tokens

Light values come from the Fresh Meadow mockup. Dark values are proposals and are final only after the phase 1 contrast test passes.

| Role | Light | Dark (proposed) | Used for |
|---|---|---|---|
| background | `#F4F7F2` | `#0F1713` | Screen background |
| surface | `#FFFFFF` | `#1E2A24` | Cards, nav pill |
| onSurface | `#1F2A24` | `#E6EEE8` | Primary text |
| onSurfaceVariant | `#5E6B63` | `#A7B5AC` | Secondary text |
| primary | `#2F6B50` | `#8FD1AC` | Buttons, selected day, active nav |
| onPrimary | `#FFFFFF` | `#0A2418` | Text on primary |
| mint container | `#DDEFE3` | `#1F3A2E` | Your chore, success |
| peach container | `#FFE6D6` | `#3F2A20` | Daily chores, punishments |
| lavender container | `#E8E3F7` | `#2E2A47` | Biweekly chores, streaks |
| sky container | `#DCEBF5` | `#1F3345` | Stats, info |
| outline | `#CFDDD2` | `#34443B` | Dividers (decorative only) |
| outlineStrong (new) | `#7C8A81` (to tune) | `#6B7C72` (to tune) | Ghost-button borders, input borders, chart axes; must reach 3:1 |

Also define `error`/`onError` and their container for the invalid-code and offline states (not in the original table). Pick values in phase 0 and test them.

### Contrast pre-check (computed 7 Dec 2026, WCAG 2.x relative luminance)

| Pair | Ratio | Result |
|---|---|---|
| onSurface on all four containers, light | 11.9 to 12.4 | Pass |
| onSurface on all four containers, dark | 10.4 to 11.5 | Pass |
| onSurfaceVariant on background / surface, light | 5.2 / 5.6 | Pass |
| onSurfaceVariant on mint / peach / sky, light | 4.66 / 4.67 / 4.59 | Pass, thin margin |
| **onSurfaceVariant on lavender, light** | **4.46** | **Fails.** Darken light onSurfaceVariant to about `#56635B`, or use onSurface on lavender cards |
| onSurfaceVariant on all surfaces, dark | 6.1 to 8.6 | Pass |
| primary on white / background / mint, light | 6.3 / 5.8 / 5.3 | Pass |
| primary on background, dark; onPrimary on primary, dark | 10.3; 9.3 | Pass |
| **outline vs background, light / dark** | **1.3 / 1.8** | **Fails 3:1 if used as a control border.** Keep for dividers; add `outlineStrong` |
| **Light chart colors on white: Mia, Sam, Alex-ok, Noor** | Mia 2.6, Sam 2.6, Noor 2.1 (Alex 6.3) | **Fail 3:1 for graphics.** Add direct labels and value text beside bars, or darken; never identify members by chart color alone |
| Dark chart color (Mia) on surface | 6.8 | Pass |
| Avatar ink on avatar fill | 9.9 to 12.1 | Pass |

Pastel containers have a lighter luminance than the cards' surface, so the contrast test must also check **card container against background** where the container edge matters. In light mode that boundary is intentionally low and relies on shadow; in dark mode it relies on the 1 dp outline.

### Members

Avatar fills are identical in both themes, so identity never changes. Ink is `#1F2A24` in light and `#10201A` in dark.

| Member | Avatar fill | Chart light | Chart dark (proposed) |
|---|---|---|---|
| Mia | `#F7C6D4` | `#D98BA3` | `#E79AB2` |
| Alex | `#BFE3CB` | `#2F6B50` | `#8FD1AC` |
| Sam | `#BFDDF2` | `#6FA7D1` | `#8DBDE3` |
| Noor | `#FFD9A8` | `#E8A66A` | `#F0B97F` |

**Unlimited members:** the app supports unlimited members but there are only four colors. Define a deterministic palette extension (for example 8 colors, assigned by join order, wrapping with initials plus a pattern/ring variant). Design this in phase 0. Avatars always show initials, so identity does not depend on color.

### Type, shape, spacing (both themes)

| Token | Value |
|---|---|
| Typeface | Plus Jakarta Sans 400, 500, 700, 800 (bundled; check the OFL license is included) |
| Headline | 30 sp / 800 (screen titles); 26 sp / 800 (chore title in shuffle) |
| Title | 18 to 20 sp / 800 |
| Body | 14 to 16 sp / 500 to 700 |
| Label | 12 sp / 700 to 800 |
| Radius | 28 dp cards, 22 dp stat tiles, 18 dp list rows, 999 dp pills and buttons |
| Spacing | 4 dp grid; 22 dp screen padding; 12 dp between cards |

Text sizes use `sp` throughout, and layouts must not clip at 1.3x (and 2.0x system maximum is best-effort: no truncation of critical info). Prefer `heightIn(min=…)` over fixed heights. Labels at 12 sp must still be readable; allow wrapping.

## 5. Dark mode strategy

1. **Setting.** Theme choice (System default, Light, Dark) in Group settings. Persist in Jetpack DataStore. Expose as `StateFlow<ThemeMode>` from the existing ViewModel layer (a small `SettingsRepository` injected into the ViewModel). The setting is per device and is not synced to Firestore (no data model change).
2. **Wiring.** `RotatoTheme(themeMode)` picks `lightColorScheme` or `darkColorScheme`. Colors Material 3 lacks (four containers, member colors, outlineStrong) live in `RotatoColors` via a `CompositionLocal`, exposed as `RotatoTheme.colors`.
3. **No hardcoded colors.** A CI grep (or detekt rule) fails on `Color(0x` outside `ui/theme/`. Also forbid `Color.White`/`Color.Black`/`Color.Gray` outside the theme package.
4. **Depth.** Light: soft shadows. Dark: tonal surfaces plus a 1 dp outline.
5. **System bars.** `enableEdgeToEdge()` with a `SystemBarStyle` that follows the **in-app** theme mode (not only the system), so a user forcing Dark on a light system still gets readable icons. Handle insets so the floating nav pill sits above the gesture bar.
6. **Dynamic color.** Off by default; opt-in toggle only if requested.
7. **No pure black or white** for background and text (see tokens).
8. **No flash on launch.** Read the saved theme before first composition (or hold the splash screen until DataStore returns) so a forced-Dark user never sees a light frame.
9. **Non-color cues.** Urgency, ownership and odds each get an icon or text label in addition to tint (for example "Due today", "Yours", "32%").

**Contrast test (JVM, no Android dependencies).** Define the list of foreground/background pairs in one place with the required threshold (4.5 text, 3 large text/icons/controls). The test iterates both schemes, so a token change that breaks contrast fails the build. It uses pure math on the token hex values, so tokens must be plain constants usable from JVM tests.

**Visual regression.** Paparazzi (JVM, no emulator, runs in CI) renders each screen in light/dark at font scale 1.0 and 1.3: 4 images per screen. Use Paparazzi's record/verify tasks; commit the golden images under `app/src/test/snapshots/` (consider Git LFS if the repo grows by over about 20 MB).

## 6. Screens and components

| # | Screen | Main components | Mockup |
|---|---|---|---|
| 1 | Home | Greeting header, week strip, chore cards, household card, FAB, floating nav pill | Done (light) |
| 2 | Shuffle reveal | Draw card stack, reason rows, odds bar, assign and redraw buttons | Done (light) |
| 3 | Insights | Diverging workload bars, stat tiles, punishment card | Done (light) |
| 4 | New chore | Title field, recurrence chips with next-three-dates preview, member picker | To design |
| 5 | Punishments | Pool list, serve and verify flow | To design |
| 6 | Group | Member list, invite code with share and QR, theme setting | To design |
| 7 | Join and onboarding | Code entry, demo mode entry point | To design |
| 8 | Empty and error states | No chores, offline, invalid invite code | To design |

New chore must support all six existing recurrence types: `ONCE`, `DAILY`, `WEEKLY`, `BIWEEKLY`, `MONTHLY`, `CUSTOM_DAYS`. Only the main four fit as chips, so the design needs a "More" or custom-days sheet. The next-three-dates preview must reuse the engine's recurrence logic (call it, do not reimplement).

Also needed in phase 0: the sign-in flow (the current `AuthScreen` covers Email/Password and Anonymous), loading/skeleton states, and the activity feed placement (currently its own screen, so decide whether it lives in Insights or a tab).

### Shared components, build in this order

1. `RotatoTheme`, `RotatoColors`, typography, shapes
2. `MemberAvatar`, `AvatarStack`
3. `ChoreCard` (pastel tint, checkbox, meta line)
4. `WeekStrip`, `DayPill`
5. `FloatingNavPill` (selected tab expands to icon plus label, others icon only)
6. `OddsBar`, `DivergingBar`
7. `DrawCard` stack (flip animation, haptic tick)
8. `StatTile`, `PunishmentCard`, `RotatoButton` (filled, outlined), `Chip`

Each component takes only data and callbacks (no ViewModel), so previews and screenshot tests stay simple.

### Accessibility requirements per component

- `ChoreCard`: merged semantics ("Dishes, assigned to Mia, due today, not done"), checkbox with state description.
- `WeekStrip`: each day pill announces date, selected state and chore count.
- `OddsBar` / `DivergingBar`: a text equivalent of each value (for example "Mia 32% chance"); not color only.
- `DrawCard`: announces the result after the flip via a live region.
- `FloatingNavPill`: each tab has a content description and a selected role; 48 dp minimum.
- All animated components check the reduce-motion preference.

### Motion

300 ms flip, a short spring on checkbox completion. **Reduce motion** replaces both with a fade. Honor the system setting (`Settings.Global.ANIMATOR_DURATION_SCALE == 0`) by default, and add an in-app override only if needed (avoid a second setting unless testing shows it is wanted). Haptic tick respects the system haptic setting.

### Tablet and foldable

Mockups are phone-only. Phase 0 designs a two-pane Home (week + chores | detail/shuffle) for width of at least 600 dp, using `WindowSizeClass`. The nav pill becomes a navigation rail at that width. Handle fold postures (tabletop) only if cheap; otherwise treat as a plain large width.

## 7. Implementation phases

Each phase ends with a gate. `./gradlew testDebugUnitTest assembleDebug` stays green after every phase. Work in short-lived branches per phase and merge only when the gate passes. Sizes: S about a day, M a few days, L about a week.

### Phase 0: Finish the design (M)
- Draw the five missing screens, a dark version of every screen, the two-pane tablet Home, the member color extension, error colors and `outlineStrong`.
- Resolve the contrast fixes in section 4 on canvas.
- **Gate:** you approve the dark palette and all eight screens in both themes.

### Phase 1: Theme foundation (M)
- Short audit of `ui/` (section 2).
- Bundle Plus Jakarta Sans; add `Color.kt`, `Type.kt`, `Shape.kt`, `RotatoColors`, `RotatoTheme` (light/dark/system).
- DataStore theme setting and the ViewModel `StateFlow`; `enableEdgeToEdge()` with the theme-following `SystemBarStyle`.
- Contrast unit test; CI grep for hardcoded colors; set up Paparazzi.
- Add a temporary theme-preview screen (debug only) showing all tokens.
- **Gate:** the contrast test passes for all pairs, the preview renders in both modes, and the old screens still work (the old theme stays in place until phase 4 so the app remains shippable; screens migrate incrementally).

### Phase 2: Shared components (L)
- Build the list in section 6, each with a light/dark `@Preview` pair and a Paparazzi test.
- **Gate:** every component has a preview pair, passes its accessibility checklist, and uses no hardcoded colors.

### Phase 3: Core screens (L)
- Rebuild Home, Shuffle reveal and Insights on the new components, wired to the existing ViewModel and `FairnessEngine`.
- Extend `LocalDemoRotatoRepository` as needed for demo parity (reasons, odds, history for Insights).
- **Gate:** the demo-mode APK runs the full shuffle flow in light and dark; existing `FairnessEngine` tests are unchanged and pass.

### Phase 4: Remaining screens (L)
- New chore, Punishments, Group (with theme setting), Join and onboarding, empty and error states.
- Remove the old theme and unused composables.
- **Gate:** no screen uses the old theme; grep check is clean.

### Phase 5: Quality and docs (M)
- Screenshot tests at font scale 1.0 and 1.3 for every screen (light and dark).
- TalkBack pass on a device, reduce-motion check, tablet/foldable check, large font (2.0x) smoke test.
- Generate `docs/screenshots/` from the screenshot tests (a Gradle task copies the hero images), write `docs/DESIGN.md`, rewrite the README.
- Choose and add a license (the README badge needs one).
- **Gate:** all the done criteria in section 1 are met.

### Cross-cutting
- Don't edit `firebase/` or `domain/FairnessEngine`; a CI check can fail the PR if those paths change in a redesign branch.
- Add to CI: unit tests, Paparazzi verify, color grep, lint.
- Track each phase as a GitHub milestone with issues per component or screen.

## 8. README plan

Sell the app in the first screen, then get a developer to a running demo in under five minutes. Keep the current build and deploy steps.

1. **Title, tagline, badges.** "A fair task-rotation app for households, built with Kotlin, Jetpack Compose and Firebase." Badges: Android, Kotlin, license.
2. **Hero screenshots.** Home, Shuffle reveal, Insights as light/dark pairs in `docs/screenshots/`, generated by the screenshot tests so they stay current.
3. **Features.** The five current features, one line and a small image each: fair weighted shuffling, flexible recurrence, unlimited members via invite code, punishments and accountability, interactive demo mode.
4. **How fairness works.** `1 / (1 + workloadDelta)^1.5`, the repeat-assignee penalty and the accountability boost, with the "why this person" screen as the example.
5. **Quick start.** Download the debug APK and try demo mode (no Firebase setup).
6. **Build from source.** `./gradlew testDebugUnitTest assembleDebug`; APK at `app/build/outputs/apk/debug/app-debug.apk`.
7. **Firebase setup.** Existing steps: Authentication, `google-services.json`, Firestore rules, indexes, Cloud Functions.
8. **Design and theming.** Fresh Meadow in two sentences, link to `docs/DESIGN.md`, how to switch between System, Light and Dark.
9. **Project structure.** Current tree plus `ui/theme/` and `ui/components/`.
10. **Contributing and license.** How to run unit and screenshot tests (`./gradlew verifyPaparazziDebug`, `recordPaparazziDebug`), and the license.

Supporting files: `docs/DESIGN.md` (token tables from section 4, component list, accessibility rules) and `docs/screenshots/`.

Screenshot images use light/dark `<picture>` tags or side-by-side tables, with alt text on each image. Also publish the demo APK as a GitHub release asset so "Quick start" links to a real download.

## 9. Risks and open decisions

| Item | Why it matters | Default if undecided |
|---|---|---|
| Dark palette | Proposed, not yet seen on screen; contrast pre-check passes except the items flagged in section 4 | Draw dark mockups in phase 0 and adjust |
| System vs. dark default | First-run experience | System |
| Dynamic color | Conflicts with the Meadow palette | Off, opt-in later |
| Font delivery | Bundled adds about 0.5 MB; downloadable needs Play services | Bundle |
| Mascot | Fresh Meadow has none | None; keep the name Rotato |
| Punishment tone | Can feel harsh in a calm design | Soft peach cards, wording set per group |
| Screenshot tooling | Needed for README images and regression | Paparazzi (verify it supports the project's AGP/Compose versions in phase 1; fall back to Roborazzi) |
| Demo mode parity | Demo repo must support every new screen | Update `LocalDemoRotatoRepository` in phase 3 |
| Tablet and foldable | Mockups are phone-only | Two-pane Home at 600 dp or wider, designed in phase 0 |
| Members beyond four colors | Unlimited members, four colors | Deterministic 8-color palette plus initials (phase 0) |
| Light chart colors fail 3:1 | Accessibility | Direct value labels, darker chart colors where needed |
| Engine data gaps | Reasons/odds may not be exposed | Derive in ViewModel, never edit the engine; escalate if impossible |
| Build tooling | Maven mirror config in `settings.gradle.kts` may block new artifacts (Paparazzi, DataStore) | Check in phase 1 that new dependencies resolve |
| Scope creep | Large rewrite touching every screen | Phase gates and incremental screen migration |
| License | The README badge needs one | Decide before phase 5 |
