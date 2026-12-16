package com.devil.acnhandbook.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.FilledTonalToggleButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected as semanticsSelected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.model.AppDesignStyle
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour as MiuixTabRowWithContour
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import top.yukonga.miuix.kmp.extra.WindowBottomSheet
import top.yukonga.miuix.kmp.extra.WindowDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.miuixShape
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton

/**
 * Attaches HyperOS vertical spring overscroll and end-of-scroll haptic feedback when
 * [AppDesignStyle.Miuix] is active; passes through unchanged under Material Design 3.
 */
@Composable
fun Modifier.acnhVerticalScroll(enabled: Boolean = true): Modifier =
    if (enabled && LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        this.overScrollVertical().scrollEndHaptic()
    } else {
        this
    }

/**
 * Style-adaptive card container: renders a borderless pure elevated [MiuixCard] with G2 smooth
 * curvature and sink press feedback under Miuix, or a themed [Surface] under Material Design 3.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AcnhCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    cornerRadius: Dp = 16.dp,
    shape: Shape = acnhRoundedShape(cornerRadius),
    containerColor: Color? = null,
    contentColor: Color? = null,
    border: BorderStroke? = null,
    tonalElevation: Dp = 1.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    val haptics = LocalHapticFeedback.current
    if (isMiuix) {
        val resolvedColor = containerColor ?: MiuixTheme.colorScheme.surfaceContainer
        val resolvedContentColor = contentColor?.takeOrElse { MiuixTheme.colorScheme.onSurfaceContainer }
            ?: if (containerColor == null) {
                MiuixTheme.colorScheme.onSurfaceContainer
            } else {
                contentColorFor(resolvedColor).takeOrElse { MiuixTheme.colorScheme.onSurfaceContainer }
            }
        val resolvedShape = miuixShape(cornerRadius)
        val longPressCallback: (() -> Unit)? = onLongClick?.let { callback ->
            {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                callback()
            }
        }
        val styledModifier = modifier
            .then(if (border != null) Modifier.border(border, resolvedShape) else Modifier)
        val colors = MiuixCardDefaults.defaultColors(
            color = resolvedColor,
            contentColor = resolvedContentColor,
        )
        val themedContent: @Composable ColumnScope.() -> Unit = {
            CompositionLocalProvider(
                LocalContentColor provides resolvedContentColor,
                LocalAcnhElevatedContainer provides true,
            ) {
                content()
            }
        }
        if (onClick != null || longPressCallback != null) {
            MiuixCard(
                modifier = styledModifier,
                cornerRadius = cornerRadius,
                insideMargin = contentPadding,
                colors = colors,
                pressFeedbackType = if (border == null) PressFeedbackType.Sink else PressFeedbackType.None,
                showIndication = true,
                onClick = onClick ?: {},
                onLongPress = longPressCallback,
                content = themedContent,
            )
        } else {
            MiuixCard(
                modifier = styledModifier,
                cornerRadius = cornerRadius,
                insideMargin = contentPadding,
                colors = colors,
                content = themedContent,
            )
        }
    } else {
        val resolvedColor = containerColor ?: MaterialTheme.colorScheme.surfaceContainerLow
        val resolvedContentColor = contentColor?.takeOrElse { contentColorFor(resolvedColor) }
            ?: contentColorFor(resolvedColor).takeOrElse { MaterialTheme.colorScheme.onSurface }
        val interactiveModifier = if (onClick != null || onLongClick != null) {
            modifier
                .clip(shape)
                .combinedClickable(
                    onClick = onClick ?: {},
                    onLongClick = onLongClick?.let { callback ->
                        {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            callback()
                        }
                    },
                )
        } else {
            modifier
        }
        Surface(
            modifier = interactiveModifier,
            shape = shape,
            color = resolvedColor,
            contentColor = resolvedContentColor,
            tonalElevation = tonalElevation,
            border = border,
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
            ) {
                CompositionLocalProvider(LocalAcnhElevatedContainer provides true) {
                    content()
                }
            }
        }
    }
}

@Composable
fun acnhCardBorder(color: Color): BorderStroke? =
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) null else BorderStroke(1.dp, color)

@Composable
fun AcnhHorizontalDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant,
) {
    val thickness = if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) 0.75.dp else 1.dp
    HorizontalDivider(modifier = modifier, thickness = thickness, color = color)
}

/** Style-adaptive primary action button matching Miuix capsule pills or Material 3 [Button]. */
@Composable
fun AcnhButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        val resolvedContentColor = if (enabled) {
            MiuixTheme.colorScheme.onPrimary
        } else {
            MiuixTheme.colorScheme.disabledOnPrimaryButton
        }
        MiuixButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            cornerRadius = 16.dp,
            colors = MiuixButtonDefaults.buttonColorsPrimary(),
            insideMargin = contentPadding,
        ) {
            CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
            }
        }
    } else {
        Button(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            contentPadding = contentPadding,
            content = content,
        )
    }
}

