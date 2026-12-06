package io.github.oin.titanpocketkeyboard

import android.view.KeyEvent

/**
 * A special value meaning that nothing should occur, not even sending or substituting a character.
 */
const val MPSUBST_NOTHING = '\uFFFF'
/**
 * A special value meaning that the substitution should be the default character, with the currently active modifiers.
 */
const val MPSUBST_BYPASS = '\u0000'
/**
 * A special value meaning that the substitution should be the default character, but as if the Shift modifier was toggled from its current state.
 */
const val MPSUBST_TOGGLE_SHIFT = '\uFFF2'
/**
 * A special value meaning that the substitution should be the default character, but as if the Alt modifier was toggled from its current state.
 */
const val MPSUBST_TOGGLE_ALT = '\uFFF5'
/**
 * A special value meaning that the substitution should be a backtick character.
 */
const val MPSUBST_BACKTICK = '\uFFF7'
/**
 * A special value meaning that the substitution should be a circumflex accent character.
 */
const val MPSUBST_CIRCUMFLEX = '\uFFF8'
/**
 * A special value meaning that the substitution should be the string ". ".
 */
const val MPSUBST_STR_DOTSPACE = '\uFFF6'
/*
 * MP01: three more special values existed upstream and were removed in 1.0-mp01.12 because no template used them.
 * To bring one back, restore its constant and its branch in `process` (upstream commit 0f660d7, MultipressController.kt):
 *  - MPSUBST_NOMETA       = '\uFFF4': the default character without any modifier       -> charFor(0)
 *  - MPSUBST_SHIFT        = '\uFFF0': the default character as if only Shift were active -> charFor(KeyEvent.META_SHIFT_ON)
 *  - MPSUBST_ALT          = '\uFFF3': the default character as if Alt were active        -> mp01AltChar(keyCode, charFor)
 * Codes still in use: \uFFFF \u0000 \uFFF2 \uFFF5 \uFFF6 \uFFF7 \uFFF8. Don't reuse \uFFF0, \uFFF3 or \uFFF4 for something else.
 */

/**
 * A controller for the Multipress functionality
 */
class MultipressController(val substitutions: Array<HashMap<Int, Array<Char>>>) {
	/**
	 * The maximum time for a subsequent press to be interpreted as a multipress, in milliseconds.
	 */
	var multipressThreshold = 300
	/**
	 * Whether to ignore the first level of multipresses.
	 */
	var ignoreFirstLevel = false
	/**
	 * Whether to ignore `MPSUBST_STR_DOTSPACE`.
	 */
	var ignoreDotSpace = false
	/**
	 * Whether to ignore consonants on the first level.
	 */
	var ignoreConsonantsOnFirstLevel = false

	private var last: Int = 0
	private var lastTime: Long = 0
	private var count: Int = 0
	private var longPressCount: Int = 0
	private var lastSubstitution: Char = MPSUBST_BYPASS

	/**
	 * Reset the state to default.
	 */
	fun reset() {
		last = 0
		lastTime = 0
		count = 0
		longPressCount = 0
		lastSubstitution = MPSUBST_BYPASS
	}

	/**
	 * MP01: a key that does not go through [process] (Enter, Tab, Escape, …) ends the sequence, so "a, Enter, a" typed
	 * quickly doesn't turn into "å" (which would delete the line break). Modifier keys don't end it: Shift held, a, a → Å.
	 */
	fun interrupt(keyCode: Int) {
		if(keyCode !in MODIFIER_KEYS) {
			reset()
		}
	}

	fun process(e: KeyEvent, metaState: Int): Char =
		process(e.keyCode, e.repeatCount, e.eventTime, metaState) { e.getUnicodeChar(it).toChar() }

