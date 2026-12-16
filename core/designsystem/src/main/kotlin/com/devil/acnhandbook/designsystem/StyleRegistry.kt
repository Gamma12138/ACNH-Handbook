package com.devil.acnhandbook.designsystem

import androidx.annotation.StringRes
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.ThemeColorMode
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

/**
 * Pluggable design-language renderer interface. Feature modules and the navigation shell remain
 * decoupled from concrete theme implementations, allowing Miuix (or another custom skin) to be
 * mounted cleanly by registering an implementation in [AcnhStyleRegistry].
 */
interface AcnhStyleRenderer {
    val style: AppDesignStyle
    val displayName: String
    @get:StringRes
    val summaryRes: Int
    val isAvailable: Boolean

    @Composable
    fun ThemeContainer(
        darkTheme: Boolean,
        dynamicColor: Boolean = false,
        content: @Composable () -> Unit,
    )
}

/** Built-in Material Design 3 renderer using the brand green palette. */
object Material3StyleRenderer : AcnhStyleRenderer {
    override val style: AppDesignStyle = AppDesignStyle.Material3
    override val displayName: String = "Material Design 3"
    override val summaryRes: Int = R.string.ds_style_md3_summary
    override val isAvailable: Boolean = true

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun ThemeContainer(
        darkTheme: Boolean,
        dynamicColor: Boolean,
        content: @Composable () -> Unit,
    ) {
        AcnhTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
    }
}

/**
 * Miuix / HyperOS design-language renderer backed by `top.yukonga.miuix.kmp:miuix-android` and
 * synchronized Material 3 color tokens so every feature module adopts the HyperOS palette and
 * continuous rounded geometry cleanly.
 */
object MiuixStyleRenderer : AcnhStyleRenderer {
    override val style: AppDesignStyle = AppDesignStyle.Miuix
    override val displayName: String = "Miuix"
    override val summaryRes: Int = R.string.ds_style_miuix_summary
    override val isAvailable: Boolean = true

    private val lightMiuixColors = miuixLightColorScheme(
        background = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFECEEEE),
        surfaceContainerHighest = Color(0xFFE0E3E2),
        onSurfaceVariantSummary = Color(0xFF5C625F),
        onBackgroundVariant = Color(0xFF5C625F),
        onSecondaryContainer = Color(0xFF5C625F),
        disabledOnSurface = Color(0xFF909692),
        disabledPrimary = Color(0xFFDCEAE0),
        disabledOnPrimary = Color(0xFF637969),
        disabledPrimaryButton = Color(0xFFDCEAE0),
        disabledOnPrimaryButton = Color(0xFF637969),
        disabledPrimarySlider = Color(0xFFDCEAE0),
        sliderKeyPoint = Color(0xFF637969),
        sliderKeyPointForeground = Color(0xFF637969),
        primary = BrandGreen,
        onPrimary = Color.White,
        primaryVariant = Color(0xFF2D5640),
        onPrimaryVariant = Color.White,
        primaryContainer = Color(0xFFD5F1DE),
        onPrimaryContainer = Color(0xFF002114),
        tertiaryContainer = Color(0xFFDAF0F8),
        onTertiaryContainer = Color(0xFF001F26),
        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFE5E2),
        onErrorContainer = Color(0xFF410002),
    )

    private val darkMiuixColors = miuixDarkColorScheme(
        background = Color(0xFF1C1C1E),
        surfaceContainer = Color(0xFF1C1C1E),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        outline = Color(0xFF787D79),
        onSurfaceVariantSummary = Color(0xFFB5B9B6),
        onBackgroundVariant = Color(0xFFB5B9B6),
        onSecondaryContainer = Color(0xFFB5B9B6),
        disabledOnSurface = Color(0xFF777C79),
        disabledPrimary = Color(0xFF2B4236),
        disabledOnPrimary = Color(0xFF9AAFA2),
        disabledPrimaryButton = Color(0xFF2B4236),
        disabledOnPrimaryButton = Color(0xFF9AAFA2),
        disabledPrimarySlider = Color(0xFF2B4236),
        sliderKeyPoint = Color(0xFF9AAFA2),
        sliderKeyPointForeground = Color(0xFF9AAFA2),
        primary = Color(0xFF7FD19C),
        onPrimary = Color(0xFF00391F),
        primaryVariant = Color(0xFF9DD5AE),
        onPrimaryVariant = Color(0xFF00391F),
        primaryContainer = Color(0xFF1B4B34),
        onPrimaryContainer = Color(0xFFB9F0CE),
        tertiaryContainer = Color(0xFF1F424D),
        onTertiaryContainer = Color(0xFFBEEAF7),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF7A1C19),
        onErrorContainer = Color(0xFFFFDAD6),
    )

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun ThemeContainer(
        darkTheme: Boolean,
        dynamicColor: Boolean,
        content: @Composable () -> Unit,
    ) {
        // HyperOS / Miuix intentionally uses a pure neutral canvas with fixed brand green accent
        // instead of Material You wallpaper tinting.
        val controller = remember(darkTheme) {
            ThemeController(
                colorSchemeMode = if (darkTheme) ColorSchemeMode.Dark else ColorSchemeMode.Light,
                lightColors = lightMiuixColors,
                darkColors = darkMiuixColors,
                keyColor = BrandGreen,
                isDark = darkTheme,
            )
        }
        MiuixTheme(
            controller = controller,
            smoothRounding = true,
        ) {
            val mc = MiuixTheme.colorScheme
            val miuixIndication = LocalIndication.current
            val miuixShapes = rememberMiuixShapes()
            val baseScheme = if (darkTheme) DarkColors else LightColors
            val bridgedScheme = remember(darkTheme, mc) {
                baseScheme.copy(
                    primary = mc.primary,
                    onPrimary = mc.onPrimary,
                    primaryContainer = mc.primaryContainer,
                    onPrimaryContainer = mc.onPrimaryContainer,
                    // Preserve baseScheme's semantic secondary palette instead of leaking Miuix's
                    // neutral button gray (`mc.secondary`) into M3 accent slots.
                    secondary = baseScheme.secondary,
                    onSecondary = baseScheme.onSecondary,
                    secondaryContainer = baseScheme.secondaryContainer,
                    onSecondaryContainer = baseScheme.onSecondaryContainer,
                    tertiary = mc.primaryVariant,
                    onTertiary = mc.onPrimaryVariant,
                    tertiaryContainer = mc.tertiaryContainer,
                    onTertiaryContainer = mc.onTertiaryContainer,
                    error = mc.error,
                    onError = mc.onError,
                    errorContainer = mc.errorContainer,
                    onErrorContainer = mc.onErrorContainer,
                    // In Miuix, `surface` is the HyperOS page canvas (#F7F7F7 light / #000000 dark)
                    // and `surfaceContainer` is the elevated card surface (#FFFFFF light / #1C1C1E dark).
                    background = mc.surface,
                    onBackground = mc.onSurface,
                    surface = mc.surface,
                    onSurface = mc.onSurface,
                    surfaceVariant = if (darkTheme) mc.surfaceContainerHighest else Color(0xFFD2D8D5),
                    onSurfaceVariant = mc.onSurfaceVariantSummary,
                    surfaceContainerLowest = if (darkTheme) Color(0xFF141416) else Color(0xFFFFFFFF),
                    surfaceContainerLow = if (darkTheme) Color(0xFF19191B) else Color(0xFFF3F5F4),
                    surfaceContainer = mc.surfaceContainer,
                    surfaceContainerHigh = mc.surfaceContainerHigh,
                    surfaceContainerHighest = mc.surfaceContainerHighest,
                    outline = mc.outline,
                    outlineVariant = mc.dividerLine,
                )
            }
            val semanticColors = if (darkTheme) DarkAcnhSemanticColors else LightAcnhSemanticColors
            MaterialTheme(
                colorScheme = bridgedScheme,
                motionScheme = MotionScheme.standard(),
                typography = AcnhTypography,
                shapes = miuixShapes,
            ) {
                CompositionLocalProvider(
                    LocalAcnhDarkTheme provides darkTheme,
                    LocalAcnhSemanticColors provides semanticColors,
                    LocalContentColor provides bridgedScheme.onBackground,
                    top.yukonga.miuix.kmp.theme.LocalContentColor provides mc.onSurface,
                    LocalIndication provides miuixIndication,
                    content = content,
                )
            }
        }
    }
}

