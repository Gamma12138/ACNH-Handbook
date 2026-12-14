package com.devil.acnhandbook.feature.islanders

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devil.acnhandbook.designsystem.AcnhCompactSlider
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHorizontalDivider
import com.devil.acnhandbook.designsystem.AcnhIconButton
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhProgressBar
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhSwitch
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.acnhRoundedShape
import com.devil.acnhandbook.domain.islanders.IslandRatingBlocker
import com.devil.acnhandbook.domain.islanders.IslandRatingCalculator
import com.devil.acnhandbook.domain.islanders.IslandRatingInput
import com.devil.acnhandbook.domain.islanders.IslandRatingResult
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IslandRatingCalculatorContent(
    input: IslandRatingInput,
    result: IslandRatingResult,
    markedResidentsCount: Int,
    onInputChange: (IslandRatingInput) -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val starGold = if (isDark) Color(0xFFF3C84B) else Color(0xFFD99A14)
    val starEmpty = MaterialTheme.colorScheme.outlineVariant

    val summaryContainer = when {
        result.stars == 5 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        result.activeBlockers.isNotEmpty() || result.villagerCapStar != null ->
            MaterialTheme.colorScheme.errorContainer.copy(alpha = if (isDark) 0.42f else 0.52f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val summaryBorder = when {
        result.stars == 5 -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        result.activeBlockers.isNotEmpty() || result.villagerCapStar != null ->
            BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
        else -> null
    }

    // 1. Live rating summary + dual progress bars + diagnosis
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = summaryContainer,
        border = summaryBorder,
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
                Text(
                    text = stringResource(R.string.islanders_rating_stars_title, result.stars),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (star in 1..5) {
                        Text(
                            text = if (star <= result.stars) "★" else "☆",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (star <= result.stars) starGold else starEmpty,
                        )
                    }
                }
            }

            Text(
                text = ratingDiagnosisText(input, result),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Development & Scenery progress toward 5-star thresholds
            ScoreProgressRow(
                label = stringResource(R.string.islanders_rating_dev_label),
                current = result.developmentPoints,
                target = IslandRatingCalculator.FIVE_STAR_DEV_TARGET,
            )
            ScoreProgressRow(
                label = stringResource(R.string.islanders_rating_scenery_label),
                current = result.sceneryPoints,
                target = IslandRatingCalculator.FIVE_STAR_SCENERY_TARGET,
            )

            if (result.activeBlockers.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    result.activeBlockers.forEach { blocker ->
                        val chipRes = when (blocker) {
                            IslandRatingBlocker.ExcessDroppedItems -> R.string.islanders_rating_blocker_dropped_chip
                            IslandRatingBlocker.TooManyTrees -> R.string.islanders_rating_blocker_trees_chip
                            IslandRatingBlocker.ClutteredBlock -> R.string.islanders_rating_blocker_clutter_chip
                        }
                        AcnhStatusTag(
                            text = stringResource(chipRes),
                            tone = AcnhTagTone.Caution,
                        )
                    }
                }
            }
        }
    }

    // 2. Quick presets
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AcnhFilterChip(
            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            selected = false,
            onClick = { onInputChange(IslandRatingCalculator.presetThreeStar(input.villagers.coerceAtLeast(8))) },
            label = { Text(stringResource(R.string.islanders_rating_preset_3star)) },
        )
        AcnhFilterChip(
            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            selected = false,
            onClick = { onInputChange(IslandRatingCalculator.presetFiveStar(input.villagers.coerceAtLeast(8))) },
            label = { Text(stringResource(R.string.islanders_rating_preset_5star)) },
        )
        if (markedResidentsCount > 0) {
            AcnhFilterChip(
                unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                selected = input.villagers == markedResidentsCount,
                onClick = { onInputChange(input.copy(villagers = markedResidentsCount.coerceIn(0, 10))) },
                label = { Text(stringResource(R.string.islanders_rating_preset_sync_residents, markedResidentsCount)) },
            )
        }
        AcnhFilterChip(
            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            selected = false,
            onClick = {
                onInputChange(
                    IslandRatingInput(
                        villagers = markedResidentsCount.coerceIn(0, 10),
                        hasMuseum = false,
                        hasUpgradedNooks = false,
                        hasAbleSisters = false,
                        bridges = 0,
                        inclines = 0,
                        fences = 0,
                        standardFurniture = 0,
                        expensiveFurniture = 0,
                        diyFurniture = 0,
                        trees = 0,
                        flowersAndCrops = 0,
                        shrubs = 0,
                        under100Weeds = true,
                        hasExcessDroppedItems = false,
                        hasClutteredBlock = false,
                    ),
                )
            },
            label = { Text(stringResource(R.string.islanders_rating_preset_reset)) },
        )
    }

    // 3. Section A: Villagers & Infrastructure
    RatingSectionCard(titleRes = R.string.islanders_rating_section_infra) {
        CompactStepperRow(
            label = stringResource(R.string.islanders_rating_villagers_label),
            valueText = stringResource(R.string.islanders_rating_villagers_unit, input.villagers),
            canDecrement = input.villagers > 0,
            canIncrement = input.villagers < 10,
            onDecrement = { onInputChange(input.copy(villagers = input.villagers - 1)) },
            onIncrement = { onInputChange(input.copy(villagers = input.villagers + 1)) },
        )
        CompactStepperRow(
            label = stringResource(R.string.islanders_rating_bridges_label),
            valueText = stringResource(R.string.islanders_rating_count_unit, input.bridges),
            canDecrement = input.bridges > 0,
            canIncrement = input.bridges < 10,
            onDecrement = { onInputChange(input.copy(bridges = input.bridges - 1)) },
            onIncrement = { onInputChange(input.copy(bridges = input.bridges + 1)) },
        )
        CompactStepperRow(
            label = stringResource(R.string.islanders_rating_inclines_label),
            valueText = stringResource(R.string.islanders_rating_count_unit, input.inclines),
            canDecrement = input.inclines > 0,
            canIncrement = input.inclines < 10,
            onDecrement = { onInputChange(input.copy(inclines = input.inclines - 1)) },
            onIncrement = { onInputChange(input.copy(inclines = input.inclines + 1)) },
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AcnhFilterChip(
                selected = input.hasMuseum,
                onClick = { onInputChange(input.copy(hasMuseum = !input.hasMuseum)) },
                label = { Text(stringResource(R.string.islanders_rating_building_museum)) },
            )
            AcnhFilterChip(
                selected = input.hasUpgradedNooks,
                onClick = { onInputChange(input.copy(hasUpgradedNooks = !input.hasUpgradedNooks)) },
                label = { Text(stringResource(R.string.islanders_rating_building_nooks)) },
            )
            AcnhFilterChip(
                selected = input.hasAbleSisters,
                onClick = { onInputChange(input.copy(hasAbleSisters = !input.hasAbleSisters)) },
                label = { Text(stringResource(R.string.islanders_rating_building_ables)) },
            )
        }
    }

    // 4. Section B: Furniture & Fences
    RatingSectionCard(titleRes = R.string.islanders_rating_section_decor) {
        RatingSliderRow(
            label = stringResource(R.string.islanders_rating_fences_label),
            value = input.fences,
            max = 250,
            step = 5,
            onValueChange = { onInputChange(input.copy(fences = it)) },
        )
        RatingSliderRow(
            label = stringResource(R.string.islanders_rating_std_furn_label),
            value = input.standardFurniture,
            max = 300,
            step = 5,
            onValueChange = { onInputChange(input.copy(standardFurniture = it)) },
        )
        RatingSliderRow(
            label = stringResource(R.string.islanders_rating_exp_furn_label),
            value = input.expensiveFurniture,
            max = 200,
            step = 5,
            onValueChange = { onInputChange(input.copy(expensiveFurniture = it)) },
        )
        RatingSliderRow(
            label = stringResource(R.string.islanders_rating_diy_furn_label),
            value = input.diyFurniture,
            max = 200,
            step = 5,
            onValueChange = { onInputChange(input.copy(diyFurniture = it)) },
        )
    }

    // 5. Section C: Nature & Landscaping
    RatingSectionCard(titleRes = R.string.islanders_rating_section_nature) {
        RatingSliderRow(
            label = stringResource(R.string.islanders_rating_trees_label),
            value = input.trees,
            max = 250,
            step = 5,
            badgeText = when {
                input.trees > IslandRatingCalculator.TREE_OVERABUNDANCE_LIMIT ->
                    stringResource(R.string.islanders_rating_trees_over)
                input.trees > IslandRatingCalculator.TREE_POINTS_CAP ->
                    stringResource(R.string.islanders_rating_trees_capped)
                else -> null
            },
            badgeTone = if (input.trees > IslandRatingCalculator.TREE_OVERABUNDANCE_LIMIT) {
                AcnhTagTone.Caution
            } else {
                AcnhTagTone.Accent
            },
            onValueChange = { onInputChange(input.copy(trees = it)) },
        )
        RatingSliderRow(
            label = stringResource(R.string.islanders_rating_flowers_label),
            value = input.flowersAndCrops,
            max = 400,
            step = 10,
            onValueChange = { onInputChange(input.copy(flowersAndCrops = it)) },
        )
        RatingSliderRow(
            label = stringResource(R.string.islanders_rating_shrubs_label),
            value = input.shrubs,
            max = 150,
            step = 5,
            onValueChange = { onInputChange(input.copy(shrubs = it)) },
        )
    }

    // 6. Section D: Environment Checks
    RatingSectionCard(titleRes = R.string.islanders_rating_section_checks) {
        RatingCheckRow(
            label = stringResource(R.string.islanders_rating_check_weeds),
            checked = input.under100Weeds,
            onCheckedChange = { onInputChange(input.copy(under100Weeds = it)) },
        )
        AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        RatingCheckRow(
            label = stringResource(R.string.islanders_rating_check_dropped),
            checked = input.hasExcessDroppedItems,
            onCheckedChange = { onInputChange(input.copy(hasExcessDroppedItems = it)) },
        )
        AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        RatingCheckRow(
            label = stringResource(R.string.islanders_rating_check_clutter),
            checked = input.hasClutteredBlock,
            onCheckedChange = { onInputChange(input.copy(hasClutteredBlock = it)) },
        )
    }

    // Formula transparency note + 5★ reward box
    Text(
        text = stringResource(R.string.islanders_rating_formula_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.islanders_guide_five_star_reward),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(10.dp),
        )
    }
}

