package com.smarttvconnect.receiver

import android.app.Activity
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Bundle
import android.graphics.Color
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebView
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.security.SecureRandom

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var image: ImageView
    private lateinit var web: WebView
    private val code: String = (100000 + SecureRandom().nextInt(900000)).toString()
    private var server: ReceiverWebSocketServer? = null
    private var nsdManager: NsdManager? = null
    private var registration: NsdManager.RegistrationListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        render()
        startReceiver()
    }
    private fun render() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 32, 48, 32); setBackgroundColor(Color.rgb(3,20,39)); isFocusableInTouchMode = true; requestFocus() }
        val title = TextView(this).apply { text = "Smart TV Connect\nAndroid TV Receiver"; textSize = 30f; setTextColor(Color.WHITE) }
        val pairing = TextView(this).apply { text = "PAIRING CODE\n$code"; textSize = 28f; setTextColor(Color.rgb(176,200,241)); setPadding(0,32,0,20) }
        status = TextView(this).apply { text = "Starting receiver..."; textSize = 18f; setTextColor(Color.WHITE) }
        image = ImageView(this).apply { adjustViewBounds = true; scaleType = ImageView.ScaleType.FIT_CENTER; visibility = View.GONE }
        web = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            visibility = View.GONE
        }
        val end = Button(this).apply { text = "End session"; isFocusable = true; setOnClickListener { server?.broadcast("{\"type\":\"SessionEnded\"}"); server?.stop(); resetStandby() } }
        root.addView(title); root.addView(pairing); root.addView(status); root.addView(image, LinearLayout.LayoutParams(-1, 0, 1f)); root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f)); root.addView(end); setContentView(root)
    }
    private fun startReceiver() {
        server = ReceiverWebSocketServer(code, status, image, web) { resetStandby() }
        server?.start(); advertisePort(8765)
    }
    private fun advertisePort(port: Int) {
        val info = NsdServiceInfo().apply { serviceName = "Smart TV Connect Receiver"; serviceType = "_smarttvconnect._tcp"; this.port = port }
        nsdManager = getSystemService(NSD_SERVICE) as NsdManager
        registration = object : NsdManager.RegistrationListener { override fun onServiceRegistered(i: NsdServiceInfo) { status.text = "Ready to pair\nListening on port ${i.port}" }; override fun onRegistrationFailed(i: NsdServiceInfo, e: Int) { status.text = "Discovery unavailable\nUse IP and port 8765" }; override fun onServiceUnregistered(i: NsdServiceInfo) {}; override fun onUnregistrationFailed(i: NsdServiceInfo,e:Int){} }
        nsdManager?.registerService(info, NsdManager.PROTOCOL_DNS_SD, registration)
    }
    private fun resetStandby() { image.visibility = View.GONE; web.visibility = View.GONE; status.text = "Ready to pair\nWaiting for authorized computer..." }
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean { val key = when (keyCode) { KeyEvent.KEYCODE_DPAD_UP -> "UP"; KeyEvent.KEYCODE_DPAD_DOWN -> "DOWN"; KeyEvent.KEYCODE_DPAD_LEFT -> "LEFT"; KeyEvent.KEYCODE_DPAD_RIGHT -> "RIGHT"; KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> "OK"; KeyEvent.KEYCODE_BACK -> { resetStandby(); "BACK" }; else -> return super.onKeyDown(keyCode,event) }; server?.broadcast("{\"type\":\"input\",\"key\":\"$key\"}"); status.text = "Remote input received\n$key"; return true }
    override fun onDestroy() { registration?.let { nsdManager?.unregisterService(it) }; server?.stop(); super.onDestroy() }
}
