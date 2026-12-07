# Rotato Design System — Fresh Meadow

Rotato uses the **Fresh Meadow** visual language across both Light and Dark themes. It prioritizes calm readability, generous spacing, transparent fairness explanations, and accessible defaults.

## Design Principles

1. **Calm first.** Soft meadow pastels, large radii, and generous breathing room. Color carries meaning only for urgency, ownership, and fairness odds.
2. **Week-first.** Home opens on a 7-day `WeekStrip` so households see what is due today and across the week.
3. **Fairness is explained.** Every shuffle reveals who was drawn, their exact odds, and the plain-language reasons why.
4. **One idea per card.** Each chore, stat tile, or punishment lives in its own tinted rounded card.
5. **Accessible by default.** Never rely on color alone; maintain 48 dp minimum touch targets, TalkBack labels on all icon-only controls, and WCAG AA contrast.

---

## Color Tokens

All foreground/background pairs are verified automatically by [`ContrastTest`](../app/src/test/java/com/rotato/app/theme/ContrastTest.kt) using WCAG 2.x relative luminance (`>= 4.5:1` for text, `>= 3.0:1` for large text, icons, control borders, and chart bars).

| Role | Light | Dark | Usage |
|---|---|---|---|
| `background` | `#F4F7F2` | `#0F1713` | Screen background |
| `surface` | `#FFFFFF` | `#1E2A24` | Cards, floating nav pill |
| `onSurface` | `#1F2A24` | `#E6EEE8` | Primary text |
| `onSurfaceVariant` | `#536058` | `#A7B5AC` | Secondary text (tuned for >= 4.5:1 on all pastel containers) |
| `primary` | `#2F6B50` | `#8FD1AC` | Primary buttons, selected day, active nav tab |
| `onPrimary` | `#FFFFFF` | `#0A2418` | Text/icons on primary |
| `mintContainer` | `#DDEFE3` | `#1F3A2E` | Your chores, invite card, draw result |
| `peachContainer` | `#FFE6D6` | `#3F2A20` | Daily chores, active punishments |
| `lavenderContainer` | `#E8E3F7` | `#2E2A47` | Biweekly chores, schedule card, streaks |
| `skyContainer` | `#DCEBF5` | `#1F3345` | Household summary, stats, info |
| `outline` | `#CFDDD2` | `#34443B` | Decorative dividers and dark-mode 1 dp card outlines |
| `outlineStrong` | `#74837A` | `#6B7C72` | Outlined buttons, chips, chart center axis (>= 3:1) |
| `error` / `onError` | `#B83227` / `#FFFFFF` | `#F2B8B5` / `#5C110C` | Validation & error states |
| `errorContainer` / `onErrorContainer` | `#FDE2DF` / `#410E0B` | `#521B18` / `#FDE2DF` | Error surfaces |

### Member Palette (Unlimited Members)

Avatar fills stay identical across light and dark themes so member identity never shifts. Ink is `#1F2A24` (light) and `#10201A` (dark). Members beyond 8 wrap deterministically by join order and gain a `2 dp` outer ring accent alongside their initials.

| Slot | Avatar Fill | Chart Light (>= 3:1) | Chart Dark (>= 3:1) |
|---|---|---|---|
| 0 | `#F7C6D4` | `#B54F6E` | `#E79AB2` |
| 1 | `#BFE3CB` | `#2F6B50` | `#8FD1AC` |
| 2 | `#BFDDF2` | `#3571A2` | `#8DBDE3` |
| 3 | `#FFD9A8` | `#B0621B` | `#F0B97F` |
| 4 | `#DDD4F7` | `#6A51AD` | `#C0B3F2` |
| 5 | `#BCEBE6` | `#1E756E` | `#7CD4CC` |
| 6 | `#F7E8A4` | `#8C6B0A` | `#E3C968` |
| 7 | `#FCD2C0` | `#B55131` | `#F0A388` |

---

## Typography, Shape & Spacing

- **Typeface:** Plus Jakarta Sans (bundled TTFs in `app/src/main/res/font/`: 400, 500, 700, 800; OFL license in `docs/licenses/PLUS_JAKARTA_SANS_OFL.txt`).
- **Scale (`sp` throughout):**
  - Headline Large: `30 sp` / 800 (screen titles)
  - Headline Medium: `26 sp` / 800 (shuffle chore title, stat values)
  - Title Large / Medium: `20 sp` & `18 sp` / 800
  - Body Large / Medium: `16 sp` & `14 sp` / 500
  - Label Medium / Small: `12 sp` / 700–800
- **Radii:** `28 dp` cards, `22 dp` stat tiles, `18 dp` list rows, `999 dp` (`CircleShape`) pills and buttons.
- **Spacing:** `4 dp` grid, `22 dp` horizontal screen padding, `12 dp` between cards, `48 dp` minimum touch target.

---

## Shared Components (`ui/components/`)

| Component | Purpose & Accessibility |
|---|---|
| `RotatoCard` | Soft shadow in light mode; tonal fill + 1 dp outline in dark mode |
| `MemberAvatar`, `AvatarStack` | Initials + deterministic 8-color fill + overflow `+N` pill |
| `ChoreCard` | Pastel tint, 48 dp checkbox target, non-color badges, merged TalkBack semantics |
| `WeekStrip`, `DayPill` | 7-day strip announcing full date, selected state, and chore count |
| `FloatingNavPill`, `RotatoNavRail` | Floating pill above gesture bar on phones; nav rail at `>= 600 dp` |
| `OddsBar`, `DivergingBar` | Direct text percentages and numeric point deltas beside every bar |
| `DrawCard` | 300 ms flip + haptic tick, reduce-motion fade fallback, polite live region |
| `StatTile`, `PunishmentCard`, `RotatoButton`, `RotatoOutlinedButton`, `RotatoChip` | Consistent pills, 48 dp targets, and non-color state cues |

---

## Dark Mode & Verification

- **Per-device persistence:** `ThemeMode` (`SYSTEM`, `LIGHT`, `DARK`) is stored locally via Jetpack DataStore (`SettingsRepository`) and read before first composition in `MainActivity` to prevent a light-mode flash on launch.
- **System bars:** `enableEdgeToEdge()` updates `SystemBarStyle` dynamically to match the in-app theme mode.
- **No hardcoded colors:** `./gradlew checkNoHardcodedColors` enforces zero `Color(0x...)` or `Color.White/Black/Gray` outside `ui/theme/`.
- **Responsive layout:** Widths `>= 600 dp` switch from `FloatingNavPill` to `RotatoNavRail` and render a two-pane Home layout.
