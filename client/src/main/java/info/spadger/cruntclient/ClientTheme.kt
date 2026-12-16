package info.spadger.cruntclient

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF245394),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5E5FF),
    onPrimaryContainer = Color(0xFF173B6B),
    secondary = Color(0xFF465C7C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFE9F8),
    onSecondaryContainer = Color(0xFF273E5D),
    background = Color(0xFFF2F6FC),
    onBackground = Color(0xFF172537),
    surface = Color.White,
    onSurface = Color(0xFF172537),
    onSurfaceVariant = Color(0xFF46566C),
    surfaceVariant = Color(0xFFE1EAF6),
    surfaceContainer = Color(0xFFE7EFFA),
    outline = Color(0xFF65778F),
    outlineVariant = Color(0xFFCED9E8),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9CBFF),
    onPrimary = Color(0xFF12345F),
    primaryContainer = Color(0xFF254876),
    onPrimaryContainer = Color(0xFFD2E4FF),
    secondary = Color(0xFFB5C9E7),
    onSecondary = Color(0xFF283C57),
    secondaryContainer = Color(0xFF2C405E),
    onSecondaryContainer = Color(0xFFD8E7FB),
    background = Color(0xFF101827),
    onBackground = Color(0xFFE3ECF9),
    surface = Color(0xFF182437),
    onSurface = Color(0xFFE3ECF9),
    onSurfaceVariant = Color(0xFFB8C8DF),
    surfaceVariant = Color(0xFF2E405C),
    surfaceContainer = Color(0xFF22314B),
    outline = Color(0xFF8D9FBA),
    outlineVariant = Color(0xFF3D506C),
)

@Composable
internal fun ClientTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
