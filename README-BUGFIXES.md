# Apple Launcher — Accumulate Rows & Bug Fixes

This note documents the accumulating‑rows redesign and the fixes made while
testing it in the Android TV emulator (16 dummy TV apps) and on a Xiaomi
MiTV‑AXSO0. Current code version: **1.00.10** (build 40).
The TV itself is still on **1.00.9** (build 39); 1.00.10 is not installed yet.

## Behaviour (sections 5–8)

- **Row 1:** only the dock row is visible. Full greeting, clock, date and
  the focused app name (now on the **right side**, below the header).
- **Row 2:** rows 1 + 2 fully visible, row 3 hidden. Greeting fades out,
  clock/date shrink. **Date is hidden from row 2 onward** — only the time shows.
- **Row 3:** rows 1 + 2 + 3 fully visible, row 4 hidden. Clock/date shrink
  further, then **stop shrinking after row 3** (same size at rows 4 and 5).
- **Row 4:** rows 2 + 3 + 4 fully visible. With constant icon size the oldest
  row necessarily scrolls/fades off at the top (near the header) — it is
  never hard‑clipped mid‑tile.
- **Row 5+:** the latest four rows stay visible; older rows leave fully.
- **Icons keep their row‑1 size at every row** (`tileScaleForRow` is always
  1.0). The header makes room instead of the tiles shrinking.
- **AM/PM:** proportional at row 2; from row 3 it is **smaller than the time**
  (70% of the clock font size), uses the light font like the digits, and its
  baseline is aligned with the digits. It is never bigger than the time.
- **Home** resets to row 1 (focused row, header size and scroll are reset in
  `onNewIntent`), so the home screen always starts as row 1 only.

## Speed fixes (row move ≈ hover move)

Horizontal moves only animate the glass highlight, so they were always fast.
Vertical moves used to stack extra work on top of the normal focus scroll:

1. a 260 ms header‑resize animator (text‑size layout pass per frame),
2. a grid‑padding animation,
3. a second “correction” smooth scroll after `smoothScrollToPosition`.

Row 1 → Row 2 took ~3 s on the TV. Fixes:

- Header/padding now apply **instantly** (no animator); the glass spring
  still provides the visual motion.
- `focusTile` goes straight to the accumulate‑correct scroll offset with
  **one** smooth scroll (formula‑based), then retries focus until the tile
  is laid out — no scroll‑to‑top + correction double animation.
- Small scroll corrections (< 120 dp) are instant `scrollBy`.
- No clip bound is used to hide the next row (it also blocked focus from
  reaching that row); the focused row is placed at the grid’s bottom edge
  instead, so the next row is simply off‑screen.

## Clip / app‑name fixes

- Removed `setClipBounds` row clipping (stale bounds cut tiles mid‑row and
  stole focus when entering row 5 under ADB keys).
- Hero (focused app name) moved to the **right side** (`layout_gravity=end`)
  and clamped below the header (`showHero` + post‑layout reposition in the
  clip‑refresh pass), fixing intermittent overlap with the clock/date.

## Boot / startup fixes (1.00.10)

- **Font style caching:** `applyFontStyle` ran on every resume, doing
  SharedPreferences reads, font‑file existence checks in 5 directories,
  debug file writes and a full view‑tree traversal. The resolved style is
  now cached per process and unchanged styles return immediately.
- **Wallpaper deferral:** the video wallpaper no longer starts on the very
  first resume; it is delayed 700 ms so first frame / tiles render first.
- **No first‑load cascade:** the tile entrance layout animation is skipped
  on the first `reloadApps` of a process (cold boot shows tiles instantly).

## Version notes

| Version | Change |
|---|---|
| 1.00.1 | Clock/date stop shrinking after row 3 |
| 1.00.2 | Date hidden from row 2; AM/PM matched to clock size |
| 1.00.3 | AM/PM enlarged 1.4× (overshoot — reverted) |
| 1.00.4 | AM/PM back to 1.0× clock size |
| 1.00.5 | AM/PM 0.85× clock size |
| 1.00.6 | Instant header/padding (animator removed), instant small corrections |
| 1.00.7 | Single formula scroll in `focusTile`, focus retry after scroll |
| 1.00.8 | Clip‑bound hiding removed (screen‑edge hiding instead) |
| 1.00.9 | App name on the right side, Home reset to row 1, AM/PM 0.70× + light font |
| 1.00.10 | Boot fixes: font cache, deferred wallpaper, no first‑load cascade |

## Known remaining issues

- **Row 5 focus in the emulator:** under ADB key events, Down from row 4
  sometimes lands on the top bar instead of row 5 (emulator timing). Rows
  1–4 are verified; row 5 needs a real‑remote check on the TV.
- **Row 4 dock visibility:** with constant icon size, four full rows plus a
  readable clock cannot physically fit a 720p screen, so the dock row
  scrolls/fades away at row 4 by design.
- Cold‑start on the slow emulator can briefly show the pre‑layout dock
  position for the first frames; the settled state is correct.
