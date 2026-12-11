package id.thailatin
/** RTGS sederhana berbasis suku kata. Kata dengan vokal tersembunyi ditangani kamus. */
object Romanizer {
  private const val C = "[ก-ฮ]"
  private const val ON = "(หนฺ|ห[งญนมยรลว](?=[ะ-ูเ-ไ่-๋]|.)|[กขคตปพผบ][รลว](?=[ะาิ-ูั่-๋อ])|$C)"
  private const val FIN = "($C(?![ะาำิ-ูั่-๋]))?"
  // pola (○ = konsonan awal) ke bunyi vokal
  private val rules = listOf("เ○ียะ" to "ia", "เ○ีย" to "ia", "เ○ือ" to "uea", "เ○าะ" to "o", "เ○า" to "ao",
    "เ○อะ" to "oe", "เ○อ" to "oe", "เ○ิ" to "oe", "เ○ะ" to "e", "เ○็" to "e", "เ○" to "e", "แ○ะ" to "ae", "แ○็" to "ae", "แ○" to "ae",
    "โ○ะ" to "o", "โ○" to "o", "ใ○" to "ai", "ไ○" to "ai", "○ัว" to "ua", "○ั" to "a", "○ะ" to "a", "○า" to "a", "○ำ" to "am",
    "○ิ" to "i", "○ี" to "i", "○ึ" to "ue", "○ือ" to "ue", "○ื" to "ue", "○ุ" to "u", "○ู" to "u", "○็อ" to "o", "○อ" to "o")
    .map { (p, v) -> Regex("^" + p.replace("○", ON) + FIN) to v }
  private fun initial(s: String): String {
    val t = if (s.length == 2 && s[0] == 'ห') s.drop(1) else s
    return t.map { if (it == 'อ') "" else Layout.latin[it.toString()] ?: "" }.joinToString("")
  }
  private fun final(c: Char) = when (c) {
    in "กขคฆ" -> "k"; in "จชซฌฎฏฐฑฒดตถทธศษส" -> "t"; in "บปพฟภ" -> "p"
    in "ญณนรลฬ" -> "n"; 'ง' -> "ng"; 'ม' -> "m"; 'ย' -> "i"; 'ว' -> "o"; else -> "" }
  fun romanize(text: String): String {
    var s = text.replace(Regex(".์|[่-๋]"), "")
    val out = StringBuilder()
    while (s.isNotEmpty()) {
      val hit = rules.firstNotNullOfOrNull { (re, v) -> re.find(s)?.let { it to v } }
      if (hit != null) {
        val (m, v) = hit
        out.append(initial(m.groupValues[1])).append(v).append(m.groupValues[2].firstOrNull()?.let { final(it) } ?: "")
        s = s.substring(m.value.length)
      } else if (s.length >= 2 && s[0] in 'ก'..'ฮ' && s[1] in 'ก'..'ฮ') {
        out.append(initial(s.take(1))).append('o').append(final(s[1])); s = s.drop(2)
      } else { out.append(Layout.latin[s.take(1)] ?: s.take(1)); s = s.drop(1) }
    }
    return out.toString()
  }
}