/**
 * Style-adaptive secondary action button: renders a soft borderless HyperOS capsule button under
 * Miuix, and a Material 3 [OutlinedButton] otherwise.
 */
@Composable
fun AcnhOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        val resolvedContentColor = if (enabled) {
            MiuixTheme.colorScheme.onSurface
        } else {
            MiuixTheme.colorScheme.disabledOnSurface
        }
        MiuixButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            cornerRadius = 16.dp,
            colors = MiuixButtonDefaults.buttonColors(
                color = MiuixTheme.colorScheme.secondary,
                contentColor = MiuixTheme.colorScheme.onSurface,
                disabledColor = MiuixTheme.colorScheme.secondary.copy(alpha = 0.55f),
                disabledContentColor = MiuixTheme.colorScheme.disabledOnSurface,
            ),
            insideMargin = contentPadding,
        ) {
            CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge) { content() }
            }
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            contentPadding = contentPadding,
            content = content,
        )
    }
}

/**
 * Style-adaptive primary segmented switcher: Miuix smooth capsule [MiuixTabRowWithContour] under
 * HyperOS, and Material 3 Expressive connected [FilledTonalToggleButton] group with shape-morphing
 * checked/pressed corners otherwise.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AcnhSegmentedTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    leadingIcons: List<ImageVector?>? = null,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        if (options.isEmpty()) return
        val clampedIndex = selectedIndex.coerceIn(options.indices)
        val isDark = LocalAcnhDarkTheme.current
        val trackShape = miuixShape(if (compact) 10.dp else 12.dp)
        val pillShape = miuixShape(if (compact) 8.dp else 10.dp)
        val selectedBg = if (isDark) {
            MiuixTheme.colorScheme.surfaceContainerHighest
        } else {
            MiuixTheme.colorScheme.surfaceContainer
        }
        val dense = compact || options.size >= 5
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = trackShape,
            color = MiuixTheme.colorScheme.surfaceContainerHigh,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                options.forEachIndexed { index, label ->
                    val isSelected = clampedIndex == index
                    val iconVector = leadingIcons?.getOrNull(index)
                    val contentColor = if (isSelected) {
                        MiuixTheme.colorScheme.primary
                    } else {
                        MiuixTheme.colorScheme.onSurfaceVariantSummary
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = if (compact) 38.dp else 44.dp)
                            .clip(pillShape)
                            .semantics {
                                role = Role.Tab
                                semanticsSelected = isSelected
                            }
                            .clickable(role = Role.Tab) {
                                if (!isSelected) onSelect(index)
                            },
                        shape = pillShape,
                        color = if (isSelected) selectedBg else Color.Transparent,
                        contentColor = contentColor,
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (dense) 4.dp else 8.dp,
                                vertical = if (compact) 6.dp else 8.dp,
                            ),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (iconVector != null && !compact) {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                            }
                            Text(
                                text = label,
                                style = if (dense) {
                                    MaterialTheme.typography.labelMedium
                                } else {
                                    MaterialTheme.typography.labelLarge
                                },
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    } else {
        val dense = compact || options.size >= 5
        val buttonHeight = if (compact) 38.dp else 42.dp
        val colors = FilledTonalToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Row(
            modifier = modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = selectedIndex == index
                val iconVector = leadingIcons?.getOrNull(index)
                val shapes = when {
                    options.size <= 1 -> FilledTonalToggleButtonDefaults.shapesFor(buttonHeight)
                    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    index == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                }
                FilledTonalToggleButton(
                    checked = isSelected,
                    onCheckedChange = { if (!isSelected) onSelect(index) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = buttonHeight)
                        .semantics { semanticsSelected = isSelected },
                    shapes = shapes,
                    colors = colors,
                    contentPadding = if (dense) {
                        PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                    } else {
                        PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    },
                ) {
                    if (iconVector != null && !compact) {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = label,
                        style = if (dense) {
                            MaterialTheme.typography.labelMedium
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun AcnhSecondaryTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
) {
    if (options.isEmpty()) return
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    val clampedIndex = selectedIndex.coerceIn(options.indices)
    if (isMiuix) {
        Column(modifier = modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 4.dp)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                options.forEachIndexed { index, label ->
                    val isSelected = clampedIndex == index
                    val pillShape = miuixShape(10.dp)
                    val bgColor = if (isSelected) {
                        MiuixTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    }
                    val fgColor = if (isSelected) {
                        MiuixTheme.colorScheme.onPrimaryContainer
                    } else {
                        MiuixTheme.colorScheme.onSurfaceVariantSummary
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 38.dp)
                            .clip(pillShape)
                            .semantics {
                                role = Role.Tab
                                semanticsSelected = isSelected
                            }
                            .clickable(role = Role.Tab) { onSelect(index) },
                        shape = pillShape,
                        color = bgColor,
                        contentColor = fgColor,
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = fgColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
        }
    } else {
        SecondaryTabRow(
            selectedTabIndex = clampedIndex,
            containerColor = Color.Transparent,
            modifier = modifier,
        ) {
            options.forEachIndexed { index, label ->
                Tab(
                    selected = clampedIndex == index,
                    onClick = { onSelect(index) },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = {
                        Text(
                            text = label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }
    }
}

/**
 * Style-adaptive modal bottom sheet using Miuix [WindowBottomSheet] when [AppDesignStyle.Miuix]
 * is active, and expanded Material 3 [ModalBottomSheet] otherwise.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcnhModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        var visible by remember { mutableStateOf(true) }
        WindowBottomSheet(
            show = visible,
            modifier = modifier,
            title = title,
            insideMargin = DpSize(0.dp, 0.dp),
            onDismissRequest = { visible = false },
            onDismissFinished = onDismissRequest,
        ) {
            CompositionLocalProvider(
                LocalAcnhElevatedContainer provides true,
                LocalAcnhSheetDismiss provides { visible = false },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    content = content,
                )
            }
        }
    } else {
        val sheetState = rememberAcnhModalSheetState()
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            modifier = modifier,
            shape = MaterialTheme.shapes.extraLarge,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            CompositionLocalProvider(
                LocalAcnhElevatedContainer provides true,
                LocalAcnhSheetDismiss provides onDismissRequest,
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp),
                    )
                }
                content()
            }
        }
    }
}

/**
 * Style-adaptive modal confirmation/input dialog using Miuix [WindowDialog] under HyperOS and
 * Material 3 [AlertDialog] otherwise.
 */
