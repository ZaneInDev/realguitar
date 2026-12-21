package br.com.rodrigokolb.realguitar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val StageBlack = Color(0xFF0E1014)
val RosewoodDark = Color(0xFF2B1C14)
val SpruceAmber = Color(0xFFD98A3C)
val BrassGold = Color(0xFFE5B567)
val SurfaceCard = Color(0xFF1A1E25)
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = Color(0xFFA6ADBB)
val ScaleHighlight = Color(0xFF4FC3F7)

private val DarkPalette = darkColorScheme(
    primary = SpruceAmber,
    secondary = BrassGold,
    background = StageBlack,
    surface = SurfaceCard,
    onPrimary = StageBlack,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun RealGuitarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkPalette, content = content)
}
