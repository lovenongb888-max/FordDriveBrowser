package com.forddrive.browser

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private lateinit var address: EditText
    private val navy = Color.rgb(7, 24, 39)
    private val blue = Color.rgb(22, 119, 184)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(navy)
            setPadding(10, 12, 10, 8)
        }
        root.addView(TextView(this).apply {
            text = "FORD DRIVE BROWSER"
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(8, 8, 8, 12)
        })

        val addressRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        address = EditText(this).apply {
            hint = "พิมพ์เว็บไซต์หรือค้นหา"
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            imeOptions = EditorInfo.IME_ACTION_GO
            layoutParams = LinearLayout.LayoutParams(0, 52, 1f)
            setOnEditorActionListener { _, id, event ->
                if (id == EditorInfo.IME_ACTION_GO ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP)) {
                    loadAddress()
                    true
                } else false
            }
        }
        addressRow.addView(address)
        addressRow.addView(makeButton("ไป") { loadAddress() })
        root.addView(addressRow)

        val navRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        navRow.addView(makeButton("ย้อนกลับ") { if (::web.isInitialized && web.canGoBack()) web.goBack() })
        navRow.addView(makeButton("หน้าแรก") { web.loadUrl("https://www.google.com") })
        navRow.addView(makeButton("รีเฟรช") { web.reload() })
        root.addView(navRow)

        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.safeBrowsingEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    return request.url.scheme !in listOf("http", "https")
                }
                override fun onPageFinished(view: WebView, url: String) {
                    address.setText(url)
                }
            }
        }
        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(makeButton("Google Maps") { launch("com.google.android.apps.maps", "https://maps.google.com") })
        bottom.addView(makeButton("YouTube") { launch("com.google.android.youtube", "https://www.youtube.com") })
        root.addView(bottom)
        root.addView(TextView(this).apply {
            text = "YouTube ใช้บนมือถือเมื่อจอดเท่านั้น • Maps ใช้งานผ่าน Android Auto ได้ตามปกติ"
            textSize = 11f
            setTextColor(Color.LTGRAY)
        })

        setContentView(root)
        if (savedInstanceState != null) web.restoreState(savedInstanceState)
        else web.loadUrl("https://www.google.com")
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 12f
        setTextColor(Color.WHITE)
        backgroundTintList = android.content.res.ColorStateList.valueOf(blue)
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(0, 50, 1f)
    }

    private fun loadAddress() {
        val query = address.text.toString().trim()
        if (query.isEmpty()) return
        val url = when {
            query.startsWith("https://") || query.startsWith("http://") -> query
            query.contains(".") && !query.contains(" ") -> "https://$query"
            else -> "https://www.google.com/search?q=" + Uri.encode(query)
        }
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(address.windowToken, 0)
        web.loadUrl(url)
    }

    private fun launch(packageName: String, fallback: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
            ?: Intent(Intent.ACTION_VIEW, Uri.parse(fallback))
        startActivity(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        web.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.destroy()
        }
        super.onDestroy()
    }
}
