package id.thailatin
data class Word(val thai: String, val rtgs: String, val casual: String)
class Predictor(val words: List<Word>, val learned: MutableMap<String, Int> = mutableMapOf()) {
  /** return: pasangan (jumlah karakter yang diganti, kata) */
  fun suggest(before: String, prev: String?): List<Pair<Int, Word>> {
    val run = before.takeLastWhile { it in '\u0E01'..'\u0E5B' }
    fun score(w: Word) = (learned[w.thai] ?: 0) * 10 + (learned["$prev>${w.thai}"] ?: 0) * 100
    for (i in run.indices) {
      val tail = run.substring(i)
      val hits = words.filter { it.thai.startsWith(tail) }
      if (hits.isNotEmpty()) return hits.sortedByDescending(::score).take(3).map { tail.length to it }
    }
    // koreksi: beda satu huruf, hanya disarankan, tidak mengganti otomatis
    val fix = words.filter { run.length > 2 && oneEdit(run, it.thai) }
    if (fix.isNotEmpty()) return fix.take(3).map { run.length to it }
    return words.sortedByDescending(::score).take(3).map { 0 to it }
  }
  fun oneEdit(a: String, b: String): Boolean {
    if (a == b || kotlin.math.abs(a.length - b.length) > 1) return false
    val p = a.commonPrefixWith(b).length
    val x = a.drop(p); val y = b.drop(p)
    return x.drop(1) == y.drop(1) || x.drop(1) == y || x == y.drop(1)
  }
}
