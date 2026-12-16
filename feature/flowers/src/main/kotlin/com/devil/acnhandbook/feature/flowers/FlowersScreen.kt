package com.devil.acnhandbook.feature.flowers

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhOrdinancePickerSheet
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.rememberAcnhAdaptiveLayout
import com.devil.acnhandbook.domain.flowers.BreedingStep
import com.devil.acnhandbook.model.IslandOrdinance

@Composable
fun FlowersScreen(
    state: FlowersUiState.Ready,
    onSelectTab: (FlowersTab) -> Unit,
    onSelectSpecies: (String) -> Unit,
    onSelectTargetColor: (String) -> Unit,
    onSelectParent: (ParentSlot, String, String) -> Unit,
    onMirrorParentAToB: () -> Unit,
    onTryStepInCalculator: (BreedingStep) -> Unit,
    onOpenRouteForColor: (String) -> Unit,
    onToggleExpandedOutcome: (String) -> Unit,
    onToggleStepCompleted: (Int) -> Unit,
    onSaveRouteNote: (String) -> Unit,
    onSetIslandOrdinance: (IslandOrdinance) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var activePickerSlot by rememberSaveable { mutableStateOf<ParentSlot?>(null) }
    var showOrdinancePicker by rememberSaveable { mutableStateOf(false) }
    val adaptive = rememberAcnhAdaptiveLayout()
    val routeList = rememberSaveable(state.selectedSpeciesId, state.selectedTargetColor, saver = LazyListState.Saver) {
        LazyListState()
    }
    var trialStep by rememberSaveable(state.selectedSpeciesId, state.selectedTargetColor) {
        mutableStateOf<Int?>(null)
    }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        if (adaptive.isCompactHeight && adaptive.isLandscape && state.selectedTab != FlowersTab.Guide) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowersSegmentedTabs(
                    selectedTab = state.selectedTab,
                    onSelectTab = onSelectTab,
                    compact = true,
                    modifier = Modifier.weight(0.48f),
                )
                SpeciesSelectorRow(
                    speciesOptions = state.speciesOptions,
                    selectedSpeciesId = state.selectedSpeciesId,
                    onSelectSpecies = onSelectSpecies,
                    compact = true,
                    modifier = Modifier.weight(0.52f),
                )
            }
        } else {
            FlowersSegmentedTabs(
                selectedTab = state.selectedTab,
                onSelectTab = onSelectTab,
                compact = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )

            if (state.selectedTab != FlowersTab.Guide) {
                SpeciesSelectorRow(
                    speciesOptions = state.speciesOptions,
                    selectedSpeciesId = state.selectedSpeciesId,
                    onSelectSpecies = onSelectSpecies,
                    compact = false,
                )
            }
        }

        when (state.selectedTab) {
            FlowersTab.Routes -> RoutesTabContent(
                state = state,
                onSelectTargetColor = onSelectTargetColor,
                listState = routeList,
                onTryStepInCalculator = { step ->
                    trialStep = step.stepNumber
                    onTryStepInCalculator(step)
                },
                onToggleStepCompleted = onToggleStepCompleted,
                onSaveRouteNote = onSaveRouteNote,
                onOpenGuide = { onSelectTab(FlowersTab.Guide) },
                onOpenOrdinancePicker = { showOrdinancePicker = true },
            )
            FlowersTab.Calculator -> CalculatorTabContent(
                state = state,
                onOpenPicker = { slot -> activePickerSlot = slot },
                trial = state.routeSteps.firstOrNull { it.stepNumber == trialStep },
                onReturnToRoute = { onSelectTab(FlowersTab.Routes) },
                onMirrorParentAToB = {
                    trialStep = null
                    onMirrorParentAToB()
                },
                onOpenRouteForColor = onOpenRouteForColor,
                onToggleExpandedOutcome = onToggleExpandedOutcome,
            )
            FlowersTab.Guide -> GuideTabContent(state = state)
        }
    }

    if (showOrdinancePicker) {
        AcnhOrdinancePickerSheet(
            selectedOrdinance = state.islandOrdinance,
            onSelect = onSetIslandOrdinance,
            onDismiss = { showOrdinancePicker = false },
        )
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
                trialStep = null
                onSelectParent(slot, color, sourceKey)
                activePickerSlot = null
            },
            onDismiss = { activePickerSlot = null },
        )
    }
}

@Composable
private fun FlowersSegmentedTabs(
    selectedTab: FlowersTab,
    onSelectTab: (FlowersTab) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    AcnhSegmentedTabs(
        options = FlowersTab.entries.map { stringResource(it.labelRes) },
        selectedIndex = FlowersTab.entries.indexOf(selectedTab).coerceAtLeast(0),
        onSelect = { onSelectTab(FlowersTab.entries[it]) },
        compact = compact,
        leadingIcons = FlowersTab.entries.map { it.icon() },
        modifier = modifier,
    )
}

@Composable
private fun SpeciesSelectorRow(
    speciesOptions: List<SpeciesOption>,
    selectedSpeciesId: String,
    onSelectSpecies: (String) -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = if (compact) {
            PaddingValues(vertical = 2.dp)
        } else {
            PaddingValues(horizontal = 16.dp, vertical = 4.dp)
        },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(speciesOptions, key = { it.id }) { option ->
            val selected = option.id == selectedSpeciesId
            AcnhFilterChip(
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
internal fun FlowerColorChip(
    option: TargetColorOption,
    selected: Boolean,
    onClick: () -> Unit,
    iconSize: Dp,
    unselectedContainerColor: Color? = null,
) {
    AcnhFilterChip(
        selected = selected,
        onClick = onClick,
        unselectedContainerColor = unselectedContainerColor,
        modifier = Modifier.heightIn(min = 48.dp),
        leadingIcon = {
            AcnhAssetImage(
                assetPath = option.assetPath,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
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

@Composable
internal fun FlowerColorDot(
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
