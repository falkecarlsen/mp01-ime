#!/usr/bin/env python3
"""Generate PickerData.kt for the MP01 Keyboard picker: items + search keywords.

Keywords = the Unicode character name(s) (lowercased) + hand-written aliases.
Run from the repo root:
  python3 tools/gen_picker_data.py > app/src/main/java/io/github/oin/titanpocketkeyboard/PickerData.kt
"""
import unicodedata

# Order matters: the first 110 are the existing picker (most used first); additions follow by category.
EMOJI = """
😀 😃 😄 😁 😆 😅 😂 🙂 😉 😊
😍 😘 😎 🤔 😐 😑 🙄 😏 😬 😌
😔 😢 😭 😤 😠 😡 😱 😳 🥲 😴
🤗 🤩 🥳 😇 🤓 🤨 😮 🥺 🤯 🤒
👍 👎 👌 ✌️ 🤞 👏 🙌 🙏 💪 👋
👀 🤷 🤦 🙈 ✋ 👉 👈 👆 👇 🤝
❤️ 🧡 💛 💚 💙 💜 🖤 🤍 💔 💯
🔥 ✨ ⭐ 🎉 🎁 🎂 ☕ 🍺 🍷 🍕
🌞 🌧️ ❄️ 🌈 🌙 🌲 🌹 🐶 🐱 🐻
🏠 🚗 🚲 ✈️ ⏰ 📅 📷 📞 💡 🔑
✅ ❌ ⚠️ ❓ ❗ ➡️ ⬅️ ⬆️ ⬇️ 🔁
🤣 🙃 😋 😛 😜 🤪 😝 🤑 🤭 🤫 🤐 😶 😒 😪 🤤 😷 🤕 🤢 🤮 🤧
🥵 🥶 😵 🤠 😈 💀 💩 🤡 👻 👽 🤖 🫠 🥱 😩 😫 😖 😣 😞 😟 😕
🙁 😯 😲 🥹 😰 😥 😓 🫡 🤥 😺
🤙 🤟 🤘 ✊ 👊 🫶 👐 🤲 ✍️ 💅 🫵 🖐️ 🖖 ☝️
👶 🧒 👦 👧 🧑 👨 👩 🧓 👴 👵 🏃 🚶 💃 🕺 🧘
💕 💖 💗 💘 💝 💋 💤 💢 💥 💦 💨 💬 💭
🐭 🐰 🦊 🐼 🐨 🐯 🦁 🐮 🐷 🐸 🐵 🐔 🐧 🐦 🦆 🦉 🐴 🦄 🐝 🦋 🐌 🐞 🐢 🐍 🐙 🐟 🐬 🐳 🦈
🌸 🌻 🌷 🌱 🍀 🍁 🍂 🌊 ⛄ ☀️ ⛅ ☁️ ⚡ 🌍
🍎 🍌 🍓 🍇 🍉 🍋 🍑 🥑 🥕 🌽 🍞 🧀 🥚 🍳 🥓 🍔 🍟 🌭 🌮 🍝 🍜 🍣 🍦 🍩 🍪 🍫 🍿 🥐 🥗 🍰 🧁 🍵 🥂 🍾 🍸 🥛
⚽ 🏀 🎾 🎮 🎲 🎵 🎶 🎸 🎧 🎬 🎨 🏆 🥇
🚌 🚆 🚇 🚕 🛴 🚀 ⛵ 🏖️ ⛰️ 🏢 🏥 🏫
📱 💻 ⌨️ 🔋 🔌 📧 ✉️ 📦 📝 📌 📎 ✏️ 📚 📖 🔒 🔓 🛒 💰 💳 🎈 🧸 🛏️ 🚿 🔨 🔧 ⚙️ 💊 ⌛ 🔔 🔕 📢 🔍
➕ ➖ ➗ ♻️ ⛔ 🚫 🆗 🆘 🆕 🔴 🟢 🔵 ⚫ ⚪ ▶️ ⏸️ 🔄 ↩️ 🏁 🚩 🇩🇰
""".split()

