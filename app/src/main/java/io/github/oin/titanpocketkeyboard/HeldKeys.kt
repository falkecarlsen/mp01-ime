package io.github.oin.titanpocketkeyboard

/**
 * MP01: the keys one handler (here: the Sym layer) took. Whoever takes a key's first down event also gets its repeats
 * and its up event, even if the mode changed while the key was held: hold Sym, hold Space, let go of Sym, then Space.
 * Without this, Space's up event skipped the Sym layer and Shift stayed on (and an arrow key's up event was never sent).
 */
class HeldKeys {
	private val keys = HashSet<Int>()

	/** @return true if this down event belongs here: a first press (repeatCount 0) when [take], or a repeat of a key taken earlier. */
	fun down(keyCode: Int, repeatCount: Int, take: Boolean): Boolean {
		if(repeatCount == 0) {
			if(take) keys.add(keyCode) else keys.remove(keyCode)
		}
		return keyCode in keys
	}

	/** @return true if [keyCode]'s up event belongs here. Forgets the key. */
	fun up(keyCode: Int): Boolean = keys.remove(keyCode)
}