@Composable
fun AcnhAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dismissLabel: String? = null,
    onDismissButton: (() -> Unit)? = onDismissRequest,
    confirmEnabled: Boolean = true,
    isDestructive: Boolean = false,
    isNeutralConfirm: Boolean = false,
    body: (@Composable ColumnScope.() -> Unit)? = null,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
        fun dismiss(action: () -> Unit) {
            if (pendingAction == null) pendingAction = action
        }
        WindowDialog(
            show = pendingAction == null,
            modifier = modifier,
            title = title,
            summary = summary,
            onDismissRequest = { dismiss(onDismissRequest) },
            onDismissFinished = { pendingAction?.invoke() },
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (body != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        content = body,
                    )
                    Spacer(Modifier.height(16.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (dismissLabel != null && onDismissButton != null) {
                        MiuixTextButton(
                            text = dismissLabel,
                            onClick = { dismiss(onDismissButton) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 48.dp),
                        )
                    }
                    MiuixTextButton(
                        text = confirmLabel,
                        onClick = { dismiss(onConfirm) },
                        enabled = confirmEnabled,
                        colors = when {
                            isDestructive -> MiuixButtonDefaults.textButtonColors(
                                color = MiuixTheme.colorScheme.errorContainer,
                                textColor = MiuixTheme.colorScheme.onErrorContainer,
                            )
                            isNeutralConfirm -> MiuixButtonDefaults.textButtonColors()
                            else -> MiuixButtonDefaults.textButtonColorsPrimary()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .heightIn(min = 48.dp),
                    )
                }
            }
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            title = { Text(title) },
            text = if (summary != null || body != null) {
                {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (summary != null) {
                            Text(summary)
                        }
                        body?.invoke(this)
                    }
                }
            } else {
                null
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirm,
                    enabled = confirmEnabled,
                    colors = if (isDestructive) {
                        ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    } else {
                        ButtonDefaults.textButtonColors()
                    },
                ) {
                    Text(confirmLabel)
                }
            },
            dismissButton = if (dismissLabel != null && onDismissButton != null) {
                {
                    TextButton(onClick = onDismissButton) {
                        Text(dismissLabel)
                    }
                }
            } else {
                null
            },
        )
    }
}