EMOJI_ALIASES = {
    "😀": "smile happy", "😃": "smile happy", "😄": "smile happy", "😁": "grin", "😆": "laugh haha",
    "😅": "phew nervous", "😂": "lol laugh haha", "🙂": "smile", "😊": "smile blush happy",
    "😍": "love heart eyes", "😘": "kiss love", "😎": "cool", "🤔": "hmm think", "😐": "meh",
    "🙄": "eye roll whatever", "😏": "smug", "😬": "awkward yikes", "😌": "calm",
    "😔": "sad", "😢": "sad cry", "😭": "cry sob sad", "😤": "angry huff", "😠": "angry mad",
    "😡": "angry mad rage", "😱": "scream shock omg", "😳": "embarrassed blush", "🥲": "smile tear",
    "😴": "sleep tired zzz", "🤗": "hug", "🤩": "wow star struck", "🥳": "party celebrate birthday",
    "😇": "angel innocent", "🤓": "nerd geek", "🤨": "suspicious skeptical", "😮": "wow surprised",
    "🥺": "please pleading puppy", "🤯": "mind blown", "🤒": "sick ill",
    "👍": "yes ok like good agree +1", "👎": "no dislike bad", "👌": "ok perfect", "✌️": "peace victory",
    "🤞": "fingers crossed luck hope", "👏": "clap applause bravo", "🙌": "hooray celebrate",
    "🙏": "please thanks pray", "💪": "strong muscle flex", "👋": "hi hello bye wave",
    "👀": "look see eyes", "🤷": "shrug idk dunno", "🤦": "facepalm", "🙈": "oops see no evil",
    "✋": "stop high five", "👉": "point right", "👈": "point left", "👆": "point up", "👇": "point down",
    "🤝": "deal agree",
    "❤️": "love red", "🧡": "love", "💛": "love", "💚": "love", "💙": "love", "💜": "love",
    "🖤": "love", "🤍": "love", "💔": "heartbreak sad", "💯": "100 hundred perfect",
    "🔥": "hot lit", "✨": "sparkle magic shiny", "⭐": "favourite favorite", "🎉": "party congrats tada",
    "🎁": "present gift", "🎂": "birthday", "☕": "coffee tea", "🍺": "beer", "🍷": "wine",
    "🌞": "sun sunny", "🌧️": "rain weather", "❄️": "snow cold winter", "🌈": "rainbow",
    "🌙": "moon night", "🌲": "tree forest christmas", "🌹": "rose flower", "🐶": "dog puppy",
    "🐱": "cat kitten", "🐻": "bear",
    "🏠": "home house", "🚗": "car drive", "🚲": "bike bicycle cycle", "✈️": "plane flight travel",
    "⏰": "alarm time", "📅": "date calendar", "📷": "photo picture", "📞": "call phone", "💡": "idea",
    "🔑": "key password",
    "✅": "done yes check ok tick", "❌": "no wrong cross x", "⚠️": "warning careful", "❓": "question",
    "❗": "important", "➡️": "right", "⬅️": "left", "⬆️": "up", "⬇️": "down", "🔁": "repeat loop again",
    "🤣": "rofl lol laugh", "🙃": "upside down silly", "😋": "yum tasty delicious", "😛": "tongue",
    "😜": "wink tongue joke", "🤪": "crazy silly", "🤑": "money rich", "🤭": "oops giggle",
    "🤫": "quiet secret shh", "🤐": "secret zip", "😶": "speechless", "😒": "unamused meh",
    "😪": "sleepy tired", "🤤": "drool", "😷": "sick mask", "🤕": "hurt injured", "🤢": "sick nausea",
    "🤮": "vomit sick", "🤧": "sneeze cold", "🥵": "hot heat", "🥶": "cold freezing", "😵": "dizzy",
    "🤠": "cowboy", "😈": "devil evil", "💀": "dead skull", "💩": "poop shit", "🤡": "clown",
    "👻": "ghost boo", "👽": "alien", "🤖": "robot bot", "🫠": "melt", "🥱": "yawn bored tired",
    "😩": "weary tired", "😫": "tired exhausted", "😞": "disappointed sad", "😟": "worried",
    "😕": "confused", "🙁": "sad frown", "😯": "surprised", "😲": "shock astonished",
    "🥹": "touched grateful", "😰": "anxious", "😥": "sad relieved", "😓": "sweat", "🫡": "salute",
    "🤥": "lie liar", "😺": "cat smile",
    "🤙": "call me shaka", "🤟": "love you", "🤘": "rock metal", "✊": "fist", "👊": "fist punch bump",
    "🫶": "heart hands love", "🤲": "palms", "✍️": "write", "💅": "nails", "🫵": "you point",
    "🖐️": "hand", "🖖": "vulcan spock", "☝️": "point up one",
    "👶": "baby", "🧒": "child kid", "👦": "boy", "👧": "girl", "🧑": "person", "👨": "man", "👩": "woman",
    "🧓": "older", "👴": "old man grandpa", "👵": "old woman grandma", "🏃": "run running",
    "🚶": "walk walking", "💃": "dance", "🕺": "dance", "🧘": "yoga meditate",
    "💕": "love", "💖": "love", "💗": "love", "💘": "love", "💝": "love gift", "💋": "kiss lips",
    "💤": "sleep zzz", "💢": "angry", "💥": "boom bang", "💦": "sweat water", "💨": "fast dash",
    "💬": "chat message speech", "💭": "thought think",
    "🐭": "mouse", "🐰": "rabbit bunny", "🦊": "fox", "🐼": "panda", "🐨": "koala", "🐯": "tiger",
    "🦁": "lion", "🐮": "cow", "🐷": "pig", "🐸": "frog", "🐵": "monkey", "🐔": "chicken",
    "🐧": "penguin", "🐦": "bird", "🦆": "duck", "🦉": "owl", "🐴": "horse", "🦄": "unicorn",
    "🐝": "bee", "🦋": "butterfly", "🐌": "snail slow", "🐞": "ladybug bug", "🐢": "turtle slow",
    "🐍": "snake", "🐙": "octopus", "🐟": "fish", "🐬": "dolphin", "🐳": "whale", "🦈": "shark",
    "🌸": "flower blossom spring", "🌻": "flower sunflower", "🌷": "flower tulip", "🌱": "plant grow",
    "🍀": "luck clover", "🍁": "leaf autumn fall", "🍂": "leaf autumn fall", "🌊": "wave sea ocean",
    "⛄": "snowman winter", "☀️": "sun sunny weather", "⛅": "cloud weather", "☁️": "cloud weather",
    "⚡": "lightning power fast", "🌍": "earth world globe",
    "🍎": "apple", "🍌": "banana", "🍓": "strawberry", "🍇": "grapes", "🍉": "watermelon",
    "🍋": "lemon", "🍑": "peach", "🥑": "avocado", "🥕": "carrot", "🌽": "corn", "🍞": "bread",
    "🧀": "cheese", "🥚": "egg", "🍳": "cooking egg breakfast", "🥓": "bacon", "🍔": "burger food",
    "🍟": "fries", "🌭": "hotdog", "🌮": "taco", "🍝": "pasta spaghetti", "🍜": "noodles ramen soup",
    "🍣": "sushi", "🍦": "ice cream", "🍩": "donut", "🍪": "cookie", "🍫": "chocolate",
    "🍿": "popcorn movie", "🥐": "croissant", "🥗": "salad", "🍰": "cake", "🧁": "cupcake cake",
    "🍵": "tea", "🥂": "cheers toast champagne", "🍾": "champagne celebrate", "🍸": "cocktail drink",
    "🥛": "milk",
    "⚽": "football soccer", "🏀": "basketball", "🎾": "tennis", "🎮": "game gaming",
    "🎲": "dice game", "🎵": "music note", "🎶": "music notes", "🎸": "guitar music",
    "🎧": "headphones music", "🎬": "movie film", "🎨": "art paint", "🏆": "trophy win",
    "🥇": "gold first medal win",
    "🚌": "bus", "🚆": "train", "🚇": "metro subway", "🚕": "taxi", "🛴": "scooter", "🚀": "rocket launch",
    "⛵": "boat sail", "🏖️": "beach holiday vacation", "⛰️": "mountain", "🏢": "office building work",
    "🏥": "hospital", "🏫": "school",
    "📱": "phone mobile", "💻": "laptop computer", "⌨️": "keyboard", "🔋": "battery", "🔌": "plug charge",
    "📧": "email mail", "✉️": "mail letter envelope", "📦": "package box parcel", "📝": "note memo write",
    "📌": "pin", "📎": "paperclip attach", "✏️": "pencil write", "📚": "books study", "📖": "book read",
    "🔒": "lock locked", "🔓": "unlock unlocked", "🛒": "shopping cart", "💰": "money", "💳": "card pay",
    "🎈": "balloon party", "🧸": "teddy bear", "🛏️": "bed sleep", "🚿": "shower", "🔨": "hammer tool",
    "🔧": "wrench tool fix", "⚙️": "gear settings", "💊": "pill medicine", "⌛": "hourglass time wait",
    "🔔": "bell notification", "🔕": "mute bell", "📢": "announcement loud", "🔍": "search find",
    "➕": "plus add", "➖": "minus", "➗": "divide", "♻️": "recycle", "⛔": "stop no entry",
    "🚫": "no forbidden", "🆗": "ok", "🆘": "sos help", "🆕": "new", "🔴": "red circle", "🟢": "green circle",
    "🔵": "blue circle", "⚫": "black circle", "⚪": "white circle", "▶️": "play", "⏸️": "pause",
    "🔄": "refresh reload sync", "↩️": "back return reply", "🏁": "finish flag", "🚩": "flag",
    "🇩🇰": "denmark danish flag dk",
}

