package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import com.example.config.WebAppConfig
import com.example.data.WebAppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class WebAppErrorType {
  OFFLINE,
  SSL,
  RENDERER_CRASH,
  GENERIC,
}

data class WebAppError(
  val type: WebAppErrorType,
  val detail: String? = null,
)

data class WebAppUiState(
  val configuredUrl: String = WebAppConfig.DEFAULT_WEB_APP_URL,
  val currentUrl: String = WebAppConfig.DEFAULT_WEB_APP_URL,
  val pageTitle: String = "",
  val isLoading: Boolean = true,
  val hasCompletedFirstLoad: Boolean = false,
  val progress: Int = 0,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val error: WebAppError? = null,
  val showAuthBanner: Boolean = false,
  val showToolbar: Boolean = true,
  val desktopMode: Boolean = false,
  val zoomEnabled: Boolean = true,
  val isSettingsOpen: Boolean = false,
  val reloadToken: Int = 0,
  val navigateHomeToken: Int = 0,
  val clearCacheToken: Int = 0,
  val webViewInstanceId: Int = 0,
  val useSoftwareLayerFallback: Boolean = false,
  val showRecoveredNoticeToken: Int = 0,
) {
  val isUsingCustomUrl: Boolean
    get() = configuredUrl != WebAppConfig.DEFAULT_WEB_APP_URL
}

class WebAppViewModel(application: Application) : AndroidViewModel(application) {
  private val preferences = WebAppPreferences(application.applicationContext)
  private var lastRendererCrashElapsedMs: Long = 0L
  private var recentRendererCrashCount: Int = 0

  private val _uiState = MutableStateFlow(
    preferences.load().let { stored ->
      WebAppUiState(
        configuredUrl = stored.url,
        currentUrl = stored.url,
        showToolbar = stored.showToolbar,
        desktopMode = stored.desktopMode,
        zoomEnabled = stored.zoomEnabled,
      )
    },
  )
  val uiState: StateFlow<WebAppUiState> = _uiState.asStateFlow()

  fun onPageStarted(url: String?) {
    val authDetected = WebAppConfig.isGoogleSignInUrl(url)
    _uiState.update { state ->
      state.copy(
        currentUrl = url ?: state.currentUrl,
        isLoading = true,
        error = null,
        showAuthBanner = authDetected,
      )
    }
  }

  fun onPageFinished(url: String?, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
    val authDetected = WebAppConfig.isGoogleSignInUrl(url)
    val sanitizedTitle = title?.trim()?.takeUnless {
      it.isEmpty() || it.startsWith("http://") || it.startsWith("https://")
    }
    _uiState.update { state ->
      state.copy(
        currentUrl = url ?: state.currentUrl,
        pageTitle = sanitizedTitle ?: state.pageTitle,
        isLoading = false,
        hasCompletedFirstLoad = true,
        progress = 100,
        canGoBack = canGoBack,
        canGoForward = canGoForward,
        showAuthBanner = authDetected,
      )
    }
  }

  fun onProgressChanged(progress: Int) {
    _uiState.update { state ->
      state.copy(
        progress = progress.coerceIn(0, 100),
        isLoading = progress < 100,
        hasCompletedFirstLoad = state.hasCompletedFirstLoad || progress >= 85,
      )
    }
  }

  fun onTitleChanged(title: String?) {
    val sanitized = title?.trim()?.takeUnless {
      it.isEmpty() || it.startsWith("http://") || it.startsWith("https://")
    } ?: return
    _uiState.update { it.copy(pageTitle = sanitized) }
  }

  fun onHistoryChanged(canGoBack: Boolean, canGoForward: Boolean) {
    _uiState.update { it.copy(canGoBack = canGoBack, canGoForward = canGoForward) }
  }

  fun onMainFrameError(type: WebAppErrorType, detail: String?) {
    _uiState.update { state ->
      state.copy(
        isLoading = false,
        hasCompletedFirstLoad = true,
        error = WebAppError(type = type, detail = detail),
      )
    }
  }

