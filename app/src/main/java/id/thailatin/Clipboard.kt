package id.thailatin
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.*
import android.widget.*
import org.json.*

data class Clip(val text: String, val pin: Boolean, val ts: Long)

/** Riwayat salinan, disimpan lokal. Klip yang tidak disematkan kedaluwarsa setelah 1 jam; maksimal 50. */
class ClipStore(c: Context) {
  private val p = c.getSharedPreferences("clips", 0)
  private fun read(): MutableList<Clip> {
    val a = try { JSONArray(p.getString("l", "[]")) } catch (e: Exception) { JSONArray() }; val now = System.currentTimeMillis()
    return (0 until a.length()).map { a.getJSONObject(it) }.map { Clip(it.getString("t"), it.getBoolean("p"), it.getLong("s")) }
      .filter { it.pin || now - it.ts < 3_600_000 }.toMutableList()
  }
  private fun write(l: List<Clip>) { p.edit().putString("l", JSONArray(l.map { JSONObject().put("t", it.text).put("p", it.pin).put("s", it.ts) }).toString()).apply() }
  fun all() = read().sortedWith(compareByDescending<Clip> { it.pin }.thenByDescending { it.ts })
  fun add(t: String) { val l = read(); val old = l.firstOrNull { it.text == t }; l.removeAll { it.text == t }; l.add(Clip(t.take(2000), old?.pin == true, System.currentTimeMillis())); write(l.takeLast(50)) }
  fun togglePin(t: String) = write(read().map { if (it.text == t) it.copy(pin = !it.pin) else it })
  fun delete(t: String) = write(read().filter { it.text != t })
}

class ClipboardPanel(c: Context, h: Int, val cfg: Settings, val store: ClipStore, val onPick: (String) -> Unit, val onBack: () -> Unit) : LinearLayout(c) {
  private var edit = false
  private val grid = GridView(c).apply { numColumns = 2; horizontalSpacing = 12; verticalSpacing = 12; setPadding(12, 12, 12, 12); clipToPadding = false }
  private val tip = TextView(c).apply { text = "Teks apa pun yang Anda salin akan disimpan di sini. Ketuk klip untuk menempel, tekan lama untuk menyematkan (📌), ikon ✎ untuk menghapus."; setPadding(24, 24, 24, 24) }
  init {
    orientation = VERTICAL
    val top = LinearLayout(c)
    top.addView(Button(c).apply { text = "ABC"; setOnClickListener { onBack() } })
    top.addView(TextView(c).apply { text = "Papan klip"; textSize = 16f; gravity = Gravity.CENTER_VERTICAL }, LayoutParams(0, -1, 1f))
    top.addView(Switch(c).apply { isChecked = cfg.on("clip"); setOnCheckedChangeListener { _, v -> cfg.p.edit().putBoolean("clip", v).apply() } })
    top.addView(Button(c).apply { text = "✎"; setOnClickListener { edit = !edit; render() } })
    addView(top); addView(tip)
    addView(grid, LayoutParams(-1, h - (48 * c.resources.displayMetrics.density).toInt()))
    render()
  }
  private fun render() {
    val l = store.all(); tip.visibility = if (l.isEmpty()) View.VISIBLE else View.GONE
    grid.adapter = object : BaseAdapter() {
      override fun getCount() = l.size; override fun getItem(i: Int) = l[i]; override fun getItemId(i: Int) = i.toLong()
      override fun getView(i: Int, v: View?, p: ViewGroup) = TextView(context).apply {
        maxLines = 4; ellipsize = TextUtils.TruncateAt.END; setPadding(24, 20, 24, 20); setTextColor(Color.BLACK)
        background = GradientDrawable().apply { setColor(Color.WHITE); cornerRadius = 24f }
        text = (if (l[i].pin) "📌 " else "") + (if (edit) "✕ " else "") + l[i].text }
    }
    grid.setOnItemClickListener { _, _, i, _ -> if (edit) { store.delete(l[i].text); render() } else onPick(l[i].text) }
    grid.setOnItemLongClickListener { _, _, i, _ -> store.togglePin(l[i].text); render(); true }
  }
}
