package id.thailatin
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*

class SettingsActivity : Activity() {
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    val cfg = Settings(this)
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 120, 40, 40) }
    fun button(t: String, f: () -> Unit) = box.addView(Button(this).apply { text = t; setOnClickListener { f() } })
    button("1. Aktifkan keyboard") { startActivity(Intent(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS)) }
    button("2. Pilih keyboard") { getSystemService(android.view.inputmethod.InputMethodManager::class.java).showInputMethodPicker() }
    listOf("latin" to "Label Latin", "suggest" to "Saran bilingual", "learn" to "Belajar kosakata", "casual" to "Romanisasi santai (sawasdee)").forEach { (k, t) ->
      box.addView(Switch(this).apply { text = t; isChecked = cfg.on(k); setOnCheckedChangeListener { _, v -> cfg.p.edit().putBoolean(k, v).apply() } })
    }
    button("Tinggi tombol: ganti") { val h = if (cfg.height >= 60) 44 else cfg.height + 8; cfg.p.edit().putInt("height", h).apply() }
    button("Hapus kamus pribadi") { cfg.learnedStore.edit().clear().apply() }
    box.addView(EditText(this).apply { hint = "Coba ketik di sini" })
    setContentView(box)
  }
}
