package id.thailatin
import android.content.Context
import android.graphics.*
import android.view.View

/** Gelembung key preview (mendukung beberapa jari sekaligus) digambar di dalam window IME. */
class PreviewOverlay(c: Context, private val cfg: Settings) : View(c) {
  private val items = HashMap<Int, Pair<RectF, String>>()
  private val d = resources.displayMetrics.density
  private val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; setShadowLayer(8 * d, 0f, 2 * d, 0x66000000) }
  private val fg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textAlign = Paint.Align.CENTER }
  init { isClickable = false; isFocusable = false }
  /** Tidak ikut menentukan tinggi window IME. */
  override fun onMeasure(w: Int, h: Int) {
    fun f(s: Int) = if (MeasureSpec.getMode(s) == MeasureSpec.EXACTLY) MeasureSpec.getSize(s) else 0
    setMeasuredDimension(f(w), f(h))
  }
  fun show(id: Int, key: RectF?, t: String) { if (key == null) items.remove(id) else items[id] = key to t; invalidate() }
  fun clear() { if (items.isNotEmpty()) { items.clear(); invalidate() } }
  override fun onDraw(g: Canvas) {
    fg.textSize = cfg.previewSp * resources.displayMetrics.scaledDensity
    for ((k, txt) in items.values) {
      val w = k.width() * 1.3f; val h = k.height() * 1.5f
      val l = (k.centerX() - w / 2).coerceIn(0f, (width - w).coerceAtLeast(0f)); val t = (k.top - h - 2 * d).coerceAtLeast(0f)
      g.drawRoundRect(l, t, l + w, t + h, 14 * d, 14 * d, bg)
      g.drawText(txt, l + w / 2, t + h / 2 + fg.textSize * 0.35f, fg)
    }
  }
}
