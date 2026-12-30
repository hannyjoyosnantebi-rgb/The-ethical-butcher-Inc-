package com.example.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Environment
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.config.WebAppConfig
import com.example.ui.components.FullscreenControlPill
import com.example.ui.components.GoogleAuthWarningBanner
import com.example.ui.components.SettingsSheet
import com.example.ui.components.WebAppErrorOverlay
import com.example.ui.components.WebAppInitialLoadingOverlay
import com.example.ui.components.WebAppTopBar
import java.util.Locale
import kotlinx.coroutines.launch

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(
  viewModel: WebAppViewModel,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  val currentConfiguredUrl by rememberUpdatedState(uiState.configuredUrl)

  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
  var defaultUserAgent by remember { mutableStateOf<String?>(null) }

  fun showMessage(message: String) {
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  fun openExternalUri(uri: Uri) {
    try {
      val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
      showMessage(context.getString(R.string.msg_no_browser))
    } catch (_: SecurityException) {
      showMessage(context.getString(R.string.msg_no_browser))
    }
  }

  fun openInBrowser(url: String) {
    val safeUrl = WebAppConfig.validateHttpsUrl(url) ?: currentConfiguredUrl
    openExternalUri(Uri.parse(safeUrl))
  }

  fun copyToClipboard(url: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.app_name), url))
    showMessage(context.getString(R.string.msg_url_copied))
  }

  val fileChooserLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult(),
  ) { result ->
    val callback = pendingFileCallback
    pendingFileCallback = null
    if (callback == null) return@rememberLauncherForActivityResult

    val uris: Array<Uri>? = if (result.resultCode == Activity.RESULT_OK) {
      val data = result.data
      val clipData = data?.clipData
      when {
        clipData != null && clipData.itemCount > 0 ->
          Array(clipData.itemCount) { index -> clipData.getItemAt(index).uri }
        data?.data != null -> arrayOf(data.data!!)
        else -> WebChromeClient.FileChooserParams.parseResult(result.resultCode, data)
      }
    } else {
      null
    }
    callback.onReceiveValue(uris)
  }

  // Handle system back button through WebView navigation history first
  BackHandler(enabled = uiState.isSettingsOpen || uiState.canGoBack) {
    if (uiState.isSettingsOpen) {
      viewModel.closeSettings()
    } else {
      webViewRef?.goBack()
    }
  }

  // Keep WebView paused/resumed in sync with Activity lifecycle
  DisposableEffect(lifecycleOwner, webViewRef) {
    val observer = LifecycleEventObserver { _, event ->
      val wv = webViewRef ?: return@LifecycleEventObserver
      when (event) {
        Lifecycle.Event.ON_RESUME -> wv.onResume()
        Lifecycle.Event.ON_PAUSE -> {
          wv.onPause()
          CookieManager.getInstance().flush()
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  // Ensure pending file picker callback is cancelled on exit
  DisposableEffect(Unit) {
    onDispose {
      pendingFileCallback?.onReceiveValue(null)
      pendingFileCallback = null
    }
  }

  // Show a subtle notice if the WebView restarted automatically after a renderer crash
  LaunchedEffect(uiState.showRecoveredNoticeToken) {
    if (uiState.showRecoveredNoticeToken > 0) {
      showMessage(context.getString(R.string.msg_webview_recovered))
    }
  }

  // React to dynamic setting changes
  LaunchedEffect(uiState.desktopMode, uiState.zoomEnabled, webViewRef) {
    val wv = webViewRef ?: return@LaunchedEffect
    if (defaultUserAgent == null) {
      defaultUserAgent = wv.settings.userAgentString
    }
    wv.settings.apply {
      userAgentString = if (uiState.desktopMode) {
        WebAppConfig.DESKTOP_USER_AGENT
      } else {
        defaultUserAgent ?: userAgentString
      }
      setSupportZoom(uiState.zoomEnabled)
      builtInZoomControls = uiState.zoomEnabled
      displayZoomControls = false
    }
  }

  // Reload command
  LaunchedEffect(uiState.reloadToken) {
    if (uiState.reloadToken > 0) {
      val wv = webViewRef ?: return@LaunchedEffect
      val current = wv.url
      if (current.isNullOrBlank()) {
        wv.loadUrl(uiState.configuredUrl)
      } else {
        wv.reload()
      }
    }
  }

  // Navigate home / new configured URL command
  LaunchedEffect(uiState.navigateHomeToken) {
    if (uiState.navigateHomeToken > 0) {
      webViewRef?.loadUrl(uiState.configuredUrl)
    }
  }

  // Clear cache & cookies command
  LaunchedEffect(uiState.clearCacheToken) {
    if (uiState.clearCacheToken > 0) {
      val wv = webViewRef
      wv?.clearCache(true)
      wv?.clearFormData()
      wv?.clearHistory()
      CookieManager.getInstance().removeAllCookies {
        CookieManager.getInstance().flush()
      }
      showMessage(context.getString(R.string.msg_cache_cleared))
      wv?.loadUrl(uiState.configuredUrl)
    }
  }

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .imePadding(),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(visible = uiState.showToolbar) {
          WebAppTopBar(
            title = uiState.pageTitle,
            currentUrl = uiState.currentUrl,
            isLoading = uiState.isLoading,
            progress = uiState.progress,
            canGoBack = uiState.canGoBack,
            canGoForward = uiState.canGoForward,
            onBackClick = { webViewRef?.goBack() },
            onForwardClick = { webViewRef?.goForward() },
            onHomeClick = { viewModel.requestHome() },
            onReloadClick = { viewModel.requestReload() },
            onSettingsClick = { viewModel.openSettings() },
          )
        }

        AnimatedVisibility(visible = uiState.showAuthBanner && uiState.error == null) {
          GoogleAuthWarningBanner(
            onOpenBrowserClick = { openInBrowser(uiState.currentUrl) },
            onDismissClick = { viewModel.dismissAuthBanner() },
          )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          key(uiState.webViewInstanceId) {
            AndroidView(
              modifier = Modifier
                .fillMaxSize()
                .testTag("apps_script_webview"),
              factory = { ctx ->
                WebView(ctx).apply {
                  layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                  )

                  if (uiState.useSoftwareLayerFallback) {
                    setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                  }

                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
                  }

                  val cookieManager = CookieManager.getInstance()
                  cookieManager.setAcceptCookie(true)
                  cookieManager.setAcceptThirdPartyCookies(this, true)

                  defaultUserAgent = settings.userAgentString
                  settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadsImagesAutomatically = true
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    javaScriptCanOpenWindowsAutomatically = true
                    setSupportMultipleWindows(true)
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    allowFileAccess = false
                    allowContentAccess = true
                    setSupportZoom(uiState.zoomEnabled)
                    builtInZoomControls = uiState.zoomEnabled
                    displayZoomControls = false
                    cacheMode = WebSettings.LOAD_DEFAULT
                    if (uiState.desktopMode) {
                      userAgentString = WebAppConfig.DESKTOP_USER_AGENT
                    }
                  }

                setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                  handleDownload(
                    context = ctx,
                    url = url,
                    userAgent = userAgent,
                    contentDisposition = contentDisposition,
                    mimeType = mimeType,
                    onMessage = ::showMessage,
                    onOpenExternal = ::openExternalUri,
                  )
                }

                webChromeClient = object : WebChromeClient() {
                  override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    viewModel.onProgressChanged(newProgress)
                  }

                  override fun onReceivedTitle(view: WebView?, title: String?) {
                    viewModel.onTitleChanged(title)
                  }

                  override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?,
                  ): Boolean {
                    pendingFileCallback?.onReceiveValue(null)
                    pendingFileCallback = filePathCallback

                    val chooserIntent = try {
                      fileChooserParams?.createIntent()
                        ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                          addCategory(Intent.CATEGORY_OPENABLE)
                          type = "*/*"
                        }
                    } catch (_: Exception) {
                      Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                      }
                    }

                    return try {
                      val wrapped = Intent.createChooser(
                        chooserIntent,
                        ctx.getString(R.string.chooser_select_file),
                      )
                      fileChooserLauncher.launch(wrapped)
                      true
                    } catch (_: ActivityNotFoundException) {
                      pendingFileCallback?.onReceiveValue(null)
                      pendingFileCallback = null
                      showMessage(ctx.getString(R.string.msg_file_picker_failed))
                      false
                    }
                  }

                  override fun onCreateWindow(
                    view: WebView?,
                    isDialog: Boolean,
                    isUserGesture: Boolean,
                    resultMsg: Message?,
                  ): Boolean {
                    val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                    val tempWebView = WebView(ctx).apply {
                      webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                          v: WebView?,
                          request: WebResourceRequest?,
                        ): Boolean {
                          val targetUri = request?.url ?: return true
                          if (WebAppConfig.shouldLoadInsideWebView(targetUri, currentConfiguredUrl)) {
                            view?.loadUrl(targetUri.toString())
                          } else if (targetUri.scheme?.lowercase(Locale.ROOT) in setOf("http", "https", "mailto", "tel", "sms")) {
                            openExternalUri(targetUri)
                          }
                          v?.post { destroyWebViewSafely(v) }
                          return true
                        }
                      }
                    }
                    transport.webView = tempWebView
                    resultMsg.sendToTarget()
                    return true
                  }
                }

                webViewClient = object : WebViewClient() {
                  override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                  ): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return true

                    if (scheme in setOf("mailto", "tel", "sms")) {
                      openExternalUri(uri)
                      return true
                    }

                    if (scheme == "intent") {
                      handleIntentUri(uri, ::openExternalUri)
                      return true
                    }

                    if (scheme != "https") {
                      if (scheme == "http") {
                        openExternalUri(uri)
                      }
                      return true
                    }

                    val urlString = uri.toString()
                    if (WebAppConfig.isGoogleSignInUrl(urlString)) {
                      viewModel.onAuthDetected()
                      return false
                    }

                    if (WebAppConfig.shouldLoadInsideWebView(uri, currentConfiguredUrl)) {
                      return false
                    }

                    openExternalUri(uri)
                    return true
                  }

                  override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    viewModel.onPageStarted(url)
                  }

                  override fun onPageFinished(view: WebView?, url: String?) {
                    viewModel.onPageFinished(
                      url = url,
                      title = view?.title,
                      canGoBack = view?.canGoBack() == true,
                      canGoForward = view?.canGoForward() == true,
                    )
                    CookieManager.getInstance().flush()
                  }

                  override fun doUpdateVisitedHistory(
                    view: WebView?,
                    url: String?,
                    isReload: Boolean,
                  ) {
                    viewModel.onHistoryChanged(
                      canGoBack = view?.canGoBack() == true,
                      canGoForward = view?.canGoForward() == true,
                    )
                  }

                  override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?,
                  ) {
                    if (request?.isForMainFrame != true) return
                    val offline = !isNetworkAvailable(ctx) ||
                      error?.errorCode == ERROR_HOST_LOOKUP ||
                      error?.errorCode == ERROR_CONNECT ||
                      error?.errorCode == ERROR_TIMEOUT
                    viewModel.onMainFrameError(
                      type = if (offline) WebAppErrorType.OFFLINE else WebAppErrorType.GENERIC,
                      detail = error?.description?.toString(),
                    )
                  }

                  override fun onReceivedSslError(
                    view: WebView?,
                    handler: SslErrorHandler?,
                    error: SslError?,
                  ) {
                    handler?.cancel()
                    viewModel.onMainFrameError(
                      type = WebAppErrorType.SSL,
                      detail = error?.url,
                    )
                  }

                  override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?,
                  ): Boolean {
                    val didCrash = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                      detail?.didCrash() == true
                    } else {
                      true
                    }
                    if (view === webViewRef) {
                      webViewRef = null
                    }
                    destroyWebViewSafely(view)
                    viewModel.onRenderProcessGone(didCrash = didCrash)
                    return true
                  }
                }

                  webViewRef = this
                  loadUrl(uiState.configuredUrl)
                }
              },
              onRelease = { view ->
                if (view === webViewRef) {
                  webViewRef = null
                }
                destroyWebViewSafely(view)
              },
            )
          }

          // Initial splash overlay until first load completes
          androidx.compose.animation.AnimatedVisibility(
            visible = !uiState.hasCompletedFirstLoad && uiState.error == null,
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            WebAppInitialLoadingOverlay(progress = uiState.progress)
          }

          // Error / Offline recovery screen
          androidx.compose.animation.AnimatedVisibility(
            visible = uiState.error != null,
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            uiState.error?.let { err ->
              WebAppErrorOverlay(
                error = err,
                onRetryClick = { viewModel.requestReload() },
                onOpenBrowserClick = { openInBrowser(uiState.configuredUrl) },
                onSettingsClick = { viewModel.openSettings() },
              )
            }
          }
        }
      }

      // Discreet floating control pill when toolbar is hidden (fullscreen mode)
      if (!uiState.showToolbar && uiState.error == null) {
        FullscreenControlPill(
          onReloadClick = { viewModel.requestReload() },
          onSettingsClick = { viewModel.openSettings() },
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 14.dp, bottom = 14.dp),
        )
      }
    }
  }

  if (uiState.isSettingsOpen) {
    SettingsSheet(
      uiState = uiState,
      onDismiss = { viewModel.closeSettings() },
      onSaveUrl = { raw ->
        val ok = viewModel.updateConfiguredUrl(raw)
        if (ok) showMessage(context.getString(R.string.msg_url_saved))
        ok
      },
      onResetUrl = {
        viewModel.resetToDefaultUrl()
        showMessage(context.getString(R.string.msg_url_reset))
      },
      onCopyUrl = { copyToClipboard(uiState.configuredUrl) },
      onToggleToolbar = { viewModel.setShowToolbar(it) },
      onToggleDesktopMode = { viewModel.setDesktopMode(it) },
      onToggleZoom = { viewModel.setZoomEnabled(it) },
      onOpenBrowser = { openInBrowser(uiState.currentUrl) },
      onClearCache = { viewModel.requestClearCache() },
    )
  }
}

