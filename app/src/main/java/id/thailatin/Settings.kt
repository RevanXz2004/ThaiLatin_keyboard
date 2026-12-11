package id.thailatin
import android.content.Context
class Settings(c: Context) {
  val p = c.getSharedPreferences("s", 0)
  val learnedStore = c.getSharedPreferences("learned", 0)
  fun on(k: String) = p.getBoolean(k, true)
  val height get() = p.getInt("height", 52)
}
