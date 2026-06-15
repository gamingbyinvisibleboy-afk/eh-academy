package com.ethicalhacking.core.ui.webview

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Renders a lesson HTML asset file inside a dark-configured WebView.
 *
 * @param assetPath relative asset path, e.g. "lessons/intro_what_is_pentest.html"
 */
@Composable
fun LessonWebView(
    assetPath: String,
    modifier: Modifier = Modifier,
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.apply {
                    javaScriptEnabled = false
                    domStorageEnabled = false
                    allowFileAccess = true
                }
                setBackgroundColor(android.graphics.Color.parseColor("#0A0E1A"))
                loadUrl("file:///android_asset/$assetPath")
            }
        },
        update = { webView ->
            webView.loadUrl("file:///android_asset/$assetPath")
        },
        modifier = modifier.fillMaxSize(),
    )
}
