package info.spadger.cruntclient

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF105C4B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCF3E4),
    onPrimaryContainer = Color(0xFF0D4438),
    secondary = Color(0xFF466257),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDEEEE7),
    onSecondaryContainer = Color(0xFF23443A),
    background = Color(0xFFF2F7F5),
    onBackground = Color(0xFF152923),
    surface = Color.White,
    onSurface = Color(0xFF152923),
    onSurfaceVariant = Color(0xFF43574F),
    surfaceVariant = Color(0xFFE0ECE7),
    surfaceContainer = Color(0xFFE8F1ED),
    outline = Color(0xFF637A70),
    outlineVariant = Color(0xFFCCDBD5),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9DE4CB),
    onPrimary = Color(0xFF103B30),
    primaryContainer = Color(0xFF205344),
    onPrimaryContainer = Color(0xFFC1F5E4),
    secondary = Color(0xFFAECBBF),
    onSecondary = Color(0xFF233F35),
    secondaryContainer = Color(0xFF2B4038),
    onSecondaryContainer = Color(0xFFD4EAE0),
    background = Color(0xFF101917),
    onBackground = Color(0xFFE1EFE9),
    surface = Color(0xFF182420),
    onSurface = Color(0xFFE1EFE9),
    onSurfaceVariant = Color(0xFFB5C9C0),
    surfaceVariant = Color(0xFF2D4038),
    surfaceContainer = Color(0xFF21312A),
    outline = Color(0xFF8DA99D),
    outlineVariant = Color(0xFF3D5249),
)

@Composable
internal fun ClientTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
