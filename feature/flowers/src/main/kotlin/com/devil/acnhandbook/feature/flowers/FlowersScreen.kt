package com.devil.acnhandbook.feature.flowers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhHeroHeader
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhWidthClass
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.domain.flowers.BreedingStep
import com.devil.acnhandbook.domain.flowers.ColorOutcome
import com.devil.acnhandbook.domain.flowers.GeneticsEngine
import com.devil.acnhandbook.domain.flowers.ParentVariant
import com.devil.acnhandbook.domain.flowers.ParentSource

@Composable
fun FlowersScreen(
    state: FlowersUiState.Ready,
    onSelectTab: (FlowersTab) -> Unit,
    onSelectSpecies: (String) -> Unit,
    onSelectTargetColor: (String) -> Unit,
    onSelectParent: (ParentSlot, String, String) -> Unit,
    onSwapParents: () -> Unit,
    onTryStepInCalculator: (BreedingStep) -> Unit,
    onOpenRouteForColor: (String) -> Unit,
    onToggleExpandedOutcome: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activePickerSlot by rememberSaveable { mutableStateOf<ParentSlot?>(null) }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            FlowersTab.entries.forEachIndexed { index, tab ->
                SegmentedButton(
                    selected = state.selectedTab == tab,
                    onClick = { onSelectTab(tab) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = FlowersTab.entries.size,
                    ),
                    icon = {
                        SegmentedButtonDefaults.Icon(active = state.selectedTab == tab) {
                            Icon(
                                imageVector = tab.icon(),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                    label = {
                        Text(
                            text = tab.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }

        if (state.selectedTab != FlowersTab.Guide) {
            SpeciesSelectorRow(
                speciesOptions = state.speciesOptions,
                selectedSpeciesId = state.selectedSpeciesId,
                onSelectSpecies = onSelectSpecies,
            )
        }

        when (state.selectedTab) {
            FlowersTab.Routes -> RoutesTabContent(
                state = state,
                onSelectTargetColor = onSelectTargetColor,
                onTryStepInCalculator = onTryStepInCalculator,
            )
            FlowersTab.Calculator -> CalculatorTabContent(
                state = state,
                onOpenPicker = { slot -> activePickerSlot = slot },
                onSwapParents = onSwapParents,
                onOpenRouteForColor = onOpenRouteForColor,
                onToggleExpandedOutcome = onToggleExpandedOutcome,
            )
            FlowersTab.Guide -> GuideTabContent(state = state)
        }
    }

    activePickerSlot?.let { slot ->
        val currentParent = if (slot == ParentSlot.A) state.parentA else state.parentB
        ParentPickerBottomSheet(
            slot = slot,
            speciesId = state.selectedSpeciesId,
            colors = state.calculatorColors,
            variantsByColor = state.pickerVariantsByColor,
            currentVariant = currentParent,
            onConfirm = { color, sourceKey ->
                onSelectParent(slot, color, sourceKey)
                activePickerSlot = null
            },
            onDismiss = { activePickerSlot = null },
        )
    }
}

@Composable
private fun SpeciesSelectorRow(
    speciesOptions: List<SpeciesOption>,
    selectedSpeciesId: String,
    onSelectSpecies: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(speciesOptions, key = { it.id }) { option ->
            val selected = option.id == selectedSpeciesId
            FilterChip(
                selected = selected,
                onClick = { onSelectSpecies(option.id) },
                modifier = Modifier.heightIn(min = 48.dp),
                leadingIcon = {
                    AcnhAssetImage(
                        assetPath = option.iconAssetPath,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                },
                label = {
                    Text(
                        text = option.name,
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
        }
    }
}

@Composable
private fun RoutesTabContent(
    state: FlowersUiState.Ready,
    onSelectTargetColor: (String) -> Unit,
    onTryStepInCalculator: (BreedingStep) -> Unit,
) {
    val selectedTarget = state.targetOptions.firstOrNull { it.colorKey == state.selectedTargetColor }
    val finalStep = state.routeSteps.lastOrNull()
    val seedLabels = remember(state.selectedSpecies, state.catalog) {
        state.selectedSpecies.seeds.keys.map { colorKey ->
            state.catalog.color(colorKey)?.label ?: colorKey
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "flowers_hero") {
            val heroColor = state.selectedTargetColor.ifEmpty {
                state.selectedSpecies.icon ?: "red"
            }
            AcnhHeroHeader(
                eyebrow = "ISLAND BOTANICAL NOTES",
                title = "花卉培育手册",
                subtitle = "选好花种与目标花色，从商店种子开始逐代杂交或试算任意亲本概率",
                badgeText = "${state.speciesOptions.size} 个花种",
                assetPath = FlowersViewModel.flowerImageAsset(state.selectedSpeciesId, heroColor),
            )
        }

        item(key = "target_header") {
            Text(
                text = "目标花色",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        item(key = "target_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.targetOptions, key = { it.colorKey }) { target ->
                    FilterChip(
                        selected = target.colorKey == state.selectedTargetColor,
                        onClick = { onSelectTargetColor(target.colorKey) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        leadingIcon = {
                            AcnhAssetImage(
                                assetPath = target.assetPath,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                        },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                FlowerColorDot(hex = target.hex, size = 10.dp)
                                Text(target.label)
                            }
                        },
                    )
                }
            }
        }

        if (selectedTarget != null && finalStep != null) {
            item(key = "route_summary") {
                ElevatedCard(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(64.dp),
                        ) {
                            AcnhAssetImage(
                                assetPath = selectedTarget.assetPath,
                                contentDescription = "${state.selectedSpecies.name}${selectedTarget.label}",
                                modifier = Modifier.padding(8.dp),
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "${selectedTarget.label}${state.selectedSpecies.name}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            val fraction = GeneticsEngine.formatFractionHint(finalStep.probability)
                            val probText = buildString {
                                append("终步概率 ")
                                append(GeneticsEngine.formatPercent(finalStep.probability))
                                if (fraction != null) append(" ($fraction)")
                            }
                            Text(
                                text = "共 ${state.routeSteps.size} 步 · $probText",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "商店基础种子：${seedLabels.joinToString("、")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        items(state.routeSteps, key = { "${state.selectedSpeciesId}_${state.selectedTargetColor}_${it.stepNumber}" }) { step ->
            BreedingStepCard(
                speciesId = state.selectedSpeciesId,
                speciesName = state.selectedSpecies.name,
                step = step,
                onTryInCalculator = { onTryStepInCalculator(step) },
            )
        }

        item(key = "bottom_spacer") {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BreedingStepCard(
    speciesId: String,
    speciesName: String,
    step: BreedingStep,
    onTryInCalculator: () -> Unit,
) {
    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "第 ${step.stepNumber} 步",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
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
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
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
                    label = if (step.isSpecialGoldStep) "金水壶" else step.parentBLabel,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "→",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                StepFlowerBadge(
                    assetPath = FlowersViewModel.flowerImageAsset(speciesId, step.targetColor),
                    label = "${step.targetColorLabel}$speciesName",
                    highlight = true,
                    modifier = Modifier.weight(1f),
                )
            }

            if (step.isSpecialGoldStep) {
                Text(
                    text = "说明：用金水壶浇灌黑玫瑰会为其添加金色标记，之后杂交或克隆均有机会产下金玫瑰（单株仅能触发一次，再次浇灌即可续标）。",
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
                        text = "目标基因：$targetFormulas",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onTryInCalculator,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("试算此步")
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
            MaterialTheme.colorScheme.surfaceContainerLow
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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CalculatorTabContent(
    state: FlowersUiState.Ready,
    onOpenPicker: (ParentSlot) -> Unit,
    onSwapParents: () -> Unit,
    onOpenRouteForColor: (String) -> Unit,
    onToggleExpandedOutcome: (String) -> Unit,
) {
    val adaptive = rememberAcnhAdaptiveLayout()
    val useTwoColumns = adaptive.widthClass == AcnhWidthClass.Expanded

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
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ParentPairSection(
                    state = state,
                    onOpenPicker = onOpenPicker,
                    onSwapParents = onSwapParents,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                calculatorResultItems(
                    state = state,
                    onOpenRouteForColor = onOpenRouteForColor,
                    onToggleExpandedOutcome = onToggleExpandedOutcome,
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "parents") {
                ParentPairSection(
                    state = state,
                    onOpenPicker = onOpenPicker,
                    onSwapParents = onSwapParents,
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

private fun androidx.compose.foundation.lazy.LazyListScope.calculatorResultItems(
    state: FlowersUiState.Ready,
    onOpenRouteForColor: (String) -> Unit,
    onToggleExpandedOutcome: (String) -> Unit,
) {
    item(key = "result_header") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "配种结果 (${state.calculationResult.outcomes.size} 种花色)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (state.calculationResult.isRangeResult) {
                        "含未知来源亲本：概率以所有可能基因型的最小 ~ 最大范围展示"
                    } else {
                        "点击花色卡片可展开基因型与等位基因公式明细"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    items(
        items = state.calculationResult.outcomes,
        key = { "${state.selectedSpeciesId}_${state.parentA.source.key}_${state.parentB.source.key}_${it.color}" },
    ) { outcome ->
        val hasRoute = outcome.color in state.selectedSpecies.targets ||
            state.selectedSpecies.nodes.values.any { it.color == outcome.color }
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
    onSwapParents: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ParentSelectorCard(
            slot = ParentSlot.A,
            speciesId = state.selectedSpeciesId,
            catalog = state.catalog,
            variant = state.parentA,
            onClick = { onOpenPicker(ParentSlot.A) },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalIconButton(
                onClick = onSwapParents,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = AcnhIcons.SwapHoriz,
                    contentDescription = "交换亲本 A 与亲本 B",
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "点击亲本更换花色与来源，或点击按钮交换位置",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        ParentSelectorCard(
            slot = ParentSlot.B,
            speciesId = state.selectedSpeciesId,
            catalog = state.catalog,
            variant = state.parentB,
            onClick = { onOpenPicker(ParentSlot.B) },
        )
    }
}

@Composable
private fun ParentSelectorCard(
    slot: ParentSlot,
    speciesId: String,
    catalog: com.devil.acnhandbook.model.FlowerCatalog,
    variant: ParentVariant,
    onClick: () -> Unit,
) {
    val flowerColor = catalog.color(variant.source.color)
    ElevatedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size(52.dp),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = slot.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (flowerColor != null) {
                        FlowerColorDot(hex = flowerColor.hex, size = 10.dp)
                    }
                    Text(
                        text = variant.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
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

            AssistChip(
                onClick = onClick,
                label = { Text("更换") },
                modifier = Modifier.heightIn(min = 48.dp),
            )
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
    val flowerTitle = "${outcome.colorLabel}$speciesName"
    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FlowerColorDot(hex = outcome.colorHex, size = 12.dp)
                            Text(
                                text = flowerTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Text(
                            text = GeneticsEngine.formatOutcomeProbability(outcome),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    LinearProgressIndicator(
                        progress = { outcome.maxProbability.toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Icon(
                    imageVector = if (expanded) AcnhIcons.ExpandLess else AcnhIcons.ExpandMore,
                    contentDescription = if (expanded) "收起基因明细" else "展开基因明细",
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
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    if (isRangeResult) {
                        Text(
                            text = "以下为各可能基因型在均匀假设下的期望占比：",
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
                        OutlinedButton(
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
                            Text("查看${flowerTitle}培育路线")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ParentPickerBottomSheet(
    slot: ParentSlot,
    speciesId: String,
    colors: List<TargetColorOption>,
    variantsByColor: Map<String, List<ParentVariant>>,
    currentVariant: ParentVariant,
    onConfirm: (color: String, sourceKey: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedColor by rememberSaveable(slot, speciesId) {
        mutableStateOf(currentVariant.source.color)
    }
    val variants = variantsByColor[selectedColor].orEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "选择${slot.title}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = "1. 选择花色",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                colors.forEach { option ->
                    FilterChip(
                        selected = option.colorKey == selectedColor,
                        onClick = { selectedColor = option.colorKey },
                        modifier = Modifier.heightIn(min = 48.dp),
                        leadingIcon = {
                            AcnhAssetImage(
                                assetPath = option.assetPath,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                FlowerColorDot(hex = option.hex, size = 10.dp)
                                Text(option.label)
                            }
                        },
                    )
                }
            }

            Text(
                text = "2. 选择基因来源",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                variants.forEach { variant ->
                    val isCurrent = variant.source.color == currentVariant.source.color &&
                        variant.source.key == currentVariant.source.key
                    Surface(
                        onClick = { onConfirm(variant.source.color, variant.source.key) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = if (isCurrent) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            null
                        },
                    ) {
                        ListItem(
                            modifier = Modifier.heightIn(min = 56.dp),
                            headlineContent = {
                                Text(
                                    text = variant.label,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            },
                            supportingContent = {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = variant.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = variant.formulaSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                    )
                                }
                            },
                            trailingContent = {
                                if (isCurrent) {
                                    Icon(
                                        imageVector = AcnhIcons.Check,
                                        contentDescription = "已选中",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideTabContent(state: FlowersUiState.Ready) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "watering_card") {
            GuideInfoCard(
                title = "浇水倍率与访客加成",
                body = "花朵默认每日有 5% 基础繁殖/克隆概率；邀请最多 5 位岛外玩家协助浇水，可触发金色闪烁并将单日概率提升至约 80%。下雨或下雪等同于自己浇水一次。",
            )
        }

        item(key = "layout_card") {
            GuideInfoCard(
                title = "独立配对与棋盘格布局",
                body = "两株相邻配对的花朵会优先进行双亲杂交；若周边没有可用配偶，浇水后则会无性克隆自身（基因型完全复制）。培育蓝玫瑰等高阶花色时，建议使用相互隔离的成对格或 5×5 棋盘格，防止中间代误克隆。",
            )
        }

        item(key = "gold_rose_card") {
            ElevatedCard(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = "images/gold-can.webp",
                        contentDescription = "金水壶",
                        modifier = Modifier.size(48.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "金玫瑰与特殊基因说明",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "外观相同的花色（如特殊红玫瑰 1110 与商店红玫瑰 2001）隐藏着不同基因，请分片区保管。黑玫瑰被金水壶正前方格浇水后，会获得产金玫瑰标记（每次成功产下金玫瑰后需再次用金水壶浇水）。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item(key = "seed_table") {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "全 8 种花卉商店种子基因速查",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    state.catalog.species.entries.forEachIndexed { index, (speciesId, species) ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AcnhAssetImage(
                                    assetPath = FlowersViewModel.flowerImageAsset(
                                        speciesId,
                                        species.icon ?: species.seeds.keys.first(),
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                                Text(
                                    text = "${species.name}${species.en?.let { " ($it)" }.orEmpty()}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            val seedLine = species.seeds.entries.joinToString("  ·  ") { (colorKey, gene) ->
                                val label = state.catalog.color(colorKey)?.label ?: colorKey
                                "$label $gene (${GeneticsEngine.alleleFormula(gene)})"
                            }
                            Text(
                                text = seedLine,
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (index < state.catalog.species.size - 1) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        item(key = "guide_bottom_spacer") {
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun GuideInfoCard(
    title: String,
    body: String,
) {
    OutlinedCard(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FlowerColorDot(
    hex: String,
    size: Dp,
) {
    val swatchColor = remember(hex) { parseFlowerHex(hex) }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(swatchColor)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            ),
    )
}

private fun parseFlowerHex(hex: String): Color {
    val cleaned = hex.removePrefix("#")
    val value = cleaned.toLongOrNull(16) ?: return Color.Gray
    return Color((0xFF000000L or value).toInt())
}

private fun FlowersTab.icon() = when (this) {
    FlowersTab.Routes -> AcnhIcons.Route
    FlowersTab.Calculator -> AcnhIcons.Calculate
    FlowersTab.Guide -> AcnhIcons.MenuBook
}
