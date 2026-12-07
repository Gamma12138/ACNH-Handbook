package com.devil.acnhandbook.designsystem

import android.os.Build
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.ThemeColorMode
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle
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
    val summary: String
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
    override val summary: String = "Google Material 3 原生动态圆角与色彩角色体系"
    override val isAvailable: Boolean = true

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
    override val summary: String = "HyperOS 质感视觉，中性画布配高对比卡片层级与 G2 连续曲率"
    override val isAvailable: Boolean = true

    private val lightMiuixColors = miuixLightColorScheme(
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

    @Composable
    override fun ThemeContainer(
        darkTheme: Boolean,
        dynamicColor: Boolean,
        content: @Composable () -> Unit,
    ) {
        val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val controller = remember(darkTheme, useDynamic) {
            ThemeController(
                colorSchemeMode = when {
                    useDynamic && darkTheme -> ColorSchemeMode.MonetDark
                    useDynamic -> ColorSchemeMode.MonetLight
                    darkTheme -> ColorSchemeMode.Dark
                    else -> ColorSchemeMode.Light
                },
                lightColors = lightMiuixColors,
                darkColors = darkMiuixColors,
                keyColor = if (useDynamic) null else BrandGreen,
                colorSpec = ThemeColorSpec.Spec2025,
                paletteStyle = ThemePaletteStyle.TonalSpot,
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
            val context = LocalContext.current
            val baseScheme = when {
                useDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && darkTheme ->
                    dynamicDarkColorScheme(context)
                useDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                    dynamicLightColorScheme(context)
                darkTheme -> DarkColors
                else -> LightColors
            }
            val darkCardInset = if (useDynamic) baseScheme.surfaceContainerHigh else Color(0xFF2C2C2E)
            val darkCardHighest = if (useDynamic) baseScheme.surfaceContainerHighest else Color(0xFF3A3A3C)
            val bridgedScheme = baseScheme.copy(
                primary = mc.primary,
                onPrimary = mc.onPrimary,
                primaryContainer = mc.primaryContainer,
                onPrimaryContainer = mc.onPrimaryContainer,
                // Preserve baseScheme's semantic secondary palette (brand green or Android Monet)
                // instead of leaking Miuix's neutral button gray (`mc.secondary`) into M3 accents.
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
                surfaceVariant = if (darkTheme) darkCardInset else mc.surfaceContainerHigh,
                onSurfaceVariant = mc.onSurfaceVariantSummary,
                surfaceContainerLowest = mc.surfaceContainer,
                surfaceContainerLow = mc.surfaceContainer,
                surfaceContainer = mc.surfaceContainer,
                surfaceContainerHigh = if (darkTheme) darkCardInset else mc.surfaceContainerHigh,
                surfaceContainerHighest = if (darkTheme) darkCardHighest else mc.surfaceContainerHighest,
                outline = mc.outline,
                outlineVariant = mc.dividerLine,
            )
            MaterialTheme(
                colorScheme = bridgedScheme,
                typography = AcnhTypography,
                shapes = miuixShapes,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides bridgedScheme.onBackground,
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
val LocalAcnhStyleRenderer = staticCompositionLocalOf<AcnhStyleRenderer> { Material3StyleRenderer }
val LocalDynamicColor = staticCompositionLocalOf { false }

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
        LocalAcnhStyleRenderer provides renderer,
        LocalDynamicColor provides dynamicColor,
    ) {
        renderer.ThemeContainer(darkTheme = isDark, dynamicColor = dynamicColor) {
            preservedContent(isDark)
        }
    }
}
