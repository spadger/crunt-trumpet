package info.spadger.cruntclient

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private const val MinSeconds = 1
private const val MaxSeconds = 60

@Composable
internal fun BlastScreen(
    defaultMessage: String,
    sendStatus: SendStatus,
    onSend: (String, Int) -> Unit,
) {
    var message by rememberSaveable { mutableStateOf(defaultMessage) }
    var seconds by rememberSaveable { mutableIntStateOf(10) }
    val focusManager = LocalFocusManager.current
    val sending = sendStatus == SendStatus.Sending

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing).imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BlastHeader()

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text(stringResource(R.string.message_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            minLines = 3,
                            maxLines = 6,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                            ),
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        DurationControl(seconds = seconds, onChange = { seconds = it })
                    }
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onSend(message, seconds)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = message.isNotBlank() && !sending,
                ) {
                    if (sending) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(end = 10.dp).size(18.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp,
                        )
                    }
                    Text(stringResource(if (sending) R.string.sending_blast else R.string.send_blast))
                }

                SendFeedback(sendStatus)
            }
        }
    }
}

@Composable
private fun BlastHeader() {
    Surface(shape = RoundedCornerShape(28.dp), color = Color(0xFF103C32)) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF102F2A), Color(0xFF185647))))
                .padding(22.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = Color(0xFFAAE9D2),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = stringResource(R.string.screen_title),
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = stringResource(R.string.screen_description),
                        color = Color(0xFFD8EEE6),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                if (this@BoxWithConstraints.maxWidth >= 260.dp) {
                    Waveform()
                }
            }
        }
    }
}

@Composable
private fun Waveform() {
    Surface(
        modifier = Modifier.size(56.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF2B6455),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(28.dp)) {
                val amplitudes = listOf(0.20f, 0.48f, 0.80f, 0.48f, 0.20f)
                amplitudes.forEachIndexed { index, amplitude ->
                    val x = size.width * (index + 1) / (amplitudes.size + 1)
                    val halfHeight = size.height * amplitude / 2
                    drawLine(
                        color = Color(0xFFC8F5E5),
                        start = Offset(x, center.y - halfHeight),
                        end = Offset(x, center.y + halfHeight),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun DurationControl(seconds: Int, onChange: (Int) -> Unit) {
    val durationLabel = stringResource(R.string.duration_label)
    val durationDescription = pluralStringResource(R.plurals.duration_accessible, seconds, seconds)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = durationLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.duration_seconds, seconds),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        .semantics { contentDescription = durationDescription },
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DurationButton(
                symbol = "−",
                description = stringResource(R.string.decrease_duration),
                enabled = seconds > MinSeconds,
                onClick = { onChange(seconds - 1) },
            )
            Slider(
                value = seconds.toFloat(),
                onValueChange = { onChange(it.roundToInt()) },
                valueRange = MinSeconds.toFloat()..MaxSeconds.toFloat(),
                modifier = Modifier.weight(1f).semantics {
                    contentDescription = durationLabel
                    stateDescription = durationDescription
                },
            )
            DurationButton(
                symbol = "+",
                description = stringResource(R.string.increase_duration),
                enabled = seconds < MaxSeconds,
                onClick = { onChange(seconds + 1) },
            )
        }
    }
}

@Composable
private fun DurationButton(
    symbol: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.semantics { contentDescription = description },
    ) {
        Text(text = symbol, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun SendFeedback(status: SendStatus) {
    val label = when (status) {
        SendStatus.Sent -> R.string.blast_sent
        SendStatus.Failed -> R.string.blast_failed
        SendStatus.Idle, SendStatus.Sending -> return
    }
    val colors = MaterialTheme.colorScheme
    val failed = status == SendStatus.Failed
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = RoundedCornerShape(16.dp),
        color = if (failed) colors.errorContainer else colors.primaryContainer,
        contentColor = if (failed) colors.onErrorContainer else colors.onPrimaryContainer,
    ) {
        Text(
            text = stringResource(label),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Preview(name = "Light", widthDp = 412, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark", widthDp = 412, heightDp = 760, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BlastScreenPreview() {
    var sendStatus by remember { mutableStateOf(SendStatus.Idle) }
    ClientTheme {
        BlastScreen(
            defaultMessage = stringResource(R.string.default_message),
            sendStatus = sendStatus,
            onSend = { _, _ -> sendStatus = SendStatus.Sent },
        )
    }
}
