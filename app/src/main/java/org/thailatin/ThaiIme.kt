package org.thailatin

import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.*
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class ThaiIme : InputMethodService() {
    private var shifted = false
    private var secret = false
    private var strip: TextView? = null
    private val handler = Handler(Looper.getMainLooper())

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreateInputView(): View = build()

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        val cls = info.inputType and InputType.TYPE_MASK_CLASS
        val v = info.inputType and InputType.TYPE_MASK_VARIATION
        secret = (cls == InputType.TYPE_CLASS_TEXT && (v == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            v == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD || v == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) ||
            (cls == InputType.TYPE_CLASS_NUMBER && v == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
        shifted = false
        setInputView(build())
        refresh()
    }

    override fun onUpdateSelection(a: Int, b: Int, c: Int, d: Int, e: Int, f: Int) {
        super.onUpdateSelection(a, b, c, d, e, f); refresh()
    }

    private fun refresh() {
        val before = if (secret) "" else currentInputConnection?.getTextBeforeCursor(40, 0)?.toString().orEmpty()
        val word = before.takeLastWhile { it in '\u0E01'..'\u0E4E' }
        strip?.text = if (word.isEmpty()) "" else "$word — ${Romanizer.romanize(word)}"
    }

    private fun build(): View {
        val latin = getSharedPreferences("prefs", MODE_PRIVATE).getBoolean("latin", true)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#F1EEF9"))
            setPadding(dp(3), 0, dp(3), dp(6))
        }
        strip = TextView(this).apply { textSize = 16f; gravity = Gravity.CENTER; setTextColor(Color.DKGRAY) }
        root.addView(strip, LinearLayout.LayoutParams(-1, dp(40)))
        fun row() = LinearLayout(this).also { root.addView(it, LinearLayout.LayoutParams(-1, dp(50))) }
        fun LinearLayout.key(main: String, sub: String = "", w: Float = 1f, fn: Boolean = false,
                             repeat: Boolean = false, act: () -> Unit) =
            addView(Key(context, main, sub, fn, repeat, act), LinearLayout.LayoutParams(0, -1, w))

        val rows = if (shifted) Layout.shift else Layout.normal
        rows.forEachIndexed { n, chars ->
            val r = row()
            if (n == 3) r.key("⇧", w = 1.5f, fn = true) { shifted = !shifted; setInputView(build()); refresh() }
            chars.forEach { c ->
                // tanda gabung ditampilkan di atas lingkaran titik
                val show = if (c in "ัิีึืฺุู็่้๊๋์ํ") "◌$c" else "$c"
                r.key(show, if (latin) Layout.label(c) else "") { type("$c") }
            }
            if (n == 3) r.key("⌫", w = 1.5f, fn = true, repeat = true) {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
            }
        }
        row().apply {
            key("ฃ", if (latin) "kh" else "") { type(if (shifted) "ฅ" else "ฃ") }
            key("🌐", fn = true) { if (!switchToPreviousInputMethod()) switchToNextInputMethod(false) }
            key("ไทย", w = 5f) { type(" ") }
            key(".") { type(".") }
            key("⏎", w = 1.8f, fn = true) {
                if (!sendDefaultEditorAction(true)) sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
        }
        return root
    }

    private fun type(s: String) {
        currentInputConnection?.commitText(s, 1)
        if (shifted) { shifted = false; setInputView(build()) }
        refresh()
    }

    private inner class Key(ctx: Context, val main: String, val sub: String, fn: Boolean,
                            val repeat: Boolean, val act: () -> Unit) : View(ctx) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        private val again = object : Runnable {
            override fun run() { act(); handler.postDelayed(this, 60) }
        }
        init {
            val bg = GradientDrawable().apply {
                setColor(Color.parseColor(if (fn) "#D3E3FD" else "#FFFFFF")); cornerRadius = dp(7).toFloat()
            }
            background = android.graphics.drawable.InsetDrawable(bg, dp(2), dp(3), dp(2), dp(3))
        }
        override fun onDraw(c: Canvas) {
            paint.color = Color.BLACK; paint.textSize = dp(20).toFloat()
            c.drawText(main, width / 2f, height * 0.55f, paint)
            paint.color = Color.GRAY; paint.textSize = dp(10).toFloat()
            c.drawText(sub, width / 2f, height * 0.85f, paint)
        }
        override fun onTouchEvent(e: MotionEvent): Boolean {
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    alpha = 0.5f
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    if (repeat) { act(); handler.postDelayed(again, 400) }
                }
                MotionEvent.ACTION_UP -> { alpha = 1f; handler.removeCallbacks(again); if (!repeat) act() }
                MotionEvent.ACTION_CANCEL -> { alpha = 1f; handler.removeCallbacks(again) }
            }
            return true
        }
        override fun onDetachedFromWindow() { handler.removeCallbacks(again); super.onDetachedFromWindow() }
    }
}
