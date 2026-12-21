package com.forddrive.browser

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private lateinit var address: EditText
    private val navy = Color.rgb(5, 17, 32)
    private val panel = Color.rgb(11, 34, 57)
    private val blue = Color.rgb(0, 145, 230)
    private val cyan = Color.rgb(0, 215, 255)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy

        val compact = resources.configuration.screenHeightDp < 650
        val pad = if (compact) 8 else 12
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(navy)
            setPadding(pad, pad, pad, pad)
            fitsSystemWindows = true
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(4, 2, 4, if (compact) 6 else 10)
        }
        header.addView(ImageView(this).apply {
            setImageResource(R.drawable.ic_ford_drive)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(if (compact) 38 else 46, if (compact) 38 else 46))
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 0, 0, 0)
        }
        brand.addView(TextView(this).apply {
            text = "FORD DRIVE BROWSER"
            textSize = if (compact) 15f else 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        brand.addView(TextView(this).apply {
            text = "SMART CONNECTIVITY • AI EDITION"
            textSize = 9f
            letterSpacing = 0.12f
            setTextColor(cyan)
        })
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(TextView(this).apply {
            text = "● ONLINE"
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(88, 235, 176))
        })
        root.addView(header)

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panel, 16, Color.rgb(34, 75, 105))
            setPadding(10, 0, 6, 0)
        }
        address = EditText(this).apply {
            hint = "พิมพ์เว็บไซต์หรือค้นหา"
            setSingleLine(true)
            textSize = 14f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(8, 0, 8, 0)
            background = null
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, id, event ->
                if (id == EditorInfo.IME_ACTION_GO ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP)) {
                    loadAddress()
                    true
                } else false
            }
        }
        searchRow.addView(address, LinearLayout.LayoutParams(0, if (compact) 46 else 50, 1f))
        searchRow.addView(actionText("ไป", blue, 44) { loadAddress() })
        root.addView(searchRow)

        val tools = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 6, 0, 6)
        }
        val toolScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(tools)
        }
        tools.addView(actionText("‹ ย้อนกลับ", panel, 94) {
            if (::web.isInitialized && web.canGoBack()) web.goBack()
        })
        tools.addView(actionText("⌂ หน้าแรก", panel, 88) { web.loadUrl("https://www.google.com") })
        tools.addView(actionText("↻ รีเฟรช", panel, 84) { web.reload() })
        tools.addView(actionText("Maps", panel, 76) {
            launch("com.google.android.apps.maps", "https://maps.google.com")
        })
        tools.addView(actionText("YouTube", panel, 86) {
            launch("com.google.android.youtube", "https://www.youtube.com")
        })
        root.addView(toolScroll)

        web = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.safeBrowsingEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mediaPlaybackRequiresUserGesture = true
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

        root.addView(TextView(this).apply {
            text = "SYNC 4A: YouTube ผ่านระบบ Ford เมื่อรถรองรับ • Browser นี้ทำงานบนมือถือ"
            textSize = 10f
            setTextColor(Color.rgb(177, 204, 224))
            gravity = Gravity.CENTER
            setPadding(4, 7, 4, 2)
            maxLines = 2
        })
        setContentView(root)

        if (savedInstanceState != null) web.restoreState(savedInstanceState)
        else web.loadUrl("https://www.google.com")
    }

    private fun rounded(color: Int, radius: Int, stroke: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
        setStroke(1, stroke)
    }

    private fun actionText(label: String, color: Int, widthDp: Int, action: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(color, 12, if (color == blue) cyan else Color.rgb(35, 70, 96))
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            val lp = LinearLayout.LayoutParams((widthDp * resources.displayMetrics.density).toInt(), 42)
            lp.marginEnd = 6
            layoutParams = lp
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
        if (::web.isInitialized) web.saveState(outState)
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
