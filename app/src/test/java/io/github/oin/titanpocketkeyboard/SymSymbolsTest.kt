package io.github.oin.titanpocketkeyboard

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class SymSymbolsTest {
	@Test fun bracketsAndSlashes() = assertEquals(
		listOf("(", ")", "/", "\\"),
		listOf(KeyEvent.KEYCODE_R, KeyEvent.KEYCODE_T, KeyEvent.KEYCODE_F, KeyEvent.KEYCODE_G).map { SYM_SYMBOLS[it] })

	/** The labels in the picker are how the combinations are learned, so they must name the right keys. */
	@Test fun pickerLabelsMatchTheSymLayer() {
		val inPicker = PickerData.SYMBOLS.map { it.text }.toSet()
		val expected = SYM_SYMBOLS.filterValues { it in inPicker }
			.entries.associate { (key, text) -> text to "Sym ${'A' + (key - KeyEvent.KEYCODE_A)}" }
		val labels = PickerData.SYMBOLS.filter { it.label?.startsWith("Sym ") == true }.associate { it.text to it.label }
		assertEquals(expected, labels)
	}
}
