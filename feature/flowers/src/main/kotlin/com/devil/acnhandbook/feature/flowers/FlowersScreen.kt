package com.devil.acnhandbook.feature.flowers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhHeroPalette
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhWidthClass
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.designsystem.rememberAcnhHeroPalette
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
                onOpenGuide = { onSelectTab(FlowersTab.Guide) },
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
    onOpenGuide: () -> Unit,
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
            FlowersHeroHeader()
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

        item(key = "garden_note") {
            GardenNoteCard(onOpenGuide = onOpenGuide)
        }

        item(key = "bottom_spacer") {
            Spacer(Modifier.height(12.dp))
        }
    }
}

private data class HeroSeedPack(
    val latinTitle: String,
    val label: String,
    val assetPath: String,
)

private val heroSeedPacks = listOf(
    HeroSeedPack(
        latinTitle = "ROSES",
        label = "玫瑰",
        assetPath = "images/flowers/rose-pink.webp",
    ),
    HeroSeedPack(
        latinTitle = "HYACINTHS",
        label = "风信子",
        assetPath = "images/flowers/hyacinth-blue.webp",
    ),
    HeroSeedPack(
        latinTitle = "TULIPS",
        label = "郁金香",
        assetPath = "images/flowers/tulip-yellow.webp",
    ),
)

