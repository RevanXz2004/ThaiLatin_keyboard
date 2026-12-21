package id.thailatin
import android.content.Context
import android.graphics.*
import android.view.*
import android.widget.*

class KeyboardView(c: Context, val cfg: Settings, val onKey: (String) -> Unit, val onLong: (String) -> Unit) : View(c) {
  var rows = Layout.normal + listOf(Layout.bottom)
    set(v) { field = v; requestLayout(); invalidate() }
  private val d = resources.displayMetrics.density
  private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
  private val keys = mutableListOf<Pair<RectF, String>>()
  private var down: String? = null
  private var long = false
  private val fn = setOf("⇧", "⌫", "?123", "⏎", "␣", "🌐", "😊")
  private var pop: PopupWindow? = null
  private var tv: TextView? = null
  private fun label(k: String) = if (k.length == 1 && (k[0] == 'ั' || k[0] in 'ิ'..'ฺ' || k[0] in '็'..'๎')) "◌$k" else k
  private fun preview(k: String?) {
    removeCallbacks(hidePv)
    val r = keys.firstOrNull { it.second == k }?.first
    if (!cfg.on("pv") || k == null || r == null || k in fn) { pop?.dismiss(); return }
    val t = tv ?: TextView(context).also {
      it.gravity = Gravity.CENTER; it.setTextColor(Color.BLACK); it.elevation = 8 * d
      it.background = android.graphics.drawable.GradientDrawable().apply { setColor(Color.WHITE); cornerRadius = 14 * d }; tv = it }
    t.text = label(k); t.textSize = cfg.previewSp.toFloat()
    val w = (r.width() * 1.3f).toInt(); val h = (r.height() * 1.5f).toInt()
    val loc = IntArray(2); getLocationOnScreen(loc)
    val x = loc[0] + r.centerX().toInt() - w / 2; val y = loc[1] + r.top.toInt() - h - (4 * d).toInt()
    val p = pop ?: PopupWindow(t, w, h).also { it.isClippingEnabled = false; it.isTouchable = false; pop = it }
    if (p.isShowing) p.update(x, y, w, h) else { p.width = w; p.height = h; p.showAtLocation(this, Gravity.NO_GRAVITY, x, y)
      if (cfg.on("pvanim")) { t.alpha = 0f; t.scaleX = .8f; t.scaleY = .8f; t.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(60).start() } else t.alpha = 1f }
  }
  private val hidePv = Runnable { pop?.dismiss() }
  private val longPress = Runnable {
    val k = down ?: return@Runnable
    if (k == "⌫") { repeat.run() } else if (k == "😊") { long = true; onLong(k) } else if (Layout.latin[k] != null) { long = true; pop?.dismiss(); onLong(k) }
  }
  private val repeat: Runnable = Runnable { long = true; onKey("⌫"); postDelayed(repeatAgain, 60) }
  private val repeatAgain = Runnable { if (down == "⌫") repeat.run() }
  override fun onMeasure(w: Int, h: Int) = setMeasuredDimension(MeasureSpec.getSize(w), (rows.size * cfg.height * d).toInt())
  override fun onDraw(g: Canvas) {
    g.drawColor(0xFFEEF0FC.toInt()); keys.clear()
    val kh = height.toFloat() / rows.size
    rows.forEachIndexed { y, row ->
      val weights = row.map { if (it == "␣") 4f else if (it == "?123" || it == "⏎") 1.5f else 1f }
      val unit = width / weights.sum(); var x = 0f
      row.forEachIndexed { i, k ->
        val r = RectF(x + 2 * d, y * kh + 3 * d, x + unit * weights[i] - 2 * d, (y + 1) * kh - 3 * d)
        x += unit * weights[i]; keys.add(r to k)
        paint.color = if (k in listOf("⇧", "⌫", "?123", "⏎", ",", ".")) 0xFFD6E0FD.toInt() else Color.WHITE
        g.drawRoundRect(r, 7 * d, 7 * d, paint)
        val mark = k.length == 1 && (k[0] == 'ั' || k[0] in 'ิ'..'ฺ' || k[0] in '็'..'๎')
        paint.color = Color.BLACK; paint.textSize = 22 * d
        g.drawText(if (k == "␣") "ไทย" else if (mark) "◌$k" else k, r.centerX(), r.centerY() + 4 * d, paint)
        if (cfg.on("latin")) Layout.latin[k]?.let {
          paint.color = Color.GRAY; paint.textSize = 11 * d; g.drawText(it, r.centerX(), r.bottom - 4 * d, paint)
        }
      }
    }
  }
  override fun onTouchEvent(e: MotionEvent): Boolean {
    when (e.actionMasked) {
      MotionEvent.ACTION_DOWN -> { down = keyAt(e); long = false; preview(down); postDelayed(longPress, 400) }
      MotionEvent.ACTION_MOVE -> { val k = keyAt(e); if (k != down && !long) { down = k; removeCallbacks(longPress); removeCallbacks(repeatAgain); preview(k); postDelayed(longPress, 400) } }
      MotionEvent.ACTION_UP -> { removeCallbacks(longPress); removeCallbacks(repeatAgain); if (!long) down?.let(onKey); down = null; postDelayed(hidePv, cfg.previewMs.toLong()) }
      MotionEvent.ACTION_CANCEL -> { removeCallbacks(longPress); removeCallbacks(repeatAgain); down = null; pop?.dismiss() }
    }
    return true
  }
  private fun keyAt(e: MotionEvent) = keys.firstOrNull { it.first.contains(e.x, e.y) }?.second
  override fun onDetachedFromWindow() { pop?.dismiss(); super.onDetachedFromWindow() }
}
