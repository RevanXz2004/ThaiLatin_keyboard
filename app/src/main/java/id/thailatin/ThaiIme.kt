package id.thailatin
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.view.*
import android.view.inputmethod.*
import android.widget.*

class ThaiIme : InputMethodService() {
  private lateinit var cfg: Settings
  private lateinit var engine: Predictor
  private lateinit var bar: LinearLayout
  private lateinit var keys: KeyboardView
  private var shifted = false
  private var prev: String? = null
  private var secret = false

  override fun onCreateInputView(): View {
    cfg = Settings(this)
    val words = assets.open("words.tsv").bufferedReader().readLines().map { it.split("\t") }
      .map { Word(it[0], Romanizer.romanize(it[0]).let { r -> it.getOrNull(1)?.ifEmpty { r } ?: r }, it.getOrElse(2) { "" }) }
    val learned = cfg.learnedStore.all.mapValues { it.value as Int }.toMutableMap()
    engine = Predictor(words, learned)
    bar = LinearLayout(this).apply { minimumHeight = (52 * resources.displayMetrics.density).toInt() }
    keys = KeyboardView(this, cfg, ::key) { k -> showChips(Diacritics.variants(Layout.latin[k]!!).map { v -> v to { type(v) } }) }
    return LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; addView(bar); addView(keys) }
  }
  override fun onStartInputView(i: EditorInfo, restarting: Boolean) {
    val v = i.inputType and InputType.TYPE_MASK_VARIATION
    secret = v == InputType.TYPE_TEXT_VARIATION_PASSWORD || v == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
      v == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD || (i.inputType and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER ||
      (i.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
    engine.learned.clear(); cfg.learnedStore.all.forEach { engine.learned[it.key] = it.value as Int }
    prev = null; keys.requestLayout(); keys.invalidate(); refresh()
  }
  private fun showChips(items: List<Pair<String, () -> Unit>>) {
    bar.removeAllViews()
    items.forEach { (text, act) ->
      bar.addView(Button(this).apply { this.text = text; isAllCaps = false; textSize = 13f; setOnClickListener { act() } },
        LinearLayout.LayoutParams(0, -2, 1f))
    }
  }
  private fun refresh() {
    if (secret || !cfg.on("suggest")) return showChips(emptyList())
    val before = currentInputConnection?.getTextBeforeCursor(30, 0)?.toString() ?: ""
    showChips(engine.suggest(before, prev).map { (n, w) ->
      val latin = if (cfg.on("casual") && w.casual.isNotEmpty()) w.casual else w.rtgs
      "${w.thai}\n$latin" to { pick(n, w) }
    })
  }
  private fun pick(n: Int, w: Word) {
    currentInputConnection.deleteSurroundingText(n, 0)
    currentInputConnection.commitText(w.thai, 1)
    if (cfg.on("learn")) listOfNotNull(w.thai, prev?.let { "$it>${w.thai}" }).forEach {
      val c = (engine.learned[it] ?: 0) + 1; engine.learned[it] = c; cfg.learnedStore.edit().putInt(it, c).apply()
    }
    prev = w.thai; refresh()
  }
  private fun type(s: String) { currentInputConnection.commitText(s, 1); refresh() }
  private fun layer() { keys.rows = (if (shifted) Layout.shift else Layout.normal) + listOf(Layout.bottom) }
  private fun key(k: String) {
    when (k) {
      "⇧" -> { shifted = !shifted; layer() }
      "⌫" -> { sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL); refresh() }
      "?123" -> if (keys.rows[0] == Layout.symbols[0]) layer() else keys.rows = Layout.symbols + listOf(Layout.bottom)
      "🌐" -> if (!switchToNextInputMethod(false)) getSystemService(InputMethodManager::class.java).showInputMethodPicker()
      "␣" -> type(" ")
      "⏎" -> if (!sendDefaultEditorAction(true)) type("\n")
      else -> { type(k); if (shifted) { shifted = false; layer() } }
    }
  }
}
