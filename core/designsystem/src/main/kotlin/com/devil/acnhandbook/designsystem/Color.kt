package com.devil.acnhandbook.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * Material Design 3 color roles derived from the handbook's brand green (#37664d).
 *
 * Used by default in Material Design 3 mode when Dynamic Color is disabled, and as the semantic
 * palette foundation across both design languages.
 */
internal val BrandGreen = Color(0xFF37664D)

data class AcnhSemanticColors(
    val positive: Color,
    val positiveContainer: Color,
    val onPositiveContainer: Color,
    val caution: Color,
    val cautionContainer: Color,
    val onCautionContainer: Color,
)

val LightAcnhSemanticColors = AcnhSemanticColors(
    positive = Color(0xFF2E6B47),
    positiveContainer = Color(0xFFB9F0CE),
    onPositiveContainer = Color(0xFF002114),
    caution = Color(0xFFBA1A1A),
    cautionContainer = Color(0xFFFFDAD6),
    onCautionContainer = Color(0xFF410002),
)

val DarkAcnhSemanticColors = AcnhSemanticColors(
    positive = Color(0xFF8BD8A8),
    positiveContainer = Color(0xFF1B4B34),
    onPositiveContainer = Color(0xFFB9F0CE),
    caution = Color(0xFFFFB4AB),
    cautionContainer = Color(0xFF7A1C19),
    onCautionContainer = Color(0xFFFFDAD6),
)

val LightColors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB9F0CE),
    onPrimaryContainer = Color(0xFF002114),
    inversePrimary = Color(0xFF9DD5AE),
    secondary = Color(0xFF516351),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E8D2),
    onSecondaryContainer = Color(0xFF0F1F10),
    tertiary = Color(0xFF3A6470),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBEEAF7),
    onTertiaryContainer = Color(0xFF001F26),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF8FAF3),
    onBackground = Color(0xFF191D18),
    surface = Color(0xFFF8FAF3),
    onSurface = Color(0xFF191D18),
    surfaceVariant = Color(0xFFDDE5DA),
    onSurfaceVariant = Color(0xFF414941),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F5EC),
    surfaceContainer = Color(0xFFECEFE7),
    surfaceContainerHigh = Color(0xFFE6E9E1),
    surfaceContainerHighest = Color(0xFFE1E4DB),
    outline = Color(0xFF717971),
    outlineVariant = Color(0xFFC1C9BF),
    inverseSurface = Color(0xFF2E322D),
    inverseOnSurface = Color(0xFFEFF2EA),
    scrim = Color(0xFF000000),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF9DD5AE),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF1D4E37),
    onPrimaryContainer = Color(0xFFB9F0CE),
    inversePrimary = BrandGreen,
    secondary = Color(0xFFB9CCB8),
    onSecondary = Color(0xFF253425),
    secondaryContainer = Color(0xFF3B4B3B),
    onSecondaryContainer = Color(0xFFD5E8D2),
    tertiary = Color(0xFFA2CDDA),
    onTertiary = Color(0xFF01363F),
    tertiaryContainer = Color(0xFF224C57),
    onTertiaryContainer = Color(0xFFBEEAF7),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF101410),
    onBackground = Color(0xFFE1E4DB),
    surface = Color(0xFF101410),
    onSurface = Color(0xFFE1E4DB),
    surfaceVariant = Color(0xFF414941),
    onSurfaceVariant = Color(0xFFC1C9BF),
    surfaceContainerLowest = Color(0xFF0B0F0B),
    surfaceContainerLow = Color(0xFF191D18),
    surfaceContainer = Color(0xFF1D211C),
    surfaceContainerHigh = Color(0xFF272B26),
    surfaceContainerHighest = Color(0xFF323730),
    outline = Color(0xFF8B938A),
    outlineVariant = Color(0xFF414941),
    inverseSurface = Color(0xFFE1E4DB),
    inverseOnSurface = Color(0xFF2E322D),
    scrim = Color(0xFF000000),
)
