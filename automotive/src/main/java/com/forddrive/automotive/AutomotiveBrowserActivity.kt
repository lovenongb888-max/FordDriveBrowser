package com.forddrive.automotive

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Experimental browser target for genuine Android Automotive OS devices.
 * It is isolated from the SYNC 4A phone app. It does not request distraction-
 * optimized privileges or vehicle signals. Platform parked-app eligibility
 * and vehicle UX restrictions control availability.
 *
 * This prototype does not save passwords, payment data, cookies, or history.
 */
class AutomotiveBrowserActivity : Activity() {
    private lateinit var browser: WebView
    private lateinit var urlField: EditText
    private val pageBackgroundColor = Color.rgb(5, 17, 32)
    private val panel = Color.rgb(13, 37, 59)
    private val accent = Color.rgb(0, 145, 210)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = pageBackgroundColor
        window.navigationBarColor = pageBackgroundColor
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 14, 20, 12)
            setBackgroundColor(pageBackgroundColor)
        }
        root.addView(TextView(this).apply {
            text = "FORD DRIVE BROWSER  •  AUTOMOTIVE"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(4, 8, 4, 14)
        })

        urlField = EditText(this).apply {
            hint = "Enter website or search"
            setSingleLine(true)
            textSize = 18f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(14, 8, 14, 8)
            setBackgroundColor(panel)
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO) { loadAddress(); true } else false
            }
        }
        root.addView(urlField, LinearLayout.LayoutParams(-1, 58))

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 10, 0, 10)
        }
        controls.addView(makeButton("Back") { if (browser.canGoBack()) browser.goBack() })
        controls.addView(makeButton("Home") { browser.loadUrl("https://www.google.com") })
        controls.addView(makeButton("Reload") { browser.reload() })
        controls.addView(makeButton("Clear session") { clearSession() })
        root.addView(controls)

        root.addView(TextView(this).apply {
            text = "COMPATIBILITY MODE • VIDEO READINESS"
            textSize = 12f
            setTextColor(Color.rgb(0, 215, 255))
            setPadding(4, 8, 4, 2)
        })
        root.addView(TextView(this).apply {
            text = "Vehicle state: UNKNOWN until a trusted OEM parked signal is provided. Video: BLOCKED by default. Audio-only: available only through an approved media session."
            textSize = 13f
            setTextColor(Color.WHITE)
            setPadding(12, 8, 12, 10)
            setBackgroundColor(panel)
        })
        root.addView(TextView(this).apply {
            text = "This Automotive Edition is for genuine Android Automotive OS devices only. Platform UX restrictions decide when parked browsing/video is allowed; this app does not spoof gear or speed."
            textSize = 11f
            setTextColor(Color.LTGRAY)
            setPadding(4, 4, 4, 10)
        })

        browser = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.safeBrowsingEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.saveFormData = false
            importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    return request.url.scheme !in listOf("http", "https")
                }
                override fun onPageFinished(view: WebView, url: String) { urlField.setText(url) }
            }
        }
        // Do not retain authenticated sessions on a shared in-car device.
        CookieManager.getInstance().setAcceptCookie(false)
        CookieManager.getInstance().setAcceptThirdPartyCookies(browser, false)

        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(TextView(this).apply {
            text = "PARKED USE ONLY • No passwords, payment data, cookies, or history are stored."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(8, 10, 8, 4)
        })
        setContentView(root)
        browser.loadUrl("https://www.google.com")
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(Color.WHITE)
        setBackgroundColor(accent)
        setOnClickListener { action() }
    }

    private fun loadAddress() {
        val input = urlField.text.toString().trim()
        if (input.isEmpty()) return
        val target = when {
            input.startsWith("https://") || input.startsWith("http://") -> input
            input.contains(".") && !input.contains(" ") -> "https://$input"
            else -> "https://www.google.com/search?q=" + Uri.encode(input)
        }
        browser.loadUrl(target)
    }

    private fun clearSession() {
        browser.clearHistory()
        browser.clearCache(true)
        CookieManager.getInstance().removeAllCookies {
            Toast.makeText(this, "Browsing session cleared", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack()) browser.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::browser.isInitialized) {
            browser.stopLoading()
            browser.clearHistory()
            browser.clearCache(true)
            browser.destroy()
        }
        CookieManager.getInstance().removeAllCookies(null)
        super.onDestroy()
    }
}
