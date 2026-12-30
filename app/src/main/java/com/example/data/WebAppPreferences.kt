package com.example.data

import android.content.Context
import com.example.config.WebAppConfig

data class StoredWebAppSettings(
  val url: String = WebAppConfig.DEFAULT_WEB_APP_URL,
  val showToolbar: Boolean = true,
  val desktopMode: Boolean = false,
  val zoomEnabled: Boolean = true,
)

class WebAppPreferences(context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun load(): StoredWebAppSettings {
    val savedUrl = prefs.getString(KEY_URL, null)
    val safeUrl = savedUrl?.let { WebAppConfig.validateHttpsUrl(it) } ?: WebAppConfig.DEFAULT_WEB_APP_URL
    return StoredWebAppSettings(
      url = safeUrl,
      showToolbar = prefs.getBoolean(KEY_SHOW_TOOLBAR, true),
      desktopMode = prefs.getBoolean(KEY_DESKTOP_MODE, false),
      zoomEnabled = prefs.getBoolean(KEY_ZOOM_ENABLED, true),
    )
  }

  fun saveUrl(url: String) {
    prefs.edit().putString(KEY_URL, url).apply()
  }

  fun resetUrl() {
    prefs.edit().remove(KEY_URL).apply()
  }

  fun saveShowToolbar(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_SHOW_TOOLBAR, enabled).apply()
  }

  fun saveDesktopMode(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_DESKTOP_MODE, enabled).apply()
  }

  fun saveZoomEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_ZOOM_ENABLED, enabled).apply()
  }

  private companion object {
    const val PREFS_NAME = "script_webview_prefs"
    const val KEY_URL = "target_url"
    const val KEY_SHOW_TOOLBAR = "show_toolbar"
    const val KEY_DESKTOP_MODE = "desktop_mode"
    const val KEY_ZOOM_ENABLED = "zoom_enabled"
  }
}
