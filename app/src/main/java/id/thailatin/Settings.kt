package id.thailatin
import android.content.Context
class Settings(c: Context) {
  val p = c.getSharedPreferences("s", 0)
  fun on(k: String, d: Boolean = true) = p.getBoolean(k, d)
  private fun i(k: String, d: Int, lo: Int, hi: Int) = p.getInt(k, d).coerceIn(lo, hi)
  var height: Int get() = i("height", 52, 40, 72); set(v) { p.edit().putInt("height", v.coerceIn(40, 72)).apply() }
  var widthPct: Int get() = i("wpct", 100, 60, 100); set(v) { p.edit().putInt("wpct", v.coerceIn(60, 100)).apply() }
  var pos: Float get() = p.getFloat("pos", .5f); set(v) { p.edit().putFloat("pos", v.coerceIn(0f, 1f)).apply() }
  var previewSp: Int get() = i("pvsp", 34, 24, 48); set(v) { p.edit().putInt("pvsp", v).apply() }
  var previewMs: Int get() = i("pvms", 90, 0, 500); set(v) { p.edit().putInt("pvms", v).apply() }
  fun resetSize() { height = 52; widthPct = 100; pos = .5f }
}
