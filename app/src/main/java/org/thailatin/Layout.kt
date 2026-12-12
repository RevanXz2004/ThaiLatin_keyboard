package org.thailatin

/** Layout Kedmanee: tiap karakter = satu tombol. */
object Layout {
    val normal = listOf("ๅ/-ภถุึคตจขช", "ๆไำพะัีรนยบล", "ฟหกดเ้่าสวง", "ผปแอิืทมใฝ")
    val shift = listOf("+๑๒๓๔ู฿๕๖๗๘๙", "๐\"ฎฑธํ๊ณฯญฐ,", "ฤฆฏโฌ็๋ษศซ.", "()ฉฮฺ์?ฒฬฦ")

    private val labels: Map<Char, String> = buildMap {
        fun add(chars: String, latin: String) = chars.forEach { put(it, latin) }
        add("ก", "k"); add("ขฃคฅฆ", "kh"); add("ง", "ng"); add("จ", "ch"); add("ฉชฌ", "ch")
        add("ซศษส", "s"); add("ญย", "y"); add("ฎด", "d"); add("ฏต", "t"); add("ฐฑฒถทธ", "th")
        add("ณน", "n"); add("บ", "b"); add("ป", "p"); add("ผพภ", "ph"); add("ฝฟ", "f")
        add("ม", "m"); add("ร", "r"); add("ลฬ", "l"); add("ว", "w"); add("หฮ", "h"); add("อ", "o")
        add("ะัาๅ", "a"); add("ำ", "am"); add("ิี", "i"); add("ึื", "ue"); add("ุู", "u")
        add("เ", "e"); add("แ", "ae"); add("โ", "o"); add("ไใ", "ai"); add("ฤ", "rue"); add("ฦ", "lue")
    }
    fun label(c: Char) = labels[c].orEmpty()
}
