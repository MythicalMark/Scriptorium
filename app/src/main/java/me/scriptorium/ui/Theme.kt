package me.scriptorium.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import me.scriptorium.ThemeMode

private val Light = lightColorScheme(
    primary = Color(0xFF2B3F9E), onPrimary = Color.White,
    primaryContainer = Color(0xFFE4E8F8), onPrimaryContainer = Color(0xFF2B3F9E),
    background = Color(0xFFEEF0F5), onBackground = Color(0xFF15182C),
    surface = Color.White, onSurface = Color(0xFF15182C),
    surfaceVariant = Color(0xFFE4E8F8), onSurfaceVariant = Color(0xFF686D85),
    outline = Color(0xFFDDE0EA), error = Color(0xFFB3262E),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF8D9BFF), onPrimary = Color(0xFF0F1120),
    primaryContainer = Color(0xFF242850), onPrimaryContainer = Color(0xFF8D9BFF),
    background = Color(0xFF0F1120), onBackground = Color(0xFFECEEFB),
    surface = Color(0xFF191C33), onSurface = Color(0xFFECEEFB),
    surfaceVariant = Color(0xFF242850), onSurfaceVariant = Color(0xFF9AA0C0),
    outline = Color(0xFF2A2E4D), error = Color(0xFFFF7B83),
)

private fun serif(size: Int) = TextStyle(
    fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
    fontSize = size.sp, lineHeight = (size + 5).sp,
)

private val AppTypography = Typography(
    headlineLarge = serif(30), headlineSmall = serif(22),
    titleLarge = serif(20), titleMedium = serif(17),
)

@Composable
fun ScriptoriumTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) Dark else Light,
        typography = AppTypography,
        content = content,
    )
}
