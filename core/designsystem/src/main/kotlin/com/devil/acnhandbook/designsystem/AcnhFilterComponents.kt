package com.devil.acnhandbook.designsystem

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected as semanticsSelected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.model.AppDesignStyle
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.extra.WindowListPopup
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.Search
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField

/** Shared single-line search bar used across catalog and encyclopedia feature screens. */
@Composable
fun AcnhSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    clearContentDescription: String = stringResource(R.string.ds_search_clear),
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchKeyboardOptions = remember { KeyboardOptions(imeAction = ImeAction.Search) }
    val searchKeyboardActions = remember(focusManager, keyboardController) {
        KeyboardActions(
            onSearch = {
                focusManager.clearFocus()
                keyboardController?.hide()
            },
        )
    }

    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        val searchBg = if (LocalAcnhElevatedContainer.current) {
            MiuixTheme.colorScheme.surfaceContainerHigh
        } else {
            MiuixTheme.colorScheme.surfaceContainer
        }
        MiuixTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(AcnhTestTags.SEARCH_FIELD),
            insideMargin = DpSize(12.dp, 11.dp),
            labelColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            backgroundColor = searchBg,
            cornerRadius = 16.dp,
            label = placeholder,
            useLabelAsPlaceholder = true,
            singleLine = true,
            keyboardOptions = searchKeyboardOptions,
            keyboardActions = searchKeyboardActions,
            leadingIcon = {
                Icon(
                    imageVector = MiuixIcons.Basic.Search,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier
                        .padding(start = 12.dp, end = 6.dp)
                        .size(18.dp),
                )
            },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    AcnhIconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .testTag(AcnhTestTags.SEARCH_CLEAR),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = clearContentDescription,
                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            } else {
                null
            },
        )
    } else {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = modifier.testTag(AcnhTestTags.SEARCH_FIELD),
            singleLine = true,
            keyboardOptions = searchKeyboardOptions,
            keyboardActions = searchKeyboardActions,
            shape = shape,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag(AcnhTestTags.SEARCH_CLEAR),
                    ) {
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
}

/**
 * Style-adaptive filter chip: smooth borderless HyperOS capsule pill under [AppDesignStyle.Miuix]
 * and standard Material 3 [FilterChip] otherwise.
 */
