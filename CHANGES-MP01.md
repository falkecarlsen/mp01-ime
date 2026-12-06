# Changes in this fork (Minimal Phone MP01)

This is a modified version of [TitanPocketKeyboard](https://github.com/oin/titanpocketkeyboard) by oin,
licensed under the GNU GPL v3 (see `LICENSE`). Modifications started in December 2026.
Upstream is unmaintained; this fork targets the **Minimal Phone MP01** (e-ink, 35-key QWERTY).

## 1.0-mp01.8 (2026-12-06)
- Own application ID **`io.github.falkecarlsen.mp01keyboard`** and name "MP01 Keyboard", so the fork installs separately from
  upstream builds. (The Kotlin package/namespace stays `io.github.oin.titanpocketkeyboard` to keep diffs against upstream small.)
- Gradle wrapper restored, regenerated with Gradle 9.9.3: `gradle-wrapper.jar` matches the official checksum and the
  distribution is pinned with `distributionSha256Sum`.

## 1.0-mp01.7 (2026-12-06)

### Build
- Android Gradle Plugin 8.1.2 → 9.5.3 (built-in Kotlin), compileSdk/targetSdk 34/33 → 37, Java 1.8 → 17,
  build-tools pinned to 37.0.0. Avoids Play Protect's "built for an older version of Android" block.
- Gradle wrapper removed: its `gradle-wrapper.jar` did not match the official Gradle 8.0 wrapper checksum
  (replaced by a verified wrapper in 1.0-mp01.8).

### MP01 keyboard support
- Left Alt and right Shift are recognised (the Titan Pocket uses right Alt / left Shift).
- Alt layer = the symbols **printed on the MP01 keys** (own table `MP01_ALT_SYMBOLS`, independent of the
  system keyboard layout, which has no Alt characters for this keyboard).
- No NUL character is sent when the system key map has no character for a key/modifier combination.
- MP01 special keys: **Mic** (keycode 667 on stock firmware, `PERIOD` with standard key layouts) types a period;
  **Emoji** (keycode 666, `PICTSYMBOLS`) opens an emoji picker. Both are fully consumed by the IME.
- Emoji picker: plain, e-ink friendly grid (no animations, black on white, system emoji font),
  colour labels under emoji that differ only by colour. Closes on pick, on Emoji or Back, or when typing.

### Danish
- New multipress template **"Danish"** (default): `aa` → å, `aaa` → æ, `oo` → ø (ordered by letter frequency:
  å 1.19 %, ø 0.94 %, æ 0.87 %).
- Long-press: A → å (then æ), O → ø. Long-press on other keys gives their printed Alt symbol.
- Multipress window default 750 → 300 ms between presses. A held key's auto-repeat always continues the
  sequence, so long-press works even with a short window.
