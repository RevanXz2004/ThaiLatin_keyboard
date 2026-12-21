package id.thailatin
import android.content.Context
import android.graphics.*
import android.view.View

/** Gelembung key preview digambar di dalam window IME sendiri (PopupWindow tidak andal di atas jendela IME). */
class PreviewOverlay(c: Context, private val cfg: Settings) : View(c) {
  private var r: RectF? = null
  private var txt = ""
  private val d = resources.displayMetrics.density
  private val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; setShadowLayer(8 * d, 0f, 2 * d, 0x66000000) }
  private val fg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textAlign = Paint.Align.CENTER }
  init { isClickable = false; isFocusable = false }
  /** Jangan ikut menentukan tinggi window IME: ukuran 0 saat diukur AT_MOST, ukuran penuh saat FrameLayout mengukur ulang (EXACTLY). */
  override fun onMeasure(w: Int, h: Int) {
    fun f(s: Int) = if (MeasureSpec.getMode(s) == MeasureSpec.EXACTLY) MeasureSpec.getSize(s) else 0
    setMeasuredDimension(f(w), f(h))
  }
  fun show(key: RectF?, t: String) {
    val was = r != null; r = key; txt = t; invalidate()
    if (key != null && !was && cfg.on("pvanim")) { alpha = 0f; animate().alpha(1f).setDuration(60).start() } else alpha = 1f
  }
  override fun onDraw(g: Canvas) {
    val k = r ?: return
    val w = k.width() * 1.3f; val h = k.height() * 1.5f
    val l = (k.centerX() - w / 2).coerceIn(0f, (width - w).coerceAtLeast(0f)); val t = (k.top - h - 2 * d).coerceAtLeast(0f)
    g.drawRoundRect(l, t, l + w, t + h, 14 * d, 14 * d, bg)
    fg.textSize = cfg.previewSp * resources.displayMetrics.scaledDensity
    g.drawText(txt, l + w / 2, t + h / 2 + fg.textSize * 0.35f, fg)
  }
}