@Composable
private fun ratingDiagnosisText(
    input: IslandRatingInput,
    result: IslandRatingResult,
): String {
    val capStar = result.villagerCapStar
    return when {
        result.stars == 5 -> stringResource(R.string.islanders_rating_diagnosis_five_star)
        capStar != null -> stringResource(
            R.string.islanders_rating_diagnosis_villager_cap,
            input.villagers,
            capStar,
        )
        result.activeBlockers.isNotEmpty() && result.devNeededForFiveStar == 0 && result.sceneryNeededForFiveStar == 0 ->
            stringResource(R.string.islanders_rating_diagnosis_blocked)
        result.devNeededForFiveStar > 0 && result.sceneryNeededForFiveStar > 0 -> stringResource(
            R.string.islanders_rating_diagnosis_need_both,
            result.devNeededForFiveStar,
            result.sceneryNeededForFiveStar,
        )
        result.devNeededForFiveStar > 0 -> stringResource(
            R.string.islanders_rating_diagnosis_need_dev,
            result.devNeededForFiveStar,
        )
        else -> stringResource(
            R.string.islanders_rating_diagnosis_need_scenery,
            result.sceneryNeededForFiveStar,
        )
    }
}

@Composable
private fun ScoreProgressRow(
    label: String,
    current: Int,
    target: Int,
) {
    val progress = (current.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val met = current >= target
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.islanders_rating_score_ratio, current, target),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (met) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AcnhProgressBar(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
        )
    }
}

