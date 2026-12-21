package id.thailatin
object Layout {
  private fun r(s: String) = s.split(" ")
  val normal = listOf(r("ๅ / - ภ ถ ุ ึ ค ต จ ข ช"), r("ๆ ไ ำ พ ะ ั ี ร น ย บ ล"),
    r("ฟ ห ก ด เ ้ ่ า ส ว ง ฃ"), r("⇧ ผ ป แ อ ิ ื ท ม ใ ฝ ⌫"))
  val shift = listOf(r("+ ๑ ๒ ๓ ๔ ู ฿ ๕ ๖ ๗ ๘ ๙"), r("๐ \" ฎ ฑ ธ ํ ๊ ณ ฯ ญ ฐ ,"),
    r("ฤ ฆ ฏ โ ฌ ็ ๋ ษ ศ ซ . ฅ"), r("⇧ ( ) ฉ ฮ ฺ ์ ? ฒ ฬ ฦ ⌫"))
  val symbols = listOf(r("1 2 3 4 5 6 7 8 9 0"), r("@ # ฿ _ & - + ( ) /"), r("* \" ' : ; ! ? % = ⌫"))
  private val nums = r("1 2 3 4 5 6 7 8 9 0")
  val qNormal = listOf(nums, r("q w e r t y u i o p"), r("a s d f g h j k l"), r("⇧ z x c v b n m ⌫"))
  val qShift = listOf(nums, r("Q W E R T Y U I O P"), r("A S D F G H J K L"), r("⇧ Z X C V B N M ⌫"))
  val bottom = r("?123 😊 📋 , 🌐 ␣ . ⏎")
  private val labels = "กk ขkh ฃkh คkh ฅkh ฆkh งng จch ฉch ชch ซs ฌch ญy ฎd ฏt ฐth ฑth ฒth ณn ดd ตt ถth ทth ธth นn บb ปp ผph ฝf พph ฟf ภph มm ยy รr ลl วw ศs ษs สs หh ฬl อo ฮh ะa ัa าa ำam ิi ีi ึue ืue ุu ูu เe แae โo ใai ไai"
  val latin = labels.split(" ").associate { it.take(1) to it.drop(1) }
}
