package id.thailatin
import android.content.Context
import android.database.sqlite.*

class PredictionDb(c: Context) : SQLiteOpenHelper(c, "pred.db", null, 1) {
  override fun onCreate(d: SQLiteDatabase) {
    d.execSQL("CREATE TABLE user_words(k TEXT PRIMARY KEY, lang TEXT, freq INTEGER, last_used INTEGER)")
    d.execSQL("CREATE TABLE word_sequences(k TEXT PRIMARY KEY, lang TEXT, freq INTEGER, last_used INTEGER)")
    d.execSQL("CREATE TABLE learned_phrases(k TEXT PRIMARY KEY, lang TEXT, freq INTEGER, last_used INTEGER)")
  }
  override fun onUpgrade(d: SQLiteDatabase, o: Int, n: Int) {}
  fun bump(table: String, key: String) {
    val d = writableDatabase; val now = System.currentTimeMillis()
    val lang = if (key.firstOrNull()?.code in 0x0E00..0x0E7F) "th" else "la"
    d.execSQL("INSERT OR IGNORE INTO $table VALUES(?,?,0,?)", arrayOf(key, lang, now))
    d.execSQL("UPDATE $table SET freq=freq+1,last_used=? WHERE k=?", arrayOf(now, key))
    prune(table)
  }
  private fun prune(t: String) { // batasi ukuran: buang 20% terjarang/terlama bila >4000 baris
    val d = writableDatabase
    if (android.database.DatabaseUtils.queryNumEntries(d, t) > 4000) d.execSQL("DELETE FROM $t WHERE k IN (SELECT k FROM $t ORDER BY freq, last_used LIMIT 800)")
  }
  fun load(table: String, into: MutableMap<String, Int>) {
    into.clear(); readableDatabase.rawQuery("SELECT k,freq FROM $table", null).use { while (it.moveToNext()) into[it.getString(0)] = it.getInt(1) }
  }
  fun clear(vararg tables: String) { tables.forEach { writableDatabase.execSQL("DELETE FROM $it") } }
}
