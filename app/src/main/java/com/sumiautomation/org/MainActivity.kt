package com.sumi.automation.org

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    // Apna live URL yahan daalo (agar local HTML use karna ho toh empty "" rakho)
    private val targetUrl = ""

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            settings.mediaPlaybackRequiresUserGesture = false

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    return false
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        val msg = error?.description?.toString() ?: "Page load failed"
                        view?.loadDataWithBaseURL(
                            null,
                            """
                            <html><body style="background:#111;color:#eee;font-family:sans-serif;padding:24px;">
                            <h3>Sumi Automation</h3>
                            <p>$msg</p>
                            </body></html>
                            """.trimIndent(),
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                }
            }

            webChromeClient = WebChromeClient()

            when {
                targetUrl.isNotBlank() -> loadUrl(targetUrl.trim())
                assetExists("index.html") -> loadUrl("file:///android_asset/index.html")
                else -> loadDataWithBaseURL(
                    null,
                    """
                    <html><body style="background:#111;color:#eee;font-family:sans-serif;padding:24px;">
                    <h3>Sumi Automation</h3>
                    <p><code>targetUrl</code> mein apna URL daalo ya <code>app/src/main/assets/index.html</code> add karo.</p>
                    </body></html>
                    """.trimIndent(),
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        }

        setContentView(webView)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    private fun assetExists(fileName: String): Boolean {
        return try {
            assets.open(fileName).use { true }
        } catch (_: Exception) {
            false
        }
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
