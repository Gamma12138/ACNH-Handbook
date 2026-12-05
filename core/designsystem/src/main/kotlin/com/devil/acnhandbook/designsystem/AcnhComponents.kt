package com.devil.acnhandbook.designsystem

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import coil3.compose.SubcomposeAsyncImage

/** Adaptive width breakpoints following Material Design 3 window size classes. */
enum class AcnhWidthClass {
    Compact,
    Medium,
    Expanded,
}

data class AcnhAdaptiveLayout(
    val widthClass: AcnhWidthClass,
    val isLandscape: Boolean,
    val isCompactHeight: Boolean,
    val navigationSuiteType: NavigationSuiteType,
    val contentMaxWidth: Dp,
)

@Composable
fun rememberAcnhAdaptiveLayout(): AcnhAdaptiveLayout {
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val sizeClass = adaptiveInfo.windowSizeClass
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactHeight = configuration.screenHeightDp < 520

    val widthClass = when {
        sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> AcnhWidthClass.Expanded
        sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> AcnhWidthClass.Medium
        else -> AcnhWidthClass.Compact
    }

    val navigationSuiteType = if (widthClass != AcnhWidthClass.Compact || isLandscape) {
        NavigationSuiteType.NavigationRail
    } else {
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
    }

    val contentMaxWidth = when (widthClass) {
        AcnhWidthClass.Compact -> Dp.Unspecified
        AcnhWidthClass.Medium -> 760.dp
        AcnhWidthClass.Expanded -> 1080.dp
    }

    return AcnhAdaptiveLayout(
        widthClass = widthClass,
        isLandscape = isLandscape,
        isCompactHeight = isCompactHeight,
        navigationSuiteType = navigationSuiteType,
        contentMaxWidth = contentMaxWidth,
    )
}

/** Constrains page content on tablets and landscape screens so cards stay readable. */
@Composable
fun AcnhContentContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = rememberAcnhAdaptiveLayout().contentMaxWidth,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val constrainedModifier = if (maxWidth != Dp.Unspecified) {
            Modifier.widthIn(max = maxWidth).fillMaxSize()
        } else {
            Modifier.fillMaxSize()
        }
        Box(modifier = constrainedModifier) {
            content()
        }
    }
}

/** Standard Material 3 empty state for milestones and empty filter results. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcnhEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = AcnhIcons.Info,
    badgeText: String? = null,
    highlights: List<String> = emptyList(),
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        val horizontalPadding = if (maxWidth >= 600.dp) 32.dp else 24.dp
        Surface(
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp),
                    )
                }

                if (badgeText != null) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                if (highlights.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        highlights.forEach { item ->
                            AcnhStatusTag(
                                text = item,
                                tone = AcnhTagTone.Neutral,
                                large = true,
                            )
                        }
                    }
                }

                if (actionLabel != null && onAction != null) {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onAction,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}

@Composable
fun AcnhLoadingState(
    message: String = "正在加载图鉴数据…",
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun AcnhErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.errorContainer,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "内容加载失败",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    textAlign = TextAlign.Center,
                )
                if (onRetry != null) {
                    OutlinedButton(
                        onClick = onRetry,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("重试")
                    }
                }
            }
        }
    }
}

data class AcnhHeroPalette(
    val container: androidx.compose.ui.graphics.Color,
    val content: androidx.compose.ui.graphics.Color,
    val pill: androidx.compose.ui.graphics.Color,
)

@Composable
fun rememberAcnhHeroPalette(): AcnhHeroPalette {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.surface.luminance() < 0.5f
    val container = if (isDark) colorScheme.primaryContainer else colorScheme.primary
    val content = if (isDark) colorScheme.onPrimaryContainer else colorScheme.onPrimary
    return AcnhHeroPalette(
        container = container,
        content = content,
        pill = content.copy(alpha = 0.16f),
    )
}

/**
 * Shared MD3 deep-green hero card container with radial concentric accents. Individual screens
 * compose their own distinct header content inside [content].
 */
@Composable
fun AcnhHeroSurface(
    modifier: Modifier = Modifier,
    palette: AcnhHeroPalette = rememberAcnhHeroPalette(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable BoxScope.(AcnhHeroPalette) -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = palette.container,
        contentColor = palette.content,
        tonalElevation = 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val center = Offset(x = size.width * 0.86f, y = size.height * 0.52f)
                drawCircle(
                    color = palette.content.copy(alpha = 0.07f),
                    radius = size.height * 0.85f,
                    center = center,
                )
                drawCircle(
                    color = palette.content.copy(alpha = 0.05f),
                    radius = size.height * 0.55f,
                    center = center,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
            ) {
                content(palette)
            }
        }
    }
}

