package com.devil.acnhandbook.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.ThemeColorMode
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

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
    override val summary: String = "HyperOS 质感视觉，高对比纯白卡片层级与顺滑连续圆角"
    override val isAvailable: Boolean = true

    @Composable
    override fun ThemeContainer(
        darkTheme: Boolean,
        dynamicColor: Boolean,
        content: @Composable () -> Unit,
    ) {
        val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val controller = remember(darkTheme, useDynamic) {
            ThemeController(
                colorSchemeMode = if (darkTheme) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight,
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
            val baseScheme = if (darkTheme) DarkColors else LightColors
            val bridgedScheme = baseScheme.copy(
                primary = mc.primary,
                onPrimary = mc.onPrimary,
                primaryContainer = mc.primaryContainer,
                onPrimaryContainer = mc.onPrimaryContainer,
                secondary = mc.secondary,
                onSecondary = mc.onSecondary,
                secondaryContainer = mc.secondaryContainer,
                onSecondaryContainer = mc.onSecondaryContainer,
                tertiary = mc.primaryVariant,
                onTertiary = mc.onPrimaryVariant,
                tertiaryContainer = mc.tertiaryContainer,
                onTertiaryContainer = mc.onTertiaryContainer,
                error = mc.error,
                onError = mc.onError,
                errorContainer = mc.errorContainer,
                onErrorContainer = mc.onErrorContainer,
                background = mc.background,
                onBackground = mc.onBackground,
                surface = mc.background,
                onSurface = mc.onSurface,
                surfaceVariant = mc.surfaceVariant,
                onSurfaceVariant = mc.onSurfaceVariantSummary,
                surfaceContainerLowest = mc.surface,
                surfaceContainerLow = mc.surface,
                surfaceContainer = mc.surfaceContainer,
                surfaceContainerHigh = mc.surfaceContainerHigh,
                surfaceContainerHighest = mc.surfaceContainerHighest,
                outline = mc.outline,
                outlineVariant = mc.dividerLine,
            )
            MaterialTheme(
                colorScheme = bridgedScheme,
                typography = AcnhTypography,
                shapes = MiuixShapes,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides bridgedScheme.onBackground,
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
