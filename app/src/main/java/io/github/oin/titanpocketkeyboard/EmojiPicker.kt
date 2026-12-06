package io.github.oin.titanpocketkeyboard

import android.content.Context
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.RelativeSizeSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * MP01: a plain emoji picker for e-ink. No animations, no ripples, black on white, large cells.
 * Uses the system emoji font (nothing bundled). Shown as the IME's input view when the Emoji key is pressed.
 */
object EmojiPicker {
	/** Common emoji, most used first (smileys, gestures, hearts, then objects and symbols). */
	val EMOJI: List<String> = listOf(
		"😀", "😃", "😄", "😁", "😆", "😅", "😂", "🙂", "😉", "😊",
		"😍", "😘", "😎", "🤔", "😐", "😑", "🙄", "😏", "😬", "😌",
		"😔", "😢", "😭", "😤", "😠", "😡", "😱", "😳", "🥲", "😴",
		"🤗", "🤩", "🥳", "😇", "🤓", "🤨", "😮", "🥺", "🤯", "🤒",
		"👍", "👎", "👌", "✌️", "🤞", "👏", "🙌", "🙏", "💪", "👋",
		"👀", "🤷", "🤦", "🙈", "✋", "👉", "👈", "👆", "👇", "🤝",
		"❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "💔", "💯",
		"🔥", "✨", "⭐", "🎉", "🎁", "🎂", "☕", "🍺", "🍷", "🍕",
		"🌞", "🌧️", "❄️", "🌈", "🌙", "🌲", "🌹", "🐶", "🐱", "🐻",
		"🏠", "🚗", "🚲", "✈️", "⏰", "📅", "📷", "📞", "💡", "🔑",
		"✅", "❌", "⚠️", "❓", "❗", "➡️", "⬅️", "⬆️", "⬇️", "🔁",
	)

	/** E-ink shows only grey: label emoji that differ only by colour. */
	private val COLOR_LABELS: Map<String, String> = mapOf(
		"❤️" to "red", "🧡" to "orange", "💛" to "yellow", "💚" to "green", "💙" to "blue",
		"💜" to "purple", "🖤" to "black", "🤍" to "white",
	)

	private const val COLUMNS = 8

	fun create(context: Context, onPick: (String) -> Unit): View {
		val dp = { v: Float -> TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, context.resources.displayMetrics).toInt() }
		val grid = GridLayout(context).apply {
			columnCount = COLUMNS
			setBackgroundColor(Color.WHITE)
			setPadding(dp(4f), dp(4f), dp(4f), dp(4f))
		}
		val cellWidth = (context.resources.displayMetrics.widthPixels - dp(8f)) / COLUMNS
		for(emoji in EMOJI) {
			val cell = TextView(context).apply {
				val label = COLOR_LABELS[emoji]
				text = if(label == null) emoji else SpannableString("$emoji\n$label").apply {
					setSpan(RelativeSizeSpan(0.33f), emoji.length + 1, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
				}
				setLineSpacing(0f, 0.9f)
				setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
				setTextColor(Color.BLACK)
				setBackgroundColor(Color.WHITE)
				gravity = Gravity.CENTER
				isClickable = true
				isFocusable = false
				setOnClickListener { onPick(emoji) }
			}
			grid.addView(cell, GridLayout.LayoutParams().apply {
				width = cellWidth
				height = dp(52f)
			})
		}
		val scroll = ScrollView(context).apply {
			setBackgroundColor(Color.WHITE)
			overScrollMode = View.OVER_SCROLL_NEVER
			isVerticalScrollBarEnabled = true
			isScrollbarFadingEnabled = false // e-ink: no fading animation
			addView(grid)
		}
		// The IME frame forces WRAP_CONTENT on the view it gets, so fix the height on an inner child.
		return FrameLayout(context).apply {
			setBackgroundColor(Color.WHITE)
			addView(scroll, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(240f)))
		}
	}
}
