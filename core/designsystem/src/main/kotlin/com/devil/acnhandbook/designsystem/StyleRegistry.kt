package com.devil.acnhandbook.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.ThemeColorMode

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
        content: @Composable () -> Unit,
    ) {
        AcnhTheme(darkTheme = darkTheme, content = content)
    }
}

/**
 * Reserved extension interface for Miuix UI style.
 *
 * To activate Miuix in the future:
 * 1. Add the Miuix Compose dependency to `:core:designsystem`.
 * 2. Call [AcnhStyleRegistry.register] with an implementation whose `isAvailable = true` and whose
 *    [ThemeContainer] mounts `MiuixTheme(...)` cleanly over [content].
 */
object MiuixStyleRenderer : AcnhStyleRenderer {
    override val style: AppDesignStyle = AppDesignStyle.Miuix
    override val displayName: String = "Miuix"
    override val summary: String = "已预留 Miuix 风格渲染器接口，未接入组件库前自动以 MD3 外观兼容显示"
    override val isAvailable: Boolean = false

    @Composable
    override fun ThemeContainer(
        darkTheme: Boolean,
        content: @Composable () -> Unit,
    ) {
        // Fallback smoothly to MD3 tokens until an external Miuix implementation overrides this slot.
        AcnhTheme(darkTheme = darkTheme, content = content)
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
    ) {
        renderer.ThemeContainer(darkTheme = isDark) {
            preservedContent(isDark)
        }
    }
}
