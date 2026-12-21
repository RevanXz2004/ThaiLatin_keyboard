package id.thailatin.updater
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import kotlin.concurrent.thread

object UpdateManager {
  private var shown = false
  fun check(a: Activity) {
    if (shown) return
    val prefs = a.getSharedPreferences("update", 0)
    thread {
      val r = GitHubReleaseChecker.fetch() ?: return@thread
      val local = try { a.packageManager.getPackageInfo(a.packageName, 0).versionName ?: "0" } catch (e: Exception) { return@thread }
      if (!r.hasApk || !VersionComparator.isNewer(r.tag, local) || prefs.getString("hidden", null) == r.tag) return@thread
      a.runOnUiThread { show(a, r, prefs) }
    }
  }
  private fun show(a: Activity, r: GitHubRelease, prefs: android.content.SharedPreferences) {
    if (shown || a.isFinishing || a.isDestroyed) return
    shown = true
    val log = r.body.ifBlank { "(tanpa changelog)" }.take(800)
    AlertDialog.Builder(a).setTitle("Update tersedia!")
      .setMessage("Versi terbaru ThaiLatin_keyboard sudah tersedia.\n\nLatest Version: ${r.tag}\n\nWhat's New:\n$log")
      .setPositiveButton("Update") { _, _ ->
        val u = if (r.url.startsWith(GitHubReleaseChecker.PAGE.substringBefore("/releases"))) r.url else GitHubReleaseChecker.PAGE
        a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u)))
      }
      .setNegativeButton("Hide") { _, _ -> prefs.edit().putString("hidden", r.tag).apply() }.show()
  }
}
