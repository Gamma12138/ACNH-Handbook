package com.devil.acnhandbook.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

val LocalAcnhDarkTheme = staticCompositionLocalOf { false }
val LocalAcnhSemanticColors = staticCompositionLocalOf { LightAcnhSemanticColors }
val LocalAcnhElevatedContainer = compositionLocalOf { false }
val LocalAcnhSheetDismiss = compositionLocalOf<(() -> Unit)?> { null }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AcnhTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (darkTheme) DarkColors else LightColors
    }
    val semanticColors = if (darkTheme) DarkAcnhSemanticColors else LightAcnhSemanticColors
    CompositionLocalProvider(
        LocalAcnhDarkTheme provides darkTheme,
        LocalAcnhSemanticColors provides semanticColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = AcnhTypography,
            shapes = AcnhShapes,
            content = content,
        )
    }
}
