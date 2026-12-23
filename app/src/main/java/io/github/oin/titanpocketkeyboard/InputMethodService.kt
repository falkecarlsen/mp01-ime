package io.github.oin.titanpocketkeyboard

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.InputType
import android.text.TextUtils
import android.util.Log
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import java.util.Locale
import android.inputmethodservice.InputMethodService as AndroidInputMethodService

/**
 * @return true if it is suitable to provide suggestions or text transforms in the given editor.
 */
fun canUseSuggestions(editorInfo: EditorInfo): Boolean {
	if(editorInfo.inputType == InputType.TYPE_NULL) {
		return false
	}

	return when(editorInfo.inputType and InputType.TYPE_MASK_VARIATION) {
		InputType.TYPE_TEXT_VARIATION_PASSWORD -> false
		InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD -> false
		InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD -> false
		InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS -> false
		InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> false
		InputType.TYPE_TEXT_VARIATION_URI -> false
		else -> true
	}
}

/**
 * @return A KeyEvent made from the given one, but with the given key code, meta state, action and source.
 */
fun makeKeyEvent(original: KeyEvent, code: Int, metaState: Int, action: Int, source: Int): KeyEvent {
	return KeyEvent(original.downTime, original.eventTime, action, code, original.repeatCount, metaState, KeyCharacterMap.VIRTUAL_KEYBOARD, code, 0, source)
}

