package info.spadger.crunttrumpet

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

internal data class TrumpetBlast(val message: String, val colour: Int)

private val Ink = Color(0xFF151018)
private val Paper = Color(0xFFFFF7EE)
private val AlertYellow = Color(0xFFFFE144)
private val IdleCoral = Color(0xFFFF796F)

@Composable
internal fun TrumpetScreen(blast: TrumpetBlast?, onEnableReopening: (() -> Unit)? = null) {
    val active = blast != null
    val accent = if (active) AlertYellow else IdleCoral
    val background = when (blast?.colour) {
        null -> Ink
        AndroidColor.RED -> Color(0xFFE10036)
        AndroidColor.BLUE -> Color(0xFF203BF5)
        else -> Color(blast.colour)
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize().background(background)) {
            BurstLines(
                modifier = Modifier.matchParentSize(),
                color = accent.copy(alpha = if (active) 0.38f else 0.14f),
            )
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.TopCenter,
            ) {
                val contentHeight = maxHeight
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = contentHeight)
                        .padding(horizontal = 22.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = Paper,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                    )
                    BlastPoster(blast = blast, accent = accent)
                    if (blast == null && onEnableReopening != null) {
                        Button(
                            onClick = onEnableReopening,
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Ink),
                        ) {
                            Text(stringResource(R.string.enable_alert_reopening))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlastPoster(blast: TrumpetBlast?, accent: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = Ink,
        contentColor = Paper,
        border = BorderStroke(2.dp, accent),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            TrumpetMark(accent)
            if (blast != null) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = accent,
                    contentColor = Ink,
                ) {
                    Text(
                        text = stringResource(R.string.incoming_blast),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                    )
                }
            }

            Text(
                text = blast?.message ?: stringResource(R.string.yoho),
                modifier = Modifier.fillMaxWidth().semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.5).sp,
                textAlign = TextAlign.Center,
            )

            if (blast == null) {
                Text(
                    text = stringResource(R.string.waiting_for_blast),
                    color = Color(0xFFD2BEC8),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun TrumpetMark(accent: Color) {
    Surface(
        modifier = Modifier.size(72.dp).rotate(-8f),
        shape = RoundedCornerShape(20.dp),
        color = accent,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(46.dp)) {
                val unit = size.width / 24
                val horn = Path().apply {
                    moveTo(2 * unit, 9 * unit)
                    lineTo(7 * unit, 9 * unit)
                    lineTo(15 * unit, 5 * unit)
                    lineTo(15 * unit, 17 * unit)
                    lineTo(7 * unit, 13 * unit)
                    lineTo(2 * unit, 13 * unit)
                    close()
                }
                drawPath(horn, color = Ink)
                drawLine(
                    color = Ink,
                    start = Offset(6 * unit, 12 * unit),
                    end = Offset(8 * unit, 17 * unit),
                    strokeWidth = 2 * unit,
                    cap = StrokeCap.Round,
                )
                for (direction in -1..1) {
                    drawLine(
                        color = Ink,
                        start = Offset(18 * unit, (11 + 3 * direction) * unit),
                        end = Offset(22 * unit, (11 + 5 * direction) * unit),
                        strokeWidth = 1.4f * unit,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun BurstLines(modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val reach = maxOf(size.width, size.height) * 0.78f
        for (ray in 0 until 24) {
            val angle = ray * (Math.PI / 12)
            val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
            drawLine(
                color = color,
                start = center + direction * (size.minDimension * 0.36f),
                end = center + direction * reach,
                strokeWidth = if (ray % 2 == 0) 5.dp.toPx() else 1.dp.toPx(),
            )
        }
    }
}

@Preview(name = "Waiting", widthDp = 412, heightDp = 760)
@Composable
private fun TrumpetIdlePreview() = TrumpetScreen(blast = null, onEnableReopening = {})

@Preview(name = "Red blast", widthDp = 412, heightDp = 760)
@Composable
private fun TrumpetRedPreview() = TrumpetScreen(TrumpetBlast("Come here please", AndroidColor.RED))

@Preview(name = "Blue blast", widthDp = 412, heightDp = 760)
@Composable
private fun TrumpetBluePreview() = TrumpetScreen(TrumpetBlast("Come here please", AndroidColor.BLUE))