# Emoji that differ only by colour on e-ink: a small label under the glyph.
EMOJI_LABELS = {
    "❤️": "red", "🧡": "orange", "💛": "yellow", "💚": "green", "💙": "blue", "💜": "purple",
    "🖤": "black", "🤍": "white", "🔴": "red", "🟢": "green", "🔵": "blue",
}

# Symbols not printed on the MP01 keys come first (the Alt layer has no ( ) / [ ] etc.).
SYMBOLS = """
( ) / \\ [ ] { } < > ~ ` ^ |
€ £ ¥ ¢ ° § ¶ © ® ™
… – — • · × ÷ ± ≠ ≈ ≤ ≥ ∞ √ ½ ¼ ¾ ² ³ ‰ µ π Ω Δ ∑
← → ↑ ↓ ↔ ⇒ ✓ ✗ ★ ☆ ♥ ♪
« » „ “ ” ‚ ‘ ’ ¡ ¿ † ‽
""".split()

SYMBOL_ALIASES = {
    "(": "paren parenthesis bracket open", ")": "paren parenthesis bracket close", "/": "slash",
    "\\": "backslash", "[": "bracket square open", "]": "bracket square close", "{": "brace curly open",
    "}": "brace curly close", "<": "less angle lt", ">": "greater angle gt", "~": "tilde approx",
    "`": "backtick grave", "^": "caret hat", "|": "pipe bar",
    "€": "euro money", "£": "pound money", "¥": "yen money", "¢": "cent money", "°": "deg celsius",
    "§": "section paragraph", "¶": "paragraph pilcrow", "©": "copyright", "®": "registered",
    "™": "trademark tm",
    "…": "ellipsis dots", "–": "dash range", "—": "dash", "•": "bullet dot", "·": "dot middle",
    "×": "times multiply x", "÷": "divide", "±": "plus minus", "≠": "not equal", "≈": "approx almost",
    "≤": "less equal", "≥": "greater equal", "∞": "infinity", "√": "root sqrt", "½": "half",
    "¼": "quarter", "¾": "three quarters", "²": "squared power", "³": "cubed power",
    "‰": "permille promille", "µ": "micro mu", "π": "pi", "Ω": "omega ohm", "Δ": "delta",
    "∑": "sum sigma",
    "←": "left", "→": "right", "↑": "up", "↓": "down", "↔": "both", "⇒": "implies then",
    "✓": "check tick done yes", "✗": "cross x no", "★": "star", "☆": "star", "♥": "heart love",
    "♪": "music note",
    "«": "guillemet quote", "»": "guillemet quote", "„": "quote", "“": "quote", "”": "quote",
    "‚": "quote", "‘": "quote apostrophe", "’": "quote apostrophe", "¡": "exclamation", "¿": "question",
    "†": "dagger dead", "‽": "interrobang",
}

