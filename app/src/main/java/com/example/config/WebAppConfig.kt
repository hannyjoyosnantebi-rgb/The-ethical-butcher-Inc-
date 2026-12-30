package com.example.config

import android.net.Uri
import java.util.Locale

/**
 * Single place to configure the target Google Apps Script web app URL.
 * Replace [DEFAULT_WEB_APP_URL] to point future APK builds at a different deployment.
 */
object WebAppConfig {
  const val DEFAULT_WEB_APP_URL =
    "https://script.google.com/macros/s/AKfycbwDAFKXRU24TwfPeNXDnTBdLXRgassuyhlUzRVaoK5G9zYhQkB5gBC_0PREQXd4soi3/exec"

  const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

  private val allowedHosts = setOf(
    "script.google.com",
    "script.googleusercontent.com",
    "docs.google.com",
    "drive.google.com",
  )

  private val allowedHostSuffixes = listOf(
    ".googleusercontent.com",
    ".gstatic.com",
    ".googleapis.com",
  )

  private val signInHosts = setOf(
    "accounts.google.com",
    "accounts.youtube.com",
  )

  /**
   * Validates user-entered URLs so only secure HTTPS web URLs are accepted.
   * Returns normalized URL string or null if invalid.
   */
  fun validateHttpsUrl(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val uri = Uri.parse(trimmed)
    val scheme = uri.scheme?.lowercase(Locale.ROOT)
    val host = uri.host?.lowercase(Locale.ROOT)
    if (scheme != "https" || host.isNullOrBlank()) return null
    return uri.toString()
  }

  /**
   * Detects Google OAuth sign-in redirects, which Google blocks inside embedded WebViews.
   */
  fun isGoogleSignInUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val host = Uri.parse(url).host?.lowercase(Locale.ROOT) ?: return false
    return host in signInHosts
  }

  /**
   * Returns true if the URL belongs to Google Apps Script's runtime or the configured host.
   * Other external URLs open in the user's browser or matching system app.
   */
  fun shouldLoadInsideWebView(uri: Uri, configuredUrl: String): Boolean {
    val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
    if (scheme != "https") return false
    val host = uri.host?.lowercase(Locale.ROOT) ?: return false
    if (host in allowedHosts) return true
    if (allowedHostSuffixes.any { host.endsWith(it) }) return true

    val configuredHost = Uri.parse(configuredUrl).host?.lowercase(Locale.ROOT)
    if (!configuredHost.isNullOrBlank()) {
      if (host == configuredHost || host.endsWith(".$configuredHost")) return true
    }
    return false
  }
}
