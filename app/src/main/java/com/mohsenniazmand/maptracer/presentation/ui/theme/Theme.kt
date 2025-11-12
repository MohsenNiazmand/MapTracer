package com.mohsenniazmand.maptracer.presentation.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
//    primary = Purple80,
//    secondary = PurpleGrey80,
//    tertiary = Pink80
//    primary = yellow,
//    secondary = darkYellow,
//    tertiary = yellow80,
//    surface = offWhite,
//    onBackground = charcoalGray,
)


private val LightColorScheme = lightColorScheme(
    primary = primaryBlue,
    secondary = darkBlue,
    tertiary = softBlue,
    surface = offWhite,
    onBackground = darkAccent,

    /* Other default colors to override */
    background = offWhite,
    onPrimary = Color.White,          // Ensures good contrast on buttons and important elements
    onSecondary = Color.White,        // High contrast for readability
    onTertiary = Color.Black,         // Soft black for softer elements
    onSurface = darkAccent            // Dark text for good contrast on light surfaces
)

//private val LightColorScheme = lightColorScheme(
//    primary = yellow,
//    secondary = darkYellow,
//    tertiary = yellow80,
//    surface = offWhite,
//    onBackground = charcoalGray,
//
//    /* Other default colors to override
//    background = Color(0xFFFFFBFE),
//    surface = Color(0xFFFFFBFE),
//    onPrimary = Color.White,
//    onSecondary = Color.White,
//    onTertiary = Color.White,
//    onBackground = Color(0xFF1C1B1F),
//    onSurface = Color(0xFF1C1B1F),
//    */
//)

@Composable
fun MapTracerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
//    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
//    val colorScheme = when {
//        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
//            val context = LocalContext.current
//            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
//        }
//
//        darkTheme -> DarkColorScheme
//        else -> LightColorScheme
//    }
//    val view = LocalView.current
//    if (!view.isInEditMode) {
//        SideEffect {
//            val window = (view.context as Activity).window
//            window.statusBarColor = colorScheme.primary.toArgb()
//            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
//        }
//    }

    val colors = if (darkTheme) {
//        DarkColorScheme
        LightColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colors,
//        typography = Typography,
        content = content
    )

//    MaterialTheme(
//        colorScheme = colorScheme,
//        typography = Typography,
//        content = content
//    )
}