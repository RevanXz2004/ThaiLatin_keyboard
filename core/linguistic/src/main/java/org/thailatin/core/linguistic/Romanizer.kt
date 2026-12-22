package org.thailatin.core.linguistic

interface Romanizer {
    fun transliterate(thaiText: String): String
}

class DefaultRomanizer : Romanizer {
    private val map = mapOf(
        "ก" to "k", "ข" to "kh", "ค" to "kh", "ฆ" to "kh", "ง" to "ng",
        "จ" to "c", "ฉ" to "ch", "ช" to "ch", "ซ" to "s", "ฌ" to "ch",
        "ญ" to "y", "ฎ" to "d", "ฏ" to "t", "ฐ" to "th", "ฑ" to "th",
        "ฒ" to "th", "ณ" to "n", "ด" to "d", "ต" to "t", "ถ" to "th",
        "ท" to "th", "ธ" to "th", "น" to "n", "บ" to "b", "ป" to "p",
        "ผ" to "ph", "ฝ" to "f", "พ" to "ph", "ฟ" to "f", "ภ" to "ph",
        "ม" to "m", "ย" to "y", "ร" to "r", "ล" to "l", "ว" to "w",
        "ศ" to "s", "ษ" to "s", "ส" to "s", "ห" to "h", "ฬ" to "l", "อ" to "o", "ฮ" to "h",
        "ะ" to "a", "า" to "aa", "ิ" to "i", "ี" to "ii", "ึ" to "ue", "ื" to "uue",
        "ุ" to "u", "ู" to "uu", "เ" to "e", "แ" to "ae", "โ" to "o", "ใ" to "ai", "ไ" to "ai"
    )
    
    override fun transliterate(thaiText: String): String {
        return thaiText.map { map[it.toString()] ?: it.toString() }.joinToString("")
    }
}