  /**
   * Handles Chromium WebView renderer process crashes or kills gracefully so the host app
   * stays alive. Recreates the WebView once automatically using a software layer fallback;
   * if crashes repeat rapidly, presents the recovery screen instead of looping.
   */
  fun onRenderProcessGone(didCrash: Boolean) {
    val now = SystemClock.elapsedRealtime()
    if (now - lastRendererCrashElapsedMs < CRASH_WINDOW_MS) {
      recentRendererCrashCount += 1
    } else {
      recentRendererCrashCount = 1
    }
    lastRendererCrashElapsedMs = now

    if (recentRendererCrashCount <= 1) {
      _uiState.update { state ->
        state.copy(
          isLoading = true,
          error = null,
          canGoBack = false,
          canGoForward = false,
          webViewInstanceId = state.webViewInstanceId + 1,
          useSoftwareLayerFallback = true,
          showRecoveredNoticeToken = state.showRecoveredNoticeToken + 1,
        )
      }
    } else {
      val reason = if (didCrash) "Renderer crashed" else "Renderer terminated by system"
      _uiState.update { state ->
        state.copy(
          isLoading = false,
          hasCompletedFirstLoad = true,
          canGoBack = false,
          canGoForward = false,
          error = WebAppError(type = WebAppErrorType.RENDERER_CRASH, detail = reason),
        )
      }
    }
  }

  fun onAuthDetected() {
    _uiState.update { it.copy(showAuthBanner = true, isLoading = false, hasCompletedFirstLoad = true) }
  }

  fun dismissAuthBanner() {
    _uiState.update { it.copy(showAuthBanner = false) }
  }

  fun openSettings() {
    _uiState.update { it.copy(isSettingsOpen = true) }
  }

  fun closeSettings() {
    _uiState.update { it.copy(isSettingsOpen = false) }
  }

  fun setShowToolbar(enabled: Boolean) {
    preferences.saveShowToolbar(enabled)
    _uiState.update { it.copy(showToolbar = enabled) }
  }

  fun setDesktopMode(enabled: Boolean) {
    preferences.saveDesktopMode(enabled)
    _uiState.update { it.copy(desktopMode = enabled, reloadToken = it.reloadToken + 1) }
  }

  fun setZoomEnabled(enabled: Boolean) {
    preferences.saveZoomEnabled(enabled)
    _uiState.update { it.copy(zoomEnabled = enabled) }
  }

  fun updateConfiguredUrl(rawUrl: String): Boolean {
    val validated = WebAppConfig.validateHttpsUrl(rawUrl) ?: return false
    preferences.saveUrl(validated)
    recentRendererCrashCount = 0
    _uiState.update { state ->
      state.copy(
        configuredUrl = validated,
        currentUrl = validated,
        pageTitle = "",
        error = null,
        showAuthBanner = false,
        isLoading = true,
        isSettingsOpen = false,
        navigateHomeToken = state.navigateHomeToken + 1,
      )
    }
    return true
  }

  fun resetToDefaultUrl() {
    preferences.resetUrl()
    recentRendererCrashCount = 0
    val defaultUrl = WebAppConfig.DEFAULT_WEB_APP_URL
    _uiState.update { state ->
      state.copy(
        configuredUrl = defaultUrl,
        currentUrl = defaultUrl,
        pageTitle = "",
        error = null,
        showAuthBanner = false,
        isLoading = true,
        navigateHomeToken = state.navigateHomeToken + 1,
      )
    }
  }

  fun requestReload() {
    val currentError = _uiState.value.error
    if (currentError?.type == WebAppErrorType.RENDERER_CRASH) {
      recentRendererCrashCount = 0
      _uiState.update { state ->
        state.copy(
          error = null,
          isLoading = true,
          canGoBack = false,
          canGoForward = false,
          useSoftwareLayerFallback = true,
          webViewInstanceId = state.webViewInstanceId + 1,
        )
      }
      return
    }
    _uiState.update { state ->
      state.copy(
        error = null,
        isLoading = true,
        reloadToken = state.reloadToken + 1,
      )
    }
  }

  fun requestHome() {
    _uiState.update { state ->
      state.copy(
        error = null,
        showAuthBanner = false,
        isLoading = true,
        navigateHomeToken = state.navigateHomeToken + 1,
      )
    }
  }

  fun requestClearCache() {
    _uiState.update { state ->
      state.copy(clearCacheToken = state.clearCacheToken + 1)
    }
  }

  private companion object {
    const val CRASH_WINDOW_MS = 15_000L
  }
}
