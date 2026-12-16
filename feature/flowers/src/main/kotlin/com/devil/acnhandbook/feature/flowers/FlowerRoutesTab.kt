package com.devil.acnhandbook.feature.flowers

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAlertDialog
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.AcnhProgressBar
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.AcnhTextButton
import com.devil.acnhandbook.designsystem.AcnhTextField
import com.devil.acnhandbook.designsystem.LocalAppDesignStyle
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.domain.flowers.BreedingStep
import com.devil.acnhandbook.domain.flowers.GeneticsEngine

@Composable
internal fun RoutesTabContent(
    state: FlowersUiState.Ready,
    listState: LazyListState,
    onSelectTargetColor: (String) -> Unit,
    onTryStepInCalculator: (BreedingStep) -> Unit,
    onToggleStepCompleted: (Int) -> Unit,
    onSaveRouteNote: (String) -> Unit,
    onOpenGuide: () -> Unit,
    onOpenOrdinancePicker: () -> Unit = {},
) {
    var showNoteDialog by rememberSaveable { mutableStateOf(false) }
    val selectedTarget = state.targetOptions.firstOrNull { it.colorKey == state.selectedTargetColor }
    val finalStep = state.routeSteps.lastOrNull()
    val seedLabels = remember(state.selectedSpeciesId, state.selectedSpecies, state.catalog, state.labelFormatter) {
        state.selectedSpecies.seeds.keys.map { colorKey ->
            GeneticsEngine.displayColorLabel(state.selectedSpeciesId, colorKey, state.catalog, state.labelFormatter)
        }
    }
    val gardenFlowerAsset = remember(state.selectedSpeciesId, state.selectedSpecies) {
        val colorKey = state.selectedSpecies.icon
            ?: state.selectedSpecies.seeds.keys.firstOrNull()
            ?: "red"
        FlowersViewModel.flowerImageAsset(state.selectedSpeciesId, colorKey)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag(AcnhTestTags.FLOWERS_ROUTES_LIST)
            .acnhVerticalScroll(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "flowers_hero") {
            FlowersHeroHeader(
                beautifulIslandActive = state.islandOrdinance == com.devil.acnhandbook.model.IslandOrdinance.BeautifulIsland,
                onOpenOrdinancePicker = onOpenOrdinancePicker,
            )
        }

        item(key = "target_header") {
            Text(
                text = stringResource(R.string.flowers_target_color_header),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item(key = "target_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.targetOptions, key = { it.colorKey }) { target ->
                    FlowerColorChip(
                        option = target,
                        selected = target.colorKey == state.selectedTargetColor,
                        onClick = { onSelectTargetColor(target.colorKey) },
                        iconSize = 22.dp,
                    )
                }
            }
        }

        if (selectedTarget != null && finalStep != null) {
            item(key = "route_summary") {
                AcnhCard(
                    cornerRadius = 20.dp,
                    shape = MaterialTheme.shapes.large,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        val fullFlowerName = stringResource(
                            R.string.flowers_full_name_format,
                            selectedTarget.label,
                            state.selectedSpecies.name,
                        )
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(64.dp),
                        ) {
                            AcnhAssetImage(
                                assetPath = selectedTarget.assetPath,
                                contentDescription = fullFlowerName,
                                modifier = Modifier.padding(8.dp),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = fullFlowerName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            val fraction = GeneticsEngine.formatFractionHint(finalStep.probability)
                            val pctWithFraction = buildString {
                                append(GeneticsEngine.formatPercent(finalStep.probability))
                                if (fraction != null) append(" ($fraction)")
                            }
                            val probText = stringResource(R.string.flowers_final_step_prob, pctWithFraction)
                            Text(
                                text = stringResource(
                                    R.string.flowers_route_summary_format,
                                    state.routeSteps.size,
                                    probText,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            )
                            val seedSep = stringResource(R.string.flowers_seed_list_sep)
                            Text(
                                text = stringResource(
                                    R.string.flowers_seed_list_prefix,
                                    seedLabels.joinToString(seedSep),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val totalSteps = state.routeSteps.size.coerceAtLeast(1)
                            val doneSteps = state.completedRouteSteps.count { stepNo ->
                                state.routeSteps.any { it.stepNumber == stepNo }
                            }
                            AcnhProgressBar(
                                progress = { doneSteps.toFloat() / totalSteps },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.flowers_nursery_progress,
                                        doneSteps,
                                        state.routeSteps.size,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                )
                                AcnhTextButton(
                                    onClick = { showNoteDialog = true },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        stringResource(
                                            if (state.routeNote.isBlank()) R.string.flowers_note_add else R.string.flowers_note_edit,
                                        ),
                                    )
                                }
                            }
                            if (state.routeNote.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ) {
                                    Text(
                                        text = stringResource(R.string.flowers_note_display, state.routeNote),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        items(
            items = state.routeSteps,
            key = { "${state.selectedSpeciesId}_${state.selectedTargetColor}_${it.stepNumber}" },
        ) { step ->
            BreedingStepCard(
                speciesId = state.selectedSpeciesId,
                speciesName = state.selectedSpecies.name,
                step = step,
                completed = step.stepNumber in state.completedRouteSteps,
                onToggleCompleted = { onToggleStepCompleted(step.stepNumber) },
                onTryInCalculator = { onTryStepInCalculator(step) },
            )
        }

        item(key = "garden_note") {
            GardenNoteCard(
                speciesName = state.selectedSpecies.name,
                flowerAssetPath = gardenFlowerAsset,
                onOpenGuide = onOpenGuide,
            )
        }

        item(key = "bottom_spacer") {
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showNoteDialog && selectedTarget != null) {
        var draft by rememberSaveable(state.selectedSpeciesId, state.selectedTargetColor) {
            mutableStateOf(state.routeNote)
        }
        val noteFlowerTitle = stringResource(
            R.string.flowers_full_name_format,
            selectedTarget.label,
            state.selectedSpecies.name,
        )
        val dismiss = { showNoteDialog = false }
        val save = {
            onSaveRouteNote(draft)
            dismiss()
        }
        val edit: (String) -> Unit = { if (it.length <= 120) draft = it }
        val noteAdaptive = rememberAcnhAdaptiveLayout()
        if (noteAdaptive.isCompactHeight && noteAdaptive.isLandscape) {
            Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(0.94f),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val focus = remember { FocusRequester() }
                        AcnhTextField(
                            value = draft,
                            onValueChange = edit,
                            modifier = Modifier.weight(1f).focusRequester(focus),
                            placeholder = stringResource(R.string.flowers_note_placeholder),
                            singleLine = false,
                            maxLines = 2,
                        )
                        LaunchedEffect(focus) { focus.requestFocus() }
                        AcnhTextButton(onClick = { draft = "" }, enabled = draft.isNotEmpty()) {
                            Text(stringResource(R.string.flowers_note_clear))
                        }
                        AcnhTextButton(onClick = dismiss) { Text(stringResource(R.string.flowers_cancel)) }
                        AcnhTextButton(onClick = save) { Text(stringResource(R.string.flowers_save)) }
                    }
                }
            }
            return
        }
        AcnhAlertDialog(
            onDismissRequest = dismiss,
            title = stringResource(R.string.flowers_note_dialog_title, noteFlowerTitle),
            confirmLabel = stringResource(R.string.flowers_save),
            onConfirm = save,
            dismissLabel = stringResource(R.string.flowers_cancel),
            body = {
                AcnhTextField(
                    value = draft,
                    onValueChange = edit,
                    placeholder = stringResource(R.string.flowers_note_placeholder),
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (draft.isNotEmpty()) {
                    AcnhTextButton(onClick = { draft = "" }) {
                        Text(stringResource(R.string.flowers_note_clear))
                    }
                }
            },
        )
    }
}

@Composable
private fun BreedingStepCard(
    speciesId: String,
    speciesName: String,
    step: BreedingStep,
    completed: Boolean,
    onToggleCompleted: () -> Unit,
    onTryInCalculator: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    AcnhCard(
        cornerRadius = 16.dp,
        shape = MaterialTheme.shapes.medium,
        border = if (isMiuix && !completed) {
            null
        } else {
            BorderStroke(
                width = if (completed) 1.5.dp else 1.dp,
                color = if (completed) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
            )
        },
        containerColor = when {
            completed -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
                .compositeOver(MaterialTheme.colorScheme.surfaceContainer)
            isMiuix -> null
            else -> MaterialTheme.colorScheme.surface
        },
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.flowers_step_badge, step.stepNumber),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                val fraction = GeneticsEngine.formatFractionHint(step.probability)
                val probLabel = buildString {
                    append(GeneticsEngine.formatPercent(step.probability))
                    if (fraction != null) append(" ($fraction)")
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = probLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                AcnhFilterChip(
                    selected = completed,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleCompleted()
                    },
                    unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    leadingIcon = if (completed) {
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
                            stringResource(
                                if (completed) R.string.flowers_step_done else R.string.flowers_step_check_in,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StepFlowerBadge(
                    assetPath = FlowersViewModel.flowerImageAsset(speciesId, step.parentAColor),
                    label = step.parentALabel,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (step.isSpecialGoldStep) "+" else "×",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                StepFlowerBadge(
                    assetPath = if (step.isSpecialGoldStep) {
                        "images/gold-can.webp"
                    } else {
                        FlowersViewModel.flowerImageAsset(speciesId, step.parentBColor)
                    },
                    label = if (step.isSpecialGoldStep) {
                        stringResource(R.string.flowers_gold_can_label)
                    } else {
                        step.parentBLabel
                    },
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "→",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                StepFlowerBadge(
                    assetPath = FlowersViewModel.flowerImageAsset(speciesId, step.targetColor),
                    label = step.targetNodeLabel.ifBlank {
                        stringResource(R.string.flowers_full_name_format, step.targetColorLabel, speciesName)
                    },
                    highlight = true,
                    modifier = Modifier.weight(1f),
                )
            }

            if (step.isSpecialGoldStep) {
                Text(
                    text = stringResource(R.string.flowers_gold_rose_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val targetFormulas = step.targetGenotypes.keys.joinToString(" / ") {
                    "$it (${GeneticsEngine.alleleFormula(it)})"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.flowers_target_gene_prefix, targetFormulas),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    AcnhOutlinedButton(
                        onClick = onTryInCalculator,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.flowers_try_in_calc))
                    }
                }
            }
        }
    }
}

@Composable
private fun StepFlowerBadge(
    assetPath: String,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (highlight) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AcnhAssetImage(
                assetPath = assetPath,
                contentDescription = label,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
