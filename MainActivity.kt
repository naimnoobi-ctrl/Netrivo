package com.netx.analyzer

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 14, 25)
    private val panel = Color.rgb(21, 28, 44)
    private val panel2 = Color.rgb(28, 37, 57)
    private val white = Color.rgb(240, 245, 255)
    private val muted = Color.rgb(151, 165, 190)
    private val cyan = Color.rgb(50, 210, 220)
    private val green = Color.rgb(66, 220, 155)
    private val executor = Executors.newSingleThreadExecutor()
    private lateinit var root: LinearLayout
    private var currentPage = "home"
    private var lastDown = "--"
    private var lastUp = "--"
    private var lastPing = "--"
    private var lastIp = "Checking…"

    private val services = listOf(
        Service("Google", "www.google.com"),
        Service("YouTube", "www.youtube.com"),
        Service("TikTok", "www.tiktok.com"),
        Service("Instagram", "www.instagram.com"),
        Service("Facebook", "www.facebook.com"),
        Service("Browser", "example.com"),
        Service("Free Fire", "ff.garena.com"),
        Service("Google Drive", "drive.google.com"),
        Service("Telegram", "telegram.org")
    )

    data class Service(val name: String, val host: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
        refreshNetworkInfo()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()

    private fun makeRoot(): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(28))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { setFillViewport(true); addView(root) }
        setContentView(scroll)
        return root
    }

    private fun text(value: String, size: Float, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }

    private fun addSpace(parent: LinearLayout, height: Int = 12) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun card(parent: LinearLayout): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(15))
            setBackgroundColor(panel)
        }
        val lp = LinearLayout.LayoutParams(-1, -2)
        lp.bottomMargin = dp(12)
        parent.addView(box, lp)
        return box
    }

    private fun button(label: String, action: () -> Unit): TextView =
        text(label, 14f, bg, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(13), dp(16), dp(13))
            setBackgroundColor(cyan)
            setOnClickListener { action() }
        }

    private fun header(title: String, subtitle: String) {
        root.addView(text("NETRIVO  /  WIFI SPEED TEST", 12f, cyan, true))
        addSpace(root, 8)
        root.addView(text(title, 27f, white, true))
        addSpace(root, 4)
        root.addView(text(subtitle, 13f, muted))
        addSpace(root, 20)
    }

    private fun showHome() {
        currentPage = "home"
        makeRoot()
        header("NetriVo", "WiFi Speed Test • Your network, clearly measured.")
        val hero = card(root)
        hero.addView(text("DOWNLOAD SPEED", 11f, muted, true))
        addSpace(hero, 5)
        hero.addView(text(lastDown, 38f, green, true))
        hero.addView(text("Mbps", 12f, muted))
        addSpace(hero, 14)
        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        stats.addView(metric("UPLOAD", lastUp), LinearLayout.LayoutParams(0, -2, 1f))
        stats.addView(metric("PING", lastPing), LinearLayout.LayoutParams(0, -2, 1f))
        hero.addView(stats)
        val testBtn = button("RUN SPEED TEST", ::runSpeedTest)
        val testLp = LinearLayout.LayoutParams(-1, -2); testLp.topMargin = dp(16)
        hero.addView(testBtn, testLp)
        root.addView(text("NETWORK INFORMATION", 12f, cyan, true))
        addSpace(root, 10)
        val info = card(root)
        info.addView(infoRow("Public / ISP IP", lastIp))
        info.addView(infoRow("Connection", connectionType()))
        info.addView(infoRow("WiFi name", wifiName()))
        info.addView(infoRow("Network status", if (isConnected()) "Connected" else "Offline"))
        addSpace(root, 4)
        root.addView(button("MORE DETAILS  →", ::showDetails))
        addSpace(root, 10)
        root.addView(text("Measurements depend on your connection and test server.", 11f, muted))
    }

    private fun metric(label: String, value: String): LinearLayout {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        box.addView(text(label, 10f, muted, true))
        addSpace(box, 4)
        box.addView(text(value, 20f, white, true))
        return box
    }

    private fun infoRow(label: String, value: String): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        row.addView(text(label, 13f, muted), LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(text(value, 13f, white, true))
        return row
    }

    private fun showDetails() {
        currentPage = "details"
        makeRoot()
        root.addView(text("←  BACK", 13f, cyan, true).apply {
            setPadding(0, 0, 0, dp(18)); setOnClickListener { showHome() }
        })
        header("More details", "Each service is checked separately.")
        root.addView(text("SERVICE CONNECTION CHECKS", 11f, cyan, true))
        addSpace(root, 10)
        services.forEach { service ->
            val c = card(root)
            c.addView(text(service.name, 17f, white, true))
            addSpace(c, 4)
            c.addView(text(service.host, 11f, muted))
            addSpace(c, 9)
            val status = text("Not tested yet", 12f, muted)
            c.addView(status)
            val check = text("CHECK CONNECTION", 11f, cyan, true).apply {
                setPadding(0, dp(10), 0, 0)
                setOnClickListener {
                    status.text = "Checking…"
                    executor.execute {
                        val result = checkHost(service.host)
                        runOnUiThread { status.text = result }
                    }
                }
            }
            c.addView(check)
            addSpace(c, 5)
            c.addView(text("Download / Upload speed: Not directly available", 11f, muted))
        }
        addSpace(root, 8)
        root.addView(text("Why no per-app speed? These services do not provide a public, comparable speed-test API. The main speed test measures your internet connection using a separate test server; it is not an app-specific speed.", 12f, muted))
    }

    private fun isConnected(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun connectionType(): String {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "Offline"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WiFi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Other"
        }
    }

    private fun wifiName(): String {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "Unavailable"
        return if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) "Connected (SSID restricted by Android)" else "N/A"
    }

    private fun refreshNetworkInfo() {
        executor.execute {
            val ip = try {
                requestText("https://api.ipify.org", 8000).trim()
            } catch (_: Exception) { "Unavailable" }
            runOnUiThread {
                lastIp = ip
                if (currentPage == "home") showHome()
            }
        }
    }

    private fun runSpeedTest() {
        if (currentPage != "home") return
        val progress = text("Testing download and upload…", 12f, cyan)
        root.addView(progress)
        executor.execute {
            try {
                val bytes = 5_000_000
                val start = System.nanoTime()
                val conn = URL("https://speed.cloudflare.com/__down?bytes=$bytes").openConnection() as HttpURLConnection
                conn.connectTimeout = 12000; conn.readTimeout = 20000
                conn.setRequestProperty("Cache-Control", "no-cache")
                var total = 0L
                conn.inputStream.use { input ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) { val n = input.read(buffer); if (n < 0) break; total += n }
                }
                conn.disconnect()
                val seconds = (System.nanoTime() - start) / 1e9
                val down = if (seconds > 0) total * 8 / seconds / 1_000_000 else 0.0

                val uploadData = ByteArray(1_000_000)
                val upStart = System.nanoTime()
                val upConn = URL("https://speed.cloudflare.com/__up").openConnection() as HttpURLConnection
                upConn.requestMethod = "POST"; upConn.doOutput = true
                upConn.connectTimeout = 12000; upConn.readTimeout = 20000
                upConn.setRequestProperty("Content-Type", "application/octet-stream")
                upConn.setFixedLengthStreamingMode(uploadData.size)
                upConn.outputStream.use { it.write(uploadData) }
                val code = upConn.responseCode
                if (code in 200..299) upConn.inputStream?.close()
                upConn.disconnect()
                val upSeconds = (System.nanoTime() - upStart) / 1e9
                val up = if (upSeconds > 0 && code in 200..299) uploadData.size * 8 / upSeconds / 1_000_000 else 0.0

                val pingStart = System.nanoTime()
                requestText("https://www.google.com/generate_204", 8000)
                val ping = (System.nanoTime() - pingStart) / 1_000_000
                runOnUiThread {
                    lastDown = String.format("%.2f", down)
                    lastUp = if (up > 0) String.format("%.2f", up) else "Failed"
                    lastPing = "$ping ms"
                    if (currentPage == "home") showHome()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    progress.text = "Test failed. Check your connection and try again."
                    progress.setTextColor(Color.rgb(255, 130, 130))
                }
            }
        }
    }

    private fun requestText(address: String, timeout: Int): String {
        val c = URL(address).openConnection() as HttpURLConnection
        c.connectTimeout = timeout; c.readTimeout = timeout
        c.setRequestProperty("User-Agent", "NetXAnalyzer/1.0")
        return try { c.inputStream.bufferedReader().use { it.readText() } } finally { c.disconnect() }
    }

    private fun checkHost(host: String): String {
        return try {
            val start = System.nanoTime()
            val c = URL("https://$host").openConnection() as HttpURLConnection
            c.requestMethod = "HEAD"; c.connectTimeout = 7000; c.readTimeout = 7000
            val code = c.responseCode
            c.disconnect()
            val ms = (System.nanoTime() - start) / 1_000_000
            "Reachable • HTTP $code • ${ms} ms"
        } catch (_: Exception) { "Unavailable / blocked / timed out" }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
