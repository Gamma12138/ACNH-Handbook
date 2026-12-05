package com.devil.acnhandbook.feature.flowers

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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhProgressBar
import com.devil.acnhandbook.designsystem.AcnhWidthClass
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.designsystem.rememberAcnhModalSheetState
import com.devil.acnhandbook.domain.flowers.ColorOutcome
import com.devil.acnhandbook.domain.flowers.GeneticsEngine
import com.devil.acnhandbook.domain.flowers.ParentVariant
import com.devil.acnhandbook.model.FlowerCatalog

@Composable
internal fun CalculatorTabContent(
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
                text = "配种结果 (${state.calculationResult.outcomes.size} 种花色)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (state.calculationResult.isRangeResult) {
                    "含未知来源，展示最小 ~ 最大可能概率"
                } else {
                    "点击花色查看基因型明细"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
    val compactHeight = rememberAcnhAdaptiveLayout().isCompactHeight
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
                text = "交换亲本 A / B",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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

                    AcnhProgressBar(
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
internal fun ParentPickerBottomSheet(
    slot: ParentSlot,
    speciesId: String,
    colors: List<TargetColorOption>,
    variantsByColor: Map<String, List<ParentVariant>>,
    currentVariant: ParentVariant,
    onConfirm: (color: String, sourceKey: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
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
                    FlowerColorChip(
                        option = option,
                        selected = option.colorKey == selectedColor,
                        onClick = { selectedColor = option.colorKey },
                        iconSize = 20.dp,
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
                        ) {
                            Text(
                                text = variant.label,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}
