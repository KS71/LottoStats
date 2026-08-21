package dk.lottotracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Farven på gevinst-beløb og positiv retur — holdes adskilt fra brand-farven (primary),
 *  så den ikke skifter med resten af app-branding'en (fx hvis primary ændres til rød). */
val WinGreen = Color(0xFF2E7D32)

private val LightColors = lightColorScheme(
    primary = Color(0xFFC4161C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFBE3A0),
    onPrimaryContainer = Color(0xFF7A1116),
    secondary = Color(0xFFF6C445),
    onSecondary = Color(0xFF3A2E00),
    background = Color(0xFFF4F7EF),
    onBackground = Color(0xFF17210F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF17210F),
    surfaceVariant = Color(0xFFECEFE6),
    onSurfaceVariant = Color(0xFF5C6B52),
    outline = Color(0xFFD1DAC7),
    outlineVariant = Color(0xFFE1E7DA),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF86D08A),
    onPrimary = Color(0xFF0A3311),
    primaryContainer = Color(0xFFF6C445),
    onPrimaryContainer = Color(0xFF231A00),
    secondary = Color(0xFFF6C445),
    onSecondary = Color(0xFF3A2E00),
    background = Color(0xFF111511),
    onBackground = Color(0xFFE6EDE0),
    surface = Color(0xFF1B211A),
    onSurface = Color(0xFFE6EDE0),
    surfaceVariant = Color(0xFF2A3324),
    onSurfaceVariant = Color(0xFFA6B29B),
    outline = Color(0xFF3A4633),
    outlineVariant = Color(0xFF2A3324),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)

@Composable
fun LottoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
