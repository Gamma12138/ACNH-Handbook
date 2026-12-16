package com.devil.acnhandbook.feature.museum

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.AcnhTimeSource
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.museum.ArtworkFilter
import com.devil.acnhandbook.domain.museum.ArtworkForgeryFilter
import com.devil.acnhandbook.domain.museum.ArtworkKindFilter
import com.devil.acnhandbook.domain.museum.CritterFilter
import com.devil.acnhandbook.domain.museum.CritterKindFilter
import com.devil.acnhandbook.domain.museum.CritterSchedule
import com.devil.acnhandbook.domain.museum.CritterWindowPlanSet
import com.devil.acnhandbook.domain.museum.CritterWindowPlanner
import com.devil.acnhandbook.domain.museum.DonationFilter
import com.devil.acnhandbook.domain.museum.FossilFilter
import com.devil.acnhandbook.domain.museum.FossilSort
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.MuseumSave
import com.devil.acnhandbook.model.Artwork
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.Fossil
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.ScientificNameTable
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MuseumTab(@get:StringRes val labelRes: Int) {
    Artworks(R.string.museum_tab_artworks),
    Critters(R.string.museum_tab_critters),
    Fossils(R.string.museum_tab_fossils),
}

data class MuseumProgressSummary(
    val hemisphere: Hemisphere,
    val artworksDonated: Int,
    val artworksTotal: Int,
    val crittersDonated: Int,
    val crittersTotal: Int,
    val fishDonated: Int = 0,
    val bugDonated: Int = 0,
    val seaDonated: Int = 0,
    val fishTotal: Int = 80,
    val bugTotal: Int = 80,
    val seaTotal: Int = 40,
    val fossilsDonated: Int,
    val fossilsTotal: Int,
) {
    val totalDonated: Int get() = artworksDonated + crittersDonated + fossilsDonated
    val totalCount: Int get() = artworksTotal + crittersTotal + fossilsTotal
}

data class MuseumFilterState(
    val selectedTab: MuseumTab = MuseumTab.Artworks,
    val artworkQuery: String = "",
    val artworkKind: ArtworkKindFilter = ArtworkKindFilter.All,
    val artworkForgery: ArtworkForgeryFilter = ArtworkForgeryFilter.All,
    val artworkStatus: DonationFilter = DonationFilter.All,
    val critterQuery: String = "",
    val critterKind: CritterKindFilter = CritterKindFilter.All,
    val critterMonth: Int? = null,
    val critterHour: Int? = null,
    val critterLeavingSoonOnly: Boolean = false,
    val critterStatus: DonationFilter = DonationFilter.All,
    val fossilQuery: String = "",
    val fossilStatus: DonationFilter = DonationFilter.All,
    val fossilSort: FossilSort = FossilSort.Number,
)

sealed interface MuseumUiState {
    data object Loading : MuseumUiState
    data class Error(val message: String?) : MuseumUiState
    data class Ready(
        val filters: MuseumFilterState,
        val progress: MuseumProgressSummary,
        val donatedArtworkIds: Set<String>,
        val donatedCritterIds: Set<String>,
        val donatedFossilIds: Set<String>,
        val artworks: List<Artwork>,
        val critters: List<Critter>,
        val fossils: List<Fossil>,
        val allArtworks: List<Artwork> = artworks,
        val allCritters: List<Critter> = critters,
        val allFossils: List<Fossil> = fossils,
        val fossilGroups: Map<String, List<Fossil>>,
        val scientificNames: ScientificNameTable,
        val currentMonth: Int,
        val currentHour: Int,
        val islandOrdinance: IslandOrdinance = IslandOrdinance.None,
        val critterWindowPlans: CritterWindowPlanSet? = null,
    ) : MuseumUiState
}

