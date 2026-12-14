package com.devil.acnhandbook.designsystem

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import com.devil.acnhandbook.model.AppDesignStyle
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import androidx.compose.runtime.remember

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
    val containerSize = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val containerWidthDp = with(density) { containerSize.width.toDp() }
    val containerHeightDp = with(density) { containerSize.height.toDp() }
    val isLandscape = containerWidthDp > containerHeightDp
    val isCompactHeight = containerHeightDp < 520.dp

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

    return remember(widthClass, isLandscape, isCompactHeight, navigationSuiteType, contentMaxWidth) {
        AcnhAdaptiveLayout(
            widthClass = widthClass,
            isLandscape = isLandscape,
            isCompactHeight = isCompactHeight,
            navigationSuiteType = navigationSuiteType,
            contentMaxWidth = contentMaxWidth,
        )
    }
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
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val horizontalPadding = if (maxWidth >= 600.dp) 32.dp else 24.dp
        val containerModifier = if (constraints.hasBoundedHeight) {
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        }
        Box(
            modifier = containerModifier,
            contentAlignment = Alignment.Center,
        ) {
            AcnhCard(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                cornerRadius = 20.dp,
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp,
                contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 28.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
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
                        AcnhButton(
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
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AcnhLoadingState(
    message: String,
    modifier: Modifier = Modifier,
) {
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (isMiuix) {
            top.yukonga.miuix.kmp.basic.CircularProgressIndicator()
        } else {
            ContainedLoadingIndicator(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                indicatorColor = MaterialTheme.colorScheme.primary,
            )
        }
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
            .verticalScroll(rememberScrollState())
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
                    text = stringResource(R.string.ds_error_load_title),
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
                    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
                        val retryContentColor = MaterialTheme.colorScheme.onErrorContainer
                        top.yukonga.miuix.kmp.basic.Button(
                            onClick = onRetry,
                            modifier = Modifier.heightIn(min = 48.dp),
                            cornerRadius = 16.dp,
                            colors = top.yukonga.miuix.kmp.basic.ButtonDefaults.buttonColors(
                                color = retryContentColor.copy(alpha = 0.14f),
                                contentColor = retryContentColor,
                            ),
                        ) {
                            CompositionLocalProvider(LocalContentColor provides retryContentColor) {
                                ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                                    Text(stringResource(R.string.ds_action_retry))
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = onRetry,
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.5f)),
                        ) {
                            Text(stringResource(R.string.ds_action_retry))
                        }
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
    return remember(colorScheme) {
        val isDark = colorScheme.surface.luminance() < 0.5f
        val container = if (isDark) colorScheme.primaryContainer else colorScheme.primary
        val content = if (isDark) colorScheme.onPrimaryContainer else colorScheme.onPrimary
        AcnhHeroPalette(
            container = container,
            content = content,
            pill = content.copy(alpha = 0.11f),
        )
    }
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
    topEndBookmark: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.(AcnhHeroPalette) -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = palette.container,
        contentColor = palette.content,
        tonalElevation = if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) 0.dp else 2.dp,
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
            if (topEndBookmark != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 14.dp),
                ) {
                    topEndBookmark()
                }
            }
        }
    }
}

/**
 * Eyebrow label or compact metric tag styled for display inside [AcnhHeroSurface].
 * Decorative kickers (`showAccentDot = true`) render flat without a container; functional
 * counters use a soft borderless tint so they blend gently into the deep-green hero card.
 */
@Composable
fun AcnhHeroEyebrowPill(
    text: String,
    palette: AcnhHeroPalette,
    modifier: Modifier = Modifier,
    showAccentDot: Boolean = false,
) {
    if (showAccentDot) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(palette.content.copy(alpha = 0.52f)),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 0.7.sp,
                ),
                color = palette.content.copy(alpha = 0.86f),
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(8.dp),
            color = palette.pill,
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                color = palette.content.copy(alpha = 0.9f),
                fontWeight = FontWeight.Medium,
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
    val context = LocalContext.current
    val request = remember(assetPath, context) {
        val normalized = assetPath.removePrefix("assets/").let {
            if (it.startsWith("images/")) it else "images/$it"
        }
        ImageRequest.Builder(context)
            .data("file:///android_asset/$normalized")
            .crossfade(false)
            .build()
    }
    val fallbackColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.35f)
    val placeholderPainter = remember(fallbackColor) { ColorPainter(fallbackColor) }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        placeholder = placeholderPainter,
        error = placeholderPainter,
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
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        val clamped = progress().coerceIn(0f, 1f)
        top.yukonga.miuix.kmp.basic.LinearProgressIndicator(
            progress = clamped,
            modifier = modifier,
            colors = top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults.progressIndicatorColors(
                foregroundColor = if (clamped > 0f) color else Color.Transparent,
                backgroundColor = trackColor,
            ),
        )
    } else {
        LinearProgressIndicator(
            progress = progress,
            modifier = modifier,
            color = color,
            trackColor = trackColor,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}

/**
 * Style-adaptive switch rendering Miuix Switch when [AppDesignStyle.Miuix] is active and Material 3
 * Switch otherwise.
 */
@Composable
fun AcnhSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        top.yukonga.miuix.kmp.basic.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
    } else {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
    }
}

