package com.devil.acnhandbook.feature.flowers

import com.devil.acnhandbook.domain.flowers.BreedingStep
import com.devil.acnhandbook.designsystem.AcnhTextButton
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhHorizontalDivider
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.AcnhProgressBar
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.AcnhWidthClass
import com.devil.acnhandbook.designsystem.LocalAppDesignStyle
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.domain.flowers.ColorOutcome
import com.devil.acnhandbook.domain.flowers.GeneticsEngine
import com.devil.acnhandbook.domain.flowers.ParentVariant
import com.devil.acnhandbook.model.FlowerCatalog

@Composable
internal fun CalculatorTabContent(
    trial: BreedingStep?,
    onReturnToRoute: () -> Unit,
    state: FlowersUiState.Ready,
    onOpenPicker: (ParentSlot) -> Unit,
    onMirrorParentAToB: () -> Unit,
    onOpenRouteForColor: (String) -> Unit,
    onToggleExpandedOutcome: (String) -> Unit,
) {
    val adaptive = rememberAcnhAdaptiveLayout()
    val useTwoColumns = adaptive.widthClass == AcnhWidthClass.Expanded

    val trialSummary: @Composable () -> Unit = {
        if (trial != null) {
            val goal = trial.targetNodeLabel.ifBlank {
                stringResource(R.string.flowers_full_name_format, trial.targetColorLabel, state.selectedSpecies.name)
            }
            val chance = GeneticsEngine.formatFractionHint(trial.probability)
                ?: GeneticsEngine.formatPercent(trial.probability)
            AcnhTextButton(onClick = onReturnToRoute, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(stringResource(R.string.flowers_trial_return, trial.stepNumber, goal, chance))
                    val targetFormulaText = trial.targetGenotypes.keys.joinToString(" / ") { code ->
                        "$code (${GeneticsEngine.alleleFormula(code)})"
                    }
                    Text(
                        text = stringResource(R.string.flowers_target_gene_prefix, targetFormulaText),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }

    if (useTwoColumns) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight()
                    .acnhVerticalScroll()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ParentPairSection(
                    state = state,
                    onOpenPicker = onOpenPicker,
                    onMirrorParentAToB = onMirrorParentAToB,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight()
                    .testTag(AcnhTestTags.FLOWERS_CALC_LIST)
                    .acnhVerticalScroll(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (trial != null) item(key = "trial") { trialSummary() }
                calculatorResultItems(
                    state = state,
                    onOpenRouteForColor = onOpenRouteForColor,
                    onToggleExpandedOutcome = onToggleExpandedOutcome,
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag(AcnhTestTags.FLOWERS_CALC_LIST)
                .acnhVerticalScroll(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (trial != null) item(key = "trial") { trialSummary() }
            item(key = "parents") {
                ParentPairSection(
                    state = state,
                    onOpenPicker = onOpenPicker,
                    onMirrorParentAToB = onMirrorParentAToB,
                )
            }
            calculatorResultItems(
                state = state,
                onOpenRouteForColor = onOpenRouteForColor,
                onToggleExpandedOutcome = onToggleExpandedOutcome,
            )
            item(key = "calc_bottom_spacer") {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private fun LazyListScope.calculatorResultItems(
    state: FlowersUiState.Ready,
    onOpenRouteForColor: (String) -> Unit,
    onToggleExpandedOutcome: (String) -> Unit,
) {
    item(key = "result_header") {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(R.string.flowers_calc_results_header, state.calculationResult.outcomes.size),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(
                    if (state.calculationResult.isRangeResult) {
                        R.string.flowers_calc_range_hint
                    } else {
                        R.string.flowers_calc_exact_hint
                    },
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    items(
        items = state.calculationResult.outcomes,
        key = { it.color },
        contentType = { "flower_outcome_card" },
    ) { outcome ->
        val hasRoute = outcome.color in state.selectedSpecies.targets
        ColorOutcomeCard(
            speciesId = state.selectedSpeciesId,
            speciesName = state.selectedSpecies.name,
            outcome = outcome,
            isRangeResult = state.calculationResult.isRangeResult,
            expanded = outcome.color in state.expandedOutcomeColors,
            hasRoute = hasRoute,
            onToggleExpand = { onToggleExpandedOutcome(outcome.color) },
            onOpenRoute = { onOpenRouteForColor(outcome.color) },
        )
    }
}

@Composable
private fun ParentPairSection(
    state: FlowersUiState.Ready,
    onOpenPicker: (ParentSlot) -> Unit,
    onMirrorParentAToB: () -> Unit,
) {
    val compactHeight = rememberAcnhAdaptiveLayout().isCompactHeight
    val alreadyIdentical = state.parentA.source.color == state.parentB.source.color &&
        state.parentA.source.key == state.parentB.source.key
    Column(verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 8.dp)) {
        ParentSelectorCard(
            slot = ParentSlot.A,
            speciesId = state.selectedSpeciesId,
            catalog = state.catalog,
            variant = state.parentA,
            compact = compactHeight,
            onClick = { onOpenPicker(ParentSlot.A) },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AcnhOutlinedButton(
                onClick = onMirrorParentAToB,
                enabled = !alreadyIdentical,
                modifier = Modifier.heightIn(min = 44.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = AcnhIcons.Flower,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.flowers_mirror_parent_a_to_b))
            }
        }

        ParentSelectorCard(
            slot = ParentSlot.B,
            speciesId = state.selectedSpeciesId,
            catalog = state.catalog,
            variant = state.parentB,
            compact = compactHeight,
            onClick = { onOpenPicker(ParentSlot.B) },
        )
    }
}

@Composable
private fun ParentSelectorCard(
    slot: ParentSlot,
    speciesId: String,
    catalog: FlowerCatalog,
    variant: ParentVariant,
    compact: Boolean,
    onClick: () -> Unit,
) {
    val flowerColor = catalog.color(variant.source.color)
    AcnhCard(
        onClick = onClick,
        cornerRadius = 16.dp,
        shape = MaterialTheme.shapes.medium,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (compact) 60.dp else 76.dp)
                .padding(
                    horizontal = 14.dp,
                    vertical = if (compact) 8.dp else 12.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size(if (compact) 44.dp else 52.dp),
            ) {
                AcnhAssetImage(
                    assetPath = FlowersViewModel.flowerImageAsset(speciesId, variant.source.color),
                    contentDescription = variant.label,
                    modifier = Modifier.padding(6.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(slot.titleRes),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (flowerColor != null) {
                        FlowerColorDot(hex = flowerColor.hex, size = 10.dp)
                    }
                    Text(
                        text = variant.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                Text(
                    text = variant.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = variant.formulaSummary,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = stringResource(R.string.flowers_change_parent),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ColorOutcomeCard(
    speciesId: String,
    speciesName: String,
    outcome: ColorOutcome,
    isRangeResult: Boolean,
    expanded: Boolean,
    hasRoute: Boolean,
    onToggleExpand: () -> Unit,
    onOpenRoute: () -> Unit,
) {
    val flowerTitle = stringResource(R.string.flowers_full_name_format, outcome.colorLabel, speciesName)
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    AcnhCard(
        cornerRadius = 16.dp,
        shape = MaterialTheme.shapes.medium,
        containerColor = if (isMiuix) null else MaterialTheme.colorScheme.surface,
        border = if (isMiuix) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .heightIn(min = 68.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AcnhAssetImage(
                    assetPath = FlowersViewModel.flowerImageAsset(speciesId, outcome.color),
                    contentDescription = flowerTitle,
                    modifier = Modifier.size(40.dp),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FlowerColorDot(hex = outcome.colorHex, size = 12.dp)
                            Text(
                                text = flowerTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Text(
                            text = GeneticsEngine.formatOutcomeProbability(outcome),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    AcnhProgressBar(
                        progress = { outcome.maxProbability.toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Icon(
                    imageVector = if (expanded) AcnhIcons.ExpandLess else AcnhIcons.ExpandMore,
                    contentDescription = stringResource(
                        if (expanded) R.string.flowers_collapse_genes else R.string.flowers_expand_genes,
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    if (isRangeResult) {
                        Text(
                            text = stringResource(R.string.flowers_range_uniform_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    outcome.genotypes.forEach { geneOutcome ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${geneOutcome.gene}  ${geneOutcome.formula}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = GeneticsEngine.formatPercent(geneOutcome.probability),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (hasRoute) {
                        AcnhOutlinedButton(
                            onClick = onOpenRoute,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Icon(
                                imageVector = AcnhIcons.Route,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.flowers_view_route_cta, flowerTitle))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ParentPickerBottomSheet(
    slot: ParentSlot,
    speciesId: String,
    colors: List<TargetColorOption>,
    variantsByColor: Map<String, List<ParentVariant>>,
    currentVariant: ParentVariant,
    onConfirm: (color: String, sourceKey: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedColor by rememberSaveable(slot, speciesId) {
        mutableStateOf(currentVariant.source.color)
    }
    val variants = variantsByColor[selectedColor].orEmpty()

    AcnhModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.flowers_picker_title, stringResource(slot.titleRes)),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = stringResource(R.string.flowers_picker_step_color),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                colors.forEach { option ->
                    FlowerColorChip(
                        option = option,
                        selected = option.colorKey == selectedColor,
                        onClick = { selectedColor = option.colorKey },
                        iconSize = 20.dp,
                        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    )
                }
            }

            Text(
                text = stringResource(R.string.flowers_picker_step_source),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                variants.forEach { variant ->
                    val isCurrent = variant.source.color == currentVariant.source.color &&
                        variant.source.key == currentVariant.source.key
                    AcnhCard(
                        onClick = { onConfirm(variant.source.color, variant.source.key) },
                        cornerRadius = 14.dp,
                        shape = MaterialTheme.shapes.medium,
                        containerColor = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = if (isCurrent) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            null
                        },
                        tonalElevation = 0.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = variant.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCurrent) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = variant.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isCurrent) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                                Text(
                                    text = variant.formulaSummary,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isCurrent) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                            if (isCurrent) {
                                Icon(
                                    imageVector = AcnhIcons.Check,
                                    contentDescription = stringResource(R.string.flowers_selected),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