@Composable
fun AcnhFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    unselectedContainerColor: Color? = null,
    role: Role = Role.Checkbox,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        val defaultUnselected = if (LocalAcnhElevatedContainer.current) {
            MiuixTheme.colorScheme.surfaceContainerHigh
        } else {
            MiuixTheme.colorScheme.surfaceContainer
        }
        val containerColor = if (selected) {
            MiuixTheme.colorScheme.primaryContainer
        } else {
            unselectedContainerColor ?: defaultUnselected
        }
        val contentColor = if (selected) {
            MiuixTheme.colorScheme.onPrimaryContainer
        } else {
            MiuixTheme.colorScheme.onSurface
        }
        Surface(
            onClick = onClick,
            shape = acnhRoundedShape(12.dp),
            color = containerColor,
            contentColor = contentColor,
            modifier = modifier.semantics {
                this.role = role
                if (role == Role.Checkbox || role == Role.RadioButton || role == Role.Tab) {
                    semanticsSelected = selected
                }
            },
        ) {
            Box(
                modifier = Modifier.padding(
                    start = if (leadingIcon != null) 10.dp else 13.dp,
                    end = if (trailingIcon != null) 10.dp else 13.dp,
                    top = 7.dp,
                    bottom = 7.dp,
                ),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides contentColor) {
                    ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (leadingIcon != null) leadingIcon()
                            label()
                            if (trailingIcon != null) trailingIcon()
                        }
                    }
                }
            }
        }
    } else {
        FilterChip(
            selected = selected,
            onClick = onClick,
            modifier = modifier.semantics { this.role = role },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            label = label,
            colors = FilterChipDefaults.filterChipColors(
                containerColor = unselectedContainerColor ?: MaterialTheme.colorScheme.surface,
            ),
            elevation = null,
        )
    }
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
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    Box(modifier = modifier) {
        AcnhFilterChip(
            selected = selected,
            onClick = { expanded = true },
            role = Role.Button,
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
        if (isMiuix) {
            WindowListPopup(
                show = expanded,
                popupModifier = Modifier.padding(horizontal = 12.dp),
                popupPositionProvider = ListPopupDefaults.DropdownPositionProvider,
                onDismissRequest = { expanded = false },
            ) {
                ListPopupColumn {
                    options.forEachIndexed { index, (value, text) ->
                        val isSelectedOption = current == value
                        Box(modifier = Modifier.semantics { semanticsSelected = isSelectedOption }) {
                            DropdownImpl(
                                text = text,
                                optionSize = options.size,
                                isSelected = isSelectedOption,
                                index = index,
                                onSelectedIndexChange = { selectedIdx ->
                                    expanded = false
                                    onSelect(options[selectedIdx].first)
                                },
                            )
                        }
                    }
                }
            }
        } else {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                options.forEach { (value, text) ->
                    val isSelectedOption = current == value
                    DropdownMenuItem(
                        text = { Text(text) },
                        modifier = Modifier.semantics { semanticsSelected = isSelectedOption },
                        trailingIcon = if (isSelectedOption) {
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
}

/** Shared compact filter-reset chip aligned across all feature filter bars. */
@Composable
fun AcnhResetFiltersChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.ds_filter_reset),
) {
    AcnhFilterChip(
        selected = false,
        onClick = onClick,
        modifier = modifier,
        role = Role.Button,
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
    fun containerColor(selected: Boolean): Color = when {
        selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
                .compositeOver(MaterialTheme.colorScheme.surfaceContainer)
        LocalAppDesignStyle.current == AppDesignStyle.Miuix -> MiuixTheme.colorScheme.surfaceContainer
        else -> CardDefaults.outlinedCardColors().containerColor
    }
}

/**
 * Selectable card container with unified batch-selection highlight and optional long-press gesture
 * (with haptic feedback) to enter multi-select mode directly from an item card.
 */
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
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    AcnhCard(
        modifier = modifier,
        onClick = onClick,
        onLongClick = onLongClick,
        cornerRadius = 16.dp,
        shape = if (isMiuix) acnhRoundedShape(16.dp) else shape,
        containerColor = containerColor,
        contentColor = contentColor,
        border = if (isMiuix && !selected) null else border,
        tonalElevation = 0.dp,
        content = content,
    )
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
                AcnhTextButton(
                    onClick = onEnterBatchMode,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 40.dp),
                ) {
                    Icon(
                        imageVector = AcnhIcons.Check,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.ds_batch_enter),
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

@Stable
class BatchBarLayout internal constructor(private val density: Density) {
    private var height by mutableStateOf(0.dp)

    fun bottomPadding(visible: Boolean, defaultPadding: Dp): Dp =
        if (visible) height + 8.dp else defaultPadding

    val modifier = Modifier.onSizeChanged { height = with(density) { it.height.toDp() } }
}

@Composable
fun rememberBatchBarLayout(): BatchBarLayout {
    val density = LocalDensity.current
    return remember(density) { BatchBarLayout(density) }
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
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    visibleSelectedCount: Int = selectedCount,
) {
    BackHandler(enabled = visible, onBack = onExitBatchMode)
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    val isCompactHeight = rememberAcnhAdaptiveLayout().isCompactHeight || acnhImeVisible()
    val selectionLabel = if (visibleSelectedCount < selectedCount) {
        stringResource(R.string.ds_batch_selected_visible, selectedCount, visibleSelectedCount)
    } else {
        stringResource(R.string.ds_batch_selected_count, selectedCount)
    }
    val motionScheme = MaterialTheme.motionScheme
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val borderColor = if (isMiuix) {
        MaterialTheme.colorScheme.outlineVariant
    } else {
        Color.Transparent
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(motionScheme.defaultEffectsSpec()) +
            slideInVertically(motionScheme.defaultSpatialSpec()) { it / 2 },
        exit = fadeOut(motionScheme.fastEffectsSpec()) +
            slideOutVertically(motionScheme.fastSpatialSpec()) { it / 2 },
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = if (isCompactHeight) 6.dp else 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (isCompactHeight && !isMiuix) {
                HorizontalFloatingToolbar(
                    expanded = true,
                    colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                        toolbarContainerColor = containerColor,
                        toolbarContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .testTag(AcnhTestTags.BATCH_BAR),
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AcnhIconButton(
                            onClick = onExitBatchMode,
                            modifier = Modifier.testTag(AcnhTestTags.BATCH_EXIT),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.ds_batch_exit),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = selectionLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        if (selectedCount > 0 && !allVisibleSelected) {
                            AcnhTextButton(
                                onClick = onClearSelection,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(stringResource(R.string.ds_batch_clear), maxLines = 1, softWrap = false)
                            }
                        }
                        AcnhTextButton(
                            onClick = onToggleSelectAllVisible,
                            enabled = totalVisibleCount > 0,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.testTag(AcnhTestTags.BATCH_SELECT_ALL),
                        ) {
                            Text(
                                text = if (allVisibleSelected) {
                                    stringResource(R.string.ds_batch_deselect_all)
                                } else {
                                    stringResource(R.string.ds_batch_select_all_compact, totalVisibleCount)
                                },
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                        BatchActionButtons(actions = actions, selectedCount = selectedCount)
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .widthIn(max = if (isCompactHeight) 760.dp else 560.dp)
                        .fillMaxWidth()
                        .testTag(AcnhTestTags.BATCH_BAR),
                    shape = if (isMiuix) acnhRoundedShape(22.dp) else RoundedCornerShape(28.dp),
                    tonalElevation = if (isMiuix) 0.dp else FloatingToolbarDefaults.ContainerExpandedElevation,
                    shadowElevation = if (isMiuix) 6.dp else FloatingToolbarDefaults.ContainerExpandedElevation,
                    color = containerColor,
                    border = if (isMiuix) BorderStroke(1.dp, borderColor) else null,
                ) {
                if (isCompactHeight) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AcnhIconButton(
                            onClick = onExitBatchMode,
                            modifier = Modifier.testTag(AcnhTestTags.BATCH_EXIT),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.ds_batch_exit),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = selectionLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        if (selectedCount > 0 && !allVisibleSelected) {
                            AcnhTextButton(
                                onClick = onClearSelection,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(stringResource(R.string.ds_batch_clear), maxLines = 1, softWrap = false)
                            }
                        }
                        AcnhTextButton(
                            onClick = onToggleSelectAllVisible,
                            enabled = totalVisibleCount > 0,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.testTag(AcnhTestTags.BATCH_SELECT_ALL),
                        ) {
                            Text(
                                text = if (allVisibleSelected) {
                                    stringResource(R.string.ds_batch_deselect_all)
                                } else {
                                    stringResource(R.string.ds_batch_select_all_compact, totalVisibleCount)
                                },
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
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            AcnhIconButton(
                                onClick = onExitBatchMode,
                                modifier = Modifier.testTag(AcnhTestTags.BATCH_EXIT),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.ds_batch_exit),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = selectionLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (selectedCount > 0 && !allVisibleSelected) {
                                AcnhTextButton(
                                    onClick = onClearSelection,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(stringResource(R.string.ds_batch_clear), maxLines = 1, softWrap = false)
                                }
                            }
                            AcnhTextButton(
                                onClick = onToggleSelectAllVisible,
                                enabled = totalVisibleCount > 0,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag(AcnhTestTags.BATCH_SELECT_ALL),
                            ) {
                                Text(
                                    text = if (allVisibleSelected) {
                                        stringResource(R.string.ds_batch_deselect_all)
                                    } else {
                                        stringResource(R.string.ds_batch_select_all_visible, totalVisibleCount)
                                    },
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
}

@Composable
private fun BatchActionButtons(
    actions: List<AcnhBatchAction>,
    selectedCount: Int,
) {
    val actionPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    actions.forEach { action ->
        if (action.emphasized) {
            AcnhButton(
                onClick = action.onClick,
                enabled = action.enabled && selectedCount > 0,
                contentPadding = actionPadding,
            ) {
                Text(action.label, maxLines = 1, softWrap = false)
            }
        } else {
            AcnhOutlinedButton(
                onClick = action.onClick,
                enabled = action.enabled && selectedCount > 0,
                contentPadding = actionPadding,
            ) {
                Text(action.label, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
fun acnhImeVisible(): Boolean = WindowInsets.ime.getBottom(LocalDensity.current) > 0
