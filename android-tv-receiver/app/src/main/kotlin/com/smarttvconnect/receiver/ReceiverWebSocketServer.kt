package com.smarttvconnect.receiver

import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.view.View
import android.webkit.WebView
import android.widget.ImageView
import android.widget.TextView
import org.java_websocket.WebSocket
import org.java_websocket.handshake.ClientHandshake
import org.java_websocket.server.WebSocketServer
import org.json.JSONObject
import java.net.InetSocketAddress

class ReceiverWebSocketServer(
    private val pairingCode: String,
    private val status: TextView,
    private val imageView: ImageView,
    private val webView: WebView,
    private val onSessionEnded: () -> Unit
) : WebSocketServer(InetSocketAddress(8765)) {
    private val main = Handler(Looper.getMainLooper())
    private var pairedSocket: WebSocket? = null
    private var sessionId = ""

    override fun onOpen(conn: WebSocket, handshake: ClientHandshake) {
        main.post { status.text = "Connection request received\nWaiting for pairing code..." }
    }
    override fun onClose(conn: WebSocket, code: Int, reason: String, remote: Boolean) {
        if (conn == pairedSocket) { pairedSocket = null; main.post { status.text = "Ready to pair\nConnection closed"; onSessionEnded() } }
    }
    override fun onError(conn: WebSocket?, ex: Exception) { main.post { status.text = "Connection error\n${ex.message ?: "unknown"}" } }
    override fun onStart() { main.post { status.text = "Ready to pair\nListening on port 8765" } }
    override fun onMessage(conn: WebSocket, message: String) {
        try {
            val msg = JSONObject(message)
            when (msg.optString("type")) {
                "Pair" -> {
                    if (msg.optString("pairingCode") != pairingCode) { conn.send(JSONObject().put("type", "PairingRejected").toString()); conn.close(1008, "invalid pairing code"); return }
                    pairedSocket = conn; sessionId = msg.optString("sessionId")
                    conn.send(JSONObject().put("type", "PairingAccepted").put("sessionId", sessionId).toString())
                    main.post { status.text = "Connected\nAuthorized computer" }
                }
                "image" -> if (conn == pairedSocket) {
                    val bytes = Base64.decode(msg.getString("base64"), Base64.DEFAULT)
                    main.post { imageView.visibility = View.VISIBLE; webView.visibility = View.GONE; imageView.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size)); status.text = "Content displayed\nImage"; conn.send(JSONObject().put("type", "ContentDisplayed").put("sessionId", sessionId).toString()) }
                }
                "url" -> if (conn == pairedSocket) {
                    val url = msg.getString("url")
                    main.post { imageView.visibility = View.GONE; webView.visibility = View.VISIBLE; webView.loadUrl(url); status.text = "Content displayed\nURL"; conn.send(JSONObject().put("type", "ContentDisplayed").put("sessionId", sessionId).toString()) }
                }
                "input" -> if (conn == pairedSocket) main.post { status.text = "Remote input received\n${msg.optString("key")}" }
                "EndSession" -> if (conn == pairedSocket) { conn.send(JSONObject().put("type", "SessionEnded").toString()); conn.close(1000, "session-ended"); main.post { onSessionEnded() } }
            }
        } catch (e: Exception) { conn.send(JSONObject().put("type", "Error").put("message", e.message ?: "invalid message").toString()) }
    }
}