/** Pill badge styled for display inside [AcnhHeroSurface]. */
@Composable
fun AcnhHeroEyebrowPill(
    text: String,
    palette: AcnhHeroPalette,
    modifier: Modifier = Modifier,
    showAccentDot: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = palette.pill,
        border = BorderStroke(1.dp, palette.content.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showAccentDot) {
                val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                val dotColor = if (isDark) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer
                }
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = palette.content,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Semantic tone options for compact status/metadata pills across feature screens. */
enum class AcnhTagTone {
    Neutral,
    Positive,
    Caution,
    Accent,
}

/** Shared compact Material 3 tag pill using semantic color roles. */
@Composable
fun AcnhStatusTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: AcnhTagTone = AcnhTagTone.Neutral,
    large: Boolean = false,
) {
    val containerColor = when (tone) {
        AcnhTagTone.Neutral -> MaterialTheme.colorScheme.surfaceContainerHigh
        AcnhTagTone.Positive -> MaterialTheme.colorScheme.primaryContainer
        AcnhTagTone.Caution -> MaterialTheme.colorScheme.errorContainer
        AcnhTagTone.Accent -> MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = when (tone) {
        AcnhTagTone.Neutral -> MaterialTheme.colorScheme.onSurfaceVariant
        AcnhTagTone.Positive -> MaterialTheme.colorScheme.onPrimaryContainer
        AcnhTagTone.Caution -> MaterialTheme.colorScheme.onErrorContainer
        AcnhTagTone.Accent -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(
        modifier = modifier,
        shape = if (large) MaterialTheme.shapes.small else MaterialTheme.shapes.extraSmall,
        color = containerColor,
    ) {
        Text(
            text = text,
            style = if (large) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(
                horizontal = if (large) 10.dp else 6.dp,
                vertical = if (large) 4.dp else 2.dp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Convenience hero header built on [AcnhHeroSurface] for pages with standard eyebrow, title,
 * subtitle, progress indicator, and trailing asset.
 */
@Composable
fun AcnhHeroHeader(
    eyebrow: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    progressText: String? = null,
    progressFraction: Float? = null,
    assetPath: String? = null,
    action: (@Composable RowScope.() -> Unit)? = null,
) {
    AcnhHeroSurface(modifier = modifier) { palette ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = palette.pill,
                    ) {
                        Text(
                            text = eyebrow,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.content,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (badgeText != null) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = palette.pill,
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.content,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                maxLines = 1,
                            )
                        }
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.content.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (progressText != null || action != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (progressText != null) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = palette.pill,
                                modifier = Modifier.weight(1f, fill = false),
                            ) {
                                Text(
                                    text = progressText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.content,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (action != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                content = action,
                            )
                        }
                    }
                }

                if (progressFraction != null) {
                    AcnhProgressBar(
                        progress = { progressFraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        color = palette.content,
                        trackColor = palette.content.copy(alpha = 0.24f),
                    )
                }
            }

            if (assetPath != null) {
                AcnhAssetImage(
                    assetPath = assetPath,
                    contentDescription = null,
                    modifier = Modifier.size(84.dp),
                )
            }
        }
    }
}

/**
 * Loads a bundled WebP asset under `core/data/src/main/assets/` using Coil 3 without requiring
 * network permissions.
 */
@Composable
fun AcnhAssetImage(
    assetPath: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    val normalized = assetPath.removePrefix("assets/").let {
        if (it.startsWith("images/")) it else "images/$it"
    }
    SubcomposeAsyncImage(
        model = "file:///android_asset/$normalized",
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        loading = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            )
        },
        error = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AcnhIcons.Flower,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    )
}

/** Creates an expanded-by-default modal sheet state without half-collapsed detents. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberAcnhModalSheetState(): SheetState =
    rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        setOf(SheetValue.Hidden, SheetValue.Expanded),
    )

/**
 * Clean MD3 progress indicator without the default trailing stop-indicator dot or track gap.
 */
@Composable
fun AcnhProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    LinearProgressIndicator(
        progress = progress,
        modifier = modifier,
        color = color,
        trackColor = trackColor,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}
