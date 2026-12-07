package com.devil.acnhandbook.designsystem

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.model.AppDesignStyle

/** Shared single-line search bar used across catalog and encyclopedia feature screens. */
@Composable
fun AcnhSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    clearContentDescription: String = "清除搜索",
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        singleLine = true,
        shape = shape,
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = clearContentDescription,
                    )
                }
            }
        },
        placeholder = {
            Text(
                text = placeholder,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ),
    )
}

/** Shared dropdown filter chip with active checkmark support for secondary filter rows. */
@Composable
fun <T> AcnhDropdownFilterChip(
    label: String,
    selected: Boolean,
    options: List<Pair<T, String>>,
    current: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    trailingContentDescription: String? = null,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box(modifier = modifier) {
        FilterChip(
            selected = selected,
            onClick = { expanded = true },
            label = {
                Text(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = AcnhIcons.ExpandMore,
                    contentDescription = trailingContentDescription,
                    modifier = Modifier.size(16.dp),
                )
            },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    trailingIcon = if (current == value) {
                        {
                            Icon(
                                imageVector = AcnhIcons.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    },
                )
            }
        }
    }
}

/** Shared compact filter-reset chip aligned across all feature filter bars. */
@Composable
fun AcnhResetFiltersChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "重置",
) {
    FilterChip(
        selected = false,
        onClick = onClick,
        modifier = modifier,
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        },
        label = { Text(label) },
    )
}

/** Shared [Saver] for persisting selected ID sets in `rememberSaveable`. */
val AcnhStringSetSaver: Saver<Set<String>, Any> = listSaver(
    save = { it.toList() },
    restore = { it.toCollection(LinkedHashSet()) },
)

/** Default styling helpers shared by [AcnhSelectableCard] across encyclopedia screens. */
object AcnhSelectableCardDefaults {
    @Composable
    fun border(selected: Boolean): BorderStroke = BorderStroke(
        width = if (selected) 2.dp else 1.dp,
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
    )

    @Composable
    fun containerColor(selected: Boolean): Color = if (selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
    } else {
        CardDefaults.outlinedCardColors().containerColor
    }
}

/**
 * Selectable card container with unified batch-selection highlight and optional long-press gesture
 * (with haptic feedback) to enter multi-select mode directly from an item card.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AcnhSelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    shape: Shape = CardDefaults.outlinedShape,
    border: BorderStroke = AcnhSelectableCardDefaults.border(selected),
    containerColor: Color = AcnhSelectableCardDefaults.containerColor(selected),
    contentColor: Color = contentColorFor(containerColor),
    content: @Composable ColumnScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Surface(
        modifier = modifier
            .clip(shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick?.let { callback ->
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        callback()
                    }
                },
            ),
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = border,
    ) {
        Column(content = content)
    }
}

/**
 * Collection section header displaying the active title, matching count summary, and a compact
 * trailing multi-select entry hidden while batch selection mode is active.
 */
@Composable
fun AcnhCollectionCountHeader(
    title: String,
    countSummary: String,
    batchActive: Boolean,
    onEnterBatchMode: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 36.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    text = countSummary,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            if (!batchActive && onEnterBatchMode != null) {
                TextButton(
                    onClick = onEnterBatchMode,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.heightIn(min = 36.dp),
                ) {
                    Icon(
                        imageVector = AcnhIcons.Check,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "多选",
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Describes an action button rendered inside [AcnhBatchSelectionBar]. */
data class AcnhBatchAction(
    val label: String,
    val emphasized: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/**
 * Shared floating capsule bar for batch archive progress updates across encyclopedia screens.
 * Handles system back navigation automatically while visible.
 */
@Composable
fun AcnhBatchSelectionBar(
    visible: Boolean,
    selectedCount: Int,
    totalVisibleCount: Int,
    allVisibleSelected: Boolean,
    onToggleSelectAllVisible: () -> Unit,
    onClearSelection: () -> Unit,
    onExitBatchMode: () -> Unit,
    actions: List<AcnhBatchAction>,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = visible, onBack = onExitBatchMode)
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    val isCompactHeight = rememberAcnhAdaptiveLayout().isCompactHeight
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val borderColor = if (isMiuix) {
        MaterialTheme.colorScheme.outlineVariant
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = if (isCompactHeight) 6.dp else 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = if (isCompactHeight) 760.dp else 560.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                tonalElevation = if (isMiuix) 0.dp else 6.dp,
                shadowElevation = 6.dp,
                color = containerColor,
                border = BorderStroke(1.dp, borderColor),
            ) {
                if (isCompactHeight) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        IconButton(
                            onClick = onExitBatchMode,
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "退出多选",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = "已选 $selectedCount 项",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        if (selectedCount > 0 && !allVisibleSelected) {
                            TextButton(
                                onClick = onClearSelection,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text("清空", maxLines = 1, softWrap = false)
                            }
                        }
                        TextButton(
                            onClick = onToggleSelectAllVisible,
                            enabled = totalVisibleCount > 0,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = if (allVisibleSelected) "取消全选" else "全选 ($totalVisibleCount)",
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        BatchActionButtons(actions = actions, selectedCount = selectedCount)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            IconButton(
                                onClick = onExitBatchMode,
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "退出多选",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = "已选 $selectedCount 项",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Spacer(Modifier.weight(1f))
                            if (selectedCount > 0 && !allVisibleSelected) {
                                TextButton(
                                    onClick = onClearSelection,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text("清空", maxLines = 1, softWrap = false)
                                }
                            }
                            TextButton(
                                onClick = onToggleSelectAllVisible,
                                enabled = totalVisibleCount > 0,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = if (allVisibleSelected) "取消全选" else "全选当前 ($totalVisibleCount)",
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BatchActionButtons(actions = actions, selectedCount = selectedCount)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchActionButtons(
    actions: List<AcnhBatchAction>,
    selectedCount: Int,
) {
    val actionPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    actions.forEach { action ->
        if (action.emphasized) {
            Button(
                onClick = action.onClick,
                enabled = action.enabled && selectedCount > 0,
                contentPadding = actionPadding,
            ) {
                Text(action.label, maxLines = 1, softWrap = false)
            }
        } else {
            OutlinedButton(
                onClick = action.onClick,
                enabled = action.enabled && selectedCount > 0,
                contentPadding = actionPadding,
            ) {
                Text(action.label, maxLines = 1, softWrap = false)
            }
        }
    }
}
