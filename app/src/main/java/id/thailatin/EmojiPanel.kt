package id.thailatin
import android.content.Context
import android.view.*
import android.widget.*

class EmojiPanel(c: Context, h: Int, val onPick: (String) -> Unit, val onBack: () -> Unit) : LinearLayout(c) {
  private val cats = listOf("😀" to "SMILEYS_AND_EMOTION", "🧑" to "PEOPLE_AND_BODY", "🐶" to "ANIMALS_AND_NATURE", "🍔" to "FOOD_AND_DRINK",
    "✈" to "TRAVEL_AND_PLACES", "⚽" to "ACTIVITIES", "💡" to "OBJECTS", "❤" to "SYMBOLS", "🏁" to "FLAGS")
  /** Emoji dengan minimum API > SDK perangkat disaring memakai minApi.txt. */
  private val tooNew: Set<String> = c.assets.open("emoji/minApi.txt").bufferedReader().readLines().flatMap { l ->
    val t = l.split(" "); if ((t[0].toIntOrNull() ?: 0) > android.os.Build.VERSION.SDK_INT) t.drop(1) else emptyList() }.toSet()
  private val grid = GridView(c).apply { numColumns = 8 }
  init {
    orientation = VERTICAL
    val tabs = LinearLayout(c).apply { addView(Button(c).apply { text = "ABC"; setOnClickListener { onBack() } }) }
    cats.forEach { (icon, f) -> tabs.addView(Button(c).apply { text = icon; setOnClickListener { load(f) } }) }
    addView(HorizontalScrollView(c).apply { addView(tabs) })
    addView(grid, LayoutParams(-1, h - (48 * c.resources.displayMetrics.density).toInt()))
    load(cats[0].second)
  }
  private fun load(f: String) {
    val list = context.assets.open("emoji/$f.txt").bufferedReader().readLines().filter { it.isNotBlank() && it !in tooNew }
    grid.adapter = object : BaseAdapter() {
      override fun getCount() = list.size; override fun getItem(i: Int) = list[i]; override fun getItemId(i: Int) = i.toLong()
      override fun getView(i: Int, v: View?, p: ViewGroup) = (v as? TextView ?: TextView(context).apply { textSize = 24f; gravity = Gravity.CENTER; setPadding(0, 12, 0, 12) }).also { it.text = list[i] }
    }
    grid.setOnItemClickListener { _, _, i, _ -> onPick(list[i]) }
  }
}
