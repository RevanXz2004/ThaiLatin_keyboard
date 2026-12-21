package id.thailatin
import android.content.Context
import android.graphics.*
import android.view.*

class KeyboardView(c: Context, val cfg: Settings, val onKey: (String) -> Unit, val onLong: (String) -> Unit) : View(c) {
  var rows = Layout.normal + listOf(Layout.bottom)
    set(v) { field = v; requestLayout(); invalidate() }
  private val d = resources.displayMetrics.density
  private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
  private val keys = mutableListOf<Pair<RectF, String>>()
  private var down: String? = null
  private var long = false
  private val longPress = Runnable {
    val k = down ?: return@Runnable
    if (k == "⌫") { repeat.run() } else if (Layout.latin[k] != null) { long = true; onLong(k) }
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
      MotionEvent.ACTION_DOWN -> { down = keys.firstOrNull { it.first.contains(e.x, e.y) }?.second; long = false; postDelayed(longPress, 400) }
      MotionEvent.ACTION_UP -> { removeCallbacks(longPress); removeCallbacks(repeatAgain); if (!long) down?.let(onKey); down = null }
      MotionEvent.ACTION_CANCEL -> { removeCallbacks(longPress); removeCallbacks(repeatAgain); down = null }
    }
    return true
  }
}
