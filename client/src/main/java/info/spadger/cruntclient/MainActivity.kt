package info.spadger.cruntclient

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pusher.rest.Pusher
import com.pusher.rest.data.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant

class MainActivity : ComponentActivity() {
    private val sender by viewModels<BlastSender>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClientTheme {
                BlastScreen(
                    defaultMessage = getString(R.string.default_message),
                    sendStatus = sender.status,
                    onSend = sender::send,
                )
            }
        }
    }
}

internal enum class SendStatus {
    Idle, Sending, Sent, Failed,
}

internal class BlastSender : ViewModel() {
    private val pusher by lazy {
        your api key here...
        Pusher("xxx", "xxx", "xxx").apply {
            setCluster("eu")
            setEncrypted(true)
        }
    }

    var status by mutableStateOf(SendStatus.Idle)
        private set

    fun send(message: String, seconds: Int) {
        if (status == SendStatus.Sending || message.isBlank()) return
        status = SendStatus.Sending

        viewModelScope.launch {
            val sent = withContext(Dispatchers.IO) {
                try {
                    val payload = mapOf(
                        "message" to message,
                        "numSeconds" to seconds,
                        "ttl" to Instant.now().plusSeconds(seconds.toLong() + 30).toString(),
                    )
                    pusher.trigger("general", "message", payload).status == Result.Status.SUCCESS
                } catch (error: RuntimeException) {
                    Log.w("BlastSender", "Unable to send blast (${error.javaClass.simpleName})")
                    false
                }
            }
            status = if (sent) SendStatus.Sent else SendStatus.Failed
        }
    }
}
