package io.github.oin.titanpocketkeyboard

/**
 * A virtual modifier that can be used in the following ways:
 *  - hold to activate, release to deactivate
 *  - press to activate until the next printing key press
 *  - double press to lock until the next press of this modifier
 *
 * Times are key event times (`KeyEvent.eventTime`, milliseconds since boot), not the wall clock.
 */
class Modifier {
	/**
	 * The maximum time of a double press needed to lock a modifier, in milliseconds.
	 */
	var lockThreshold = 250

	/**
	 * The minimum time of a long press needed to apply the modifier until it is released, in milliseconds.
	 */
	var nextThreshold = 350

	private var held = false
	private var lock = false
	private var next = false
	private var preventNext = false
	private var lastTime: Long = 0
	/** [next] was set by auto-capitalisation (not by the user), so it may be taken back. */
	private var auto = false

	fun reset() {
		held = false
		lock = false
		next = false
		preventNext = false
		lastTime = 0
		auto = false
	}

	fun get() : Boolean {
		return lock || held || next
	}
	/** MP01: on because the user pressed it, not because of auto-capitalisation. */
	fun byUser(): Boolean {
		return lock || held || (next && !auto)
	}
	fun isLocked(): Boolean {
		return lock
	}
	fun isHeld(): Boolean {
		return held
	}

	fun onKeyDown(t: Long) {
		if(held) {
			return // MP01: a repeat of the held key (e.g. Sym + Space held) must not toggle the lock
		}
		held = true
		auto = false

		if(t - lastTime < lockThreshold) {
			lock = !lock
			preventNext = true
		} else {
			preventNext = lock || next
			lock = false
		}
		lastTime = t
	}
	fun onKeyUp(t: Long) {
		next = !lock && t - lastTime < nextThreshold && !preventNext
		preventNext = false
		held = false
	}

	/**
	 * MP01: auto-capitalisation. [on] turns the modifier on for the next key (cursor at the start of a sentence);
	 * false takes that back when the cursor has moved where no capital is needed. A next-press set by the user stays.
	 */
	fun setAutoNext(on: Boolean) {
		if(on) {
			next = true
			auto = true
		} else if(auto) {
			next = false
			auto = false
		}
	}
	fun nextDidConsume() {
		next = false
		preventNext = true
		auto = false
	}
}

/**
 * A virtual modifier that can be used in the following ways:
 *  - hold to activate, release to deactivate
 *  - press to lock until the next press of this modifier
 */
class SimpleModifier {
	var lockThreshold = 350

	private var held = false
	private var lock = false
	private var lastTime: Long = 0

	fun reset() {
		held = false
		lock = false
		lastTime = 0
	}

	fun get() : Boolean {
		return lock || held
	}
	fun isLocked(): Boolean {
		return lock
	}
	fun isHeld(): Boolean {
		return held
	}

	fun onKeyDown(t: Long) {
		held = true

		lock = !lock
		lastTime = t
	}

	/** MP01: another key was pressed. If this modifier is held it was a combination, not a tap, so it must not stay locked. */
	fun used() {
		if(held) {
			lock = false
		}
	}
	fun onKeyUp(t: Long) {
		if(t - lastTime > lockThreshold) {
			lock = false
		}
		held = false
	}
}
