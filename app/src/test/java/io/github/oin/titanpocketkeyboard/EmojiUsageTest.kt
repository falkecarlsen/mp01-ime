package io.github.oin.titanpocketkeyboard

import org.junit.Assert.assertEquals
import org.junit.Test

class EmojiUsageTest {
	private val items = listOf("a", "b", "c", "d").map { PickerItem(it, "same") }
	private fun order(counts: Map<String, Int>) = EmojiUsage.sort(items, counts).map { it.text }

	@Test fun noCountsKeepOrder() = assertEquals(listOf("a", "b", "c", "d"), order(emptyMap()))
	@Test fun mostUsedFirstRestKeepsOrder() = assertEquals(listOf("d", "b", "a", "c"), order(mapOf("b" to 1, "d" to 2)))

	@Test fun addCountsOneUse() =
		assertEquals(mapOf("a" to 1, "b" to 2), EmojiUsage.add(EmojiUsage.add(mapOf("b" to 1), "a"), "b"))

	@Test fun allAreHalvedAtTheMaximum() =
		assertEquals(mapOf("a" to 25, "b" to 10, "c" to 0), EmojiUsage.add(mapOf("a" to 49, "b" to 20, "c" to 1), "a"))

	@Test fun searchShowsMostUsedFirstAmongEqualMatches() =
		assertEquals("c", PickerSearch.filter(EmojiUsage.sort(items, mapOf("c" to 1)), "same").first().text)
}
