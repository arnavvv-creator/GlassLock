package dev.pranav.applock.core.utils

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import dev.pranav.applock.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val versionName: String,
    val apkDownloadUrl: String,
    val releaseNotes: String
)

data class ReleaseLogEntry(
    val version: String,
    val notes: String
)

object UpdateChecker {
    private const val GITHUB_RELEASES_API =
        "https://api.github.com/repos/arnavvv-creator/GlassLock/releases/latest"
    private const val GITHUB_RELEASES_LIST_API =
        "https://api.github.com/repos/arnavvv-creator/GlassLock/releases?per_page=8"

    val localChangelog = listOf(
        ReleaseLogEntry(
            version = "v1.0.6",
            notes = "• Added subtle Made by Arnav footer in Settings"
        ),
        ReleaseLogEntry(
            version = "v1.0.5",
            notes = "• Fixed passcode dot count reading hashed password length (now stores & displays your exact PIN length: 4 dots for 4-digit PIN, 7 dots for 7-digit PIN)"
        ),
        ReleaseLogEntry(
            version = "v1.0.4",
            notes = "• Fixed passcode dots & input limit to match your exact PIN length (4-digit PIN caps at 4 digits and immediately checks & shows wrong-PIN error)\n• Added true frosted glass transparency & ambient depth across all 3 UI themes (Smoked, iOS Dark, iOS Light)\n• Disabled HTTP caching for faster New Build Live update checks"
        ),
        ReleaseLogEntry(
            version = "v1.0.3",
            notes = "• iOS Liquid Glass UI (Dark Mode & Light Mode) with circular frosted keypad, ABC sub-labels, mesh backdrop & Apple green toggles\n• 5 Accent Colors + Pure AMOLED Black toggle\n• 30s wrong-PIN cooldown (anti-brute force)\n• Category filter chips (Finance, Social, Shopping)\n• Quick Re-Lock All button & Update Log in Settings\n• Battery optimizations across Accessibility, Usage Stats & Shizuku"
        ),
        ReleaseLogEntry(
            version = "v2.5.4",
            notes = "• Show only launchable user apps by default in Select Apps"
        ),
        ReleaseLogEntry(
            version = "v2.5.3",
            notes = "• Fixed Vault adaptive icon & Samsung compatibility (targetSdk 35 + V1/V2/V3 signing)"
        ),
        ReleaseLogEntry(
            version = "v2.5.2",
            notes = "• Automatic app relaunch after in-place update"
        ),
        ReleaseLogEntry(
            version = "v2.5.1",
            notes = "• Initial GlassLock release with Smoked Acrylic UI & in-app GitHub updater"
        )
    )

    suspend fun checkForUpdate(): AppUpdateInfo? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(GITHUB_RELEASES_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                useCaches = false
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "GlassLock-Android")
            }

            if (conn.responseCode != HttpURLConnection.HTTP_OK) return@withContext null

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tagName = json.optString("tag_name", "").removePrefix("v").trim()
            if (tagName.isBlank()) return@withContext null

            if (!isNewerVersion(tagName, BuildConfig.VERSION_NAME)) {
                return@withContext null
            }

            val assets = json.optJSONArray("assets") ?: return@withContext null
            var apkUrl: String? = null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url", "")
                    break
                }
            }

            if (apkUrl.isNullOrBlank()) return@withContext null

            val rawBody = json.optString("body", "").trim()
            val notes = if (rawBody.isNotBlank()) rawBody.take(1500) else "Bug fixes and improvements."

            AppUpdateInfo(
                versionName = tagName,
                apkDownloadUrl = apkUrl,
                releaseNotes = notes
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchReleaseLogs(): List<ReleaseLogEntry> = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(GITHUB_RELEASES_LIST_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                useCaches = false
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "GlassLock-Android")
            }

            if (conn.responseCode != HttpURLConnection.HTTP_OK) return@withContext localChangelog

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONArray(body)
            val entries = mutableListOf<ReleaseLogEntry>()
            for (i in 0 until arr.length()) {
                val item = arr.getJSONObject(i)
                val tag = item.optString("tag_name", "").ifBlank { continue }
                val notes = item.optString("body", "").trim().ifBlank { "Release $tag" }
                entries.add(ReleaseLogEntry(version = tag, notes = notes))
            }
            if (entries.isEmpty()) localChangelog else entries
        } catch (_: Exception) {
            localChangelog
        }
    }

    suspend fun downloadAndInstallApk(
        context: Context,
        apkUrl: String,
        onError: (String) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                withContext(Dispatchers.Main) {
                    val permIntent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        "package:${context.packageName}".toUri()
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(permIntent)
                }
                return@withContext
            }

            val apkFile = File(context.cacheDir, "glasslock_update.apk")
            if (apkFile.exists()) apkFile.delete()

            val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 10000
                readTimeout = 30000
                setRequestProperty("User-Agent", "GlassLock-Android")
            }

            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                withContext(Dispatchers.Main) {
                    onError("Download failed (HTTP ${conn.responseCode})")
                }
                return@withContext
            }

            conn.inputStream.use { input ->
                apkFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )

            withContext(Dispatchers.Main) {
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(installIntent)
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                onError(e.message ?: "Failed to download update")
            }
        }
    }

    internal fun isNewerVersion(remote: String, local: String): Boolean {
        val remoteParts = remote.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val localParts = local.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }
}
