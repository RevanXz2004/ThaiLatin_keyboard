package id.thailatin
import org.junit.Assert.*
import org.junit.Test
class EngineTest {
  @Test fun syllables() {
    mapOf("ฉัน" to "chan", "กา" to "ka", "บ้าน" to "ban", "เรียน" to "rian", "ไป" to "pai", "คน" to "khon", "ครับ" to "khrap", "เมือง" to "mueang")
      .forEach { (t, r) -> assertEquals(t, r, Romanizer.romanize(t)) }
  }
  @Test fun predict() {
    val p = Predictor(listOf(Word("ครับ", "khrap", "")))
    assertEquals(2, p.suggest("คร", null)[0].first)
    assertTrue(p.oneEdit("ครัป", "ครับ"))
  }
}