@Composable
private fun FlowersHeroHeader() {
    val palette = rememberAcnhHeroPalette()
    AcnhHeroSurface(palette = palette) { heroPalette ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            val wideHero = maxWidth >= 560.dp
            if (wideHero) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FlowersHeroCopy(
                        palette = heroPalette,
                        modifier = Modifier.weight(1f),
                    )
                    HeroSeedPackRow(
                        palette = heroPalette,
                        packWidth = 86.dp,
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FlowersHeroCopy(palette = heroPalette)
                    HeroSeedPackRow(
                        palette = heroPalette,
                        packWidth = 0.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowersHeroCopy(
    palette: AcnhHeroPalette,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = palette.pill,
            border = BorderStroke(1.dp, palette.content.copy(alpha = 0.24f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                )
                Text(
                    text = "ISLAND BOTANICAL NOTES",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.content.copy(alpha = 0.88f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = "花卉培育手册",
            style = MaterialTheme.typography.headlineSmall,
            color = palette.content,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "选好目标花色，从商店开始，一步一步配出稀有花。",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.content.copy(alpha = 0.86f),
        )
    }
}

@Composable
private fun HeroSeedPackRow(
    palette: AcnhHeroPalette,
    packWidth: Dp,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = if (packWidth == 0.dp) Modifier.fillMaxWidth() else Modifier,
    ) {
        heroSeedPacks.forEach { pack ->
            val cardModifier = if (packWidth == 0.dp) {
                Modifier.weight(1f)
            } else {
                Modifier.width(packWidth)
            }
            Surface(
                modifier = cardModifier,
                shape = MaterialTheme.shapes.medium,
                color = palette.pill,
                border = BorderStroke(1.dp, palette.content.copy(alpha = 0.22f)),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = pack.latinTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.content.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    AcnhAssetImage(
                        assetPath = pack.assetPath,
                        contentDescription = pack.label,
                        modifier = Modifier.size(36.dp),
                    )
                    Text(
                        text = pack.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.content,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun GardenNoteCard(
    onOpenGuide: () -> Unit,
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = AcnhIcons.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "花圃笔记",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            GardenPlotDiagram(modifier = Modifier.fillMaxWidth())

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "给新花留一格空地",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "让两株亲本相邻种植，周围留出空地。与其他同种花隔开，方便确认后代的来源。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            OutlinedButton(
                onClick = onOpenGuide,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = AcnhIcons.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("查看培育指南")
            }
        }
    }
}

/**
 * 4×3 garden layout showing two adjacent parent flowers surrounded by empty breeding slots.
 */
@Composable
private fun GardenPlotDiagram(
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.width(204.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (col in 0 until 4) {
                            val hasParentFlower = row == 1 && (col == 1 || col == 2)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.18f),
                                shape = RoundedCornerShape(8.dp),
                                color = if (hasParentFlower) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (hasParentFlower) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                ),
                            ) {
                                if (hasParentFlower) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        AcnhAssetImage(
                                            assetPath = "images/flowers/rose-red.webp",
                                            contentDescription = "相邻亲本花朵",
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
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

private enum class GuideTopicId {
    SeedBags,
    Alleles,
    PairingAndWatering,
    CrossVsClone,
    ProbabilityMeaning,
    SeedLookup,
}

@Composable
private fun GuideTabContent(state: FlowersUiState.Ready) {
    val uriHandler = LocalUriHandler.current
    var expandedTopics by rememberSaveable {
        mutableStateOf(
            setOf(
                GuideTopicId.SeedBags.name,
                GuideTopicId.Alleles.name,
            ),
        )
    }
    fun toggleTopic(id: GuideTopicId) {
        val key = id.name
        expandedTopics = if (key in expandedTopics) {
            expandedTopics - key
        } else {
            expandedTopics + key
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "guide_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "培育指南",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "动森花卉杂交、孟德尔基因记号与概率读法说明，点击条目可展开或收起。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_seed_bags") {
            GuideAccordionCard(
                title = "从种子袋开始",
                expanded = GuideTopicId.SeedBags.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.SeedBags) },
            ) {
                Text(
                    text = "商店种子有固定的基因型。两株颜色一样的花可能携带不同基因，按路线保留指定步骤的新花。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_alleles") {
            GuideAccordionCard(
                title = "怎样读 AA、Aa、aa？",
                expanded = GuideTopicId.Alleles.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.Alleles) },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "每个位点有两个等位基因。杂交时，两株亲本各随机传下一个。以 Aa × Aa 为例，方格里四种配对机会相同：",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    PunnettSquareTable()

                    Text(
                        text = "所以 AA、Aa、aa 的概率分别是 ¼、½、¼。若两株都是 Aa Bb，要得到 AA BB，两个位点必须同时命中，概率为 ¼ × ¼ = 1/16。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "本手册用 A、B、C 依次表示游戏的前三个位点，玫瑰另有第四个位点 D。数字 0、1、2 表示这一对里有几个大写字母，例如 1110 写成 Aa Bb Cc dd。花色要由该花种的整组基因查表确定。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item(key = "topic_watering") {
            GuideAccordionCard(
                title = "成对种植，每天浇水",
                expanded = GuideTopicId.PairingAndWatering.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.PairingAndWatering) },
            ) {
                Text(
                    text = "将两株同种花相邻放置，与其他同种花隔开，周围至少留一个可生长的空格。进入花苞期后，浇水或下雨都能让花在次日有机会繁殖。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_cloning") {
            GuideAccordionCard(
                title = "区分杂交和克隆",
                expanded = GuideTopicId.CrossVsClone.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.CrossVsClone) },
            ) {
                Text(
                    text = "单株也可能繁殖出基因相同的克隆花。若两株亲本来自同一步骤，路线概率按分别培育的两株计算。只有在基因型已经确定时，用它的克隆株配对才一定得到同样的概率。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_probability") {
            GuideAccordionCard(
                title = "读懂概率",
                expanded = GuideTopicId.ProbabilityMeaning.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.ProbabilityMeaning) },
            ) {
                Text(
                    text = "路线给出一次成功杂交的结果分布。每天是否长出新花还受浇水等条件影响。计算器默认按普通杂交计算，金玫瑰的特殊条件请看金色路线。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item(key = "topic_seed_lookup") {
            GuideAccordionCard(
                title = "全 ${state.catalog.species.size} 种花卉商店种子基因速查",
                expanded = GuideTopicId.SeedLookup.name in expandedTopics,
                onToggle = { toggleTopic(GuideTopicId.SeedLookup) },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

        item(key = "guide_references") {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "参考资料",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                uriHandler.openUri("https://aiterusawato.github.io/satogu/acnh/flowers/advanced.html")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = "花卉繁殖研究 ↗",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                uriHandler.openUri("https://yuexr.github.io/acnh/bluerose.html")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = "蓝玫瑰路线来源 ↗",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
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
private fun GuideAccordionCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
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
                    .clickable(onClick = onToggle)
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) AcnhIcons.ExpandLess else AcnhIcons.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 14.dp),
                ) {
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    content()
                }
            }
        }
    }
}

@Composable
private fun PunnettSquareTable() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Aa × Aa 的遗传方格",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PunnettRow(
                    cells = listOf("配子", "A", "a"),
                    isHeaderRow = true,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PunnettRow(
                    cells = listOf("A", "AA", "Aa"),
                    isHeaderRow = false,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PunnettRow(
                    cells = listOf("a", "Aa", "aa"),
                    isHeaderRow = false,
                )
            }
        }
    }
}

@Composable
private fun PunnettRow(
    cells: List<String>,
    isHeaderRow: Boolean,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        cells.forEachIndexed { index, value ->
            val isHeaderCell = isHeaderRow || index == 0
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (isHeaderCell) {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        } else {
                            Color.Transparent
                        },
                    )
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = if (isHeaderCell) FontFamily.Default else FontFamily.Monospace,
                    fontWeight = if (isHeaderCell) FontWeight.SemiBold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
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
