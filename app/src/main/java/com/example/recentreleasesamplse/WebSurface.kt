package com.example.recentreleasesamplse



import android.os.Bundle
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.web.WebContent
import androidx.web.WebFeature
import androidx.web.compose.WebSurface
import androidx.web.compose.WebViewBridge
import androidx.web.compose.retainWebContent
/**
 * The primary Compose-based Activity demonstrating [WebContent] and [WebSurface] usage. Showcases
 * presenting [WebContent] within Compose via [WebSurface] and retaining [WebContent] instances.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppContent() }
    }
}
@Composable
fun AppContent() {
    if (
        !WebFeature.isFeatureSupported(WebFeature.WEB_CONTENT) ||
        !WebFeature.isFeatureSupported(WebFeature.WEB_SURFACE)
    ) {
        Text("WebContent or WebSurface feature is not supported on this device.")
        return
    }
    val webContent = retainWebContent()
    val urlInputState = rememberTextFieldState("https://www.google.com")
    var pendingUrl by retain { mutableStateOf<String?>("https://www.google.com") }
    var showWebView by rememberSaveable { mutableStateOf(true) }
    Scaffold(
        topBar = {
            Column(Modifier.padding(8.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        state = urlInputState,
                        modifier = Modifier.weight(1f),
                        lineLimits = TextFieldLineLimits.SingleLine,
                    )
                    Button(
                        onClick = { pendingUrl = urlInputState.text.toString() },
                        modifier = Modifier.padding(start = 8.dp),
                    ) {
                        Text("Go")
                    }
                }
                Row(Modifier.fillMaxWidth()) {
                    Button(onClick = { showWebView = !showWebView }) {
                        Text(
                            if (showWebView) "Hide WebSurface (Leave Composition)"
                            else "Show WebSurface (Enter Composition)"
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        if (showWebView) {
            WebSurface(
                content = webContent,
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                bridgeFactory = { context ->
                    WebViewBridge(context).apply {
                        settings.javaScriptEnabled = true
                        webViewClient = WebViewClient()
                    }
                },
                bridgeUpdate = { bridge ->
                    pendingUrl?.let { url ->
                        bridge.loadUrl(url)
                        pendingUrl = null
                    }
                },
            )
        }
    }
}
