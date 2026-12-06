package com.devil.acnhandbook.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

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

/** Compact chip that toggles multi-select batch archive mode without cluttering filter rows. */
@Composable
fun AcnhBatchToggleChip(
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "批量",
) {
    FilterChip(
        selected = active,
        onClick = onToggle,
        modifier = modifier,
        leadingIcon = if (active) {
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
        label = {
            Text(
                text = if (active) "退出批量" else label,
                maxLines = 1,
            )
        },
    )
}

/** Describes an action button rendered inside [AcnhBatchSelectionBar]. */
data class AcnhBatchAction(
    val label: String,
    val emphasized: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/** Shared docked bottom bar for batch archive progress updates across encyclopedia screens. */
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
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 4.dp,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "已选 $selectedCount 项",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        TextButton(
                            onClick = onToggleSelectAllVisible,
                            enabled = totalVisibleCount > 0,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(if (allVisibleSelected) "取消全选" else "全选当前 ($totalVisibleCount)")
                        }
                        if (selectedCount > 0 && !allVisibleSelected) {
                            TextButton(
                                onClick = onClearSelection,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text("清空")
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        TextButton(
                            onClick = onExitBatchMode,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text("完成")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        actions.forEach { action ->
                            val actionPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            if (action.emphasized) {
                                Button(
                                    onClick = action.onClick,
                                    enabled = action.enabled && selectedCount > 0,
                                    contentPadding = actionPadding,
                                ) {
                                    Text(action.label, maxLines = 1)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = action.onClick,
                                    enabled = action.enabled && selectedCount > 0,
                                    contentPadding = actionPadding,
                                ) {
                                    Text(action.label, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