# Look-alikes on a small grey screen get a label. Symbols on the Sym layer show their key (SYM_SYMBOLS in InputMethodService.kt).
SYMBOL_LABELS = {
    "(": "Sym R", ")": "Sym T", "/": "Sym F", "\\": "Sym G", "€": "Sym E",
    "–": "en", "—": "em", "•": "bullet", "·": "middle", "„": "low", "“": "left", "”": "right",
    "‚": "low", "‘": "left", "’": "right", "×": "times", "☆": "open",
}

SKIP = {0xFE0F, 0x200D}


def unicode_name(text):
    if all(0x1F1E6 <= ord(c) <= 0x1F1FF for c in text):  # flags: names are letters, use aliases only
        return ""
    return " ".join(unicodedata.name(c).lower() for c in text if ord(c) not in SKIP)


def kt_string(s):
    out = []
    for c in s:
        if c in '\\"$':
            out.append("\\" + c)
        else:
            out.append(c)
    return '"' + "".join(out) + '"'


def items(chars, aliases, labels, name):
    assert len(chars) == len(set(chars)), f"duplicate in {name}"
    missing = [c for c in aliases if c not in chars]
    assert not missing, f"aliases for unknown items in {name}: {missing}"
    lines = []
    for c in chars:
        keywords = " ".join(w for w in (unicode_name(c), aliases.get(c, "")) if w)
        label = labels.get(c)
        label_kt = kt_string(label) if label else "null"
        lines.append(f"\t\tPickerItem({kt_string(c)}, {kt_string(keywords)}, {label_kt}),")
    return lines


print(f"""package io.github.oin.titanpocketkeyboard

// GENERATED by tools/gen_picker_data.py (MP01): picker items and their search keywords.
// Keywords = Unicode character name (Unicode {unicodedata.unidata_version}, lowercased) + hand-written aliases.

object PickerData {{
	/** Common emoji, most used first. {len(EMOJI)} items. */
	val EMOJI: List<PickerItem> = listOf(""")
print("\n".join(items(EMOJI, EMOJI_ALIASES, EMOJI_LABELS, "EMOJI")))
print(f"""\t)

	/** Symbols that are not printed on the MP01 keys first, then typography and maths. {len(SYMBOLS)} items. */
	val SYMBOLS: List<PickerItem> = listOf(""")
print("\n".join(items(SYMBOLS, SYMBOL_ALIASES, SYMBOL_LABELS, "SYMBOLS")))
print("\t)\n}")
