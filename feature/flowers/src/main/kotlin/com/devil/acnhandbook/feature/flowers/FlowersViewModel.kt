package com.devil.acnhandbook.feature.flowers

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.domain.flowers.BreedingStep
import com.devil.acnhandbook.domain.flowers.CrossCalculationResult
import com.devil.acnhandbook.domain.flowers.GeneticsEngine
import com.devil.acnhandbook.domain.flowers.ParentVariant
import com.devil.acnhandbook.model.FlowerCatalog
import com.devil.acnhandbook.model.FlowerSpecies
import com.devil.acnhandbook.model.PhenotypeTable
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class FlowersTab(val label: String) {
    Routes("培育路线"),
    Calculator("配种计算"),
    Guide("培育指南"),
}

enum class ParentSlot(val title: String) {
    A("亲本 A"),
    B("亲本 B"),
}

data class SpeciesOption(
    val id: String,
    val name: String,
    val enName: String?,
    val iconAssetPath: String,
)

data class TargetColorOption(
    val colorKey: String,
    val label: String,
    val hex: String,
    val assetPath: String,
)

sealed interface FlowersUiState {
    data object Loading : FlowersUiState
    data class Error(val message: String) : FlowersUiState
    data class Ready(
        val selectedTab: FlowersTab,
        val speciesOptions: List<SpeciesOption>,
        val selectedSpeciesId: String,
        val selectedSpecies: FlowerSpecies,
        val catalog: FlowerCatalog,
        val targetOptions: List<TargetColorOption>,
        val selectedTargetColor: String,
        val routeSteps: List<BreedingStep>,
        val calculatorColors: List<TargetColorOption>,
        val parentA: ParentVariant,
        val parentB: ParentVariant,
        val calculationResult: CrossCalculationResult,
        val expandedOutcomeColors: Set<String>,
        val pickerVariantsByColor: Map<String, List<ParentVariant>>,
    ) : FlowersUiState
}

