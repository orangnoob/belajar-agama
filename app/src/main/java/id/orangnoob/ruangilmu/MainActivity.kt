package id.orangnoob.ruangilmu

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private var pendingExportBytes: ByteArray? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        setContentView(webView)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
            loadsImagesAutomatically = true
            mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }
        webView.addJavascriptInterface(DownloadBridge(), "AndroidDownload")
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                if (uri.toString().startsWith("file:///android_asset/")) return false
                if (uri.scheme == "http" || uri.scheme == "https" ||
                    uri.scheme == "mailto" || uri.scheme == "tel") {
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    } catch (_: Exception) {
                        false
                    }
                }
                return false
            }

            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                installBlobDownloadSupport()
            }
        }

        if (savedInstanceState == null) {
            webView.loadUrl("file:///android_asset/Agama.html")
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private fun installBlobDownloadSupport() {
        val script = """
            (function() {
              if (window.__androidBlobDownloadInstalled) return;
              window.__androidBlobDownloadInstalled = true;
              document.addEventListener('click', function(event) {
                var link = event.target.closest ? event.target.closest('a[download]') : null;
                if (!link || !link.href || !link.href.startsWith('blob:')) return;
                event.preventDefault();
                fetch(link.href).then(function(response) { return response.blob(); })
                  .then(function(blob) {
                    var reader = new FileReader();
                    reader.onloadend = function() {
                      AndroidDownload.saveDataUrl(reader.result, link.download || 'ruang-ilmu-progres.json');
                    };
                    reader.readAsDataURL(blob);
                  }).catch(function() {});
              }, true);
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    inner class DownloadBridge {
        @JavascriptInterface
        fun saveDataUrl(dataUrl: String, requestedName: String) {
            try {
                val encoded = dataUrl.substringAfter("base64,", "")
                if (encoded.isBlank()) return
                val bytes = Base64.decode(encoded, Base64.DEFAULT)
                val safeName = requestedName.substringAfterLast('/').substringAfterLast('\\')
                    .replace(Regex("[^A-Za-z0-9._-]"), "_")
                    .ifBlank { "ruang-ilmu-progres.json" }

                runOnUiThread {
                    pendingExportBytes = bytes
                    val createDocument = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "application/json"
                        putExtra(Intent.EXTRA_TITLE, safeName)
                    }
                    try {
                        startActivityForResult(createDocument, REQUEST_CREATE_EXPORT)
                    } catch (_: Exception) {
                        pendingExportBytes = null
                        Toast.makeText(this@MainActivity, "Tidak dapat membuka pemilih penyimpanan", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (_: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Gagal menyiapkan file ekspor", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    @Deprecated("Deprecated API retained for compatibility with minSdk 23")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_CREATE_EXPORT) return

        val bytes = pendingExportBytes
        pendingExportBytes = null
        val destination: Uri? = if (resultCode == RESULT_OK) data?.data else null
        if (bytes == null || destination == null) return

        try {
            contentResolver.openOutputStream(destination, "w")?.use { it.write(bytes) }
                ?: throw IllegalStateException("Unable to open destination")
            Toast.makeText(this, "Progres berhasil diekspor", Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Gagal menyimpan file ekspor", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated in Android 13; retained for compatibility with older API levels")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (this::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        if (this::webView.isInitialized) {
            webView.removeJavascriptInterface("AndroidDownload")
            webView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val REQUEST_CREATE_EXPORT = 7101
    }
}
