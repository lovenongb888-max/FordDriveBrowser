package com.forddrive.browser

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.webkit.SafeBrowsingResponse
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var addressBar: EditText
    private lateinit var progress: ProgressBar
    private lateinit var status: TextView

    private val navy = Color.rgb(7, 24, 39)
    private val panel = Color.rgb(14, 42, 64)
    private val blue = Color.rgb(22, 119, 184)
    private val white = Color.WHITE

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(navy)
        }

        val header = TextView(this).apply {
            text = "FORD DRIVE BROWSER"
            textSize = 19f
            setTextColor(white)
            setPadding(18)
            setBackgroundColor(navy)
        }
        page.addView(header)

        val addressRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(10)
            setBackgroundColor(panel)
        }
        addressBar = EditText(this).apply {
            hint = "พิมพ์เว็บไซต์หรือค้นหา"
            setSingleLine(true)
            textSize = 15f
            setTextColor(white)
            setHintTextColor(Color.LTGRAY)
            setSelectAllOnFocus(false)
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(12)
            setBackgroundColor(Color.rgb(30, 57, 77))
            layoutParams = LinearLayout.LayoutParams(0, 48, 1f)
            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP)) {
                    loadAddress()
                    true
                } else false
            }
        }
        val go = makeButton("ไป", blue) { loadAddress() }
        addressRow.addView(addressBar)
        addressRow.addView(go)
        page.addView(addressRow)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(6)
            setBackgroundColor(panel)
        }
        actions.addView(makeButton("ย้อนกลับ") { if (webView.canGoBack()) webView.goBack() })
        actions.addView(makeButton("หน้าแรก") { webView.loadUrl("https://www.google.com") })
        actions.addView(makeButton("รีเฟรช") { webView.reload() })
        page.addView(actions)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(blue)
        }
        page.addView(progress, LinearLayout.LayoutParams(-1, 4))

        webView = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.safeBrowsingEnabled = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    return when (uri.scheme?.lowercase()) {
                        "http", "https" -> false
                        else -> {
                            try { startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: Exception) {}
                            true
                        }
                    }
                }
                override fun onPageFinished(view: WebView, url: String) {
                    addressBar.setText(url)
                    status.text = "พร้อมใช้งาน"
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    progress.progress = newProgress
                    progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
                }
            }
        }
        page.addView(webView, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(8)
            setBackgroundColor(navy)
        }
        val footerButtons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        footerButtons.addView(makeButton("Google Maps", blue) { openMaps() })
        footerButtons.addView(makeButton("YouTube", blue) { openYouTube() })
        footer.addView(footerButtons)
        status = TextView(this).apply {
            text = "ใช้ YouTube บนมือถือเมื่อจอดเท่านั้น"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(8)
        }
        footer.addView(status)
        page.addView(footer)

        setContentView(page)
        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl("https://www.google.com")
        }
    }

    private fun makeButton(label: String, color: Int = blue, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 12f
            isAllCaps = false
            setTextColor(white)
            backgroundTintList = android.content.res.ColorStateList.valueOf(color)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(0, 48, 1f).apply {
                setMargins(3, 2, 3, 2)
            }
        }
    }

    private fun loadAddress() {
        var value = addressBar.text.toString().trim()
        if (value.isBlank()) return
        val url = if (value.startsWith("http://") || value.startsWith("https://")) {
            value
        } else if (value.contains(".") && !value.contains(" ")) {
            "https://$value"
        } else {
            "https://www.google.com/search?q=" + Uri.encode(value)
        }
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(addressBar.windowToken, 0)
        webView.loadUrl(url)
    }

    private fun openMaps() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q="))
            .setPackage("com.google.android.apps.maps")
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com")))
        }
    }

    private fun openYouTube() {
        // Launch the official YouTube app/site. Android Auto video availability is controlled by Google and vehicle compatibility.
        val appIntent = packageManager.getLaunchIntentForPackage("com.google.android.youtube")
        try {
            if (appIntent != null) startActivity(appIntent)
            else startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com")))
        } catch (_: Exception) {
            Toast.makeText(this, "ไม่พบแอป YouTube", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
