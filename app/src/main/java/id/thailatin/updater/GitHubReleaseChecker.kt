package id.thailatin.updater
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitHubRelease(val tag: String, val name: String, val body: String, val url: String, val published: String, val hasApk: Boolean)

object GitHubReleaseChecker {
  const val PAGE = "https://github.com/RevanXz2004/ThaiLatin_keyboard/releases"
  private const val API = "https://api.github.com/repos/RevanXz2004/ThaiLatin_keyboard/releases/latest"
  fun parse(json: String): GitHubRelease? = try {
    val o = JSONObject(json); val a = o.optJSONArray("assets")
    GitHubRelease(o.getString("tag_name"), o.optString("name"), o.optString("body"), o.optString("html_url", PAGE),
      o.optString("published_at"), (0 until (a?.length() ?: 0)).any { a!!.getJSONObject(it).optString("name").endsWith(".apk") })
  } catch (e: Exception) { null }
  /** Blocking; panggil dari thread background. null jika gagal apa pun (offline, HTTP error, rate limit, JSON rusak). */
  fun fetch(): GitHubRelease? = try {
    val c = URL(API).openConnection() as HttpURLConnection
    c.connectTimeout = 8000; c.readTimeout = 8000; c.setRequestProperty("Accept", "application/vnd.github+json")
    try { if (c.responseCode == 200) parse(c.inputStream.bufferedReader().readText()) else null } finally { c.disconnect() }
  } catch (e: Exception) { null }
}
