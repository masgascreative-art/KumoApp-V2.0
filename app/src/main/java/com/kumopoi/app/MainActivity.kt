package com.kumopoi.app

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.webkit.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var swipe: SwipeRefreshLayout
    private var fileCallback: ValueCallback<Array<Uri>>? = null

    private val filePicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        fileCallback?.onReceiveValue(
            WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        )
        fileCallback = null
    }

    private fun isOwnSite(uri: Uri) = uri.host?.endsWith("kumopoi.com") == true

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        swipe = SwipeRefreshLayout(this).apply { addView(webView) }
        setContentView(swipe)

        val startUrl = getString(R.string.start_url)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            // Blokir popup / tab baru otomatis (sumber iklan paling sering)
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false)

        webView.webViewClient = object : WebViewClient() {
            // 1) Blokir semua permintaan ke server iklan
            override fun shouldInterceptRequest(view: WebView, req: WebResourceRequest): WebResourceResponse? =
                if (AdBlocker.isAd(req.url)) AdBlocker.emptyResponse() else null

            // 2) Atur ke mana link boleh pergi
            override fun shouldOverrideUrlLoading(view: WebView, req: WebResourceRequest): Boolean {
                val url = req.url
                if (isOwnSite(url)) return false
                if (AdBlocker.isAd(url)) return true              // link iklan: diam saja
                if (!req.hasGesture()) return true                // redirect otomatis tanpa diklik: blokir
                // Link luar yang benar-benar diklik (WA, Shopee, dll) dibuka di aplikasi luar
                try { startActivity(Intent(Intent.ACTION_VIEW, url)) } catch (_: Exception) {}
                return true
            }

            // 3) Sembunyikan sisa kotak iklan
            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                view.evaluateJavascript(AdBlocker.HIDE_ADS_JS, null)
            }
            override fun onPageFinished(view: WebView, url: String) {
                view.evaluateJavascript(AdBlocker.HIDE_ADS_JS, null)
                swipe.isRefreshing = false
            }

            override fun onReceivedError(view: WebView, req: WebResourceRequest, err: WebResourceError) {
                if (req.isForMainFrame) {
                    view.loadData(
                        "<html><body style='font-family:sans-serif;text-align:center;padding-top:40%'>" +
                        "<h3>Tidak ada koneksi</h3><p>Tarik layar ke bawah untuk mencoba lagi.</p></body></html>",
                        "text/html", "UTF-8")
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(
                view: WebView, callback: ValueCallback<Array<Uri>>, params: FileChooserParams
            ): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = callback
                return try { filePicker.launch(params.createIntent()); true }
                catch (_: Exception) { fileCallback = null; false }
            }
            // Tolak permintaan membuka jendela baru (popup iklan)
            override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean,
                                        resultMsg: android.os.Message): Boolean = false
        }

        swipe.setOnRefreshListener {
            if (webView.url?.startsWith("http") == true) webView.reload() else webView.loadUrl(startUrl)
        }
        swipe.setOnChildScrollUpCallback { _, _ -> webView.scrollY > 0 }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack() else finish()
            }
        })

        if (savedInstanceState != null) webView.restoreState(savedInstanceState)
        else webView.loadUrl(startUrl)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }
}
