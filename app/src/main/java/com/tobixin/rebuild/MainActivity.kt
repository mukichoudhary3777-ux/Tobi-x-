package com.tobixin.rebuild

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Properties
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val io = Executors.newSingleThreadExecutor()
    private var supabaseUrl = ""
    private var publishableKey = ""
    @Volatile private var keyVerified = false
    @Volatile private var selectedGame = "com.dts.freefiremax"
    @Volatile private var selectedSurfaceMode = 1

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadConfig()
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(AndroidBridge(), "Android")
        setContentView(web)
        web.loadUrl("file:///android_asset/ui/index.html")
    }

    private fun loadConfig() {
        val p = Properties()
        assets.open("supabase-config.properties").use { p.load(it) }
        supabaseUrl = p.getProperty("SUPABASE_URL", "").trim().trimEnd('/')
        publishableKey = p.getProperty("SUPABASE_PUBLISHABLE_KEY", "").trim()
    }

    private fun js(script: String) = runOnUiThread { if (::web.isInitialized) web.evaluateJavascript(script, null) }
    private fun toast(message: String) = runOnUiThread { Toast.makeText(this, message, Toast.LENGTH_LONG).show() }

    private fun checkRoot() {
        io.execute {
            val rooted = try {
                val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
                val output = process.inputStream.bufferedReader().use { it.readText() }
                val exit = process.waitFor()
                exit == 0 && output.contains("uid=0")
            } catch (_: Exception) { false }
            js("updateRootStatus('${if (rooted) "Granted" else "Not available"}', $rooted)")
            toast(if (rooted) "Root access is available" else "Root access was not granted or this phone is not rooted")
        }
    }

    private fun launchSelectedGame() {
        val candidates = if (selectedGame == "com.garena.game.ffi") {
            listOf("com.garena.game.ffi", "com.dts.freefireth")
        } else {
            listOf("com.dts.freefiremax")
        }
        val launchIntent = candidates.firstNotNullOfOrNull { packageName ->
            try { packageManager.getLaunchIntentForPackage(packageName) } catch (_: Exception) { null }
        }
        if (launchIntent == null) {
            toast("Selected game is not installed. Install it first, then try again.")
            js("appendLaunchDiag('GAME CHECK', false, 'Selected game not installed')")
            return
        }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(launchIntent)
        toast("Opening selected game")
        js("appendLaunchDiag('GAME LAUNCH', true, 'Opened installed game')")
    }

    inner class AndroidBridge {
        @JavascriptInterface fun verifyKey(key: String) {
            if (key.isBlank()) { keyVerified = false; js("updateKeyStatus('Please enter your license key', false)"); return }
            if (supabaseUrl.isBlank() || publishableKey.isBlank() || publishableKey.startsWith("PASTE_")) {
                keyVerified = false
                js("updateKeyStatus('Supabase key is not configured', false)")
                return
            }
            io.execute {
                var conn: HttpURLConnection? = null
                try {
                    val endpoint = URL("$supabaseUrl/rest/v1/rpc/verify_license_key")
                    conn = (endpoint.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        connectTimeout = 15000
                        readTimeout = 15000
                        doOutput = true
                        setRequestProperty("apikey", publishableKey)
                        setRequestProperty("Authorization", "Bearer $publishableKey")
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Accept", "application/json")
                    }
                    val body = JSONObject().put("p_license_key", key.trim()).toString()
                    conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                    val code = conn.responseCode
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    val response = stream?.bufferedReader()?.use { it.readText() } ?: ""
                    if (code !in 200..299) throw IllegalStateException("Server error $code")
                    val valid = response.trim().equals("true", ignoreCase = true)
                    keyVerified = valid
                    if (valid) {
                        js("updateKeyStatus('License active', true); setKeyCreator('TOBI × RIN'); updateDeviceOS('Android'); showDashboard();")
                    } else {
                        js("updateKeyStatus('Invalid, expired, or inactive key', false)")
                    }
                } catch (_: Exception) {
                    keyVerified = false
                    js("updateKeyStatus('Could not contact license server', false)")
                } finally { conn?.disconnect() }
            }
        }

        @JavascriptInterface fun isKeyVerified(): Boolean = keyVerified
        @JavascriptInterface fun getSavedKey(): String = ""
        @JavascriptInterface fun getKeyCreator(): String = "TOBI × RIN"
        @JavascriptInterface fun isAudioMuted(): Boolean = false
        @JavascriptInterface fun isVideoEnabled(): Boolean = true
        @JavascriptInterface fun setAudioMuted(value: Boolean) {}
        @JavascriptInterface fun setVideoEnabled(value: Boolean) {}
        @JavascriptInterface fun setCurrentScreen(value: String) {}
        @JavascriptInterface fun getSelectedGame(): String = selectedGame
        @JavascriptInterface fun getSelectedSurfaceMode(): String = selectedSurfaceMode.toString()

        @JavascriptInterface fun selectGame(value: String) {
            selectedGame = if (value == "com.garena.game.ffi" || value == "com.dts.freefireth") "com.garena.game.ffi" else "com.dts.freefiremax"
            toast("Game selection saved")
        }

        @JavascriptInterface fun selectSurfaceMode(value: Int) {
            selectedSurfaceMode = if (value == 0) 0 else 1
            runOnUiThread {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                    startActivity(intent)
                    toast("Allow Display over other apps, then select overlay mode again")
                } else {
                    startService(Intent(this@MainActivity, FloatingOverlayService::class.java))
                    toast("TOBI × RIN floating overlay started")
                }
            }
        }

        @JavascriptInterface fun selectAndroidVersion(value: String) { toast("Android version profile is informational only in this rebuild") }
        @JavascriptInterface fun requestRoot() { checkRoot() }
        @JavascriptInterface fun deployPayload(value: String) {
            if (!keyVerified) { toast("Verify an active license key first"); return }
            runOnUiThread { launchSelectedGame() }
        }
        @JavascriptInterface fun stopHack() {
            runOnUiThread {
                stopService(Intent(this@MainActivity, FloatingOverlayService::class.java))
                toast("TOBI × RIN overlay stopped. No game processes were modified.")
            }
        }
        @JavascriptInterface fun backToDash() { js("showDashboard()") }
        @JavascriptInterface fun checkLaunchStatus() {
            val installed = packageManager.getLaunchIntentForPackage(selectedGame) != null
            toast(if (installed) "Selected game is installed" else "Selected game is not installed")
            js("appendLaunchDiag('GAME STATUS', $installed, '${if (installed) "Installed" else "Not installed"}')")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        io.shutdownNow()
        if (::web.isInitialized) web.destroy()
    }
}
