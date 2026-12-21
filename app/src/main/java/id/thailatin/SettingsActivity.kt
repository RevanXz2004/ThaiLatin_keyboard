package id.thailatin
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.*
import id.thailatin.updater.UpdateManager

class SettingsActivity : Activity() {
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    val cfg = Settings(this); val db = PredictionDb(this)
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 100, 40, 40) }
    fun button(t: String, f: () -> Unit) = box.addView(Button(this).apply { text = t; setOnClickListener { f() } })
    button("1. Aktifkan keyboard") { startActivity(Intent(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS)) }
    button("2. Pilih keyboard") { getSystemService(InputMethodManager::class.java).showInputMethodPicker() }
    val test = EditText(this).apply { hint = "Coba ketik di sini" }
    button("Keyboard Resize") { cfg.p.edit().putBoolean("resize_req", true).apply(); test.requestFocus(); getSystemService(InputMethodManager::class.java).showSoftInput(test, 0) }
    listOf("latin" to "Label Latin", "suggest" to "Saran teks", "nextword" to "Prediksi kata berikutnya", "learn" to "Personalized learning",
      "phrase" to "Saran frasa", "autocorrect" to "Saran koreksi", "pv" to "Key preview", "pvanim" to "Animasi key preview").forEach { (k, t) ->
      box.addView(Switch(this).apply { text = t; isChecked = cfg.on(k); setOnCheckedChangeListener { _, v -> cfg.p.edit().putBoolean(k, v).apply() } })
    }
    box.addView(Switch(this).apply { text = "Romanisasi santai (sawasdee)"; isChecked = cfg.on("casual", false); setOnCheckedChangeListener { _, v -> cfg.p.edit().putBoolean("casual", v).apply() } })
    button("Ukuran key preview (ganti)") { cfg.previewSp = if (cfg.previewSp >= 44) 28 else cfg.previewSp + 8 }
    button("Durasi key preview (ganti)") { cfg.previewMs = if (cfg.previewMs >= 300) 0 else cfg.previewMs + 100 }
    button("Hapus kata yang dipelajari") { db.clear("user_words"); toast() }
    button("Hapus riwayat (urutan & frasa)") { db.clear("word_sequences", "learned_phrases"); toast() }
    button("Reset semua pembelajaran") { db.clear("user_words", "word_sequences", "learned_phrases"); toast() }
    box.addView(test)
    setContentView(ScrollView(this).apply { addView(box) })
    UpdateManager.check(this)
  }
  private fun toast() = Toast.makeText(this, "Selesai", Toast.LENGTH_SHORT).show()
}
