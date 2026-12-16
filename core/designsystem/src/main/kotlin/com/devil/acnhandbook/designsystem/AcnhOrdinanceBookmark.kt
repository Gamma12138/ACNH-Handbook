package com.devil.acnhandbook.designsystem

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.IslandOrdinance

/**
 * Physical handbook bookmark ribbon hanging flush from the top-right edge of an [AcnhHeroSurface].
 * Echoes the golden bookmark ribbon on the app's launcher icon and lets players tap to switch
 * ordinances in place without navigating back to Settings.
 */
@Composable
fun AcnhOrdinanceBookmarkRibbon(
    ordinance: IslandOrdinance,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val labelRes = ordinance.bookmarkLabelRes() ?: return
    val isDark = LocalAcnhDarkTheme.current
    val ribbonColor = if (isDark) Color(0xFFDAB65C) else Color(0xFFF6D67E)
    val inkColor = Color(0xFF2B2006)
    val notchDepth: Dp = 4.5.dp
    val density = LocalDensity.current
    val ribbonShape = remember(density, notchDepth) {
        val notchPx = with(density) { notchDepth.toPx() }
        GenericShape { size, _ ->
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(size.width / 2f, (size.height - notchPx).coerceAtLeast(0f))
            lineTo(0f, size.height)
            close()
        }
    }
    val haptic = LocalHapticFeedback.current
    val switchCd = stringResource(R.string.ds_ordinance_switch_cd)
    val label = stringResource(labelRes)

    Box(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .heightIn(min = 48.dp)
                        .clearAndSetSemantics {
                            role = Role.Button
                            contentDescription = "$label, $switchCd"
                        }
                        .clickable(role = Role.Button) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Surface(
            modifier = Modifier
                .clip(ribbonShape)
                .drawWithContent {
                    drawContent()
                    // Subtle top tuck shadow so the ribbon reads as emerging from the top edge.
                    drawLine(
                        color = Color.Black.copy(alpha = 0.16f),
                        start = Offset(0f, 0.5.dp.toPx()),
                        end = Offset(size.width, 0.5.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                },
            shape = ribbonShape,
            color = ribbonColor,
            contentColor = inkColor,
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier.padding(start = 9.dp, end = 9.dp, top = 5.dp, bottom = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BookmarkGlyph(
                    color = inkColor.copy(alpha = 0.85f),
                    modifier = Modifier.size(width = 7.dp, height = 9.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.1.sp,
                    ),
                    fontWeight = FontWeight.Bold,
                    color = inkColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Compact inline bookmark badge for regular [AcnhCard] surfaces (such as the Today shop hours
 * card or individual affected shop rows), sharing the same warm gold visual identity as
 * [AcnhOrdinanceBookmarkRibbon].
 */
@Composable
fun AcnhOrdinanceBookmarkTag(
    ordinance: IslandOrdinance,
    modifier: Modifier = Modifier,
    shortLabel: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val labelRes = if (shortLabel) {
        ordinance.bookmarkLabelRes()
    } else {
        ordinance.displayNameRes().takeIf { ordinance != IslandOrdinance.None }
    } ?: return
    val isDark = LocalAcnhDarkTheme.current
    val containerColor = if (isDark) Color(0xFF473A1A) else Color(0xFFF5E6BD)
    val contentColor = if (isDark) Color(0xFFF3D27A) else Color(0xFF5A4000)
    val haptic = LocalHapticFeedback.current
    val switchCd = stringResource(R.string.ds_ordinance_switch_cd)
    val label = stringResource(labelRes)

    Box(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .heightIn(min = 48.dp)
                        .clearAndSetSemantics {
                            role = Role.Button
                            contentDescription = "$label, $switchCd"
                        }
                        .clickable(role = Role.Button) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        val tagShape = acnhRoundedShape(6.dp)
        Surface(
            modifier = Modifier.clip(tagShape),
            shape = tagShape,
            color = containerColor,
            contentColor = contentColor,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BookmarkGlyph(
                    color = contentColor,
                    modifier = Modifier.size(width = 7.dp, height = 9.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BookmarkGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(size.width / 2f, size.height * 0.72f)
            lineTo(0f, size.height)
            close()
        }
        drawPath(path = path, color = color)
    }
}

/**
 * Shared quick-switcher modal sheet launched when tapping any [AcnhOrdinanceBookmarkRibbon] or
 * [AcnhOrdinanceBookmarkTag] across feature pages.
 */
@Composable
fun AcnhOrdinancePickerSheet(
    selectedOrdinance: IslandOrdinance,
    onSelect: (IslandOrdinance) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    AcnhModalBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.ds_ordinance_picker_title),
    ) {
        val dismissSheet = LocalAcnhSheetDismiss.current ?: onDismiss
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.ds_ordinance_picker_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            IslandOrdinance.entries.forEach { ordinance ->
                val selected = ordinance == selectedOrdinance
                val itemColor = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        .compositeOver(MaterialTheme.colorScheme.surfaceContainer)
                } else if (isMiuix) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
                val itemBorder = if (isMiuix) {
                    null
                } else if (selected) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                }
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = itemColor,
                    border = itemBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .testTag(AcnhTestTags.settingsOrdinanceOption(ordinance.wire))
                        .selectable(
                            selected = selected,
                            role = Role.RadioButton,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (!selected) {
                                    onSelect(ordinance)
                                }
                                dismissSheet()
                            },
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = stringResource(ordinance.displayNameRes()),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(ordinance.descriptionRes()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (selected) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = AcnhIcons.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@StringRes
private fun IslandOrdinance.bookmarkLabelRes(): Int? = when (this) {
    IslandOrdinance.EarlyBird -> R.string.ds_ordinance_bookmark_early
    IslandOrdinance.NightOwl -> R.string.ds_ordinance_bookmark_night
    IslandOrdinance.BeautifulIsland -> R.string.ds_ordinance_bookmark_beautiful
    IslandOrdinance.BellBoom -> R.string.ds_ordinance_bookmark_bell
    IslandOrdinance.None -> null
}

@StringRes
private fun IslandOrdinance.displayNameRes(): Int = when (this) {
    IslandOrdinance.None -> R.string.ds_ordinance_none_name
    IslandOrdinance.EarlyBird -> R.string.ds_ordinance_early_name
    IslandOrdinance.NightOwl -> R.string.ds_ordinance_night_name
    IslandOrdinance.BeautifulIsland -> R.string.ds_ordinance_beautiful_name
    IslandOrdinance.BellBoom -> R.string.ds_ordinance_bell_name
}

@StringRes
private fun IslandOrdinance.descriptionRes(): Int = when (this) {
    IslandOrdinance.None -> R.string.ds_ordinance_none_desc
    IslandOrdinance.EarlyBird -> R.string.ds_ordinance_early_desc
    IslandOrdinance.NightOwl -> R.string.ds_ordinance_night_desc
    IslandOrdinance.BeautifulIsland -> R.string.ds_ordinance_beautiful_desc
    IslandOrdinance.BellBoom -> R.string.ds_ordinance_bell_desc
}