/**
 * Animated hemisphere globe indicator whose lit half rotates smoothly 180 degrees between
 * Northern (top cap) and Southern (bottom cap) hemispheres.
 */
@Composable
fun AcnhHemisphereGlobeIcon(
    isNorth: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isNorth) 0f else 180f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "hemisphere_rotation",
    )
    val density = LocalDensity.current
    val strokeWidthPx = remember(density) { with(density) { 1.75.dp.toPx() } }
    val outerStroke = remember(strokeWidthPx) { Stroke(width = strokeWidthPx) }
    val meridianStroke = remember(strokeWidthPx) { Stroke(width = strokeWidthPx * 0.7f) }

    Canvas(
        modifier = modifier
            .then(
                if (contentDescription != null) {
                    Modifier.semantics {
                        this.contentDescription = contentDescription
                    }
                } else {
                    Modifier
                },
            )
            .graphicsLayer {
                rotationZ = rotation
            },
    ) {
        val inset = strokeWidthPx / 2f
        val diameter = size.minDimension - strokeWidthPx
        val topLeft = Offset(
            x = (size.width - diameter) / 2f,
            y = (size.height - diameter) / 2f,
        )
        val arcSize = Size(diameter, diameter)
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = diameter / 2f

        // Dimmed opposite half so the lit hemisphere always reads as part of a full globe.
        drawArc(
            color = tint.copy(alpha = 0.16f),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = topLeft,
            size = arcSize,
        )

        // Lit hemisphere cap (top half at 0 deg = North, rotates to bottom at 180 deg = South).
        drawArc(
            color = tint.copy(alpha = 0.90f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = topLeft,
            size = arcSize,
        )

        // Meridian ellipse and equator divider.
        drawOval(
            color = tint.copy(alpha = 0.55f),
            topLeft = Offset(center.x - radius * 0.42f, inset),
            size = Size(radius * 0.84f, diameter),
            style = meridianStroke,
        )
        drawCircle(
            color = tint,
            radius = radius,
            center = center,
            style = outerStroke,
        )
        drawLine(
            color = tint,
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = strokeWidthPx * 0.85f,
            cap = StrokeCap.Round,
        )
    }
}

/**
 * Compact Material 3 slider using a sleek pill track (without trailing stop dots) and circular
 * thumb instead of the tall bar handle, matching mobile player timelines and interactive meters.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AcnhCompactSlider(
    state: SliderState,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    trackHeight: Dp = 5.dp,
    thumbSize: Dp = 14.dp,
    wavy: Boolean = false,
    waveActive: Boolean = false,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        Box(
            modifier = modifier.heightIn(min = 44.dp),
            contentAlignment = Alignment.Center,
        ) {
            top.yukonga.miuix.kmp.basic.Slider(
                value = state.value,
                onValueChange = { next ->
                    state.value = next
                    onValueChange(next)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                valueRange = state.trackRange,
                steps = state.steps,
                onValueChangeFinished = onValueChangeFinished,
                height = 24.dp,
            )
        }
        return
    }
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val density = LocalDensity.current
    val resolvedActiveColor = if (enabled) activeColor else activeColor.copy(alpha = 0.38f)

    Slider(
        state = state,
        onValueChange = onValueChange,
        modifier = modifier.heightIn(min = 44.dp),
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        thumb = {
            Box(
                modifier = Modifier.size(thumbSize + 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(thumbSize)
                        .background(resolvedActiveColor, CircleShape),
                )
            }
        },
        track = { sliderState ->
            if (wavy) {
                val trackStroke = with(density) {
                    Stroke(width = trackHeight.toPx(), cap = StrokeCap.Round)
                }
                LinearWavyProgressIndicator(
                    progress = { sliderState.coercedValueAsFraction.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackHeight + 8.dp),
                    color = resolvedActiveColor,
                    trackColor = inactiveColor,
                    stroke = trackStroke,
                    trackStroke = trackStroke,
                    gapSize = 0.dp,
                    stopSize = 0.dp,
                    amplitude = { if (waveActive && enabled) 1f else 0f },
                    wavelength = 24.dp,
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackHeight),
                ) {
                    val fraction = sliderState.coercedValueAsFraction.coerceIn(0f, 1f)
                    val corner = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(
                        color = inactiveColor,
                        cornerRadius = corner,
                    )
                    val activeWidth = size.width * fraction
                    if (activeWidth > 0f) {
                        drawRoundRect(
                            color = resolvedActiveColor,
                            size = Size(activeWidth, size.height),
                            cornerRadius = corner,
                        )
                    }
                }
            }
        },
    )
}
