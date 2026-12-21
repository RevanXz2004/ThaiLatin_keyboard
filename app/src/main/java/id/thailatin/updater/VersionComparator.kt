package id.thailatin.updater
object VersionComparator {
  private fun parts(v: String) = Regex("\\d+").findAll(v.trim().removePrefix("v").removePrefix("V").substringBefore('-')).map { it.value.toLong() }.toList()
  fun isNewer(remote: String, local: String): Boolean {
    val a = parts(remote); val b = parts(local)
    for (i in 0 until maxOf(a.size, b.size)) { val x = a.getOrElse(i) { 0 }; val y = b.getOrElse(i) { 0 }; if (x != y) return x > y }
    return false
  }
}
