package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val DarkColorScheme = darkColorScheme(
    primary = TurquoisePrimary,
    onPrimary = Color.White,
    secondary = DeepNavySecondary,
    onSecondary = TurquoiseLight,
    tertiary = CeruleanAccent,
    background = DarkBackground,
    surface = Color(0xFF10363F),
    onBackground = TurquoiseLight,
    onSurface = PureWhite,
    primaryContainer = DeepNavySecondary,
    onPrimaryContainer = TurquoiseLight,
    surfaceVariant = Color(0xFF12434E),
    onSurfaceVariant = TurquoiseLight
)

private val LightColorScheme = lightColorScheme(
    primary = TurquoisePrimary,
    onPrimary = Color.White,
    secondary = DeepNavySecondary,
    onSecondary = Color.White,
    tertiary = CeruleanAccent,
    background = TurquoiseLight,
    surface = PureWhite,
    onBackground = DeepNavySecondary,
    onSurface = DeepNavySecondary,
    primaryContainer = TurquoiseLight,
    onPrimaryContainer = DeepNavySecondary,
    surfaceVariant = TurquoiseLight,
    onSurfaceVariant = DeepNavySecondary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Enforced brand personality
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            var context = view.context
            while (context is android.content.ContextWrapper) {
                if (context is Activity) {
                    break
                }
                context = context.baseContext
            }
            if (context is Activity) {
                val window = context.window
                window.statusBarColor = colorScheme.primary.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
