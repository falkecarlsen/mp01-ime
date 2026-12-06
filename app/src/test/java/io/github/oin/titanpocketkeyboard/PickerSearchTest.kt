package io.github.oin.titanpocketkeyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PickerSearchTest {
	private fun first(items: List<PickerItem>, query: String) = PickerSearch.filter(items, query).firstOrNull()?.text

	@Test fun prefixOfNameFindsEmoji() = assertEquals("🤔", first(PickerData.EMOJI, "thin"))
	@Test fun aliasFindsEmoji() = assertEquals("😂", first(PickerData.EMOJI, "lol"))
	@Test fun digitsFindEmoji() = assertEquals("💯", first(PickerData.EMOJI, "100"))
	@Test fun severalWordsNarrowDown() = assertEquals("👍", first(PickerData.EMOJI, "thumbs up"))
	@Test fun colourWordsNarrowHearts() = assertEquals("❤️", first(PickerData.EMOJI, "heart red"))
	@Test fun queryIsCaseInsensitive() = assertEquals("🤔", first(PickerData.EMOJI, "THIN"))
	@Test fun extraSpacesAreIgnored() = assertEquals("👍", first(PickerData.EMOJI, "  thumbs   up "))
	@Test fun symbolByAlias() = assertEquals("/", first(PickerData.SYMBOLS, "slash"))
	@Test fun symbolByName() = assertEquals("€", first(PickerData.SYMBOLS, "euro"))
	@Test fun exactWordBeatsPrefix() = assertEquals("π", first(PickerData.SYMBOLS, "pi"))
	@Test fun noMatchIsEmpty() = assertTrue(PickerSearch.filter(PickerData.EMOJI, "qqxz").isEmpty())
	@Test fun emptyQueryKeepsOrder() = assertEquals(PickerData.EMOJI, PickerSearch.filter(PickerData.EMOJI, " "))

	@Test fun everyItemIsSearchable() {
		for(item in PickerData.EMOJI + PickerData.SYMBOLS) {
			assertTrue("no keywords: ${item.text}", item.words.isNotEmpty())
			assertTrue("not found by its first word: ${item.text}", item in PickerSearch.filter(PickerData.EMOJI + PickerData.SYMBOLS, item.words.first()))
		}
	}
}
