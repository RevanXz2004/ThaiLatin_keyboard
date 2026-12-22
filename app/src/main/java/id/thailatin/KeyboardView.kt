package id.thailatin
import android.content.Context
import android.graphics.*
import android.view.*

/** Tombol digambar di kanvas; sentuhan dilacak per jari (multi-touch) agar mengetik dua jari tidak kehilangan/merusak input. */
class KeyboardView(c: Context, val cfg: Settings, val onKey: (String) -> Unit, val onLong: (String) -> Unit) : View(c) {
  var rows = Layout.normal + listOf(Layout.bottom)
    set(v) { field = v; requestLayout(); invalidate() }
  var overlay: PreviewOverlay? = null
  var spaceLabel = "ไทย"
  private class Ptr(var key: String?, var long: Boolean = false)
  private val d = resources.displayMetrics.density
  private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
  private val keys = ArrayList<Pair<RectF, String>>()
  private val ptrs = HashMap<Int, Ptr>()
  private var lpId = -1
  private val fn = setOf("⇧", "⌫", "?123", "⏎", "␣", "🌐", "😊")
  private fun isMark(k: String) = k.length == 1 && (k[0] == 'ั' || k[0] in 'ิ'..'ฺ' || k[0] in '็'..'๎')
  private fun label(k: String) = if (isMark(k)) "◌$k" else k

  private val longPress = Runnable {
    val p = ptrs[lpId] ?: return@Runnable; val k = p.key ?: return@Runnable
    when {
      k == "⌫" -> repeat.run()
      k == "😊" || k == "🌐" -> { p.long = true; onLong(k) }
      Layout.latin[k] != null || (k.length == 1 && Diacritics.variants(k.lowercase()).isNotEmpty()) -> { p.long = true; overlay?.clear(); onLong(k) }
    }
  }
  private val repeat: Runnable = Runnable { ptrs[lpId]?.long = true; onKey("⌫"); postDelayed(repeatAgain, 60) }
  private val repeatAgain = Runnable { if (ptrs[lpId]?.key == "⌫") repeat.run() }
  private val hidePv = Runnable { overlay?.clear() }

  private fun preview(id: Int, k: String?) {
    removeCallbacks(hidePv)
    val r = keys.firstOrNull { it.second == k }?.first
    if (!cfg.on("pv") || k == null || r == null || k in fn) overlay?.show(id, null, "")
    else overlay?.show(id, RectF(r.left + left, r.top + top, r.right + left, r.bottom + top), label(k))
  }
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
        paint.color = Color.BLACK; paint.textSize = 22 * d
        g.drawText(if (k == "␣") spaceLabel else label(k), r.centerX(), r.centerY() + 4 * d, paint)
        if (cfg.on("latin")) Layout.latin[k]?.let { paint.color = Color.GRAY; paint.textSize = 11 * d; g.drawText(it, r.centerX(), r.bottom - 4 * d, paint) }
      }
    }
  }
  private fun keyAt(x: Float, y: Float) = keys.firstOrNull { it.first.contains(x, y) }?.second
  private fun cancelTimers() { removeCallbacks(longPress); removeCallbacks(repeatAgain); removeCallbacks(repeat) }

  override fun onTouchEvent(e: MotionEvent): Boolean {
    val idx = e.actionIndex; val id = e.getPointerId(idx)
    when (e.actionMasked) {
      MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
        val k = keyAt(e.getX(idx), e.getY(idx)); ptrs[id] = Ptr(k); preview(id, k)
        cancelTimers(); lpId = id; postDelayed(longPress, 400)
      }
      MotionEvent.ACTION_MOVE -> for (i in 0 until e.pointerCount) {
        val pid = e.getPointerId(i); val p = ptrs[pid] ?: continue
        val k = keyAt(e.getX(i), e.getY(i))
        if (k != p.key && !p.long) { p.key = k; preview(pid, k); if (pid == lpId) { cancelTimers(); postDelayed(longPress, 400) } }
      }
      MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
        val p = ptrs.remove(id); overlay?.show(id, null, "")
        if (id == lpId) cancelTimers()
        if (p != null && !p.long) p.key?.let(onKey)
        if (ptrs.isEmpty()) postDelayed(hidePv, cfg.previewMs.toLong())
      }
      MotionEvent.ACTION_CANCEL -> { cancelTimers(); ptrs.clear(); overlay?.clear() }
    }
    return true
  }
  override fun onDetachedFromWindow() { cancelTimers(); ptrs.clear(); overlay?.clear(); super.onDetachedFromWindow() }
}