/** Central registry for active and reserved UI style renderers. */
object AcnhStyleRegistry {
    private val mutableRenderers = mutableStateMapOf<AppDesignStyle, AcnhStyleRenderer>(
        AppDesignStyle.Material3 to Material3StyleRenderer,
        AppDesignStyle.Miuix to MiuixStyleRenderer,
    )

    val renderers: List<AcnhStyleRenderer>
        get() = AppDesignStyle.entries.mapNotNull { mutableRenderers[it] }

    fun resolve(style: AppDesignStyle): AcnhStyleRenderer =
        mutableRenderers[style] ?: Material3StyleRenderer

    fun register(renderer: AcnhStyleRenderer) {
        mutableRenderers[renderer.style] = renderer
    }
}

val LocalAppDesignStyle = staticCompositionLocalOf { AppDesignStyle.Material3 }

@Composable
fun ThemeColorMode.resolveDarkTheme(): Boolean = when (this) {
    ThemeColorMode.System -> isSystemInDarkTheme()
    ThemeColorMode.Light -> false
    ThemeColorMode.Dark -> true
}

/**
 * Top-level theme host resolving [themeColorMode] polarity and dispatching rendering through the
 * active [AcnhStyleRenderer] registered in [AcnhStyleRegistry].
 */
@Composable
fun AcnhAppThemeHost(
    themeColorMode: ThemeColorMode,
    designStyle: AppDesignStyle,
    dynamicColor: Boolean = false,
    content: @Composable (darkTheme: Boolean) -> Unit,
) {
    val isDark = themeColorMode.resolveDarkTheme()
    val renderer = AcnhStyleRegistry.resolve(designStyle)
    val latestContent by rememberUpdatedState(content)
    val preservedContent = remember {
        movableContentOf { dark: Boolean ->
            latestContent(dark)
        }
    }
    CompositionLocalProvider(
        LocalAppDesignStyle provides designStyle,
        LocalAcnhDarkTheme provides isDark,
    ) {
        renderer.ThemeContainer(darkTheme = isDark, dynamicColor = dynamicColor) {
            preservedContent(isDark)
        }
    }
}