	/**
	 * Process a key press. Pure Kotlin, so it can be tested on the JVM.
	 * @param time the key event's time in milliseconds (`KeyEvent.eventTime`)
	 * @param metaState the meta state, including the IME's own modifiers
	 * @param charFor the key's character for a meta state (`KeyEvent.getUnicodeChar`), 0 if none
	 * @return A character for the substitution, or `MPSUBST_NOTHING` if no action should occur, or `MPSUBST_STR_*` if a specific string must be used.
	 */
	fun process(keyCode: Int, repeatCount: Int, time: Long, metaState: Int, charFor: (Int) -> Char): Char {
		val t = time
		// MP01: a repeat of the held key (long press, about 500 ms) always continues the sequence, even when it
		// arrives after the (short) multipress window; otherwise long-press variants never trigger.
		if(last == keyCode && (repeatCount > 0 || t - lastTime < multipressThreshold)) {
			lastTime = t

			if(repeatCount == 1) {
				++longPressCount
				count = 0
			} else if(repeatCount > 1) {
				return MPSUBST_BYPASS
			}

			if(longPressCount >= substitutions.size) {
				longPressCount = 0
			}

			//FIXME: Rather than doing this, mark these undesirables another way
			if(ignoreConsonantsOnFirstLevel && longPressCount == 0 && keyCode in arrayOf(KeyEvent.KEYCODE_C, KeyEvent.KEYCODE_S)) {
				return MPSUBST_BYPASS
			}

			val map = substitutions[longPressCount]
			var substitution: Char
			if(keyCode in map) {
				val subst = map[keyCode]!!

				val index = if(count < subst.size) count else 0
				substitution = subst[index]

				substitution = when(substitution) {
					MPSUBST_BYPASS -> charFor(metaState)
					MPSUBST_TOGGLE_SHIFT -> {
						val mstate = if((metaState and KeyEvent.META_SHIFT_MASK) != 0) {
							0
						} else {
							KeyEvent.META_SHIFT_ON
						}
						charFor(mstate)
					}
					MPSUBST_TOGGLE_ALT -> {
						if((metaState and KeyEvent.META_ALT_MASK) != 0) {
							charFor(0)
						} else {
							mp01AltChar(keyCode, charFor)
						}
					}
					MPSUBST_BACKTICK -> '`'
					MPSUBST_CIRCUMFLEX -> '^'
					in arrayOf('`', '´', '^', '¨', '~') -> KeyEvent.getDeadChar(substitution.code, charFor(0).code).toChar()
					else -> substitution
				}

				++count
				if(count >= subst.size) {
					count = 0
				}

				if(substitution != MPSUBST_STR_DOTSPACE && ignoreFirstLevel && longPressCount == 0) {
					return MPSUBST_BYPASS
				}
				if(substitution == MPSUBST_STR_DOTSPACE && ignoreDotSpace) {
					return MPSUBST_BYPASS
				}

				if(lastSubstitution == substitution) {
					return MPSUBST_NOTHING
				}

				lastSubstitution = substitution
				return substitution
			}
		} else {
			count = 0
			longPressCount = 0
			lastSubstitution = MPSUBST_BYPASS
		}

		last = keyCode
		lastTime = t
		return MPSUBST_BYPASS
	}

	private companion object {
		/** Same keys as `KeyEvent.isModifierKey`, which can't run in JVM tests. */
		val MODIFIER_KEYS = setOf(
			KeyEvent.KEYCODE_SHIFT_LEFT, KeyEvent.KEYCODE_SHIFT_RIGHT, KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ALT_RIGHT,
			KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_CTRL_RIGHT, KeyEvent.KEYCODE_META_LEFT, KeyEvent.KEYCODE_META_RIGHT,
			KeyEvent.KEYCODE_SYM, KeyEvent.KEYCODE_NUM, KeyEvent.KEYCODE_FUNCTION,
		)
	}
}

/** MP01: the symbol printed on the key (Alt layer), falling back to the system key map.
 * (A missing character is 0 = MPSUBST_BYPASS, which falls back to normal handling.) */
fun mp01AltChar(keyCode: Int, charFor: (Int) -> Char): Char =
	MP01_ALT_SYMBOLS[keyCode]?.firstOrNull() ?: charFor(KeyEvent.META_ALT_ON)
