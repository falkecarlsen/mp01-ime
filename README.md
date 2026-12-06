# MP01 Keyboard

A keyboard app (input method) for the **Minimal Phone MP01**'s physical QWERTY keyboard. It doesn't use the screen
for normal typing.
Fork of [TitanPocketKeyboard](https://github.com/oin/titanpocketkeyboard) by oin (unmaintained), adapted to the MP01.
The original README is archived in [`README-upstream.md`](README-upstream.md).

## Features
- **Alt = the symbols printed on the keys.** Hold Alt, tap Alt for one character, or double-tap Alt to lock.
- **Sym = navigation and editing.** Hold or tap Sym, then press a key (table below). The status bar shows the active modifier.
- **Danish:** `aa` → å, `aaa` → æ, `oo` → ø (presses within 300 ms). Long-press A → å/æ, O → ø.
- Long-press any other key → its printed symbol.
- **Mic** types a period. **Emoji** opens an e-ink-friendly emoji and symbol picker (Shift + Emoji: symbols first).
  Type to filter by name (`thin` → 🤔), Enter picks the framed first match, Sym switches page, Backspace edits, Back or Emoji closes.
- Auto-capitalisation and double space → `. ` (both can be switched off).
- Privacy: the only permission is `VIBRATE`. No internet, no microphone.

### Sym layer
| Key | Action | Key | Action |
|---|---|---|---|
| W A S D / K H J L | ↑ ← ↓ → | Y / O | Home / End |
| I / U | Page Up / Page Down | Q, Z | Tab |
| C / V / X | Copy / Paste / Cut | P | Escape |
| E / B / M / N | `€` `$` `%` `=` | Space | Shift (to select) |

## Install
Requires Android 10+ (minSdk 29). Built and tested on the MP01 with Android 14.
```sh
JAVA_HOME=/path/to/jdk-21 ./gradlew assembleDebug     # needs the Android SDK (platform 37, build-tools 37.0.0)
adb install app/build/outputs/apk/debug/app-debug.apk
adb shell ime enable io.github.falkecarlsen.mp01keyboard/io.github.oin.titanpocketkeyboard.InputMethodService
adb shell ime set    io.github.falkecarlsen.mp01keyboard/io.github.oin.titanpocketkeyboard.InputMethodService
```
Or enable it in Settings → System → Keyboard. After updating, reopen the app you're typing in.

Settings (template, timing, multipress) are in the "MP01 Keyboard Settings" app.

## Changes and license
Changes from upstream: [`CHANGES-MP01.md`](CHANGES-MP01.md). License: **GNU GPL v3** ([`LICENSE`](LICENSE)), like the original.
