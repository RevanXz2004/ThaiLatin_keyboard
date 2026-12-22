package id.thailatin
import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.text.InputType
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.*
import android.view.inputmethod.*
import android.widget.*

class ThaiIme : InputMethodService() {
  private lateinit var cfg: Settings; private lateinit var db: PredictionDb; private lateinit var engine: Predictor
  private lateinit var root: LinearLayout; private lateinit var bar: LinearLayout; private lateinit var keys: KeyboardView
  private var qwerty = false
  private var toolbarOpen = false
  private val ui = Handler(Looper.getMainLooper())
  private val io = java.util.concurrent.Executors.newSingleThreadExecutor()
  private val doRefresh = Runnable { refreshNow() }
  private var shifted = false; private var prev: String? = null; private var secret = false
  private val dp get() = resources.displayMetrics.density
  private val sw get() = resources.displayMetrics.widthPixels

  private val store by lazy { ClipStore(this) }
  override fun onCreate() {
    super.onCreate()
    val s = Settings(this); val cm = getSystemService(android.content.ClipboardManager::class.java)
    cm.addPrimaryClipChangedListener {
      val c = cm.primaryClip ?: return@addPrimaryClipChangedListener
      if (!s.on("clip") || c.description.extras?.getBoolean("android.content.extra.IS_SENSITIVE") == true) return@addPrimaryClipChangedListener
      c.getItemAt(0)?.coerceToText(this)?.toString()?.takeIf { it.isNotBlank() }?.let { store.add(it) }
    }
  }
  override fun onCreateInputView(): View {
    cfg = Settings(this); db = PredictionDb(this); qwerty = cfg.on("qwerty", false)
    val words = assets.open("words.tsv").bufferedReader().readLines().map { it.split("\t") }
      .map { Word(it[0], it.getOrNull(1)?.ifEmpty { null } ?: Romanizer.romanize(it[0]), it.getOrElse(2) { "" }) }
    engine = Predictor(words); engine.load(db)
    bar = LinearLayout(this).apply { minimumHeight = (52 * dp).toInt() }
    keys = KeyboardView(this, cfg, ::key) { k ->
      if (k == "😊") startResize()
      else if (k == "🌐") getSystemService(InputMethodManager::class.java).showInputMethodPicker()
      else { val base = Layout.latin[k] ?: k.lowercase()
        showChips(Diacritics.variants(base).map { v -> val o = if (k[0].isUpperCase()) v.uppercase() else v; o to { type(o) } }, true) } }
    root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val ov = PreviewOverlay(this, cfg); keys.overlay = ov
    showMain(); return FrameLayout(this).apply { addView(root); addView(ov, FrameLayout.LayoutParams(-1, -1)) }
  }
  private fun fit(v: View) {
    val w = sw * cfg.widthPct / 100
    v.layoutParams = LinearLayout.LayoutParams(w, -2).apply { leftMargin = ((sw - w) * cfg.pos).toInt() }
  }
  private fun showMain() { root.removeAllViews(); fit(bar); fit(keys); root.addView(bar); root.addView(keys); layer(); keys.requestLayout(); refresh() }
  override fun onConfigurationChanged(c: Configuration) { super.onConfigurationChanged(c); if (::root.isInitialized) showMain() }
  override fun onStartInputView(i: EditorInfo, restarting: Boolean) {
    val v = i.inputType and InputType.TYPE_MASK_VARIATION; val cl = i.inputType and InputType.TYPE_MASK_CLASS
    secret = v == InputType.TYPE_TEXT_VARIATION_PASSWORD || v == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
      v == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD || cl == InputType.TYPE_CLASS_NUMBER ||
      (i.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0
    engine.load(db); prev = null; showMain()
    if (cfg.on("resize_req", false)) { cfg.p.edit().putBoolean("resize_req", false).apply(); startResize() }
  }
  private fun showChips(items: List<Pair<String, () -> Unit>>, force: Boolean = false) {
    bar.removeAllViews()
    fun add(t: String, w: Float, f: () -> Unit) = bar.addView(Button(this).apply { text = t; isAllCaps = false; textSize = 13f; setOnClickListener { f() } }, LinearLayout.LayoutParams(0, -2, w))
    add(if (toolbarOpen && !force) "◂" else "▸", .6f) { toolbarOpen = !toolbarOpen; refreshNow() }
    if (toolbarOpen && !force) {
      add("⚙", 1f) { startActivity(Intent(this, SettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
      add("📋", 1f) { showClip() }
      add("⇔", 1f) { startResize() }
    } else items.forEach { (t, f) -> add(t, 1f, f) }
  }
  private fun refresh() { ui.removeCallbacks(doRefresh); ui.postDelayed(doRefresh, 30) }
  private fun refreshNow() {
    if (secret || !cfg.on("suggest")) return showChips(emptyList())
    val before = currentInputConnection?.getTextBeforeCursor(30, 0)?.toString() ?: ""
    val o = Opts(cfg.on("nextword"), cfg.on("phrase"), cfg.on("autocorrect"))
    showChips(engine.suggest(before, prev, o).map { (n, w) ->
      val latin = if (cfg.on("casual", false) && w.casual.isNotEmpty()) w.casual else w.rtgs
      "${w.thai}\n$latin" to { pick(n, w) } })
  }
  private fun learn(table: String, key: String, into: MutableMap<String, Int>) { into[key] = (into[key] ?: 0) + 1; engine.invalidate(); io.execute { try { db.bump(table, key) } catch (e: Exception) {} } }
  private fun pick(n: Int, w: Word) {
    currentInputConnection?.deleteSurroundingText(n, 0); currentInputConnection?.commitText(w.thai, 1)
    if (cfg.on("learn") && !secret) {
      if (w.thai !in engine.known) learn("user_words", w.thai, engine.user)
      prev?.let { learn("word_sequences", "$it\t${w.thai}", engine.seq); if (cfg.on("phrase") && w.thai[0].code in 0x0E00..0x0E7F) learn("learned_phrases", it + w.thai, engine.phr) }
    }
    prev = w.thai; refresh()
  }
  private fun learnTyped() { // kata baru yang diketik sendiri, disimpan saat spasi
    if (secret || !cfg.on("learn")) return
    val b = currentInputConnection?.getTextBeforeCursor(24, 0)?.toString() ?: return
    val t = b.takeLastWhile { it in '\u0E01'..'\u0E5B' }.ifEmpty { b.takeLastWhile { it.isLetter() && it.code < 128 } }
    if (t.length in 2..20 && t !in engine.known) learn("user_words", t, engine.user)
    if (t.isNotEmpty()) prev = t
  }
  private fun type(s: String) { currentInputConnection?.commitText(s, 1); refresh() }
  private fun layer() {
    keys.spaceLabel = if (qwerty) "English" else "ไทย"
    keys.rows = (if (qwerty) (if (shifted) Layout.qShift else Layout.qNormal) else if (shifted) Layout.shift else Layout.normal) + listOf(Layout.bottom)
  }
  private fun showEmoji() {
    val p = EmojiPanel(this, (5 * cfg.height * dp).toInt(), { currentInputConnection?.commitText(it, 1) }, ::showMain)
    root.removeAllViews(); fit(p); root.addView(p)
  }
  private fun showClip() {
    val p = ClipboardPanel(this, (5 * cfg.height * dp).toInt(), cfg, store, { currentInputConnection?.commitText(it, 1) }, ::showMain)
    root.removeAllViews(); fit(p); root.addView(p)
  }
  private fun startResize() {
    ui.removeCallbacks(doRefresh)
    var move = false; var x0 = 0f; var y0 = 0f; var h0 = 0; var w0 = 0
    val drag = TextView(this).apply { text = "⇕ ⇔  seret"; gravity = Gravity.CENTER; setBackgroundColor(0x22000000) }
    val mv = Button(this).apply { text = "Move"; setOnClickListener { move = !move; text = if (move) "Move ✓" else "Move" } }
    drag.setOnTouchListener { _, e ->
      when (e.actionMasked) {
        MotionEvent.ACTION_DOWN -> { x0 = e.rawX; y0 = e.rawY; h0 = cfg.height; w0 = cfg.widthPct }
        MotionEvent.ACTION_MOVE -> {
          if (move) { val room = sw * (100 - cfg.widthPct) / 100f; if (room > 0) { cfg.pos = cfg.pos + (e.rawX - x0) / room; x0 = e.rawX } }
          else { cfg.height = h0 + ((y0 - e.rawY) / dp / 5).toInt(); cfg.widthPct = w0 + ((e.rawX - x0) / sw * 100).toInt() }
          fit(keys); fit(bar); keys.requestLayout()
        }
      }; true }
    bar.removeAllViews()
    bar.addView(Button(this).apply { text = "Reset"; setOnClickListener { cfg.resetSize(); fit(keys); fit(bar); keys.requestLayout() } }, LinearLayout.LayoutParams(0, -2, 1f))
    bar.addView(mv, LinearLayout.LayoutParams(0, -2, 1f)); bar.addView(drag, LinearLayout.LayoutParams(0, -1, 2f))
    bar.addView(Button(this).apply { text = "Selesai"; setOnClickListener { showMain() } }, LinearLayout.LayoutParams(0, -2, 1f))
    if (root.childCount != 2) showMainNoRefresh()
  }
  private fun showMainNoRefresh() { root.removeAllViews(); fit(bar); fit(keys); root.addView(bar); root.addView(keys) }
  private fun key(k: String) {
    when (k) {
      "⇧" -> { shifted = !shifted; layer() }
      "⌫" -> { sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL); refresh() }
      "?123" -> if (keys.rows[0] == Layout.symbols[0]) layer() else keys.rows = Layout.symbols + listOf(Layout.bottom)
      "🌐" -> { qwerty = !qwerty; shifted = false; cfg.p.edit().putBoolean("qwerty", qwerty).apply(); layer() }
      "😊" -> showEmoji()
      "␣" -> { learnTyped(); type(" ") }
      "⏎" -> if (!sendDefaultEditorAction(true)) type("\n")
      else -> { type(k); if (shifted) { shifted = false; layer() } }
    }
  }
}
