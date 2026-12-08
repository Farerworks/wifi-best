package io.github.farerworks.wifibest.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.farerworks.wifibest.R

/*
 * Visual style (docs/design/DIRECTION.md): a light grey (or near-black) page of rounded cards,
 * two colours only (cobalt blue and a deep ink), plus the three score colours. Large bold
 * headings, grey secondary text and one full-width main button per screen. Font: Pretendard (SIL Open Font License, see third_party/pretendard).
 */

val Pretendard = FontFamily(
    Font(R.font.pretendard_regular, FontWeight.Normal),
    Font(R.font.pretendard_regular, FontWeight.Medium),
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),
    Font(R.font.pretendard_bold, FontWeight.Bold),
)

/** Colours the screens use directly, on top of the Material scheme. */
@Immutable
data class WbColors(
    val page: Color,
    val card: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    /** Background of the main buttons; white text sits on it. */
    val accent: Color,
    /** Blue text and small blue marks on the page or a card (lighter in dark mode for contrast). */
    val accentText: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val track: Color,
    val good: Color,
    val fair: Color,
    val poor: Color,
)

private val Light = WbColors(
    page = Color(0xFFF3F4F6),
    card = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF141C2E),
    textSecondary = Color(0xFF5B6470),
    textTertiary = Color(0xFF6E7681),
    accent = Color(0xFF2150D8),
    accentText = Color(0xFF2150D8),
    accentSoft = Color(0xFFE8EEFC),
    onAccent = Color(0xFFFFFFFF),
    track = Color(0xFFE3E6EA),
    good = Color(0xFF12A150),
    fair = Color(0xFFE07A00),
    poor = Color(0xFFE5483B),
)

private val Dark = WbColors(
    page = Color(0xFF0F1013),
    card = Color(0xFF1B1D21),
    textPrimary = Color(0xFFF1F3F5),
    textSecondary = Color(0xFFA3ABB5),
    textTertiary = Color(0xFF6B737D),
    accent = Color(0xFF3D6BEB),
    accentText = Color(0xFF7FA2F7),
    accentSoft = Color(0xFF1A2747),
    onAccent = Color(0xFFFFFFFF),
    track = Color(0xFF2D3036),
    good = Color(0xFF3DD68C),
    fair = Color(0xFFFFA940),
    poor = Color(0xFFFF6B5E),
)

val LocalWbColors = staticCompositionLocalOf { Light }

/** The only gaps the screens use (docs/design/POLISH.md 4). */
object Spacing {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
}

/** Fixed heights (docs/design/POLISH.md 4). */
object Sizes {
    val tabBar = 64.dp
    val topBar = 56.dp
    val rowOneLine = 56.dp
    val rowTwoLine = 72.dp
    val rowThreeLine = 88.dp
    val button = 56.dp
    val buttonSecondary = 48.dp
    val chip = 22.dp
    val touch = 48.dp
}

/** Kept for code that only needs score colours. */
@Immutable
data class ScoreColors(val good: Color, val fair: Color, val poor: Color)

val LocalScoreColors = staticCompositionLocalOf { ScoreColors(Light.good, Light.fair, Light.poor) }

/**
 * Break lines between words, not inside them, so Korean reads "안드로이드" instead of
 * "안드 / 로이드". Android applies this from 13 (Korean from 15) and ignores it below.
 */
private val WordLineBreak = LineBreak.Paragraph.copy(wordBreak = LineBreak.WordBreak.Phrase)

private fun style(size: Int, weight: FontWeight, line: Int) =
    TextStyle(fontFamily = Pretendard, fontSize = size.sp, fontWeight = weight, lineHeight = line.sp, lineBreak = WordLineBreak)

private val AppTypography = Typography(
    displaySmall = style(36, FontWeight.Bold, 44),
    headlineMedium = style(28, FontWeight.Bold, 36),
    headlineSmall = style(24, FontWeight.Bold, 32),
    titleLarge = style(22, FontWeight.Bold, 28),
    titleMedium = style(17, FontWeight.SemiBold, 24),
    titleSmall = style(15, FontWeight.SemiBold, 22),
    bodyLarge = style(17, FontWeight.Normal, 26),
    bodyMedium = style(15, FontWeight.Normal, 22),
    bodySmall = style(13, FontWeight.Normal, 18),
    labelLarge = style(16, FontWeight.SemiBold, 22),
    labelMedium = style(13, FontWeight.SemiBold, 18),
    labelSmall = style(12, FontWeight.SemiBold, 16),
)

/** Score numbers: fixed-width digits so a changing score does not shift the layout. */
val ScoreBig = TextStyle(fontFamily = Pretendard, fontSize = 40.sp, fontWeight = FontWeight.Bold, lineHeight = 44.sp, fontFeatureSettings = "tnum")
val ScoreSmall = TextStyle(fontFamily = Pretendard, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp, fontFeatureSettings = "tnum")

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun WifiBestTheme(
    dark: Boolean = isSystemInDarkTheme(),
    /** Off by default: the app keeps its own blue instead of wallpaper colours. */
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val c = if (dark) Dark else Light
    val context = LocalContext.current
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> darkColorScheme(
            primary = c.accent, onPrimary = c.onAccent, primaryContainer = c.accentSoft,
            background = c.page, surface = c.card, onSurface = c.textPrimary,
            onSurfaceVariant = c.textSecondary, surfaceContainerLow = c.card, error = c.poor,
        )
        else -> lightColorScheme(
            primary = c.accent, onPrimary = c.onAccent, primaryContainer = c.accentSoft,
            background = c.page, surface = c.card, onSurface = c.textPrimary,
            onSurfaceVariant = c.textSecondary, surfaceContainerLow = c.card, error = c.poor,
        )
    }
    CompositionLocalProvider(
        LocalWbColors provides c,
        LocalScoreColors provides ScoreColors(c.good, c.fair, c.poor),
    ) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, shapes = AppShapes, content = content)
    }
}
