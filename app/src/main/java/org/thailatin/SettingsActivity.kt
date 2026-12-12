package org.thailatin

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.*

class SettingsActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val prefs = getSharedPreferences("prefs", MODE_PRIVATE)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 120, 40, 40) }
        box.addView(Button(this).apply {
            text = "1. Aktifkan keyboard"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        })
        box.addView(Button(this).apply {
            text = "2. Pilih keyboard"
            setOnClickListener { getSystemService(InputMethodManager::class.java).showInputMethodPicker() }
        })
        box.addView(Switch(this).apply {
            text = "Label Latin"
            isChecked = prefs.getBoolean("latin", true)
            setOnCheckedChangeListener { _, on -> prefs.edit().putBoolean("latin", on).apply() }
        })
        box.addView(EditText(this).apply { hint = "Coba ketik di sini" })
        setContentView(box)
    }
}
