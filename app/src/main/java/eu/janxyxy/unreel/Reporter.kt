package eu.janxyxy.unreel

import android.os.SystemClock
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Sends tiny events to your own server: "active" (Instagram is in use, at most once a minute) and
 * "block" (a Reel was blocked). Just the kind, no content, no account data. Off until a token is set.
 * Fire and forget: when there is no connection the event is dropped.
 */
object Reporter {
    private const val ACTIVE_GAP_MS = 60_000L
    private val executor = Executors.newSingleThreadExecutor()
    private var lastActive = 0L

    fun active(prefs: Prefs) {
        val now = SystemClock.elapsedRealtime()
        if (lastActive != 0L && now - lastActive < ACTIVE_GAP_MS) return
        lastActive = now
        send(prefs, "active")
    }

    fun block(prefs: Prefs) = send(prefs, "block")

    private fun send(prefs: Prefs, kind: String) {
        val token = prefs.reportToken
        if (token.isEmpty()) return
        val url = prefs.reportUrl
        executor.execute {
            try {
                val c = URL(url).openConnection() as HttpURLConnection
                c.requestMethod = "POST"
                c.connectTimeout = 8_000
                c.readTimeout = 8_000
                c.doOutput = true
                c.setRequestProperty("Authorization", "Bearer $token")
                c.setRequestProperty("Content-Type", "application/json")
                c.outputStream.use { it.write("{\"kind\":\"$kind\"}".toByteArray()) }
                c.responseCode
                c.disconnect()
            } catch (_: Exception) {
            }
        }
    }
}
