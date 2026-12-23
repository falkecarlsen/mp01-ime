package io.github.oin.titanpocketkeyboard

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.RelativeSizeSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * MP01: a plain emoji and symbol picker for e-ink. No animations, no ripples, black on white, large cells.
 * Uses the system emoji font (nothing bundled). Shown as the IME's input view when the Emoji key is pressed.
 *
 * Typing filters the current page by name ("thin" finds 🤔); the first match is framed and Enter picks it.
 * Emoji are sorted by use ([counts]) each time the picker opens; symbols keep their fixed places.
 * The input method service routes keys here (see InputMethodService.onPickerKeyDown).
 */
class EmojiPicker(private val context: Context, private val counts: () -> Map<String, Int>, private val onPick: (String) -> Unit) {
	enum class Page { EMOJI, SYMBOLS }

	private val dp = { v: Float -> TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, context.resources.displayMetrics).toInt() }

	/** Emoji the system font can't draw are left out (they would show as boxes). */
	private val drawableEmoji = Paint().let { paint -> PickerData.EMOJI.filter { paint.hasGlyph(it.text) } }
	private var emoji = drawableEmoji

	var page = Page.EMOJI
		private set
	var query = ""
		private set
	private var results: List<PickerItem> = emptyList()

	private val cellWidth = (context.resources.displayMetrics.widthPixels - dp(8f)) / COLUMNS
	private val cells = HashMap<PickerItem, TextView>()
	private var framedCell: TextView? = null
	private val frame = GradientDrawable().apply {
		setColor(Color.WHITE)
		setStroke(dp(2f), Color.BLACK)
	}

	private val emojiTab = tab("Emoji") { setPage(Page.EMOJI) }
	private val symbolsTab = tab("Symbols") { setPage(Page.SYMBOLS) }
	private val queryView = TextView(context).apply {
		setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
		setTextColor(Color.BLACK)
		gravity = Gravity.CENTER_VERTICAL or Gravity.END
		setPadding(dp(6f), 0, dp(6f), 0)
		maxLines = 1
	}
	private val grid = GridLayout(context).apply {
		columnCount = COLUMNS
		setBackgroundColor(Color.WHITE)
		setPadding(dp(4f), dp(4f), dp(4f), dp(4f))
	}
	private val scroll = ScrollView(context).apply {
		setBackgroundColor(Color.WHITE)
		overScrollMode = View.OVER_SCROLL_NEVER
		isVerticalScrollBarEnabled = true
		isScrollbarFadingEnabled = false // e-ink: no fading animation
		addView(grid)
	}

	val view: View = FrameLayout(context).apply {
		setBackgroundColor(Color.WHITE)
		val column = LinearLayout(context).apply {
			orientation = LinearLayout.VERTICAL
			addView(LinearLayout(context).apply {
				orientation = LinearLayout.HORIZONTAL
				addView(emojiTab, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT))
				addView(symbolsTab, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT))
				addView(queryView, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
			}, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(BAR_HEIGHT_DP)))
			addView(View(context).apply { setBackgroundColor(Color.BLACK) },
				LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f)))
			addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
		}
		// The IME frame forces WRAP_CONTENT on the view it gets, so fix the height on an inner child.
		addView(column, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(HEIGHT_DP)))
	}

	init {
		refresh()
	}

	/** Start fresh on [page] with an empty query (each time the picker is opened). */
	fun open(page: Page) {
		this.page = page
		query = ""
		emoji = EmojiUsage.sort(drawableEmoji, counts())
		refresh()
	}

	fun setPage(page: Page) {
		this.page = page
		refresh()
	}

	fun switchPage() = setPage(if(page == Page.EMOJI) Page.SYMBOLS else Page.EMOJI)

	/** Add typed text to the query. Leading and double spaces are dropped. */
	fun type(text: String) {
		if(text == " " && (query.isEmpty() || query.endsWith(" "))) {
			return
		}
		query += text
		refresh()
	}

	fun backspace() {
		if(query.isNotEmpty()) {
			query = query.dropLast(1)
			refresh()
		}
	}

	/** Pick the framed (first) result, if there is one. */
	fun pickFirst() {
		results.firstOrNull()?.let { onPick(it.text) }
	}

	private fun refresh() {
		results = PickerSearch.filter(if(page == Page.EMOJI) emoji else PickerData.SYMBOLS, query)
		styleTab(emojiTab, page == Page.EMOJI)
		styleTab(symbolsTab, page == Page.SYMBOLS)
		queryView.text = when {
			query.isEmpty() -> "type to search · Sym: page"
			results.isEmpty() -> "$query▏ no match"
			else -> "$query▏ ${results.size}"
		}
		queryView.setTextColor(if(query.isEmpty()) Color.DKGRAY else Color.BLACK)

		grid.removeAllViews()
		framedCell?.setBackgroundColor(Color.WHITE)
		framedCell = null
		for(item in results) {
			grid.addView(cells.getOrPut(item) { cell(item) })
		}
		framedCell = results.firstOrNull()?.let { cells[it] }?.apply { background = frame }
		scroll.scrollTo(0, 0)
	}

	private fun cell(item: PickerItem) = TextView(context).apply {
		val label = item.label
		text = if(label == null) item.text else SpannableString("${item.text}\n$label").apply {
			setSpan(RelativeSizeSpan(0.33f), item.text.length + 1, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
		}
		setLineSpacing(0f, 0.9f)
		setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
		setTextColor(Color.BLACK)
		setBackgroundColor(Color.WHITE)
		gravity = Gravity.CENTER
		isClickable = true
		isFocusable = false
		setOnClickListener { onPick(item.text) }
		layoutParams = GridLayout.LayoutParams().apply {
			width = cellWidth
			height = dp(52f)
		}
	}

	private fun tab(title: String, onClick: () -> Unit) = TextView(context).apply {
		text = title
		setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
		gravity = Gravity.CENTER
		setPadding(dp(10f), 0, dp(10f), 0)
		isClickable = true
		isFocusable = false
		setOnClickListener { onClick() }
	}

	/** Selected tab: inverted (white on black), which reads clearly on e-ink. */
	private fun styleTab(tab: TextView, selected: Boolean) {
		tab.setBackgroundColor(if(selected) Color.BLACK else Color.WHITE)
		tab.setTextColor(if(selected) Color.WHITE else Color.BLACK)
		tab.typeface = if(selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
	}

	companion object {
		private const val COLUMNS = 8
		private const val HEIGHT_DP = 264f
		private const val BAR_HEIGHT_DP = 34f
	}
}