@Composable
private fun RatingSectionCard(
    @StringRes titleRes: Int,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}

@Composable
private fun CompactStepperRow(
    label: String,
    valueText: String,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AcnhIconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDecrement()
                },
                enabled = canDecrement,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = AcnhIcons.Remove,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
            Surface(
                shape = acnhRoundedShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            AcnhIconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onIncrement()
                },
                enabled = canIncrement,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = AcnhIcons.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RatingSliderRow(
    label: String,
    value: Int,
    max: Int,
    step: Int,
    badgeText: String? = null,
    badgeTone: AcnhTagTone = AcnhTagTone.Accent,
    onValueChange: (Int) -> Unit,
) {
    val sliderState = remember(max) {
        SliderState(
            value = value.toFloat(),
            trackRange = 0f..max.toFloat(),
        )
    }
    LaunchedEffect(value) {
        if (!sliderState.isDragging && sliderState.value.roundToInt() != value) {
            sliderState.value = value.toFloat().coerceIn(0f, max.toFloat())
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (badgeText != null) {
                    AcnhStatusTag(text = badgeText, tone = badgeTone)
                }
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        AcnhCompactSlider(
            state = sliderState,
            onValueChange = { raw ->
                sliderState.value = raw
                val snapped = ((raw / step).roundToInt() * step).coerceIn(0, max)
                if (snapped != value) {
                    onValueChange(snapped)
                }
            },
            onValueChangeFinished = {
                val snapped = ((sliderState.value / step).roundToInt() * step).coerceIn(0, max)
                sliderState.value = snapped.toFloat()
                if (snapped != value) {
                    onValueChange(snapped)
                }
            },
            trackHeight = 6.dp,
            thumbSize = 16.dp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun RatingCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        AcnhSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

internal val IslandRatingInputSaver: Saver<IslandRatingInput, Any> = listSaver(
    save = {
        listOf(
            it.villagers,
            it.hasMuseum,
            it.hasUpgradedNooks,
            it.hasAbleSisters,
            it.bridges,
            it.inclines,
            it.fences,
            it.standardFurniture,
            it.expensiveFurniture,
            it.diyFurniture,
            it.trees,
            it.flowersAndCrops,
            it.shrubs,
            it.under100Weeds,
            it.hasExcessDroppedItems,
            it.hasClutteredBlock,
        )
    },
    restore = { list ->
        IslandRatingInput(
            villagers = list[0] as Int,
            hasMuseum = list[1] as Boolean,
            hasUpgradedNooks = list[2] as Boolean,
            hasAbleSisters = list[3] as Boolean,
            bridges = list[4] as Int,
            inclines = list[5] as Int,
            fences = list[6] as Int,
            standardFurniture = list[7] as Int,
            expensiveFurniture = list[8] as Int,
            diyFurniture = list[9] as Int,
            trees = list[10] as Int,
            flowersAndCrops = list[11] as Int,
            shrubs = list[12] as Int,
            under100Weeds = list[13] as Boolean,
            hasExcessDroppedItems = list[14] as Boolean,
            hasClutteredBlock = list[15] as Boolean,
        )
    },
)
