package org.thailatin

/** RTGS tingkat suku kata (aturan dasar + kamus pengecualian). Tanpa dependensi Android. */
object Romanizer {
    private val exceptions = mapOf("สวัสดี" to "sawatdi", "ตลาด" to "talat", "ขนม" to "khanom")
    private const val C = "[ก-ฮ]"
    private const val V = "[ะัาำิีึืุู็]"
    private val syllable = Regex(
        "([เแโไใ])?($C)([รล](?=$C|$V)|ว(?=$V))?" +
        "(ียะ?|ือะ?|ัว|าะ|[ะัาำิีึืุู็]|อ(?!$V)|ว(?=$C(?!$V)))?" +
        "($C(?!$V))?")

    private fun initial(c: Char) = if (c == 'อ') "" else Layout.label(c)
    private fun final(c: Char) = when (c) {
        in "กขคฆ" -> "k"
        in "จชซฌฎฏฐฑฒดตถทธศษส" -> "t"
        in "บปพฟภ" -> "p"
        in "ญณนรลฬ" -> "n"
        'ง' -> "ng"; 'ม' -> "m"; 'ย' -> "i"; 'ว' -> "o"
        else -> Layout.label(c)
    }

    fun romanize(text: String): String {
        exceptions[text]?.let { return it }
        // buang konsonan bisu (+ ์) lalu tanda nada: RTGS tidak menandai nada
        val s = text.replace(Regex("$C[ิุ]?์"), "").replace(Regex("[่้๊๋]"), "")
        val out = StringBuilder()
        var i = 0
        while (i < s.length) {
            val m = syllable.matchAt(s, i)
            if (m == null) { out.append(s[i++]); continue }
            val (lead, c1, c2, vowel, coda) = m.destructured
            var end = coda
            var next = m.range.last + 1
            // vokal tanpa konsonan akhir: kembalikan ke suku berikutnya
            if (end.isNotEmpty() && (vowel == "ะ" || vowel == "ำ" || lead == "ไ" || lead == "ใ")) {
                end = ""; next--
            }
            val v = when (lead) {
                "เ" -> when (vowel) {
                    "ีย", "ียะ" -> "ia"; "ือ", "ือะ" -> "uea"; "า" -> "ao"
                    "าะ" -> "o"; "อ", "ิ" -> "oe"; else -> "e"
                }
                "แ" -> "ae"; "โ" -> "o"; "ไ", "ใ" -> "ai"
                else -> when (vowel) {
                    "ะ", "ั", "า" -> "a"; "ำ" -> "am"; "ิ", "ี" -> "i"; "ึ", "ื" -> "ue"
                    "ุ", "ู" -> "u"; "าะ", "อ", "็" -> "o"; "ัว", "ว" -> "ua"
                    "ือ" -> "ue"; "ียะ", "ีย" -> "ia"
                    else -> if (end.isEmpty()) "a" else "o"
                }
            }
            out.append(initial(c1[0]))
            if (c2.isNotEmpty()) out.append(initial(c2[0]))
            out.append(v)
            if (end.isNotEmpty()) out.append(final(end[0]))
            i = next
        }
        return out.toString()
    }
}
