package com.devil.acnhandbook.feature.flowers

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.flowers.BreedingStep
import com.devil.acnhandbook.domain.flowers.CrossCalculationResult
import com.devil.acnhandbook.domain.flowers.DefaultFlowerLabelFormatter
import com.devil.acnhandbook.domain.flowers.FlowerLabelFormatter
import com.devil.acnhandbook.domain.flowers.GeneticsEngine
import com.devil.acnhandbook.domain.flowers.ParentVariant
import com.devil.acnhandbook.domain.save.FlowerProgressSave
import com.devil.acnhandbook.model.FlowerCatalog
import com.devil.acnhandbook.model.FlowerSpecies
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.PhenotypeTable
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FlowersTab(@get:StringRes val labelRes: Int) {
    Routes(R.string.flowers_tab_routes),
    Calculator(R.string.flowers_tab_calculator),
    Guide(R.string.flowers_tab_guide),
}

enum class ParentSlot(@get:StringRes val titleRes: Int) {
    A(R.string.flowers_parent_a),
    B(R.string.flowers_parent_b),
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
    data class Error(val message: String?) : FlowersUiState
    data class Ready(
        val selectedTab: FlowersTab,
        val speciesOptions: List<SpeciesOption>,
        val selectedSpeciesId: String,
        val selectedSpecies: FlowerSpecies,
        val catalog: FlowerCatalog,
        val labelFormatter: FlowerLabelFormatter,
        val targetOptions: List<TargetColorOption>,
        val selectedTargetColor: String,
        val routeSteps: List<BreedingStep>,
        val completedRouteSteps: Set<Int>,
        val routeNote: String,
        val calculatorColors: List<TargetColorOption>,
        val parentA: ParentVariant,
        val parentB: ParentVariant,
        val calculationResult: CrossCalculationResult,
        val expandedOutcomeColors: Set<String>,
        val pickerVariantsByColor: Map<String, List<ParentVariant>>,
        val islandOrdinance: IslandOrdinance = IslandOrdinance.None,
    ) : FlowersUiState
}

