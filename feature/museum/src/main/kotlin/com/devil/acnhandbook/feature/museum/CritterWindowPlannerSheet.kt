package com.devil.acnhandbook.feature.museum

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhButton
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHemisphereGlobeIcon
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.acnhCardBorder
import com.devil.acnhandbook.designsystem.acnhRoundedShape
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.domain.museum.CritterKindFilter
import com.devil.acnhandbook.domain.museum.CritterTimeWindow
import com.devil.acnhandbook.domain.museum.CritterWindowCategory
import com.devil.acnhandbook.domain.museum.CritterWindowPlan
import com.devil.acnhandbook.domain.museum.CritterWindowPlanSet
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Critter
import java.util.Locale

private enum class WindowPlannerMode {
    MinimalRoute,
    TopWindows,
}

@Composable
internal fun CritterWindowPlannerEntryBar(
    plans: CritterWindowPlanSet,
    selectedKind: CritterKindFilter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePlan = when (selectedKind) {
        CritterKindFilter.Fish -> plans.fish
        CritterKindFilter.Bug -> plans.bug
        CritterKindFilter.Sea -> plans.sea
        CritterKindFilter.All -> null
    }
    val hasRemaining = activePlan?.let { it.missingCount > 0 } ?: (plans.totalMissing > 0)
    val subtitle = when {
        activePlan != null && activePlan.missingCount == 0 ->
            stringResource(R.string.museum_window_entry_category_done)
        activePlan != null ->
            stringResource(
                R.string.museum_window_entry_category_summary,
                activePlan.missingCount,
                activePlan.minimalRoute.size,
            )
        plans.totalMissing == 0 ->
            stringResource(R.string.museum_window_entry_all_done)
        else ->
            stringResource(
                R.string.museum_window_entry_all_summary,
                plans.fish.missingCount,
                plans.bug.missingCount,
                plans.sea.missingCount,
            )
    }

    AcnhCard(
        onClick = onClick,
        border = acnhCardBorder(
            if (hasRemaining) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            },
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = acnhRoundedShape(10.dp),
                color = if (hasRemaining) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = AcnhIcons.Route,
                        contentDescription = null,
                        tint = if (hasRemaining) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.museum_window_entry_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                AcnhStatusTag(
                    text = stringResource(
                        if (hasRemaining) {
                            R.string.museum_window_entry_cta
                        } else {
                            R.string.museum_window_entry_done_badge
                        },
                    ),
                    tone = if (hasRemaining) AcnhTagTone.Positive else AcnhTagTone.Neutral,
                )
                Icon(
                    imageVector = AcnhIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
internal fun CritterWindowPlannerSheet(
    plans: CritterWindowPlanSet,
    allCritters: List<Critter>,
    initialKind: CritterKindFilter,
    hemisphere: Hemisphere,
    onToggleHemisphere: (() -> Unit)? = null,
    onOpenCritter: ((String) -> Unit)? = null,
    onApplyWindow: (kind: CritterKindFilter, month: Int, hour: Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    val defaultCategory = remember(initialKind, plans) {
        when (initialKind) {
            CritterKindFilter.Fish -> CritterWindowCategory.Fish
            CritterKindFilter.Bug -> CritterWindowCategory.Bug
            CritterKindFilter.Sea -> CritterWindowCategory.Sea
            CritterKindFilter.All -> when {
                plans.fish.missingCount > 0 -> CritterWindowCategory.Fish
                plans.bug.missingCount > 0 -> CritterWindowCategory.Bug
                plans.sea.missingCount > 0 -> CritterWindowCategory.Sea
                else -> CritterWindowCategory.Fish
            }
        }
    }
    var selectedCategory by rememberSaveable(defaultCategory) { mutableStateOf(defaultCategory) }
    var mode by rememberSaveable { mutableStateOf(WindowPlannerMode.MinimalRoute) }

    val critterById = remember(allCritters) { allCritters.associateBy { it.id } }
    val activePlan = plans.forCategory(selectedCategory)
    val categories = CritterWindowCategory.entries
    val tabLabels = listOf(
        stringResource(R.string.museum_window_tab_fish, plans.fish.missingCount),
        stringResource(R.string.museum_window_tab_bug, plans.bug.missingCount),
        stringResource(R.string.museum_window_tab_sea, plans.sea.missingCount),
    )

    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.museum_window_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                val hemiLabel = stringResource(
                    if (hemisphere == Hemisphere.North) {
                        R.string.museum_hero_hemi_north
                    } else {
                        R.string.museum_hero_hemi_south
                    },
                )
                val hemiCd = stringResource(
                    if (hemisphere == Hemisphere.North) {
                        R.string.museum_hemi_toggle_to_south
                    } else {
                        R.string.museum_hemi_toggle_to_north
                    },
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .then(if (onToggleHemisphere != null) Modifier.minimumInteractiveComponentSize() else Modifier)
                        .clip(RoundedCornerShape(999.dp))
                        .then(
                            if (onToggleHemisphere != null) {
                                Modifier
                                    .clickable(role = Role.Button, onClick = onToggleHemisphere)
                                    .semantics(mergeDescendants = true) { contentDescription = hemiCd }
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        AcnhHemisphereGlobeIcon(
                            isNorth = hemisphere == Hemisphere.North,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = hemiLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            AcnhSegmentedTabs(
                options = tabLabels,
                selectedIndex = categories.indexOf(selectedCategory).coerceAtLeast(0),
                onSelect = { index ->
                    categories.getOrNull(index)?.let { selectedCategory = it }
                },
                compact = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (activePlan.missingCount == 0) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = AcnhIcons.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = stringResource(R.string.museum_window_all_donated_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.museum_window_all_donated_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AcnhFilterChip(
                        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        selected = mode == WindowPlannerMode.MinimalRoute,
                        onClick = { mode = WindowPlannerMode.MinimalRoute },
                        label = {
                            Text(
                                stringResource(
                                    R.string.museum_window_mode_route,
                                    activePlan.minimalRoute.size,
                                ),
                            )
                        },
                    )
                    AcnhFilterChip(
                        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        selected = mode == WindowPlannerMode.TopWindows,
                        onClick = { mode = WindowPlannerMode.TopWindows },
                        label = { Text(stringResource(R.string.museum_window_mode_top)) },
                    )
                }

                Text(
                    text = when (mode) {
                        WindowPlannerMode.MinimalRoute -> stringResource(
                            R.string.museum_window_route_desc,
                            activePlan.missingCount,
                            activePlan.minimalRoute.size,
                        )
                        WindowPlannerMode.TopWindows -> stringResource(
                            R.string.museum_window_top_desc,
                            activePlan.missingCount,
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val windows = when (mode) {
                    WindowPlannerMode.MinimalRoute -> activePlan.minimalRoute
                    WindowPlannerMode.TopWindows -> activePlan.topWindows
                }
                var cumulative = 0
                val targetKindFilter = selectedCategory.toKindFilter()

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    windows.forEachIndexed { idx, window ->
                        cumulative += window.critterIds.size
                        WindowStopCard(
                            index = idx + 1,
                            mode = mode,
                            window = window,
                            plan = activePlan,
                            cumulativeCovered = cumulative,
                            critterById = critterById,
                            onOpenCritter = onOpenCritter,
                            onApply = {
                                onApplyWindow(
                                    targetKindFilter,
                                    window.month,
                                    if (window.isAllDay) null else window.startHour,
                                )
                                onDismiss()
                            },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WindowStopCard(
    index: Int,
    mode: WindowPlannerMode,
    window: CritterTimeWindow,
    plan: CritterWindowPlan,
    cumulativeCovered: Int,
    critterById: Map<String, Critter>,
    onOpenCritter: ((String) -> Unit)? = null,
    onApply: () -> Unit,
) {
    var expandedNames by rememberSaveable(
        plan.category.name,
        mode.name,
        window.month,
        window.startHour,
        window.endHourExclusive,
    ) {
        mutableStateOf(false)
    }

    val monthLabel = formatShortMonth(window.month)
    val timeRangeText = if (window.isAllDay) {
        stringResource(R.string.museum_schedule_all_day)
    } else {
        String.format(
            Locale.US,
            "%02d:00–%02d:00",
            window.startHour,
            window.endHourExclusive,
        )
    }
    val critters = remember(window.critterIds, critterById) {
        window.critterIds.mapNotNull { critterById[it] }
    }
    val collapsedLimit = 6
    val visibleCritters = if (expandedNames || critters.size <= collapsedLimit) {
        critters
    } else {
        critters.take(collapsedLimit)
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AcnhStatusTag(
                        text = when (mode) {
                            WindowPlannerMode.MinimalRoute -> stringResource(R.string.museum_window_stop_badge, index)
                            WindowPlannerMode.TopWindows -> stringResource(R.string.museum_window_top_badge, index)
                        },
                        tone = if (index == 1) AcnhTagTone.Positive else AcnhTagTone.Accent,
                    )
                    Text(
                        text = stringResource(R.string.museum_window_month_range, monthLabel, timeRangeText),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                AcnhStatusTag(
                    text = when (mode) {
                        WindowPlannerMode.MinimalRoute -> stringResource(R.string.museum_window_gain_badge, window.critterIds.size)
                        WindowPlannerMode.TopWindows -> stringResource(R.string.museum_window_active_badge, window.critterIds.size)
                    },
                    tone = AcnhTagTone.Positive,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val metaText = when (mode) {
                    WindowPlannerMode.MinimalRoute -> {
                        val cumulativeText = stringResource(
                            R.string.museum_window_cumulative_meta,
                            cumulativeCovered,
                            plan.missingCount,
                        )
                        if (window.totalActiveMissingCount > window.critterIds.size) {
                            stringResource(
                                R.string.museum_window_cumulative_with_total_meta,
                                cumulativeText,
                                window.totalActiveMissingCount,
                            )
                        } else {
                            cumulativeText
                        }
                    }
                    WindowPlannerMode.TopWindows -> stringResource(
                        R.string.museum_window_duration_meta,
                        window.durationHours,
                    )
                }
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (window.rainOnlyCount > 0) {
                    AcnhStatusTag(
                        text = stringResource(R.string.museum_window_rain_note, window.rainOnlyCount),
                        tone = AcnhTagTone.Caution,
                    )
                }
            }

            if (critters.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    visibleCritters.forEach { critter ->
                        Surface(
                            shape = acnhRoundedShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier
                                .clip(acnhRoundedShape(8.dp))
                                .then(
                                    if (onOpenCritter != null) {
                                        Modifier.clickable(role = Role.Button) {
                                            onOpenCritter(critter.id)
                                        }
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            Text(
                                text = critter.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (critters.size > collapsedLimit) {
                        val extraCount = critters.size - collapsedLimit
                        Surface(
                            shape = acnhRoundedShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .clip(acnhRoundedShape(8.dp))
                                .clickable(role = Role.Button) { expandedNames = !expandedNames },
                        ) {
                            Text(
                                text = if (expandedNames) {
                                    stringResource(R.string.museum_window_collapse_names)
                                } else {
                                    stringResource(R.string.museum_window_expand_names, extraCount)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            AcnhButton(
                onClick = onApply,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp),
            ) {
                Text(stringResource(R.string.museum_window_apply_cta))
            }
        }
    }
}

private fun CritterWindowCategory.toKindFilter(): CritterKindFilter = when (this) {
    CritterWindowCategory.Fish -> CritterKindFilter.Fish
    CritterWindowCategory.Bug -> CritterKindFilter.Bug
    CritterWindowCategory.Sea -> CritterKindFilter.Sea
}
