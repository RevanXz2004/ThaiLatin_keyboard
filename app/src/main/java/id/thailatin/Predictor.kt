package id.thailatin
data class Word(val thai: String, val rtgs: String, val casual: String)
data class Opts(val next: Boolean = true, val phrase: Boolean = true, val fix: Boolean = true)
class Predictor(val words: List<Word>) {
  val user = HashMap<String, Int>(); val seq = HashMap<String, Int>(); val phr = HashMap<String, Int>()
  val known = words.map { it.thai }.toSet()
  private val byThai = words.associateBy { it.thai }
  private var cache: List<String>? = null
  fun invalidate() { cache = null }
  fun load(db: PredictionDb) { cache = null; db.load("user_words", user); db.load("word_sequences", seq); db.load("learned_phrases", phr) }
  private fun w(t: String) = byThai[t] ?: Word(t, if (t[0].code in 0x0E00..0x0E7F) Romanizer.romanize(t) else "", "")
  private fun isTh(c: Char) = c in '\u0E01'..'\u0E5B'
  fun suggest(before: String, prev: String?, o: Opts = Opts()): List<Pair<Int, Word>> {
    val th = before.takeLastWhile(::isTh)
    val la = before.takeLastWhile { it in 'a'..'z' || it in 'A'..'Z' }.lowercase()
    fun sc(t: String) = (user[t] ?: 0) * 10 + (if (prev != null) (seq["$prev\t$t"] ?: 0) * 100 else 0) + (phr[t] ?: 0) * 5
    if (la.isNotEmpty()) {
      val own = user.keys.filter { it.isNotEmpty() && it[0].code < 128 && it.lowercase().startsWith(la) && it.length > la.length }.sortedByDescending(::sc).map { la.length to w(it) }
      val rom = words.filter { (it.casual.ifEmpty { it.rtgs }.ifEmpty { Romanizer.romanize(it.thai) }).startsWith(la) }.map { la.length to it }
      return (own + rom).take(3)
    }
    if (th.isNotEmpty()) {
      val all = cache ?: (words.map { it.thai } + user.keys.filter { it.isNotEmpty() && isTh(it[0]) } + phr.keys.filter { it.isNotEmpty() }).distinct().also { cache = it }
      val pool = if (o.phrase) all else all.filter { it !in phr }
      for (i in th.indices) {
        val tail = th.substring(i)
        val hits = pool.filter { it.startsWith(tail) && it != tail }
        if (hits.isNotEmpty()) return hits.sortedByDescending(::sc).take(3).map { tail.length to w(it) }
      }
      if (o.fix && th.length > 2) pool.filter { oneEdit(th, it) }.take(3).let { if (it.isNotEmpty()) return it.map { t -> th.length to w(t) } }
      return emptyList()
    }
    val nxt = if (o.next && prev != null) seq.filterKeys { it.startsWith("$prev\t") }.entries.sortedByDescending { it.value }.map { it.key.substringAfter('\t') } else emptyList()
    return (nxt + words.map { it.thai }.sortedByDescending(::sc)).distinct().take(3).map { 0 to w(it) }
  }
  fun oneEdit(a: String, b: String): Boolean {
    if (a == b || kotlin.math.abs(a.length - b.length) > 1) return false
    val p = a.commonPrefixWith(b).length; val x = a.drop(p); val y = b.drop(p)
    return x.drop(1) == y.drop(1) || x.drop(1) == y || x == y.drop(1)
  }
}