@HiltViewModel
class MuseumViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    private val progressRepository: ProgressRepository,
    private val timeSource: AcnhTimeSource,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private sealed interface CatalogLoadState {
        data object Loading : CatalogLoadState
        data class Error(val message: String?) : CatalogLoadState
        data class Loaded(
            val catalog: ContentCatalog,
            val fossilGroups: Map<String, List<Fossil>>,
            val fishTotal: Int,
            val bugTotal: Int,
            val seaTotal: Int,
        ) : CatalogLoadState
    }

    private val catalogState = MutableStateFlow<CatalogLoadState>(CatalogLoadState.Loading)
    private var loadJob: Job? = null
    private val filterState = MutableStateFlow(readFilterStateFromSavedState())

    private data class PlanInput(
        val critters: List<Critter>,
        val donated: Set<String>,
        val hemisphere: Hemisphere,
        val month: Int,
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    private val windowPlans = combine(catalogState, progressRepository.museum, timeSource.hourTick) { load, save, now ->
        val catalog = (load as? CatalogLoadState.Loaded)?.catalog ?: return@combine null
        PlanInput(catalog.critters, save.critters.toSet(), save.hemisphere, now.monthValue)
    }.distinctUntilChanged().mapLatest { input ->
        if (input == null) return@mapLatest null
        input to withContext(Dispatchers.Default) {
            CritterWindowPlanner.planAll(input.critters, input.donated, input.hemisphere, input.month)
        }
    }.onStart { emit(null) }

    val uiState: StateFlow<MuseumUiState> = combine(
        catalogState,
        progressRepository.museum,
        filterState,
        timeSource.hourTick,
        progressRepository.islandOrdinance,
    ) { load, save, filters, clock, ordinance ->
        when (load) {
            is CatalogLoadState.Loading -> MuseumUiState.Loading
            is CatalogLoadState.Error -> MuseumUiState.Error(load.message)
            is CatalogLoadState.Loaded -> buildReadyState(load, save, filters, clock, ordinance)
        }
    }.combine(windowPlans) { state, computed ->
        if (state !is MuseumUiState.Ready || computed == null) return@combine state
        val (input, plans) = computed
        if (input.critters === state.allCritters) {
            state.copy(critterWindowPlans = plans)
        } else {
            state
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MuseumUiState.Loading,
    )

    init {
        loadCatalog()
    }

    fun retryLoad() {
        loadCatalog()
    }

    fun selectTab(tab: MuseumTab) {
        updateFilters { copy(selectedTab = tab) }
    }

    fun setHemisphere(hemisphere: Hemisphere) {
        viewModelScope.launch {
            progressRepository.updateMuseum { current ->
                if (current.hemisphere == hemisphere) current else current.copy(hemisphere = hemisphere)
            }
        }
    }

    fun setArtworkQuery(query: String) {
        updateFilters { copy(artworkQuery = query) }
    }

    fun setArtworkKind(kind: ArtworkKindFilter) {
        updateFilters { copy(artworkKind = kind) }
    }

    fun setArtworkForgery(forgery: ArtworkForgeryFilter) {
        updateFilters { copy(artworkForgery = forgery) }
    }

    fun setArtworkStatus(status: DonationFilter) {
        updateFilters { copy(artworkStatus = status) }
    }

    fun resetArtworkFilters() {
        updateFilters {
            copy(
                artworkQuery = "",
                artworkKind = ArtworkKindFilter.All,
                artworkForgery = ArtworkForgeryFilter.All,
                artworkStatus = DonationFilter.All,
            )
        }
    }

    fun toggleArtworkDonated(id: String) {
        viewModelScope.launch {
            progressRepository.updateMuseum { current ->
                current.copy(artworks = toggleOrderedId(current.artworks, id))
            }
        }
    }

    fun batchSetArtworkDonated(ids: Set<String>, donated: Boolean) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            progressRepository.updateMuseum { current ->
                current.copy(artworks = applyBatchOrderedIds(current.artworks, ids, donated))
            }
        }
    }

    fun setCritterQuery(query: String) {
        updateFilters { copy(critterQuery = query) }
    }

    fun setCritterKind(kind: CritterKindFilter) {
        updateFilters { copy(critterKind = kind) }
    }

    fun setCritterMonth(month: Int?) {
        updateFilters { copy(critterMonth = month) }
    }

    fun setCritterHour(hour: Int?) {
        updateFilters { copy(critterHour = hour) }
    }

    fun applyCritterNowPreset(now: LocalDateTime = timeSource.now()) {
        updateFilters {
            val isSameNow = critterMonth == now.monthValue && critterHour == now.hour
            if (isSameNow) {
                copy(critterMonth = null, critterHour = null)
            } else {
                copy(critterMonth = now.monthValue, critterHour = now.hour)
            }
        }
    }

    /** Explicitly sets the schedule filter to the current month/hour without toggling off. */
    fun setCritterNowPreset(now: LocalDateTime = timeSource.now()) {
        updateFilters {
            copy(critterMonth = now.monthValue, critterHour = now.hour)
        }
    }

    /** Opens Critters tab with a preset filter from external jump links (Today dashboard / Golden Tools). */
    fun openCrittersPreset(
        kind: CritterKindFilter,
        leavingSoonOnly: Boolean,
        missingOnly: Boolean,
    ) {
        updateFilters {
            copy(
                selectedTab = MuseumTab.Critters,
                critterKind = kind,
                critterMonth = null,
                critterHour = null,
                critterLeavingSoonOnly = leavingSoonOnly,
                critterStatus = if (missingOnly) DonationFilter.Missing else DonationFilter.All,
                critterQuery = "",
            )
        }
    }

    /** Jumps directly to a planned missing-critter hunting window. */
    fun applyCritterWindow(
        kind: CritterKindFilter,
        month: Int,
        hour: Int?,
    ) {
        updateFilters {
            copy(
                critterKind = kind,
                critterMonth = month,
                critterHour = hour,
                critterStatus = DonationFilter.Missing,
                critterLeavingSoonOnly = false,
                critterQuery = "",
            )
        }
    }

    fun setCritterLeavingSoonOnly(enabled: Boolean) {
        updateFilters { copy(critterLeavingSoonOnly = enabled) }
    }

    fun setCritterStatus(status: DonationFilter) {
        updateFilters { copy(critterStatus = status) }
    }

    fun resetCritterFilters() {
        updateFilters {
            copy(
                critterQuery = "",
                critterKind = CritterKindFilter.All,
                critterMonth = null,
                critterHour = null,
                critterLeavingSoonOnly = false,
                critterStatus = DonationFilter.All,
            )
        }
    }

    fun toggleCritterDonated(id: String) {
        viewModelScope.launch {
            progressRepository.updateMuseum { current ->
                current.copy(critters = toggleOrderedId(current.critters, id))
            }
        }
    }

    fun batchSetCritterDonated(ids: Set<String>, donated: Boolean) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            progressRepository.updateMuseum { current ->
                current.copy(critters = applyBatchOrderedIds(current.critters, ids, donated))
            }
        }
    }

    fun setFossilQuery(query: String) {
        updateFilters { copy(fossilQuery = query) }
    }

    fun setFossilStatus(status: DonationFilter) {
        updateFilters { copy(fossilStatus = status) }
    }

    fun setFossilSort(sort: FossilSort) {
        updateFilters { copy(fossilSort = sort) }
    }

    fun resetFossilFilters() {
        updateFilters {
            copy(
                fossilQuery = "",
                fossilStatus = DonationFilter.All,
                fossilSort = FossilSort.Number,
            )
        }
    }

    fun toggleFossilDonated(id: String) {
        viewModelScope.launch {
            progressRepository.updateMuseum { current ->
                current.copy(fossils = toggleOrderedId(current.fossils, id))
            }
        }
    }

    fun batchSetFossilDonated(ids: Set<String>, donated: Boolean) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            progressRepository.updateMuseum { current ->
                current.copy(fossils = applyBatchOrderedIds(current.fossils, ids, donated))
            }
        }
    }

    fun setIslandOrdinance(ordinance: IslandOrdinance) {
        viewModelScope.launch {
            progressRepository.saveIslandOrdinance(ordinance)
        }
    }

    private fun loadCatalog() {
        loadJob?.cancel()
        catalogState.value = CatalogLoadState.Loading
        loadJob = viewModelScope.launch {
            try {
                contentRepository.observeCatalog().collect { catalog ->
                    val fossilGroups = catalog.fossils
                        .filter { !it.group.isNullOrBlank() }
                        .groupBy { it.group.orEmpty() }
                    catalogState.value = CatalogLoadState.Loaded(
                        catalog = catalog,
                        fossilGroups = fossilGroups,
                        fishTotal = catalog.critters.count { it.kind == "fish" },
                        bugTotal = catalog.critters.count { it.kind == "bug" },
                        seaTotal = catalog.critters.count { it.kind == "sea" },
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                catalogState.value = CatalogLoadState.Error(error.message)
            }
        }
    }

    private fun buildReadyState(
        loaded: CatalogLoadState.Loaded,
        save: MuseumSave,
        filters: MuseumFilterState,
        now: LocalDateTime,
        islandOrdinance: IslandOrdinance,
    ): MuseumUiState.Ready {
        val catalog = loaded.catalog
        val donatedArtworks = save.artworks.toSet()
        val donatedCritters = save.critters.toSet()
        val donatedFossils = save.fossils.toSet()

        val filteredArtworks = ArtworkFilter.filter(
            artworks = catalog.artworks,
            donatedIds = donatedArtworks,
            kind = filters.artworkKind,
            forgery = filters.artworkForgery,
            status = filters.artworkStatus,
            query = filters.artworkQuery,
        )
        val filteredCritters = CritterFilter.filter(
            critters = catalog.critters,
            donatedIds = donatedCritters,
            hemisphere = save.hemisphere,
            kind = filters.critterKind,
            month1to12 = filters.critterMonth,
            hour0to23 = filters.critterHour,
            status = filters.critterStatus,
            query = filters.critterQuery,
            scientificNames = catalog.scientificNames,
            leavingSoonOnly = filters.critterLeavingSoonOnly,
            referenceMonth1to12 = filters.critterMonth ?: now.monthValue,
        )
        val filteredFossils = FossilFilter.filter(
            fossils = catalog.fossils,
            donatedIds = donatedFossils,
            status = filters.fossilStatus,
            sort = filters.fossilSort,
            query = filters.fossilQuery,
        )

        val fishDonated = catalog.critters.count { it.kind == "fish" && it.id in donatedCritters }
        val bugDonated = catalog.critters.count { it.kind == "bug" && it.id in donatedCritters }
        val seaDonated = catalog.critters.count { it.kind == "sea" && it.id in donatedCritters }

        return MuseumUiState.Ready(
            filters = filters,
            progress = MuseumProgressSummary(
                hemisphere = save.hemisphere,
                artworksDonated = donatedArtworks.size,
                artworksTotal = catalog.artworks.size,
                crittersDonated = donatedCritters.size,
                crittersTotal = catalog.critters.size,
                fishDonated = fishDonated,
                bugDonated = bugDonated,
                seaDonated = seaDonated,
                fishTotal = loaded.fishTotal,
                bugTotal = loaded.bugTotal,
                seaTotal = loaded.seaTotal,
                fossilsDonated = donatedFossils.size,
                fossilsTotal = catalog.fossils.size,
            ),
            donatedArtworkIds = donatedArtworks,
            donatedCritterIds = donatedCritters,
            donatedFossilIds = donatedFossils,
            artworks = filteredArtworks,
            critters = filteredCritters,
            fossils = filteredFossils,
            allArtworks = catalog.artworks,
            allCritters = catalog.critters,
            allFossils = catalog.fossils,
            fossilGroups = loaded.fossilGroups,
            scientificNames = catalog.scientificNames,
            currentMonth = now.monthValue,
            currentHour = now.hour,
            islandOrdinance = islandOrdinance,
        )
    }

    private fun toggleOrderedId(current: List<String>, id: String): List<String> =
        if (id in current) current.filterNot { it == id } else current + id

    private fun applyBatchOrderedIds(
        current: List<String>,
        targetIds: Set<String>,
        present: Boolean,
    ): List<String> = if (present) {
        current + targetIds.filterNot { it in current }
    } else {
        current.filterNot { it in targetIds }
    }

    private inline fun updateFilters(transform: MuseumFilterState.() -> MuseumFilterState) {
        val next = filterState.value.transform()
        filterState.value = next
        writeFilterStateToSavedState(next)
    }

    private fun readFilterStateFromSavedState(): MuseumFilterState = MuseumFilterState(
        selectedTab = savedStateHandle.get<String>(KEY_TAB)
            ?.let { name -> MuseumTab.entries.firstOrNull { it.name == name } }
            ?: MuseumTab.Artworks,
        artworkQuery = savedStateHandle.get<String>(KEY_ART_QUERY).orEmpty(),
        artworkKind = savedStateHandle.get<String>(KEY_ART_KIND)
            ?.let { name -> ArtworkKindFilter.entries.firstOrNull { it.name == name } }
            ?: ArtworkKindFilter.All,
        artworkForgery = savedStateHandle.get<String>(KEY_ART_FORGERY)
            ?.let { name -> ArtworkForgeryFilter.entries.firstOrNull { it.name == name } }
            ?: ArtworkForgeryFilter.All,
        artworkStatus = savedStateHandle.get<String>(KEY_ART_STATUS)
            ?.let { name -> DonationFilter.entries.firstOrNull { it.name == name } }
            ?: DonationFilter.All,
        critterQuery = savedStateHandle.get<String>(KEY_CRITTER_QUERY).orEmpty(),
        critterKind = savedStateHandle.get<String>(KEY_CRITTER_KIND)
            ?.let { name -> CritterKindFilter.entries.firstOrNull { it.name == name } }
            ?: CritterKindFilter.All,
        critterMonth = savedStateHandle.get<Int>(KEY_CRITTER_MONTH)?.takeIf { it in 1..12 },
        critterHour = savedStateHandle.get<Int>(KEY_CRITTER_HOUR)?.takeIf { it in 0..23 },
        critterLeavingSoonOnly = savedStateHandle.get<Boolean>(KEY_CRITTER_LEAVING) ?: false,
        critterStatus = savedStateHandle.get<String>(KEY_CRITTER_STATUS)
            ?.let { name -> DonationFilter.entries.firstOrNull { it.name == name } }
            ?: DonationFilter.All,
        fossilQuery = savedStateHandle.get<String>(KEY_FOSSIL_QUERY).orEmpty(),
        fossilStatus = savedStateHandle.get<String>(KEY_FOSSIL_STATUS)
            ?.let { name -> DonationFilter.entries.firstOrNull { it.name == name } }
            ?: DonationFilter.All,
        fossilSort = savedStateHandle.get<String>(KEY_FOSSIL_SORT)
            ?.let { name -> FossilSort.entries.firstOrNull { it.name == name } }
            ?: FossilSort.Number,
    )

    private fun writeFilterStateToSavedState(state: MuseumFilterState) {
        savedStateHandle[KEY_TAB] = state.selectedTab.name
        savedStateHandle[KEY_ART_QUERY] = state.artworkQuery
        savedStateHandle[KEY_ART_KIND] = state.artworkKind.name
        savedStateHandle[KEY_ART_FORGERY] = state.artworkForgery.name
        savedStateHandle[KEY_ART_STATUS] = state.artworkStatus.name
        savedStateHandle[KEY_CRITTER_QUERY] = state.critterQuery
        savedStateHandle[KEY_CRITTER_KIND] = state.critterKind.name
        savedStateHandle[KEY_CRITTER_MONTH] = state.critterMonth
        savedStateHandle[KEY_CRITTER_HOUR] = state.critterHour
        savedStateHandle[KEY_CRITTER_LEAVING] = state.critterLeavingSoonOnly
        savedStateHandle[KEY_CRITTER_STATUS] = state.critterStatus.name
        savedStateHandle[KEY_FOSSIL_QUERY] = state.fossilQuery
        savedStateHandle[KEY_FOSSIL_STATUS] = state.fossilStatus.name
        savedStateHandle[KEY_FOSSIL_SORT] = state.fossilSort.name
    }

    companion object {
        private const val KEY_TAB = "museum_tab"
        private const val KEY_ART_QUERY = "museum_art_query"
        private const val KEY_ART_KIND = "museum_art_kind"
        private const val KEY_ART_FORGERY = "museum_art_forgery"
        private const val KEY_ART_STATUS = "museum_art_status"
        private const val KEY_CRITTER_QUERY = "museum_critter_query"
        private const val KEY_CRITTER_KIND = "museum_critter_kind"
        private const val KEY_CRITTER_MONTH = "museum_critter_month"
        private const val KEY_CRITTER_HOUR = "museum_critter_hour"
        private const val KEY_CRITTER_LEAVING = "museum_critter_leaving"
        private const val KEY_CRITTER_STATUS = "museum_critter_status"
        private const val KEY_FOSSIL_QUERY = "museum_fossil_query"
        private const val KEY_FOSSIL_STATUS = "museum_fossil_status"
        private const val KEY_FOSSIL_SORT = "museum_fossil_sort"

        fun critterIconAsset(id: String): String = "images/critters/$id.webp"
        fun critterPortraitAsset(id: String): String = "images/critters/portraits/$id.webp"

        fun isCritterAvailableNow(critter: Critter, hemisphere: Hemisphere, month: Int, hour: Int): Boolean =
            CritterSchedule.isActive(critter, hemisphere, month, hour)
    }
}