val templates = hashMapOf(
	// MP01 / Danish (most frequent first: å 1.19 %, ø 0.94 %, æ 0.87 % of letters; Wikipedia "Letter frequency"):
	// a, aa = å, aaa = æ, aaaa = a · o, oo = ø, ooo = o
	"da" to hashMapOf(
		KeyEvent.KEYCODE_A to arrayOf('å', 'æ', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_O to arrayOf('ø', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_SPACE to arrayOf(MPSUBST_STR_DOTSPACE)
	),
	"fr" to hashMapOf(
		KeyEvent.KEYCODE_A to arrayOf('`', '^', 'æ', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_E to arrayOf('´', '`', '^', '¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_I to arrayOf('^', '¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_O to arrayOf('^', 'œ', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_U to arrayOf('`', '^', '¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_Y to arrayOf('¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_C to arrayOf('ç', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_SPACE to arrayOf(MPSUBST_STR_DOTSPACE)
	),
	"fr-ext" to hashMapOf(
		KeyEvent.KEYCODE_A to arrayOf('`', '^', '´', '¨', 'æ', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_E to arrayOf('´', '`', '^', '¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_I to arrayOf('^', '´', '¨', '`', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_O to arrayOf('^', '´', 'œ', '¨', '~', '`', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_U to arrayOf('`', '^', '´', '¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_Y to arrayOf('¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_C to arrayOf('ç', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_SPACE to arrayOf(MPSUBST_STR_DOTSPACE)
	),
	"es" to hashMapOf(
		KeyEvent.KEYCODE_A to arrayOf('´', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_E to arrayOf('´', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_I to arrayOf('´', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_O to arrayOf('´', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_U to arrayOf('´', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_SPACE to arrayOf(MPSUBST_STR_DOTSPACE)
	),
	"de" to hashMapOf(
		KeyEvent.KEYCODE_A to arrayOf('¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_O to arrayOf('¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_U to arrayOf('¨', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_S to arrayOf('ß', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_SPACE to arrayOf(MPSUBST_STR_DOTSPACE)
	),
	"pt" to hashMapOf(
		KeyEvent.KEYCODE_A to arrayOf('´', '^', '`', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_E to arrayOf('´', '^', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_I to arrayOf('´', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_O to arrayOf('´', '^', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_U to arrayOf('´', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_C to arrayOf('ç', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_SPACE to arrayOf(MPSUBST_STR_DOTSPACE)
	),
	"order1" to hashMapOf( // áàâäã
		KeyEvent.KEYCODE_A to arrayOf('´', '`', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_E to arrayOf('´', '`', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_I to arrayOf('´', '`', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_O to arrayOf('´', '`', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_U to arrayOf('´', '`', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_SPACE to arrayOf(MPSUBST_STR_DOTSPACE)
	),
	"order2" to hashMapOf( // àáâäã
		KeyEvent.KEYCODE_A to arrayOf('`', '´', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_E to arrayOf('`', '´', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_I to arrayOf('`', '´', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_O to arrayOf('`', '´', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_U to arrayOf('`', '´', '^', '¨', '~', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_SPACE to arrayOf(MPSUBST_STR_DOTSPACE)
	)
)

/**
 * Minimal Phone MP01: symbols printed on the keys (reached with Alt).
 * Taken from a physical key-by-key scan of the MP01 keyboard (row by row, left to right).
 */
/** Minimal-only keycodes on stock firmware (framework-patched Generic.kl): Emoji = EM, Mic = MIC. */
const val MP01_KEYCODE_EM = 666
const val MP01_KEYCODE_MIC = 667

val MP01_ALT_SYMBOLS: Map<Int, String> = mapOf(
	// Row 1
	KeyEvent.KEYCODE_Q to "&", KeyEvent.KEYCODE_W to "1", KeyEvent.KEYCODE_E to "2", KeyEvent.KEYCODE_R to "3",
	KeyEvent.KEYCODE_T to "_", KeyEvent.KEYCODE_Y to "-", KeyEvent.KEYCODE_U to "+", KeyEvent.KEYCODE_I to "!",
	KeyEvent.KEYCODE_O to "#", KeyEvent.KEYCODE_P to "$",
	// Row 2
	KeyEvent.KEYCODE_A to "@", KeyEvent.KEYCODE_S to "4", KeyEvent.KEYCODE_D to "5", KeyEvent.KEYCODE_F to "6",
	KeyEvent.KEYCODE_G to "=", KeyEvent.KEYCODE_H to ":", KeyEvent.KEYCODE_J to ";", KeyEvent.KEYCODE_K to "'",
	KeyEvent.KEYCODE_L to "\"",
	// Row 3
	KeyEvent.KEYCODE_Z to "7", KeyEvent.KEYCODE_X to "8", KeyEvent.KEYCODE_C to "9", KeyEvent.KEYCODE_V to "*",
	KeyEvent.KEYCODE_B to "%", KeyEvent.KEYCODE_N to "?", KeyEvent.KEYCODE_M to ",",
	// Special keys: stock Minimal keycodes (EM = 666, MIC = 667) and the rebuilt standard ones
	MP01_KEYCODE_MIC to ".", KeyEvent.KEYCODE_PERIOD to ".",
	MP01_KEYCODE_EM to "0", KeyEvent.KEYCODE_PICTSYMBOLS to "0",
)

/** MP01: text typed by the Sym layer. The picker shows these combinations as labels (SYMBOL_LABELS in tools/gen_picker_data.py). */
val SYM_SYMBOLS: Map<Int, String> = mapOf(
	KeyEvent.KEYCODE_R to "(", KeyEvent.KEYCODE_T to ")",
	KeyEvent.KEYCODE_F to "/", KeyEvent.KEYCODE_G to "\\",
	KeyEvent.KEYCODE_E to "€", KeyEvent.KEYCODE_B to "$", KeyEvent.KEYCODE_N to "=", KeyEvent.KEYCODE_M to "%",
)

class InputMethodService : AndroidInputMethodService() {
	private lateinit var vibrator: Vibrator
	private val shift = Modifier()
	private val alt = Modifier()
	private val sym = SimpleModifier()
	private var lastShift = false
	private var lastAlt = false
	private var lastSym = false

	private var autoCapitalize = false

	private val multipress = MultipressController(arrayOf(
		templates["da"]!!,
		hashMapOf(
			KeyEvent.KEYCODE_Q to arrayOf(MPSUBST_TOGGLE_ALT, '°', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_W to arrayOf(MPSUBST_TOGGLE_ALT, '&', '↑', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_E to arrayOf(MPSUBST_TOGGLE_ALT, '€', '∃', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_R to arrayOf(MPSUBST_TOGGLE_ALT, '®', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_T to arrayOf(MPSUBST_TOGGLE_ALT, '[', '{', '<', '≤', '†', '™', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_Y to arrayOf(MPSUBST_TOGGLE_ALT, ']', '}', '>', '≥', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_U to arrayOf(MPSUBST_TOGGLE_ALT, '—', '–', '∪', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_I to arrayOf(MPSUBST_TOGGLE_ALT, '|', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_O to arrayOf('ø', MPSUBST_BYPASS), // MP01: long-press O = ø
			KeyEvent.KEYCODE_P to arrayOf(MPSUBST_TOGGLE_ALT, ';', '¶', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_A to arrayOf('å', 'æ', MPSUBST_BYPASS), // MP01: long-press A = å, then æ (like the Minimal keyboard)
			KeyEvent.KEYCODE_S to arrayOf(MPSUBST_TOGGLE_ALT, 'ß', '§', '↓', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_D to arrayOf(MPSUBST_TOGGLE_ALT, '∂', '→', '⇒', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_F to arrayOf(MPSUBST_TOGGLE_ALT, MPSUBST_CIRCUMFLEX, MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_G to arrayOf(MPSUBST_TOGGLE_ALT, '•', '·', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_H to arrayOf(MPSUBST_TOGGLE_ALT, '²', '♯', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_J to arrayOf(MPSUBST_TOGGLE_ALT, '=', '≠', '≈', '±', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_K to arrayOf(MPSUBST_TOGGLE_ALT, '%', '‰', '‱', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_L to arrayOf(MPSUBST_TOGGLE_ALT, MPSUBST_BACKTICK, MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_Z to arrayOf(MPSUBST_TOGGLE_ALT, '¡', '‽', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_X to arrayOf(MPSUBST_TOGGLE_ALT, '×', 'χ', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_C to arrayOf(MPSUBST_TOGGLE_ALT, 'ç', '©', '¢', '⊂', '⊄', '⊃', '⊅', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_V to arrayOf(MPSUBST_TOGGLE_ALT, '∀', '√', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_B to arrayOf(MPSUBST_TOGGLE_ALT, '…', 'ß', '∫', '♭', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_N to arrayOf(MPSUBST_TOGGLE_ALT, '~', '¬', '∩', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_M to arrayOf(MPSUBST_TOGGLE_ALT, '$', '€', '£', '¿', MPSUBST_TOGGLE_SHIFT, MPSUBST_BYPASS),
			KeyEvent.KEYCODE_SPACE to arrayOf('\t', '⇥', MPSUBST_BYPASS)
		)
	))

	override fun onCreate() {
		super.onCreate()
		vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
		updateFromPreferences() // and again in onStartInput, so changed settings apply in the next text field
	}

	override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
		super.onStartInput(attribute, restarting)

		updateFromPreferences()

		if(!sym.get()) {
			updateAutoCapitalization()
		}
	}

	// MP01: emoji/symbol picker, shown as the input view only while requested (otherwise no on-screen UI)
	private var emojiPickerVisible = false
	private var picker: EmojiPicker? = null
	private var pickerPage = EmojiPicker.Page.EMOJI
	/** Keys whose down event the picker consumed: their up event is consumed too, even if the picker has closed. */
	private val pickerConsumedKeys = HashSet<Int>()
	/** Keys the Sym layer took: their repeats and up events go there too, even after Sym was released. */
	private val symKeys = HeldKeys()

	override fun onCreateInputView(): View {
		val newPicker = EmojiPicker(this, { emojiCounts(keyboardPreferences(this)) }) { text ->
			if(picker?.page == EmojiPicker.Page.EMOJI && mayCountEmoji()) {
				countEmoji(keyboardPreferences(this), text)
			}
			currentInputConnection?.commitText(text, 1)
			setEmojiPickerVisible(false)
		}
		newPicker.open(pickerPage)
		picker = newPicker
		return newPicker.view
	}

	/** Not in password fields (nor email and URL fields), nor where the app asks keyboards not to learn (private browsing). */
	private fun mayCountEmoji(): Boolean {
		val editor = currentInputEditorInfo ?: return false
		return canUseSuggestions(editor) && (editor.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) == 0
	}

	override fun onEvaluateInputViewShown(): Boolean = emojiPickerVisible

	override fun onEvaluateFullscreenMode(): Boolean = false

	override fun onFinishInputView(finishingInput: Boolean) {
		emojiPickerVisible = false
		super.onFinishInputView(finishingInput)
	}

	private fun setEmojiPickerVisible(visible: Boolean, page: EmojiPicker.Page = EmojiPicker.Page.EMOJI) {
		emojiPickerVisible = visible
		multipress.reset()
		if(visible) {
			pickerPage = page
			picker?.open(page)
			requestShowSelf(0)
		} else {
			requestHideSelf(0)
			if(!sym.get()) {
				updateAutoCapitalization() // opening the picker used up a pending capital
			}
		}
		updateInputViewShown()
	}

	/** MP01 special keys (Emoji, Mic) are fully consumed here, so the system never sees them. */
	private fun isMp01SpecialKey(keyCode: Int) =
		keyCode == MP01_KEYCODE_EM || keyCode == KeyEvent.KEYCODE_PICTSYMBOLS || keyCode == MP01_KEYCODE_MIC

	override fun onUpdateSelection(
		oldSelStart: Int,
		oldSelEnd: Int,
		newSelStart: Int,
		newSelEnd: Int,
		candidatesStart: Int,
		candidatesEnd: Int
	) {
		if(!sym.get()) {
			updateAutoCapitalization()
		}

		super.onUpdateSelection(
			oldSelStart,
			oldSelEnd,
			newSelStart,
			newSelEnd,
			candidatesStart,
			candidatesEnd
		)
	}

	/**
	 * MP01: keys while the picker is open. Letters, digits (Alt + key) and Space type into the search query,
	 * Backspace deletes from it, Enter picks the framed (first) match, Sym switches between Emoji and Symbols,
	 * Emoji or Back closes. Alt and Shift keep their normal modifier handling.
	 * @return true if the key was consumed.
	 */
	private fun onPickerKeyDown(event: KeyEvent): Boolean {
		val picker = picker ?: return false
		val first = event.repeatCount == 0 && !event.isLongPress
		when(event.keyCode) {
			KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ALT_RIGHT,
			KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT -> return false
			KeyEvent.KEYCODE_BACK -> if(first) setEmojiPickerVisible(false)
			MP01_KEYCODE_EM, KeyEvent.KEYCODE_PICTSYMBOLS -> if(first) {
				if(alt.get()) {
					picker.type("0") // printed on the key
					consumeModifierNext()
				} else {
					setEmojiPickerVisible(false)
				}
			}
			MP01_KEYCODE_MIC -> {} // ignored: a period is no use in a search
			KeyEvent.KEYCODE_SYM -> if(first) picker.switchPage()
			KeyEvent.KEYCODE_ENTER -> if(first) picker.pickFirst()
			KeyEvent.KEYCODE_DEL -> picker.backspace() // repeats while held
			else -> {
				if(event.isCtrlPressed || !(event.isPrintingKey || event.keyCode == KeyEvent.KEYCODE_SPACE)) {
					return false
				}
				if(first) {
					val text = if(alt.get()) {
						MP01_ALT_SYMBOLS[event.keyCode]
					} else {
						event.getUnicodeChar(0).takeIf { it != 0 }?.toChar()?.toString()
					}
					if(text != null) {
						picker.type(text.lowercase(Locale.ROOT))
					}
					consumeModifierNext()
				}
			}
		}
		return true
	}

	override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
		// MP01: the picker gets keys first while it is open
		if(emojiPickerVisible && onPickerKeyDown(event)) {
			pickerConsumedKeys.add(event.keyCode)
			return true
		}
		pickerConsumedKeys.remove(event.keyCode)

		// Update modifier states
		if(!event.isLongPress && event.repeatCount == 0) {
			when(event.keyCode) {
				KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ALT_RIGHT -> {
					alt.onKeyDown(event.eventTime)
					updateStatusIconIfNeeded(true)
				}
				KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT -> {
					shift.onKeyDown(event.eventTime)
					updateStatusIconIfNeeded(true)
				}
				KeyEvent.KEYCODE_SYM -> {
					sym.onKeyDown(event.eventTime)
					onSymPossiblyChanged()
					updateStatusIconIfNeeded(true)
				}
				else -> sym.used()
			}
		}

		if(event.isCtrlPressed) {
			return super.onKeyDown(keyCode, event)
		}

		// MP01: Emoji key opens the picker (Shift + Emoji: on the Symbols page); Mic key types a period (owner's choice).
		// With Alt active they fall through to the printed-symbol table below (Alt+Emoji = 0, Alt+Mic = .).
		if(isMp01SpecialKey(event.keyCode) && !alt.get()) {
			if(event.repeatCount == 0 && !event.isLongPress) {
				if(event.keyCode == MP01_KEYCODE_MIC) {
					multipress.reset()
					sendCharacter(".", strict = true)
					consumeModifierNext()
				} else {
					setEmojiPickerVisible(true, if(shift.byUser()) EmojiPicker.Page.SYMBOLS else EmojiPicker.Page.EMOJI)
					consumeModifierNext()
				}
			}
			return true
		}

		// Use special behavior when the SYM modifier is enabled (or was, when this key was first pressed)
		if(symKeys.down(event.keyCode, event.repeatCount, sym.get())) {
			return onSymKey(event, true)
		}

		// MP01: Alt + key = the symbol printed on the key. Own table, so it works whatever
		// keyboard layout Android has selected (the system key map has no Alt symbols for left Alt).
		if(alt.get() && !event.isLongPress && event.repeatCount == 0) {
			val printed = MP01_ALT_SYMBOLS[event.keyCode]
			if(printed != null) {
				multipress.reset()
				sendCharacter(printed, strict = true)
				consumeModifierNext()
				return true
			}
		}

		// Apply multipress substitution
		if(event.isPrintingKey || event.keyCode == KeyEvent.KEYCODE_SPACE) {
			val char = multipress.process(event, enhancedMetaState(event))
			if(char != MPSUBST_BYPASS) {
				if(char != MPSUBST_NOTHING) {
					currentInputConnection?.deleteSurroundingText(1, 0)
					updateAutoCapitalization()
					when(char) {
						MPSUBST_STR_DOTSPACE -> currentInputConnection?.commitText(". ", 2)
						else -> sendCharacter(char.toString())
					}

					consumeModifierNext()
				}
				vibrate()
				return true
			}
		}

		// Use default behavior for backspace and delete, with a few tweaks
		if(event.keyCode == KeyEvent.KEYCODE_DEL || event.keyCode == KeyEvent.KEYCODE_FORWARD_DEL) {
			multipress.reset()

			consumeModifierNext()

			return super.onKeyDown(keyCode, event)
		}

		// Ignore all long presses after this point
		if(event.isLongPress || event.repeatCount > 0) {
			return true
		}

		// Print something if it is a simple printing key press
		if((event.isPrintingKey || event.keyCode == KeyEvent.KEYCODE_SPACE || (event.keyCode == KeyEvent.KEYCODE_ENTER && shift.get()))) {
			val code = event.getUnicodeChar(enhancedMetaState(event))
			if(code != 0) { // 0 = no character for this key/modifier combination: don't send a NUL character
				currentInputConnection?.commitText(code.toChar().toString(), 1)
			}

			consumeModifierNext()
			return true
		}

		if(event.keyCode == KeyEvent.KEYCODE_ENTER) {
			consumeModifierNext()
		}
		multipress.interrupt(event.keyCode)

		return super.onKeyDown(keyCode, event)
	}

	override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
		if(pickerConsumedKeys.remove(event.keyCode) || isMp01SpecialKey(event.keyCode)) {
			return true
		}
		// Update modifier states
		when(event.keyCode) {
			KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ALT_RIGHT -> {
				alt.onKeyUp(event.eventTime)
				updateStatusIconIfNeeded(true)
			}
			KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT -> {
				shift.onKeyUp(event.eventTime)
				updateStatusIconIfNeeded(true)
			}
			KeyEvent.KEYCODE_SYM -> {
				sym.onKeyUp(event.eventTime)
				onSymPossiblyChanged()
				updateStatusIconIfNeeded(true)
			}
		}

		// The Sym layer gets the up event of every key whose down event it got
		if(symKeys.up(event.keyCode)) {
			return onSymKey(event, false)
		}

		return super.onKeyUp(keyCode, event)
	}

	/**
	 * Handle a key down event when the SYM modifier is enabled.
	 */
	private fun onSymKey(event: KeyEvent, pressed: Boolean): Boolean {

		// The SPACE key is equivalent to hitting Shift
		if(event.keyCode == KeyEvent.KEYCODE_SPACE) {
			if(pressed) {
				shift.onKeyDown(event.eventTime)
			} else {
				shift.onKeyUp(event.eventTime)
			}
			updateStatusIconIfNeeded(true)
			return true
		}

		// Some keys simulate a D-Pad
		val dpadKey = when(event.keyCode) {
			// WASD to directional keys
			KeyEvent.KEYCODE_W -> KeyEvent.KEYCODE_DPAD_UP
			KeyEvent.KEYCODE_A -> KeyEvent.KEYCODE_DPAD_LEFT
			KeyEvent.KEYCODE_S -> KeyEvent.KEYCODE_DPAD_DOWN
			KeyEvent.KEYCODE_D -> KeyEvent.KEYCODE_DPAD_RIGHT
			// HJKL to directional keys
			KeyEvent.KEYCODE_H -> KeyEvent.KEYCODE_DPAD_LEFT
			KeyEvent.KEYCODE_J -> KeyEvent.KEYCODE_DPAD_DOWN
			KeyEvent.KEYCODE_K -> KeyEvent.KEYCODE_DPAD_UP
			KeyEvent.KEYCODE_L -> KeyEvent.KEYCODE_DPAD_RIGHT
			//
			else -> 0
		}
		if(dpadKey != 0) {
			sendKey(dpadKey, event, pressed)
			return true
		}

		// Some keys simulate keyboard keys
		val kbdKey = when(event.keyCode) {
			KeyEvent.KEYCODE_Y -> KeyEvent.KEYCODE_MOVE_HOME
			KeyEvent.KEYCODE_U -> KeyEvent.KEYCODE_PAGE_DOWN
			KeyEvent.KEYCODE_I -> KeyEvent.KEYCODE_PAGE_UP
			KeyEvent.KEYCODE_O -> KeyEvent.KEYCODE_MOVE_END
			KeyEvent.KEYCODE_P -> KeyEvent.KEYCODE_ESCAPE
			KeyEvent.KEYCODE_X -> KeyEvent.KEYCODE_CUT
			KeyEvent.KEYCODE_C -> KeyEvent.KEYCODE_COPY
			KeyEvent.KEYCODE_V -> KeyEvent.KEYCODE_PASTE
			KeyEvent.KEYCODE_Z -> KeyEvent.KEYCODE_TAB
			KeyEvent.KEYCODE_Q -> KeyEvent.KEYCODE_TAB
			else -> 0
		}
		if(kbdKey != 0) {
			sendKey(kbdKey, event, pressed)
			return true
		}

		// Some keys type text
		if(event.repeatCount == 0 && !event.isLongPress && pressed) {
			val str = SYM_SYMBOLS[event.keyCode]
			if(str != null) {
				multipress.reset()
				sendCharacter(str)
			}
		}

		// Other non-printing keys pass through
		if(!event.isPrintingKey) {
			return if(pressed) {
				super.onKeyDown(event.keyCode, event)
			} else {
				super.onKeyUp(event.keyCode, event)
			}
		}

		// The rest is ignored

		return true
	}

	/**
	 * Send a key press or release (D-pad and keyboard keys alike, as from a D-pad).
	 */
	private fun sendKey(code: Int, original: KeyEvent, pressed: Boolean) {
		currentInputConnection?.sendKeyEvent(makeKeyEvent(original, code, enhancedMetaState(original), if(pressed) KeyEvent.ACTION_DOWN else KeyEvent.ACTION_UP, InputDevice.SOURCE_DPAD))
	}

	/**
	 * Send a character, possibly uppercased depending on the Shift modifier.
	 */
	private fun sendCharacter(str: String, strict: Boolean = false) {
		var text = str
		if(!strict && shift.get()) {
			text = text.uppercase(Locale.getDefault())
		}
		currentInputConnection?.commitText(text, 1)
	}

	/**
	 * Make the device vibrate.
	 */
	private fun vibrate() {
		vibrator.vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
	}

	/**
	 * Update the icon in the status bar according to modifier states.
	 */
	private fun updateStatusIconIfNeeded(force: Boolean = false) {
		val shiftState = shift.get()
		val altState = alt.get()
		val symState = sym.get()
		if(force || symState != lastSym || altState != lastAlt || shiftState != lastShift) {
			if(sym.get()) {
				if(shift.get()) {
					showStatusIcon(R.drawable.symshift)
				} else {
					showStatusIcon(R.drawable.sym)
				}
			} else if(alt.get()) {
				showStatusIcon(R.drawable.alt)
			} else if(shift.get()) {
				if(shift.isLocked()) {
					showStatusIcon(R.drawable.shiftlock)
				} else {
					showStatusIcon(R.drawable.shift)
				}
			} else {
				hideStatusIcon()
			}
		}
		lastShift = shiftState
		lastAlt = altState
		lastSym = symState
	}

	/**
	 * Update the Shift modifier state for auto-capitalization.
	 */
	private fun updateAutoCapitalization() {
		if(!autoCapitalize) {
			return
		}
		if(currentInputEditorInfo == null || currentInputConnection == null) {
			return
		}

		// MP01: also turns it off again when the cursor moved where no capital is needed
		shift.setAutoNext(currentInputConnection.getCursorCapsMode(TextUtils.CAP_MODE_SENTENCES) > 0 && canUseSuggestions(currentInputEditorInfo))
		updateStatusIconIfNeeded()
	}

	/**
	 * Inform modifiers that the "next" key press has been consumed.
	 */
	private fun consumeModifierNext() {
		shift.nextDidConsume()
		alt.nextDidConsume()
		updateStatusIconIfNeeded()
	}

	/**
	 * @return The metaState of the given event, enhanced with our own modifiers.
	 */
	private fun enhancedMetaState(original: KeyEvent): Int {
		var metaState = original.metaState
		if(shift.get()) {
			metaState = metaState or KeyEvent.META_SHIFT_ON
		}
		if(alt.get()) {
			metaState = metaState or KeyEvent.META_ALT_ON
		}
		return metaState
	}

	/**
	 * Handle what happens when the SYM modifier has possibly changed.
	 */
	private fun onSymPossiblyChanged() {
		if(sym.get() && !lastSym) {
			if(shift.get() && !shift.isHeld()) {
				shift.reset()
			}
		} else if(!sym.get() && lastSym) {
			updateAutoCapitalization()
		}
	}

	/**
	 * Update values from the preferences.
	 */
	private fun updateFromPreferences() {
		val preferences = keyboardPreferences(this)

		autoCapitalize = preferences.getBoolean("AutoCapitalize", true)

		val lockThreshold = preferences.getInt("ModifierLockThreshold", 250)
		shift.lockThreshold = lockThreshold
		alt.lockThreshold = lockThreshold
		sym.lockThreshold = lockThreshold

		val nextThreshold = preferences.getInt("ModifierNextThreshold", 350)
		shift.nextThreshold = nextThreshold
		alt.nextThreshold = nextThreshold

		multipress.multipressThreshold = preferences.getInt("MultipressThreshold", 300)
		multipress.ignoreFirstLevel = !preferences.getBoolean("UseFirstLevel", true)
		multipress.ignoreDotSpace = !preferences.getBoolean("DotSpace", true)
		multipress.ignoreConsonantsOnFirstLevel = preferences.getBoolean("FirstLevelOnlyVowels", false)

		val templateId = preferences.getString("FirstLevelTemplate", "da")
		if(templates.containsKey(templateId)) {
			multipress.substitutions[0] = templates[templateId]!!
		}
	}
}