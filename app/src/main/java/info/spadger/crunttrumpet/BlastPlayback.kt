package info.spadger.crunttrumpet

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// The listener and activity share playback on the main thread.
internal object BlastPlayback {
    private data class Alert(val message: String, val startedAt: Long, val durationMillis: Long)

    private val handler = Handler(Looper.getMainLooper())
    private var nextFrame: Runnable? = null

    var activityResumed = false
    var frame by mutableStateOf<TrumpetBlast?>(null)
        private set

    fun start(context: Context, message: String, seconds: Int) {
        if (seconds !in 1..60) return
        stop()
        val alert = Alert(message, SystemClock.elapsedRealtime(), seconds * 1_000L)
        update(context.applicationContext, alert)
    }

    fun stop() {
        nextFrame?.let(handler::removeCallbacks)
        nextFrame = null
        frame = null
    }

    private fun update(context: Context, alert: Alert) {
        val remaining = remainingMillis(alert)
        if (remaining <= 0) {
            stop()
            return
        }

        val elapsed = alert.durationMillis - remaining
        val colour = if (elapsed / 1_000 % 2 == 0L) Color.RED else Color.BLUE
        frame = TrumpetBlast(alert.message, colour)

        if (!activityResumed && Settings.canDrawOverlays(context)) {
            try {
                context.startActivity(
                    Intent(context, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                )
            } catch (error: SecurityException) {
                Log.w("BlastPlayback", "Android blocked reopening the alert", error)
            }
        }

        nextFrame = Runnable { update(context, alert) }.also {
            handler.postDelayed(it, (1_000 - elapsed % 1_000).coerceAtMost(remaining))
        }
    }

    private fun remainingMillis(alert: Alert): Long =
        alert.durationMillis - (SystemClock.elapsedRealtime() - alert.startedAt)
}