@HiltViewModel
class FlowersViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private var catalog: FlowerCatalog? = null
    private var phenotypes: PhenotypeTable? = null

    private val _uiState = MutableStateFlow<FlowersUiState>(FlowersUiState.Loading)
    val uiState: StateFlow<FlowersUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun retryLoad() {
        loadData()
    }

    fun selectTab(tab: FlowersTab) {
        savedStateHandle[KEY_TAB] = tab.name
        val ready = _uiState.value as? FlowersUiState.Ready
        if (ready != null) {
            _uiState.value = ready.copy(selectedTab = tab)
        } else {
            rebuildReadyState()
        }
    }

    fun selectSpecies(speciesId: String) {
        val cat = catalog ?: return
        val species = cat.species[speciesId] ?: return
        savedStateHandle[KEY_SPECIES] = speciesId
        val nextTarget = species.targets.firstOrNull().orEmpty()
        savedStateHandle[KEY_TARGET_COLOR] = nextTarget
        resetParentsForSpecies(speciesId, cat)
        savedStateHandle[KEY_EXPANDED_COLORS] = emptyList<String>()
        rebuildReadyState()
    }

    fun selectTargetColor(color: String) {
        savedStateHandle[KEY_TARGET_COLOR] = color
        rebuildReadyState()
    }

    fun selectParent(slot: ParentSlot, color: String, sourceKey: String) {
        when (slot) {
            ParentSlot.A -> {
                savedStateHandle[KEY_PARENT_A_COLOR] = color
                savedStateHandle[KEY_PARENT_A_SOURCE] = sourceKey
            }
            ParentSlot.B -> {
                savedStateHandle[KEY_PARENT_B_COLOR] = color
                savedStateHandle[KEY_PARENT_B_SOURCE] = sourceKey
            }
        }
        savedStateHandle[KEY_EXPANDED_COLORS] = emptyList<String>()
        rebuildReadyState()
    }

    fun swapParents() {
        val aColor = savedStateHandle.get<String>(KEY_PARENT_A_COLOR)
        val aSource = savedStateHandle.get<String>(KEY_PARENT_A_SOURCE)
        val bColor = savedStateHandle.get<String>(KEY_PARENT_B_COLOR)
        val bSource = savedStateHandle.get<String>(KEY_PARENT_B_SOURCE)
        savedStateHandle[KEY_PARENT_A_COLOR] = bColor
        savedStateHandle[KEY_PARENT_A_SOURCE] = bSource
        savedStateHandle[KEY_PARENT_B_COLOR] = aColor
        savedStateHandle[KEY_PARENT_B_SOURCE] = aSource
        savedStateHandle[KEY_EXPANDED_COLORS] = emptyList<String>()
        rebuildReadyState()
    }

    fun tryStepInCalculator(step: BreedingStep) {
        val speciesId = savedStateHandle.get<String>(KEY_SPECIES) ?: return
        val cat = catalog ?: return
        val species = cat.species[speciesId] ?: return
        if (step.isSpecialGoldStep) {
            val blackRef = if (species.nodes.containsKey("black")) "black" else "unknown:black"
            savedStateHandle[KEY_PARENT_A_COLOR] = "black"
            savedStateHandle[KEY_PARENT_A_SOURCE] = blackRef
            savedStateHandle[KEY_PARENT_B_COLOR] = "black"
            savedStateHandle[KEY_PARENT_B_SOURCE] = blackRef
        } else {
            savedStateHandle[KEY_PARENT_A_COLOR] = step.parentAColor
            savedStateHandle[KEY_PARENT_A_SOURCE] = step.parentARef
            savedStateHandle[KEY_PARENT_B_COLOR] = step.parentBColor
            savedStateHandle[KEY_PARENT_B_SOURCE] = step.parentBRef
        }
        savedStateHandle[KEY_EXPANDED_COLORS] = emptyList<String>()
        savedStateHandle[KEY_TAB] = FlowersTab.Calculator.name
        rebuildReadyState()
    }

    fun openRouteForColor(color: String) {
        val speciesId = savedStateHandle.get<String>(KEY_SPECIES) ?: return
        val species = catalog?.species?.get(speciesId) ?: return
        if (color in species.targets || species.nodes.values.any { it.color == color }) {
            savedStateHandle[KEY_TARGET_COLOR] = color
            savedStateHandle[KEY_TAB] = FlowersTab.Routes.name
            rebuildReadyState()
        }
    }

    fun toggleExpandedOutcome(color: String) {
        val current = savedStateHandle.get<List<String>>(KEY_EXPANDED_COLORS).orEmpty().toMutableSet()
        if (!current.add(color)) current.remove(color)
        savedStateHandle[KEY_EXPANDED_COLORS] = current.toList()
        val ready = _uiState.value as? FlowersUiState.Ready
        if (ready != null) {
            _uiState.value = ready.copy(expandedOutcomeColors = current)
        } else {
            rebuildReadyState()
        }
    }

    private fun loadData() {
        _uiState.value = FlowersUiState.Loading
        viewModelScope.launch {
            try {
                val loadedCatalog = contentRepository.loadCatalog()
                catalog = loadedCatalog.flowers
                phenotypes = loadedCatalog.phenotypes
                rebuildReadyState()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (error: Throwable) {
                _uiState.value = FlowersUiState.Error(
                    error.message ?: "无法读取花卉配置数据",
                )
            }
        }
    }

    private fun rebuildReadyState() {
        val cat = catalog ?: return
        val table = phenotypes ?: return
        if (cat.species.isEmpty()) {
            _uiState.value = FlowersUiState.Error("花卉图鉴数据为空")
            return
        }

        val speciesId = savedStateHandle.get<String>(KEY_SPECIES)
            ?.takeIf { cat.species.containsKey(it) }
            ?: cat.species.keys.first()
        savedStateHandle[KEY_SPECIES] = speciesId
        val species = cat.species.getValue(speciesId)

        val tabName = savedStateHandle.get<String>(KEY_TAB)
        val tab = FlowersTab.entries.firstOrNull { it.name == tabName } ?: FlowersTab.Routes

        val targetColor = savedStateHandle.get<String>(KEY_TARGET_COLOR)
            ?.takeIf { it in species.targets }
            ?: species.targets.firstOrNull().orEmpty()
        savedStateHandle[KEY_TARGET_COLOR] = targetColor

        val availableColors = GeneticsEngine.availableColors(speciesId, cat, table)
        val variantsByColor = availableColors.associateWith { color ->
            GeneticsEngine.variants(speciesId, color, cat, table)
        }

        val parentA = resolveSavedParent(
            slot = ParentSlot.A,
            speciesId = speciesId,
            cat = cat,
            availableColors = availableColors,
            variantsByColor = variantsByColor,
        )
        val parentB = resolveSavedParent(
            slot = ParentSlot.B,
            speciesId = speciesId,
            cat = cat,
            availableColors = availableColors,
            variantsByColor = variantsByColor,
        )

        val speciesOptions = cat.species.entries.map { (id, item) ->
            val iconColor = item.icon ?: item.seeds.keys.firstOrNull() ?: "red"
            SpeciesOption(
                id = id,
                name = item.name,
                enName = item.en,
                iconAssetPath = flowerImageAsset(id, iconColor),
            )
        }

        val targetOptions = species.targets.map { color ->
            colorOption(speciesId, color, cat)
        }
        val calculatorColorOptions = availableColors.map { color ->
            colorOption(speciesId, color, cat)
        }
        val routeSteps = if (targetColor.isNotEmpty()) {
            GeneticsEngine.breedingRoute(speciesId, targetColor, cat, table)
        } else {
            emptyList()
        }
        val calculation = GeneticsEngine.calculate(speciesId, parentA, parentB, cat, table)
        val expanded = savedStateHandle.get<List<String>>(KEY_EXPANDED_COLORS).orEmpty().toSet()

        _uiState.value = FlowersUiState.Ready(
            selectedTab = tab,
            speciesOptions = speciesOptions,
            selectedSpeciesId = speciesId,
            selectedSpecies = species,
            catalog = cat,
            targetOptions = targetOptions,
            selectedTargetColor = targetColor,
            routeSteps = routeSteps,
            calculatorColors = calculatorColorOptions,
            parentA = parentA,
            parentB = parentB,
            calculationResult = calculation,
            expandedOutcomeColors = expanded,
            pickerVariantsByColor = variantsByColor,
        )
    }

    private fun resolveSavedParent(
        slot: ParentSlot,
        speciesId: String,
        cat: FlowerCatalog,
        availableColors: List<String>,
        variantsByColor: Map<String, List<ParentVariant>>,
    ): ParentVariant {
        val colorKey = if (slot == ParentSlot.A) KEY_PARENT_A_COLOR else KEY_PARENT_B_COLOR
        val sourceKey = if (slot == ParentSlot.A) KEY_PARENT_A_SOURCE else KEY_PARENT_B_SOURCE

        val savedColor = savedStateHandle.get<String>(colorKey)?.takeIf { it in availableColors }
        val savedSource = savedStateHandle.get<String>(sourceKey)

        if (savedColor != null) {
            val candidates = variantsByColor[savedColor].orEmpty()
            val matched = candidates.firstOrNull { it.source.key == savedSource }
                ?: candidates.firstOrNull()
            if (matched != null) {
                savedStateHandle[sourceKey] = matched.source.key
                return matched
            }
        }

        val species = cat.species.getValue(speciesId)
        val defaultColor = when (slot) {
            ParentSlot.A -> species.seeds.keys.firstOrNull() ?: availableColors.first()
            ParentSlot.B -> species.seeds.keys.drop(1).firstOrNull()
                ?: species.seeds.keys.firstOrNull()
                ?: availableColors.first()
        }
        val defaultVariant = variantsByColor[defaultColor]?.firstOrNull()
            ?: variantsByColor.values.flatten().first()
        savedStateHandle[colorKey] = defaultVariant.source.color
        savedStateHandle[sourceKey] = defaultVariant.source.key
        return defaultVariant
    }

    private fun resetParentsForSpecies(speciesId: String, cat: FlowerCatalog) {
        val species = cat.species[speciesId] ?: return
        val seeds = species.seeds.keys.toList()
        val firstColor = seeds.firstOrNull() ?: "red"
        val secondColor = seeds.getOrNull(1) ?: firstColor
        savedStateHandle[KEY_PARENT_A_COLOR] = firstColor
        savedStateHandle[KEY_PARENT_A_SOURCE] = "seed:$firstColor"
        savedStateHandle[KEY_PARENT_B_COLOR] = secondColor
        savedStateHandle[KEY_PARENT_B_SOURCE] = "seed:$secondColor"
    }

    private fun colorOption(
        speciesId: String,
        colorKey: String,
        cat: FlowerCatalog,
    ): TargetColorOption {
        val color = cat.color(colorKey)
        return TargetColorOption(
            colorKey = colorKey,
            label = GeneticsEngine.displayColorLabel(speciesId, colorKey, cat),
            hex = color?.hex ?: "#888888",
            assetPath = flowerImageAsset(speciesId, colorKey),
        )
    }

    companion object {
        private const val KEY_TAB = "flowers_tab"
        private const val KEY_SPECIES = "flowers_species"
        private const val KEY_TARGET_COLOR = "flowers_target_color"
        private const val KEY_PARENT_A_COLOR = "flowers_parent_a_color"
        private const val KEY_PARENT_A_SOURCE = "flowers_parent_a_source"
        private const val KEY_PARENT_B_COLOR = "flowers_parent_b_color"
        private const val KEY_PARENT_B_SOURCE = "flowers_parent_b_source"
        private const val KEY_EXPANDED_COLORS = "flowers_expanded_colors"

        fun flowerImageAsset(speciesId: String, colorKey: String): String =
            "images/flowers/$speciesId-$colorKey.webp"
    }
}
