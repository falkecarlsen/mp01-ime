package io.github.oin.titanpocketkeyboard

import android.content.SharedPreferences

/** MP01: how often each emoji was picked, to show the most used first. Pure Kotlin, no Android dependencies. */
object EmojiUsage {
	private const val MAX_COUNT = 50

	/** @return [counts] with one more use of [emoji]. All are halved when one reaches the maximum, so new favourites can catch up. */
	fun add(counts: Map<String, Int>, emoji: String): Map<String, Int> {
		val count = (counts[emoji] ?: 0) + 1
		val added = counts + (emoji to count)
		return if(count < MAX_COUNT) added else added.mapValues { it.value / 2 }
	}

	/** Most used first; equal counts keep their order. */
	fun sort(items: List<PickerItem>, counts: Map<String, Int>): List<PickerItem> =
		items.sortedByDescending { counts[it.text] ?: 0 }
}

/** The counts are kept with the settings (one entry per emoji), so "Reset to defaults" clears them too. */
private const val COUNT_PREFIX = "EmojiCount "

fun emojiCounts(preferences: SharedPreferences): Map<String, Int> =
	preferences.all.filterKeys { it.startsWith(COUNT_PREFIX) }
		.entries.associate { it.key.removePrefix(COUNT_PREFIX) to (it.value as? Int ?: 0) }

fun countEmoji(preferences: SharedPreferences, emoji: String) {
	val editor = preferences.edit()
	EmojiUsage.add(emojiCounts(preferences), emoji).forEach { (text, count) -> editor.putInt(COUNT_PREFIX + text, count) }
	editor.apply()
}