/** Style-adaptive checkbox: circular HyperOS [MiuixCheckbox] under Miuix and Material 3 [Checkbox] otherwise. */
@Composable
fun AcnhCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        MiuixCheckbox(
            state = ToggleableState(checked),
            onClick = onCheckedChange?.let { callback -> { callback(!checked) } },
            modifier = if (onCheckedChange != null) modifier.minimumInteractiveComponentSize() else modifier,
            enabled = enabled,
        )
    } else {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
    }
}

/** Style-adaptive text input using borderless [MiuixTextField] under Miuix and [OutlinedTextField] in MD3. */
@Composable
fun AcnhTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    label: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        MiuixTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            insideMargin = DpSize(12.dp, if (label == null) 10.dp else 16.dp),
            labelColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            backgroundColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            cornerRadius = 14.dp,
            label = label ?: placeholder,
            useLabelAsPlaceholder = label == null,
            enabled = enabled,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            trailingIcon = trailingIcon,
        )
    } else {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            singleLine = singleLine,
            maxLines = maxLines,
            label = label?.let { { Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis) } },
            placeholder = if (placeholder.isNotEmpty()) {
                { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            } else {
                null
            },
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            trailingIcon = trailingIcon,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ),
        )
    }
}

/** Style-adaptive lightweight text action button with bridged content color under Miuix. */
@Composable
fun AcnhTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isDestructive: Boolean = false,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        isDestructive -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = acnhRoundedShape(12.dp),
            color = Color.Transparent,
            contentColor = contentColor,
            modifier = modifier.heightIn(min = 40.dp),
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                    Row(
                        modifier = Modifier.padding(contentPadding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        content = content,
                    )
                }
            }
        }
    } else {
        TextButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            contentPadding = contentPadding,
            colors = if (isDestructive) {
                ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            } else {
                ButtonDefaults.textButtonColors()
            },
            content = content,
        )
    }
}

/** Style-adaptive icon button preserving >= 48dp accessible hit target across both styles. */
@Composable
fun AcnhIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        MiuixIconButton(
            onClick = onClick,
            modifier = modifier
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .then(if (enabled) Modifier else Modifier.semantics { disabled() }),
            enabled = enabled,
        ) {
            val tint = if (enabled) LocalContentColor.current else MiuixTheme.colorScheme.disabledOnSurface
            CompositionLocalProvider(LocalContentColor provides tint, content = content)
        }
    } else {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            content = content,
        )
    }
}
