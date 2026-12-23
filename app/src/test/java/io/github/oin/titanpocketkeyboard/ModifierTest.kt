package io.github.oin.titanpocketkeyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Times are key event times in ms; defaults: lock threshold 250, next threshold 350. */
class ModifierTest {
	private fun tap(m: Modifier, t: Long) { m.onKeyDown(t); m.onKeyUp(t + 50) }

	@Test fun tapAppliesToNextKeyOnly() {
		val m = Modifier()
		tap(m, 1000)
		assertTrue(m.get())
		m.nextDidConsume()
		assertFalse(m.get())
	}

	@Test fun doubleTapLocksAndThirdTapUnlocks() {
		val m = Modifier()
		tap(m, 1000)
		tap(m, 1100)
		assertTrue(m.isLocked())
		m.nextDidConsume()
		assertTrue(m.get())
		tap(m, 2000)
		assertFalse(m.get())
	}

	@Test fun holdIsActiveUntilRelease() {
		val m = Modifier()
		m.onKeyDown(1000)
		assertTrue(m.get())
		m.onKeyUp(1600) // longer than the next threshold: no next-press afterwards
		assertFalse(m.get())
	}

	/** Fix: Sym + Space held sends Space repeats every ~50 ms; each used to toggle the lock, leaving Shift locked at random. */
	@Test fun repeatsWhileHeldDoNotToggleLock() {
		val m = Modifier()
		m.onKeyDown(1000)
		for(t in 1050L..1450L step 50) m.onKeyDown(t) // 9 repeats: an odd number of toggles used to leave it locked
		m.onKeyUp(1500)
		assertFalse(m.get())
	}

	/** Fix: auto-capitalisation could only switch Shift on, never off, giving capitals mid-word. */
	@Test fun autoCapitalTakenBackWhenNotNeeded() {
		val m = Modifier()
		m.setAutoNext(true)
		assertTrue(m.get())
		m.setAutoNext(false)
		assertFalse(m.get())
	}

	/** Mid-sentence the user taps Shift; a cursor update arriving after that must not take it back. */
	@Test fun userShiftTapIsNotTakenBackByAutoCapitalisation() {
		val m = Modifier()
		m.setAutoNext(true)
		m.nextDidConsume() // a capital was typed
		tap(m, 1000)
		m.setAutoNext(false)
		assertTrue(m.get())
	}

	@Test fun tappingShiftCancelsAnAutoCapital() {
		val m = Modifier()
		m.setAutoNext(true)
		tap(m, 1000)
		assertFalse(m.get())
	}

	/** Fix: at the start of a sentence the Emoji key opened the Symbols page, as if Shift had been pressed. */
	@Test fun autoCapitalIsNotByUser() {
		val m = Modifier()
		m.setAutoNext(true)
		assertTrue(m.get())
		assertFalse(m.byUser())
		m.onKeyDown(1000)
		m.setAutoNext(true) // a cursor update while Shift is held
		assertTrue(m.byUser())
	}

	@Test fun tappedAndLockedShiftAreByUser() {
		val m = Modifier()
		tap(m, 1000)
		assertTrue(m.byUser())
		tap(m, 1100)
		m.nextDidConsume()
		assertTrue(m.byUser())
	}

	/** Fix: a fast Sym + C left Sym locked, so the next x cut text. */
	@Test fun fastCombinationDoesNotLockSimpleModifier() {
		val sym = SimpleModifier()
		sym.onKeyDown(1000); sym.used()
		assertTrue(sym.get())
		sym.onKeyUp(1100)
		assertFalse(sym.get())
	}

	@Test fun keysAfterATapKeepSimpleModifierLocked() {
		val sym = SimpleModifier()
		sym.onKeyDown(1000); sym.onKeyUp(1100)
		sym.used()
		assertTrue(sym.get())
	}

	@Test fun simpleModifierTapLocksHoldDoesNot() {
		val sym = SimpleModifier()
		sym.onKeyDown(1000); sym.onKeyUp(1100)
		assertTrue(sym.get())
		sym.onKeyDown(2000); sym.onKeyUp(2100)
		assertFalse(sym.get())
		sym.onKeyDown(3000)
		assertTrue(sym.get())
		sym.onKeyUp(3500)
		assertFalse(sym.get())
	}
}
