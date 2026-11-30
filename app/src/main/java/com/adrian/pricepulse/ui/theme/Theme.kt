package com.adrian.pricepulse.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = PP_Primary,
    background = PP_LightBg,
    surface = PP_LightCard,
    onSurface = PP_Text,
    onBackground = PP_Text
)

private val DarkColors = darkColorScheme(
    primary = androidx.compose.ui.graphics.Color(0xFF2DD4BF),
    onPrimary = androidx.compose.ui.graphics.Color(0xFF062C2A),
    secondary = androidx.compose.ui.graphics.Color(0xFF5EEAD4),
    onSecondary = androidx.compose.ui.graphics.Color(0xFF062C2A),
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFF12343A),
    onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFFCCFBF1),
    tertiary = androidx.compose.ui.graphics.Color(0xFF38BDF8),
    surfaceVariant = PP_DarkCard,
    onSurfaceVariant = PP_Text2Dark,
    outline = PP_Text2Dark,
    outlineVariant = PP_DarkBorder,
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF12343A),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFFCCFBF1),
    background = PP_DarkBg,
    surface = PP_DarkCard,
    onSurface = PP_TextDark,
    onBackground = PP_TextDark
)

@Composable
fun PricePulseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = { androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onBackground, content = content) }
    )
}