private fun destroyWebViewSafely(webView: WebView?) {
  if (webView == null) return
  runCatching {
    (webView.parent as? ViewGroup)?.removeView(webView)
    webView.stopLoading()
    webView.webChromeClient = null
    webView.destroy()
  }
}

private fun isNetworkAvailable(context: Context): Boolean {
  val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
  val network = cm.activeNetwork ?: return false
  val caps = cm.getNetworkCapabilities(network) ?: return false
  return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

private fun handleIntentUri(uri: Uri, onOpenExternal: (Uri) -> Unit) {
  try {
    val parsed = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)
    val fallbackUrl = parsed.getStringExtra("browser_fallback_url")
    val dataUri = parsed.data
    when {
      dataUri != null && dataUri.scheme?.lowercase(Locale.ROOT) in setOf("https", "http", "mailto", "tel", "sms") ->
        onOpenExternal(dataUri)
      !fallbackUrl.isNullOrBlank() -> {
        val fb = Uri.parse(fallbackUrl)
        if (fb.scheme?.lowercase(Locale.ROOT) in setOf("https", "http")) {
          onOpenExternal(fb)
        }
      }
    }
  } catch (_: Exception) {
    // Ignore malformed intent URIs safely
  }
}

private fun handleDownload(
  context: Context,
  url: String,
  userAgent: String,
  contentDisposition: String,
  mimeType: String,
  onMessage: (String) -> Unit,
  onOpenExternal: (Uri) -> Unit,
) {
  val uri = Uri.parse(url)
  val scheme = uri.scheme?.lowercase(Locale.ROOT)
  if (scheme != "https" && scheme != "http") {
    onMessage(context.getString(R.string.msg_download_failed))
    return
  }

  val guessed = URLUtil.guessFileName(url, contentDisposition, mimeType)
    .ifBlank { context.getString(R.string.download_default_filename) }
  val safeName = guessed.replace(Regex("[^a-zA-Z0-9._-]"), "_")

  try {
    val request = DownloadManager.Request(uri).apply {
      setTitle(safeName)
      setDescription(context.getString(R.string.app_name))
      setMimeType(mimeType.ifBlank { null })
      addRequestHeader("User-Agent", userAgent)
      CookieManager.getInstance().getCookie(url)?.let { cookie ->
        addRequestHeader("Cookie", cookie)
      }
      setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
      setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
    }
    val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
    if (dm != null) {
      dm.enqueue(request)
      onMessage(context.getString(R.string.msg_download_started, safeName))
    } else {
      onOpenExternal(uri)
    }
  } catch (_: Exception) {
    onOpenExternal(uri)
  }
}
