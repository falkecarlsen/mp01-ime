package io.github.oin.titanpocketkeyboard

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Test

/** The Danish template, as the keyboard uses it. Times are key event times in ms; the window is 300 ms. */
class MultipressControllerTest {
	private val longPress = hashMapOf(
		KeyEvent.KEYCODE_A to arrayOf('å', 'æ', MPSUBST_BYPASS),
		KeyEvent.KEYCODE_W to arrayOf(MPSUBST_TOGGLE_ALT, MPSUBST_BYPASS),
	)
	private val mp = MultipressController(arrayOf(templates.getValue("da"), longPress))
	private var t = 1000L

	private val plain = mapOf(KeyEvent.KEYCODE_A to 'a', KeyEvent.KEYCODE_O to 'o', KeyEvent.KEYCODE_W to 'w', KeyEvent.KEYCODE_SPACE to ' ')

	/** Press [keyCode] [gap] ms after the previous press; returns what the controller says to type. */
	private fun press(keyCode: Int, gap: Long = 100, repeat: Int = 0): Char {
		t += gap
		return mp.process(keyCode, repeat, t, 0) { meta -> plain.getValue(keyCode).let { if(meta == 0) it else it.uppercaseChar() } }
	}

	@Test fun firstPressTypesNormally() = assertEquals(MPSUBST_BYPASS, press(KeyEvent.KEYCODE_A))

	@Test fun aaGivesAring() {
		press(KeyEvent.KEYCODE_A)
		assertEquals('å', press(KeyEvent.KEYCODE_A))
	}

	@Test fun aaaGivesAe() {
		press(KeyEvent.KEYCODE_A); press(KeyEvent.KEYCODE_A)
		assertEquals('æ', press(KeyEvent.KEYCODE_A))
	}

	@Test fun aaaaGivesPlainA() {
		repeat(3) { press(KeyEvent.KEYCODE_A) }
		assertEquals('a', press(KeyEvent.KEYCODE_A))
	}

	@Test fun ooGivesOslash() {
		press(KeyEvent.KEYCODE_O)
		assertEquals('ø', press(KeyEvent.KEYCODE_O))
	}

	@Test fun doubleSpaceGivesPeriod() {
		press(KeyEvent.KEYCODE_SPACE)
		assertEquals(MPSUBST_STR_DOTSPACE, press(KeyEvent.KEYCODE_SPACE))
	}

	/** Fix: timing uses the key event's time, so only the gap between presses counts. */
	@Test fun slowSecondPressIsNotASubstitution() {
		press(KeyEvent.KEYCODE_A)
		assertEquals(MPSUBST_BYPASS, press(KeyEvent.KEYCODE_A, gap = 400))
	}

	@Test fun longPressAGivesAring() {
		press(KeyEvent.KEYCODE_A)
		assertEquals('å', press(KeyEvent.KEYCODE_A, gap = 500, repeat = 1))
	}

	@Test fun longPressGivesPrintedSymbol() {
		press(KeyEvent.KEYCODE_W)
		assertEquals('1', press(KeyEvent.KEYCODE_W, gap = 500, repeat = 1))
	}

	/** Fix: "a, Enter, a" typed fast became "å" and deleted the line break. */
	@Test fun enterEndsTheSequence() {
		press(KeyEvent.KEYCODE_A)
		mp.interrupt(KeyEvent.KEYCODE_ENTER)
		assertEquals(MPSUBST_BYPASS, press(KeyEvent.KEYCODE_A))
	}

	@Test fun shiftDoesNotEndTheSequence() {
		press(KeyEvent.KEYCODE_A)
		mp.interrupt(KeyEvent.KEYCODE_SHIFT_LEFT)
		assertEquals('å', press(KeyEvent.KEYCODE_A))
	}
}
