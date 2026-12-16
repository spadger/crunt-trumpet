package info.spadger.crunttrumpet

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    private var canReopenAlerts by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)

        setContent {
            val blast = BlastPlayback.frame
            BackHandler(enabled = blast != null) {}
            TrumpetScreen(
                blast = blast,
                onEnableReopening = if (canReopenAlerts) null else ::openReopeningSettings,
            )
        }

        startForegroundService(Intent(this, ListenerService::class.java))
    }

    override fun onResume() {
        super.onResume()
        canReopenAlerts = Settings.canDrawOverlays(this)
        BlastPlayback.activityResumed = true
    }

    override fun onPause() {
        BlastPlayback.activityResumed = false
        super.onPause()
    }

    private fun openReopeningSettings() {
        startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
        )
    }
}

class StartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.w("BOOT", "YEah, booting now!")

        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            context.startForegroundService(Intent(context, ListenerService::class.java))
        }
    }
}
