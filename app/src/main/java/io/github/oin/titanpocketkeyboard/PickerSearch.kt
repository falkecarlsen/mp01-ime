package io.github.oin.titanpocketkeyboard

/**
 * MP01: one entry of the emoji/symbol picker.
 * @param text what is typed when the entry is picked
 * @param keywords search words (Unicode name + aliases), lowercase, separated by spaces or punctuation
 * @param label optional small label shown under the glyph (for look-alikes on e-ink)
 */
data class PickerItem(val text: String, val keywords: String, val label: String? = null) {
	/** Keywords split into words, the first word being the start of the Unicode name. */
	val words: List<String> = keywords.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }
}

/** MP01: filtering of picker entries by a typed query. Pure Kotlin, no Android dependencies. */
object PickerSearch {
	/**
	 * @return the items matching [query], best first. Every query word must be the start of one of an item's words
	 * ("thin" finds 🤔 "thinking face"). Items with exact word matches come first, then those whose first word matches,
	 * then the original order. An empty query returns all items unchanged.
	 */
	fun filter(items: List<PickerItem>, query: String): List<PickerItem> {
		val terms = query.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
		if(terms.isEmpty()) {
			return items
		}
		return items.withIndex()
			.mapNotNull { (index, item) -> score(item, terms)?.let { Triple(item, it, index) } }
			.sortedWith(compareByDescending<Triple<PickerItem, Int, Int>> { it.second }.thenBy { it.third })
			.map { it.first }
	}

	/** @return null if [item] does not match all [terms], otherwise a rank (higher is better). */
	private fun score(item: PickerItem, terms: List<String>): Int? {
		var score = 0
		for(term in terms) {
			if(item.text == term) {
				score += 3 // typing the symbol itself
				continue
			}
			if(item.words.none { it.startsWith(term) }) {
				return null
			}
			if(item.words.any { it == term }) {
				score += 2
			}
		}
		if(item.words.firstOrNull()?.startsWith(terms.first()) == true) {
			score += 1
		}
		return score
	}
}