@HiltViewModel
class FlowersViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    private val progressRepository: ProgressRepository,
    private val savedStateHandle: SavedStateHandle,
    private val labelFormatterFactory: FlowerLabelFormatterFactory,
) : ViewModel() {

    constructor(
        contentRepository: ContentDataSource,
        progressRepository: ProgressRepository,
        savedStateHandle: SavedStateHandle,
    ) : this(
        contentRepository = contentRepository,
        progressRepository = progressRepository,
        savedStateHandle = savedStateHandle,
        labelFormatterFactory = FlowerLabelFormatterFactory { DefaultFlowerLabelFormatter },
    )

    private sealed interface LoadState {
        data object Loading : LoadState
        data class Error(val message: String?) : LoadState
        data class Loaded(
            val catalog: FlowerCatalog,
            val phenotypes: PhenotypeTable,
            val localeKey: String,
            val formatter: FlowerLabelFormatter,
        ) : LoadState
    }

    private data class SavedParentPair(
        val aColor: String,
        val aSource: String,
        val bColor: String,
        val bSource: String,
    )

    private val loadState = MutableStateFlow<LoadState>(LoadState.Loading)
    private val viewVersion = MutableStateFlow(0L)
    private var loadJob: Job? = null
    private val variantsCache = mutableMapOf<String, Pair<List<String>, Map<String, List<ParentVariant>>>>()
    private val routeStepsCache = mutableMapOf<String, List<BreedingStep>>()
    private val calculationCache = mutableMapOf<String, CrossCalculationResult>()
    private val speciesParentMemory = mutableMapOf<String, SavedParentPair>()

    val uiState: StateFlow<FlowersUiState> = combine(
        loadState,
        progressRepository.flowerProgress,
        progressRepository.islandOrdinance,
        viewVersion,
    ) { load, flowerProgress, ordinance, _ ->
        when (load) {
            is LoadState.Loading -> FlowersUiState.Loading
            is LoadState.Error -> FlowersUiState.Error(load.message)
            is LoadState.Loaded -> buildReadyState(load, flowerProgress, ordinance)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FlowersUiState.Loading,
    )

    init {
        loadData()
    }

    private fun loadedCatalog(): FlowerCatalog? = (loadState.value as? LoadState.Loaded)?.catalog

    fun retryLoad() {
        loadData()
    }

    fun selectTab(tab: FlowersTab) {
        savedStateHandle[KEY_TAB] = tab.name
        viewVersion.value += 1
    }

    fun selectSpecies(speciesId: String) {
        val cat = loadedCatalog() ?: return
        val species = cat.species[speciesId] ?: return
        rememberCurrentSpeciesParents()
        savedStateHandle[KEY_SPECIES] = speciesId
        val nextTarget = species.targets.firstOrNull().orEmpty()
        savedStateHandle[KEY_TARGET_COLOR] = nextTarget
        val remembered = speciesParentMemory[speciesId]
        if (remembered != null) {
            savedStateHandle[KEY_PARENT_A_COLOR] = remembered.aColor
            savedStateHandle[KEY_PARENT_A_SOURCE] = remembered.aSource
            savedStateHandle[KEY_PARENT_B_COLOR] = remembered.bColor
            savedStateHandle[KEY_PARENT_B_SOURCE] = remembered.bSource
        } else {
            resetParentsForSpecies(speciesId, cat)
        }
        savedStateHandle[KEY_EXPANDED_COLORS] = emptyList<String>()
        viewVersion.value += 1
    }

    fun selectTargetColor(color: String) {
        savedStateHandle[KEY_TARGET_COLOR] = color
        viewVersion.value += 1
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
        rememberCurrentSpeciesParents()
        viewVersion.value += 1
    }

    fun mirrorParentAToB() {
        val ready = uiState.value as? FlowersUiState.Ready
        val aColor = savedStateHandle.get<String>(KEY_PARENT_A_COLOR) ?: ready?.parentA?.source?.color ?: return
        val aSource = savedStateHandle.get<String>(KEY_PARENT_A_SOURCE) ?: ready?.parentA?.source?.key ?: return
        savedStateHandle[KEY_PARENT_B_COLOR] = aColor
        savedStateHandle[KEY_PARENT_B_SOURCE] = aSource
        savedStateHandle[KEY_EXPANDED_COLORS] = emptyList<String>()
        rememberCurrentSpeciesParents()
        viewVersion.value += 1
    }

    private fun rememberCurrentSpeciesParents() {
        val currentSpecies = savedStateHandle.get<String>(KEY_SPECIES) ?: return
        val aColor = savedStateHandle.get<String>(KEY_PARENT_A_COLOR) ?: return
        val aSource = savedStateHandle.get<String>(KEY_PARENT_A_SOURCE) ?: return
        val bColor = savedStateHandle.get<String>(KEY_PARENT_B_COLOR) ?: return
        val bSource = savedStateHandle.get<String>(KEY_PARENT_B_SOURCE) ?: return
        speciesParentMemory[currentSpecies] = SavedParentPair(aColor, aSource, bColor, bSource)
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
        viewVersion.value += 1
    }

    fun tryStepInCalculator(step: BreedingStep) {
        val speciesId = savedStateHandle.get<String>(KEY_SPECIES) ?: return
        val cat = loadedCatalog() ?: return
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
        viewVersion.value += 1
    }

    fun openRouteForColor(color: String) {
        val speciesId = savedStateHandle.get<String>(KEY_SPECIES) ?: return
        val species = loadedCatalog()?.species?.get(speciesId) ?: return
        if (color in species.targets) {
            savedStateHandle[KEY_TARGET_COLOR] = color
            savedStateHandle[KEY_TAB] = FlowersTab.Routes.name
            viewVersion.value += 1
        }
    }

    fun toggleExpandedOutcome(color: String) {
        val current = savedStateHandle.get<List<String>>(KEY_EXPANDED_COLORS).orEmpty().toMutableSet()
        if (!current.add(color)) current.remove(color)
        savedStateHandle[KEY_EXPANDED_COLORS] = current.toList()
        viewVersion.value += 1
    }

    fun toggleRouteStepCompleted(stepNumber: Int) {
        val ready = uiState.value as? FlowersUiState.Ready ?: return
        val routeKey = FlowerProgressSave.routeKey(ready.selectedSpeciesId, ready.selectedTargetColor)
        viewModelScope.launch {
            progressRepository.updateFlowerProgress { current ->
                val existing = current.completedRouteSteps[routeKey].orEmpty()
                val next = if (stepNumber in existing) {
                    existing.filterNot { it == stepNumber }
                } else {
                    (existing + stepNumber).sorted()
                }
                val updatedMap = if (next.isEmpty()) {
                    current.completedRouteSteps - routeKey
                } else {
                    current.completedRouteSteps + (routeKey to next)
                }
                current.copy(completedRouteSteps = updatedMap)
            }
        }
    }

    fun saveRouteNote(note: String) {
        val ready = uiState.value as? FlowersUiState.Ready ?: return
        val routeKey = FlowerProgressSave.routeKey(ready.selectedSpeciesId, ready.selectedTargetColor)
        val trimmed = note.trim().take(120)
        viewModelScope.launch {
            progressRepository.updateFlowerProgress { current ->
                val updatedNotes = if (trimmed.isEmpty()) {
                    current.routeNotes - routeKey
                } else {
                    current.routeNotes + (routeKey to trimmed)
                }
                current.copy(routeNotes = updatedNotes)
            }
        }
    }

    fun setIslandOrdinance(ordinance: IslandOrdinance) {
        viewModelScope.launch {
            progressRepository.saveIslandOrdinance(ordinance)
        }
    }

    private fun loadData() {
        loadJob?.cancel()
        loadState.value = LoadState.Loading
        loadJob = viewModelScope.launch {
            try {
                contentRepository.observeCatalog().collect { loadedCatalog ->
                    val localeKey = contentRepository.activeLocaleKey.value
                    variantsCache.clear()
                    loadState.value = if (loadedCatalog.flowers.species.isEmpty()) {
                        LoadState.Error(null)
                    } else {
                        LoadState.Loaded(
                            catalog = loadedCatalog.flowers,
                            phenotypes = loadedCatalog.phenotypes,
                            localeKey = localeKey,
                            formatter = labelFormatterFactory.create(localeKey),
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                loadState.value = LoadState.Error(error.message)
            }
        }
    }

    private fun buildReadyState(
        loaded: LoadState.Loaded,
        flowerProgress: FlowerProgressSave,
        islandOrdinance: IslandOrdinance,
    ): FlowersUiState {
        val cat = loaded.catalog
        val table = loaded.phenotypes
        val formatter = loaded.formatter
        if (cat.species.isEmpty()) {
            return FlowersUiState.Error(null)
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

        val (availableColors, variantsByColor) = variantsCache.getOrPut("${loaded.localeKey}:$speciesId") {
            val colors = GeneticsEngine.availableColors(speciesId, cat, table)
            colors to colors.associateWith { color ->
                GeneticsEngine.variants(speciesId, color, cat, table, formatter)
            }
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
            colorOption(speciesId, color, cat, formatter)
        }
        val calculatorColorOptions = availableColors.map { color ->
            colorOption(speciesId, color, cat, formatter)
        }
        val routeSteps = if (targetColor.isNotEmpty()) {
            routeStepsCache.getOrPut("${loaded.localeKey}:$speciesId:$targetColor") {
                GeneticsEngine.breedingRoute(speciesId, targetColor, cat, table, formatter)
            }
        } else {
            emptyList()
        }
        val calcKey = "${loaded.localeKey}:$speciesId:${parentA.source.key}:${parentB.source.key}"
        val calculation = calculationCache.getOrPut(calcKey) {
            GeneticsEngine.calculate(speciesId, parentA, parentB, cat, table, formatter)
        }
        val expanded = savedStateHandle.get<List<String>>(KEY_EXPANDED_COLORS).orEmpty().toSet()

        return FlowersUiState.Ready(
            selectedTab = tab,
            speciesOptions = speciesOptions,
            selectedSpeciesId = speciesId,
            selectedSpecies = species,
            catalog = cat,
            labelFormatter = formatter,
            targetOptions = targetOptions,
            selectedTargetColor = targetColor,
            routeSteps = routeSteps,
            completedRouteSteps = flowerProgress.completedStepsFor(speciesId, targetColor),
            routeNote = flowerProgress.noteFor(speciesId, targetColor),
            calculatorColors = calculatorColorOptions,
            parentA = parentA,
            parentB = parentB,
            calculationResult = calculation,
            expandedOutcomeColors = expanded,
            pickerVariantsByColor = variantsByColor,
            islandOrdinance = islandOrdinance,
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
        formatter: FlowerLabelFormatter,
    ): TargetColorOption {
        val color = cat.color(colorKey)
        return TargetColorOption(
            colorKey = colorKey,
            label = GeneticsEngine.displayColorLabel(speciesId, colorKey, cat, formatter),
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
