package io.github.farerworks.wifibest.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.CompositionLocalProvider

/** Colours for good, fair and poor scores, tuned separately for light and dark backgrounds. */
@Immutable
data class ScoreColors(val good: Color, val fair: Color, val poor: Color)

private val LightScore = ScoreColors(good = Color(0xFF1B7F3B), fair = Color(0xFFA15C00), poor = Color(0xFFC62828))
private val DarkScore = ScoreColors(good = Color(0xFF7BD88F), fair = Color(0xFFFFB960), poor = Color(0xFFFF8A80))

val LocalScoreColors = staticCompositionLocalOf { LightScore }

@Composable
fun WifiBestTheme(
    dark: Boolean = isSystemInDarkTheme(),
    /** Android 12+ takes colours from the wallpaper. Off gives the fixed Material palette. */
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> darkColorScheme()
        else -> lightColorScheme()
    }
    CompositionLocalProvider(LocalScoreColors provides if (dark) DarkScore else LightScore) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
