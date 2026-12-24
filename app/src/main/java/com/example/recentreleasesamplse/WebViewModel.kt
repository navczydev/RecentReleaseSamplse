package com.example.recentreleasesamplse

import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.web.WebContent
import androidx.web.WebContentView

/**
 * Holds WebContent across configuration changes (e.g., rotation, dark mode)
 * and Compose navigation transitions without leaking the Activity.
 */
class WebViewModel : ViewModel() {
    val webContent = WebContent()

    override fun onCleared() {
        // Destroy the underlying web engine when the ViewModel is permanently cleared
        webContent.close()
        super.onCleared()
    }
}

@Composable
fun WebScreen(
    modifier: Modifier = Modifier,
    viewModel: WebViewModel = viewModel()
) {
    WebContentPage(
        webContent = viewModel.webContent,
        startUrl = "https://www.google.com",
        modifier = modifier
    )
}

@Composable
fun WebContentPage(
    webContent: WebContent,
    startUrl: String,
    modifier: Modifier = Modifier
) {
    var attachedView by remember { mutableStateOf<WebContentView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }

    // Intercept system back presses to navigate within web history first
    BackHandler(enabled = canGoBack) {
        attachedView?.goBack()
    }

    key(webContent) {
        AndroidView(
            factory = { context ->
                webContent.attach(context, ::WebContentView).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true

                    // Set WebViewClient on attach so it never holds a stale Activity reference
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean = false

                        override fun doUpdateVisitedHistory(
                            view: WebView?,
                            url: String?,
                            isReload: Boolean
                        ) {
                            canGoBack = view?.canGoBack() == true
                        }
                    }

                    // Only load startUrl on first creation; subsequent re-attachments keep current page
                    if (url == null) {
                        loadUrl(startUrl)
                    } else {
                        canGoBack = this.canGoBack()
                    }

                    attachedView = this
                }
            },
            modifier = modifier,
            onRelease = { view ->
                attachedView = null
                // The view must leave the hierarchy before WebContent is detached
                (view.parent as? ViewGroup)?.removeView(view)
                webContent.detach()
            }
        )
    }
}