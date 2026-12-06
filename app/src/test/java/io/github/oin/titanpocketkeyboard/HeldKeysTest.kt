package io.github.oin.titanpocketkeyboard

import android.view.KeyEvent.KEYCODE_SPACE
import android.view.KeyEvent.KEYCODE_W
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeldKeysTest {
	private val sym = HeldKeys()

	/** Fix: hold Sym, hold Space, release Sym, release Space: Space's repeats and up event must still reach the Sym layer. */
	@Test fun keyStaysWithSymAfterSymIsReleased() {
		assertTrue(sym.down(KEYCODE_SPACE, 0, take = true))
		assertTrue(sym.down(KEYCODE_SPACE, 1, take = false)) // Sym released, Space still repeating
		assertTrue(sym.up(KEYCODE_SPACE))
	}

	@Test fun keyPressedBeforeSymIsNotTaken() {
		assertFalse(sym.down(KEYCODE_W, 0, take = false))
		assertFalse(sym.down(KEYCODE_W, 1, take = true)) // Sym pressed while W is held
		assertFalse(sym.up(KEYCODE_W))
	}

	@Test fun upIsForgotten() {
		sym.down(KEYCODE_W, 0, take = true)
		sym.up(KEYCODE_W)
		assertFalse(sym.up(KEYCODE_W))
	}
}
