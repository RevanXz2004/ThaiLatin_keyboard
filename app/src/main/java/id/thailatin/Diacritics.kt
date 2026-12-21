package id.thailatin
object Diacritics {
  private val map = mapOf('a' to "a à â á ä", 'e' to "e è ê é ë", 'i' to "i ì î í ï", 'o' to "o ò ô ó ö", 'u' to "u ù û ú ü")
  fun variants(label: String) = label.firstOrNull { it in map }?.let { map.getValue(it).split(" ") } ?: emptyList()
}
