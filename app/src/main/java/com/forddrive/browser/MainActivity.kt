package com.forddrive.browser

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.view.Gravity
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.Toast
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
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 2, 4, if (compact) 8 else 10)
        }
        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        brandRow.addView(ImageView(this).apply {
            setImageResource(R.drawable.ic_ford_drive)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(if (compact) 40 else 46, if (compact) 40 else 46))
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(10, 0, 4, 0)
        }
        brand.addView(TextView(this).apply {
            text = "FORD DRIVE BROWSER"
            textSize = if (compact) 15f else 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        })
        brand.addView(TextView(this).apply {
            text = "SMART CONNECTIVITY • AI EDITION"
            textSize = 9f
            letterSpacing = 0.08f
            setTextColor(cyan)
            maxLines = 1
        })
        brandRow.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(brandRow)
        val statusRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            setPadding(0, 5, 2, 0)
        }
        statusRow.addView(TextView(this).apply {
            text = "● พร้อมใช้งานบนมือถือ"
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(88, 235, 176))
            background = rounded(panel, 10, Color.rgb(35, 70, 96))
            setPadding(10, 5, 10, 5)
            maxLines = 1
        })
        header.addView(statusRow)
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

        root.addView(sectionLabel("BROWSER CONTROLS • ควบคุมเว็บไซต์"))
        val tools = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val toolScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
            addView(tools)
        }
        tools.addView(actionText("‹ ย้อนกลับ", panel, 94) {
            if (::web.isInitialized && web.canGoBack()) web.goBack()
        })
        tools.addView(actionText("› ไปข้างหน้า", panel, 98) {
            if (::web.isInitialized && web.canGoForward()) web.goForward()
        })
        tools.addView(actionText("⌂ หน้าแรก", panel, 88) { web.loadUrl("https://www.google.com") })
        tools.addView(actionText("↻ รีเฟรช", panel, 84) { web.reload() })
        root.addView(toolScroll)

        root.addView(sectionLabel("QUICK APPS • แอปที่ใช้บ่อย"))
        val apps = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val appScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
            addView(apps)
        }
        apps.addView(actionText("Google Maps", Color.rgb(17, 73, 87), 118) {
            launch("com.google.android.apps.maps", "https://maps.google.com")
        })
        apps.addView(actionText("YouTube • มือถือ", Color.rgb(91, 35, 48), 132) {
            showYouTubeNotice()
        })
        apps.addView(actionText("คู่มือ Android Auto", Color.rgb(35, 61, 82), 142) {
            showCarGuide()
        })
        apps.addView(actionText("Compatibility Mode", Color.rgb(24, 75, 82), 156) {
            showCompatibilityMode()
        })
        root.addView(appScroll)

        root.addView(videoReadinessPanel(compact))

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
            text = "สถานะ: Browser ทำงานบนมือถือ  •  จอ SYNC 4A ใช้ได้เฉพาะแอปที่ Ford / Android Auto รองรับ"
            textSize = 9f
            setTextColor(Color.rgb(177, 204, 224))
            gravity = Gravity.CENTER
            setPadding(6, 8, 6, 2)
            maxLines = 2
        })
        setContentView(root)

        if (savedInstanceState != null) web.restoreState(savedInstanceState)
        else web.loadUrl("https://www.google.com")
    }

    private fun videoReadinessPanel(compact: Boolean): LinearLayout {
        val support = VideoPlatformSupport.UNSUPPORTED
        val motion = VehicleMotionState.UNKNOWN
        val decision = VideoReadinessPolicy.decide(support, motion, audioOnlyAvailable = false)
        val panelView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(panel, 12, Color.rgb(47, 91, 120))
            setPadding(12, if (compact) 7 else 9, 12, if (compact) 7 else 9)
        }
        panelView.addView(TextView(this).apply {
            text = "VIDEO READINESS • ตรวจสอบความพร้อมวิดีโอ"
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(cyan)
        })
        panelView.addView(TextView(this).apply {
            text = when (decision) {
                PlaybackDecision.VIDEO_ALLOWED -> "พร้อมแสดงภาพวิดีโอ"
                PlaybackDecision.AUDIO_ONLY -> "กำลังเคลื่อนที่: เล่นเสียงเท่านั้น"
                PlaybackDecision.BLOCKED -> "ยังไม่รองรับภาพบน SYNC 4A • ปิดการแสดงภาพไว้"
            }
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 4, 0, 2)
        })
        panelView.addView(TextView(this).apply {
            text = "Android Auto ไม่ส่งข้อมูลเกียร์ P/D ให้แอปมือถือทั่วไป • รถคันนี้ไม่พบ “Parked video playback available” • ใช้ YouTube บนมือถือและเสียงผ่านระบบสื่อที่รองรับเท่านั้น"
            textSize = 10f
            setTextColor(Color.rgb(190, 211, 225))
            maxLines = 3
        })
        return panelView
    }

    private fun sectionLabel(value: String) = TextView(this).apply {
        text = value
        textSize = 9f
        letterSpacing = 0.08f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.rgb(119, 190, 224))
        setPadding(4, 7, 4, 4)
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
        try {
            val intent = packageManager.getLaunchIntentForPackage(packageName)
                ?: Intent(Intent.ACTION_VIEW, Uri.parse(fallback))
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "ไม่พบแอปที่รองรับ กรุณาติดตั้งหรืออัปเดตแอปก่อน", Toast.LENGTH_LONG).show()
        }
    }

    private fun showCompatibilityMode() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Compatibility Mode • SYNC 4A")
            .setMessage(
                "สถานะรถ: UNKNOWN (Android Auto ไม่เปิดเผยเกียร์ P/D ให้แอปมือถือทั่วไป)\n\n" +
                "ความเข้ากันได้ของวิดีโอ: NOT CONFIRMED สำหรับ Ranger Sport 2025 คันนี้\n\n" +
                "ผลลัพธ์: BLOCKED — ไม่ส่งภาพวิดีโอขึ้นจอ SYNC 4A ผ่านช่องทางที่ไม่ได้รับอนุญาต\n\n" +
                "เสียง: ใช้ได้ผ่าน YouTube / แอปสื่อที่รองรับการเล่นเสียงเบื้องหลัง โดยแอปต้นทางและ Android Auto เป็นผู้ควบคุม\n\n" +
                "เมื่อ Google และรถรองรับ Parked Video อย่างเป็นทางการ โหมดนี้จึงจะเปิดภาพได้เมื่อได้รับสัญญาณจอดที่เชื่อถือได้เท่านั้น"
            )
            .setPositiveButton("เข้าใจแล้ว", null)
            .show()
    }

    private fun showYouTubeNotice() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("YouTube ทำงานบนโทรศัพท์")
            .setMessage(
                "ปุ่มนี้เปิดแอป YouTube บนโทรศัพท์ ภาพวิดีโอจะแสดงบนโทรศัพท์ ส่วนเสียงอาจออกลำโพงรถได้ ไอคอน YouTube ที่ปรากฏบนแถบด้านล่างของ Android Auto ระหว่างเล่นบนมือถือ สอดคล้องกับตัวบ่งชี้/ตัวควบคุมสื่อที่กำลังเล่น ไม่ใช่แอป YouTube สำหรับเปิดวิดีโอบนจอรถ (ในรายการแอป Android Auto ของรถคันนี้มี YouTube Music เท่านั้น) สำหรับ Ford Ranger Sport 2025 คันที่ทดสอบ ยังไม่พบตัวเลือก “Parked video playback available” จึงยังไม่มีหลักฐานว่ารองรับการเล่นวิดีโอผ่าน Android Auto"
            )
            .setPositiveButton("เปิด YouTube บนมือถือ") { _, _ ->
                launch("com.google.android.youtube", "https://www.youtube.com")
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    private fun showCarGuide() {
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("ทดสอบ Ford SYNC 4A / Android Auto")
            .setMessage(
                """1. จอดรถในที่ปลอดภัยและเข้าเกียร์ P
2. เชื่อมต่อ Android Auto กับรถ (ไร้สายหรือ USB)
3. เปิด Google Maps จากปุ่มในแอป แล้วเริ่มเส้นทางบนจอรถ
4. เมื่อเริ่มนำทางแล้ว ให้ปิดหน้าจอมือถือและสังเกตว่าจอรถยังนำทางต่อหรือไม่

ตรวจวิดีโอ: เข้า Android Auto settings ขณะเชื่อมต่อรถ แล้วมองหา “Parked video playback available” หากไม่พบข้อความนี้ แสดงว่ายังไม่มีการยืนยันสิทธิ์เล่นวิดีโอ Android Auto สำหรับรถ/ภูมิภาคนั้น

หมายเหตุ: แอปนี้ไม่สามารถอ่านสถานะการเชื่อมต่อ Android Auto โดยตรง และไม่สามารถบังคับให้ Browser/YouTube แสดงบนจอ SYNC 4A ได้"""
            )
            .setPositiveButton("เปิดการตั้งค่า Android", null)
            .setNegativeButton("ปิด", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                } catch (_: Exception) {
                    Toast.makeText(this, "ไม่สามารถเปิดการตั้งค่าได้", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
        }
        dialog.show()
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
