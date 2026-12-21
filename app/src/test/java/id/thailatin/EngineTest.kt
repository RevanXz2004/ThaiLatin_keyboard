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
class UpdaterTest {
  @Test fun versions() {
    val c = id.thailatin.updater.VersionComparator
    assertTrue(c.isNewer("v1.1.0", "1.0.0")); assertTrue(c.isNewer("1.2.0", "1.1.0")); assertTrue(c.isNewer("v1.10.0", "1.9.0"))
    assertFalse(c.isNewer("1.2.0", "1.2.0")); assertFalse(c.isNewer("1.1.0", "1.2.0"))
  }
  @Test fun parse() {
    val r = id.thailatin.updater.GitHubReleaseChecker.parse("""{"tag_name":"v1.1.0","body":null,"assets":[{"name":"a.apk"}]}""")!!
    assertTrue(r.hasApk); assertNull(id.thailatin.updater.GitHubReleaseChecker.parse("{rusak"))
  }
  @Test fun nextWord() {
    val p = Predictor(listOf(Word("ครับ", "khrap", ""), Word("ค่ะ", "kha", "")))
    p.seq["ไม่\tค่ะ"] = 3
    assertEquals("ค่ะ", p.suggest("ไม่ ", "ไม่")[0].second.thai)
  }
}
