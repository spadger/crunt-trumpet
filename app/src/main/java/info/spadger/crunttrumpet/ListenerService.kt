package info.spadger.crunttrumpet

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.Network
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.pusher.client.Pusher
import com.pusher.client.PusherOptions
import com.pusher.client.connection.ConnectionEventListener
import com.pusher.client.connection.ConnectionState
import com.pusher.client.connection.ConnectionStateChange
import org.json.JSONException
import org.json.JSONObject
import java.time.Instant
import java.time.format.DateTimeParseException

class ListenerService : Service() {
    override fun onBind(p0: Intent?): IBinder? {
        TODO("Not yet implemented")
    }

    private var pusher: Pusher? = null
    private val handler = Handler(Looper.getMainLooper())
    private val connectivity by lazy { getSystemService(ConnectivityManager::class.java) }
    private val reconnect = Runnable {
        pusher?.takeIf { it.connection.state == ConnectionState.DISCONNECTED }?.connect()
    }
    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            if (pusher?.connection?.state == ConnectionState.DISCONNECTED) {
                handler.removeCallbacks(reconnect)
                reconnect.run()
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "superchan"
        private const val RECONNECT_DELAY_MILLIS = 30_000L
    }

    override fun onCreate() {
        super.onCreate()
        connectivity.registerDefaultNetworkCallback(networkCallback, handler)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.e("start", "starting!")

        val notification = createServiceNotification()
        startForeground(1, notification)


        if (pusher == null) {
            pusher = connectPusher()
        }

        super.onStartCommand(intent, flags, startId)
        return START_STICKY
    }

    override fun onDestroy() {
        val client = pusher
        pusher = null
        connectivity.unregisterNetworkCallback(networkCallback)
        handler.removeCallbacksAndMessages(null)
        client?.disconnect()
        BlastPlayback.stop()
        super.onDestroy()
    }

    private fun showBlast(data: String) {
        val message: String
        val seconds: Int
        val expiresAt: Instant?
        try {
            val payload = JSONObject(data)
            message = payload.getString("message")
            seconds = payload.getInt("numSeconds")
            expiresAt = if (payload.has("ttl")) Instant.parse(payload.getString("ttl")) else null
        } catch (error: JSONException) {
            Log.w("Pusher", "Ignoring malformed blast payload", error)
            return
        } catch (_: DateTimeParseException) {
            Log.w("Pusher", "Ignoring blast with invalid ttl")
            return
        }
        handler.post {
            if (expiresAt != null && !expiresAt.isAfter(Instant.now())) return@post
            if (pusher != null) BlastPlayback.start(this, message, seconds)
        }
    }

    private fun connectPusher(): Pusher {
        val options = PusherOptions()
        options.setCluster("eu");

        your api key here...
        val pusher = Pusher("xxx", options)

        pusher.subscribe("general").bind("message") { event -> showBlast(event.data) }
        pusher.connect(object : ConnectionEventListener {
            override fun onConnectionStateChange(change: ConnectionStateChange) {
                Log.i(
                    "Pusher",
                    "State changed from ${change.previousState} to ${change.currentState}"
                )
                handler.post {
                    if (this@ListenerService.pusher !== pusher) return@post
                    handler.removeCallbacks(reconnect)
                    // The SDK stops retrying when it reaches DISCONNECTED.
                    if (change.currentState == ConnectionState.DISCONNECTED) {
                        handler.postDelayed(reconnect, RECONNECT_DELAY_MILLIS)
                    }
                }
            }

            override fun onError(
                message: String?,
                code: String?,
                e: Exception?
            ) {
                Log.e(
                    "Pusher",
                    "There was a problem connecting! code ($code), message ($message), exception($e)"
                )
            }
        }, ConnectionState.ALL)

        return pusher
    }

    private fun createServiceNotification(): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
            .setAction(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .addFlags(Intent.FLAG_FROM_BACKGROUND)
            .addFlags(Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)



        val pendingIntent = PendingIntent.getActivity(
            this.applicationContext,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val channel =
            NotificationChannel(CHANNEL_ID, "PuppyBoggle", NotificationManager.IMPORTANCE_DEFAULT)
                .apply {
                    lightColor = Color.BLUE
                    lockscreenVisibility = Notification.VISIBILITY_PRIVATE
                }

        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle("PuppyBoggle")
            .setContentText("I'll tell you when it's time to stop...")
            .setSmallIcon(android.R.drawable.sym_def_app_icon)
            .setContentIntent(pendingIntent)
            .setOngoing(false)
            .setAutoCancel(true)
            .setChannelId(CHANNEL_ID)
            .setCategory(Notification.CATEGORY_ALARM)
            .setPriority(NotificationManager.IMPORTANCE_MAX)
            .build()
        return notification
    }
}
