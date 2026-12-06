package com.devil.acnhandbook.feature.islanders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.islanders.ArchiveNpcScope
import com.devil.acnhandbook.domain.islanders.IslandersFilters
import com.devil.acnhandbook.domain.islanders.NpcFilterState
import com.devil.acnhandbook.domain.islanders.NpcPhotoSources
import com.devil.acnhandbook.domain.islanders.ProgressFilter
import com.devil.acnhandbook.domain.islanders.VillagerFilterState
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.domain.save.IslandersSave
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.EventGuide
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.NpcAccessEntry
import com.devil.acnhandbook.model.NpcFlow
import com.devil.acnhandbook.model.Villager
import com.devil.acnhandbook.model.VillagerFlow
import com.devil.acnhandbook.model.VillagerMeta
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class IslandersTab(val label: String) {
    Villagers("岛民"),
    Npcs("NPC"),
    Flows("流程"),
    Events("活动"),
}

enum class NpcDirectoryMode(val label: String) {
    Active("NPC 图鉴"),
    Archive("非常驻档案"),
}

enum class FlowGuideMode(val label: String) {
    Villagers("岛民相处"),
    Npcs("NPC 解锁"),
}

enum class EventsGuideMode(val label: String) {
    Festivals("节日活动"),
    Requests("NPC 委托"),
    Birthdays("生日日历"),
}

data class NamedFilterOption(
    val value: String,
    val label: String,
)

data class IslandersProgressSummary(
    val villagersMet: Int,
    val villagersPhotos: Int,
    val villagersTotal: Int,
    val activeNpcsMet: Int,
    val activeNpcsPhotos: Int,
    val activeNpcsTotal: Int,
    val activeNpcsPhotosTotal: Int,
    val archiveCameoMet: Int,
    val archiveCameoPhotos: Int,
    val archiveCameoTotal: Int,
    val archiveCameoPhotosTotal: Int,
    val archiveAbsentTotal: Int,
)

data class IslandersViewOptions(
    val selectedTab: IslandersTab = IslandersTab.Villagers,
    val npcMode: NpcDirectoryMode = NpcDirectoryMode.Active,
    val flowMode: FlowGuideMode = FlowGuideMode.Villagers,
    val eventsMode: EventsGuideMode = EventsGuideMode.Festivals,
    val villagerFilters: VillagerFilterState = VillagerFilterState(),
    val activeNpcFilters: NpcFilterState = NpcFilterState(),
    val archiveNpcFilters: NpcFilterState = NpcFilterState(),
    val festivalMonth: Int? = null,
    val shoppingMonth: Int? = LocalDate.now().monthValue,
    val shoppingType: String? = null,
    val birthdayBrowseMonth: Int = LocalDate.now().monthValue,
)

sealed interface IslandersUiState {
    data object Loading : IslandersUiState
    data class Error(val message: String) : IslandersUiState
    data class Ready(
        val options: IslandersViewOptions,
        val progress: IslandersProgressSummary,
        val hemisphere: Hemisphere,
        val playerBirthday: BirthdaySave?,
        val today: LocalDate,
        val villagers: List<Villager>,
        val allVillagers: List<Villager>,
        val activeNpcs: List<Npc>,
        val allActiveNpcs: List<Npc>,
        val archiveNpcs: List<Npc>,
        val allArchiveNpcs: List<Npc>,
        val metVillagers: Set<String>,
        val photoVillagers: Set<String>,
        val metActiveNpcs: Set<String>,
        val photoActiveNpcs: Set<String>,
        val metArchiveNpcs: Set<String>,
        val photoArchiveNpcs: Set<String>,
        val villagerMeta: VillagerMeta,
        val speciesOptions: List<NamedFilterOption>,
        val personalityOptions: List<NamedFilterOption>,
        val genderOptions: List<NamedFilterOption>,
        val hobbyOptions: List<NamedFilterOption>,
        val activeNpcCategories: List<String>,
        val archivePlatforms: List<String>,
        val npcFlow: NpcFlow,
        val villagerFlow: VillagerFlow,
        val npcAccess: Map<String, NpcAccessEntry>,
        val eventGuide: EventGuide,
        val friendshipMeterScore: Int,
    ) : IslandersUiState
}

@HiltViewModel
class IslandersViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    private val progressRepository: ProgressRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private sealed interface LoadState {
        data object Loading : LoadState
        data class Loaded(
            val catalog: ContentCatalog,
            val speciesOptions: List<NamedFilterOption>,
            val personalityOptions: List<NamedFilterOption>,
            val genderOptions: List<NamedFilterOption>,
            val hobbyOptions: List<NamedFilterOption>,
            val activeNpcCategories: List<String>,
            val archivePlatforms: List<String>,
        ) : LoadState
        data class Failed(val message: String) : LoadState
    }

    private val loadState = MutableStateFlow<LoadState>(LoadState.Loading)
    private val options = MutableStateFlow(
        IslandersViewOptions(
            selectedTab = savedStateHandle.get<String>(KEY_TAB)
                ?.let { name -> IslandersTab.entries.firstOrNull { it.name == name } }
                ?: IslandersTab.Villagers,
        ),
    )

    private val viewPrefs = combine(
        options,
        progressRepository.friendshipMeterScore,
    ) { viewOptions, friendshipScore ->
        viewOptions to friendshipScore
    }

    val uiState: StateFlow<IslandersUiState> = combine(
        loadState,
        progressRepository.islanders,
        progressRepository.birthday,
        progressRepository.museum,
        viewPrefs,
    ) { catalogState, islandersSave, birthdaySave, museumSave, (viewOptions, friendshipScore) ->
        when (catalogState) {
            is LoadState.Loading -> IslandersUiState.Loading
            is LoadState.Failed -> IslandersUiState.Error(catalogState.message)
            is LoadState.Loaded -> buildReadyState(
                loaded = catalogState,
                save = islandersSave,
                birthday = birthdaySave,
                hemisphere = museumSave.hemisphere,
                options = viewOptions,
                friendshipMeterScore = friendshipScore,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = IslandersUiState.Loading,
    )

    init {
        retryLoad()
    }

    fun retryLoad() {
        loadState.value = LoadState.Loading
        viewModelScope.launch {
            runCatching { contentRepository.loadCatalog() }
                .onSuccess { catalog ->
                    val meta = catalog.villagerMeta
                    val speciesLabels = meta.fieldLabels["speciesEn"].orEmpty()
                    val personalityLabels = meta.fieldLabels["personalityEn"].orEmpty()
                    val genderLabels = meta.fieldLabels["genderEn"].orEmpty()
                    val hobbyLabels = meta.fieldLabels["hobbyEn"].orEmpty()
                    val activeNpcs = catalog.activeNpcs
                    val archiveNpcs = catalog.archiveNpcs
                    loadState.value = LoadState.Loaded(
                        catalog = catalog,
                        speciesOptions = distinctOptions(catalog.villagers.mapNotNull { it.speciesEn }, speciesLabels),
                        personalityOptions = distinctOptions(catalog.villagers.mapNotNull { it.personalityEn }, personalityLabels),
                        genderOptions = distinctOptions(catalog.villagers.mapNotNull { it.genderEn }, genderLabels),
                        hobbyOptions = distinctOptions(catalog.villagers.mapNotNull { it.hobbyEn }, hobbyLabels),
                        activeNpcCategories = activeNpcs.mapNotNull { it.category }.distinct(),
                        archivePlatforms = archiveNpcs.flatMap { npc -> npc.functionalHistory.map { it.platform } }.distinct(),
                    )
                }
                .onFailure { error ->
                    loadState.value = LoadState.Failed(error.message ?: "无法读取岛民与活动数据")
                }
        }
    }

    fun selectTab(tab: IslandersTab) {
        savedStateHandle[KEY_TAB] = tab.name
        options.value = options.value.copy(selectedTab = tab)
    }

    fun setFriendshipMeterScore(score: Int) {
        viewModelScope.launch {
            progressRepository.saveFriendshipMeterScore(score)
        }
    }

    fun selectNpcMode(mode: NpcDirectoryMode) {
        options.value = options.value.copy(npcMode = mode)
    }

    fun selectFlowMode(mode: FlowGuideMode) {
        options.value = options.value.copy(flowMode = mode)
    }

    fun selectEventsMode(mode: EventsGuideMode) {
        options.value = options.value.copy(eventsMode = mode)
    }

    fun setVillagerQuery(query: String) = updateVillagerFilters { it.copy(query = query) }
    fun setVillagerSpecies(speciesEn: String?) = updateVillagerFilters { it.copy(speciesEn = speciesEn) }
    fun setVillagerPersonality(personalityEn: String?) = updateVillagerFilters { it.copy(personalityEn = personalityEn) }
    fun setVillagerGender(genderEn: String?) = updateVillagerFilters { it.copy(genderEn = genderEn) }
    fun setVillagerHobby(hobbyEn: String?) = updateVillagerFilters { it.copy(hobbyEn = hobbyEn) }
    fun setVillagerBirthdayMonth(month: Int?) = updateVillagerFilters { it.copy(birthdayMonth = month) }
    fun setVillagerMetFilter(filter: ProgressFilter) = updateVillagerFilters { it.copy(metFilter = filter) }
    fun setVillagerPhotoFilter(filter: ProgressFilter) = updateVillagerFilters { it.copy(photoFilter = filter) }
    fun resetVillagerFilters() {
        options.value = options.value.copy(villagerFilters = VillagerFilterState())
    }

    fun setNpcQuery(query: String) = updateActiveOrArchiveNpcFilters { it.copy(query = query) }
    fun setNpcCategory(category: String?) = updateActiveOrArchiveNpcFilters { it.copy(category = category) }
    fun setNpcArchiveScope(scope: ArchiveNpcScope) = updateArchiveNpcFilters { it.copy(archiveScope = scope) }
    fun setNpcPlatform(platform: String?) = updateArchiveNpcFilters { it.copy(platform = platform) }
    fun setNpcMetFilter(filter: ProgressFilter) = updateActiveOrArchiveNpcFilters { it.copy(metFilter = filter) }
    fun setNpcPhotoFilter(filter: ProgressFilter) = updateActiveOrArchiveNpcFilters { it.copy(photoFilter = filter) }
    fun resetNpcFilters() {
        val current = options.value
        options.value = if (current.npcMode == NpcDirectoryMode.Active) {
            current.copy(activeNpcFilters = NpcFilterState())
        } else {
            current.copy(archiveNpcFilters = NpcFilterState())
        }
    }

    fun setFestivalMonth(month: Int?) {
        options.value = options.value.copy(festivalMonth = month)
    }

    fun setShoppingMonth(month: Int?) {
        options.value = options.value.copy(shoppingMonth = month)
    }

    fun setShoppingType(type: String?) {
        options.value = options.value.copy(shoppingType = type)
    }

    fun setBirthdayBrowseMonth(month: Int) {
        if (month in 1..12) {
            options.value = options.value.copy(birthdayBrowseMonth = month)
        }
    }

    fun toggleMet(group: IslandersGroup, id: String) {
        viewModelScope.launch {
            val current = progressRepository.islanders.first()
            val updatedIds = toggleId(current.metIds(group), id)
            progressRepository.saveIslanders(
                current.copy(met = current.met + (group to updatedIds)),
            )
        }
    }

    fun togglePhoto(group: IslandersGroup, id: String) {
        if (group != IslandersGroup.Villagers && !NpcPhotoSources.hasPhoto(id)) return
        viewModelScope.launch {
            val current = progressRepository.islanders.first()
            val updatedPhotos = toggleId(current.photoIds(group), id)
            // Getting a villager's photo implies having met them, unless user explicitly turns met off.
            val updatedMet = if (id in updatedPhotos && id !in current.metIds(group)) {
                current.metIds(group) + id
            } else {
                current.metIds(group)
            }
            progressRepository.saveIslanders(
                current.copy(
                    met = current.met + (group to updatedMet),
                    photos = current.photos + (group to updatedPhotos),
                ),
            )
        }
    }

    fun saveBirthday(month: Int, day: Int) {
        if (!BirthdayCalculator.isValid(month, day)) return
        viewModelScope.launch {
            progressRepository.saveBirthday(BirthdaySave(month = month, day = day))
            options.value = options.value.copy(birthdayBrowseMonth = month)
        }
    }

    fun clearBirthday() {
        viewModelScope.launch {
            progressRepository.clearBirthday()
        }
    }

    private fun updateVillagerFilters(transform: (VillagerFilterState) -> VillagerFilterState) {
        val current = options.value
        options.value = current.copy(villagerFilters = transform(current.villagerFilters))
    }

    private fun updateActiveOrArchiveNpcFilters(transform: (NpcFilterState) -> NpcFilterState) {
        val current = options.value
        options.value = if (current.npcMode == NpcDirectoryMode.Active) {
            current.copy(activeNpcFilters = transform(current.activeNpcFilters))
        } else {
            current.copy(archiveNpcFilters = transform(current.archiveNpcFilters))
        }
    }

    private fun updateArchiveNpcFilters(transform: (NpcFilterState) -> NpcFilterState) {
        val current = options.value
        options.value = current.copy(archiveNpcFilters = transform(current.archiveNpcFilters))
    }

    private fun buildReadyState(
        loaded: LoadState.Loaded,
        save: IslandersSave,
        birthday: BirthdaySave?,
        hemisphere: Hemisphere,
        options: IslandersViewOptions,
        friendshipMeterScore: Int,
    ): IslandersUiState.Ready {
        val catalog = loaded.catalog
        val activeNpcs = catalog.activeNpcs
        val archiveNpcs = catalog.archiveNpcs
        val archiveCameo = catalog.archiveCameoNpcs
        val filteredVillagers = IslandersFilters.filterVillagers(
            villagers = catalog.villagers,
            filters = options.villagerFilters,
            save = save,
        )
        val filteredActiveNpcs = IslandersFilters.filterNpcs(
            npcs = activeNpcs,
            filters = options.activeNpcFilters,
            save = save,
            group = IslandersGroup.Npcs,
        )
        val filteredArchiveNpcs = IslandersFilters.filterNpcs(
            npcs = archiveNpcs,
            filters = options.archiveNpcFilters,
            save = save,
            group = IslandersGroup.Archive,
        )

        return IslandersUiState.Ready(
            options = options,
            progress = IslandersProgressSummary(
                villagersMet = save.metIds(IslandersGroup.Villagers).size,
                villagersPhotos = save.photoIds(IslandersGroup.Villagers).size,
                villagersTotal = catalog.villagers.size,
                activeNpcsMet = save.metIds(IslandersGroup.Npcs).size,
                activeNpcsPhotos = save.photoIds(IslandersGroup.Npcs).count { NpcPhotoSources.hasPhoto(it) },
                activeNpcsTotal = activeNpcs.size,
                activeNpcsPhotosTotal = activeNpcs.count { NpcPhotoSources.hasPhoto(it.id) },
                archiveCameoMet = save.metIds(IslandersGroup.Archive).size,
                archiveCameoPhotos = save.photoIds(IslandersGroup.Archive).count { NpcPhotoSources.hasPhoto(it) },
                archiveCameoTotal = archiveCameo.size,
                archiveCameoPhotosTotal = archiveCameo.count { NpcPhotoSources.hasPhoto(it.id) },
                archiveAbsentTotal = archiveNpcs.size - archiveCameo.size,
            ),
            hemisphere = hemisphere,
            playerBirthday = birthday,
            today = LocalDate.now(),
            villagers = filteredVillagers,
            allVillagers = catalog.villagers,
            activeNpcs = filteredActiveNpcs,
            allActiveNpcs = activeNpcs,
            archiveNpcs = filteredArchiveNpcs,
            allArchiveNpcs = archiveNpcs,
            metVillagers = save.metIds(IslandersGroup.Villagers).toHashSet(),
            photoVillagers = save.photoIds(IslandersGroup.Villagers).toHashSet(),
            metActiveNpcs = save.metIds(IslandersGroup.Npcs).toHashSet(),
            photoActiveNpcs = save.photoIds(IslandersGroup.Npcs)
                .filterTo(HashSet()) { NpcPhotoSources.hasPhoto(it) },
            metArchiveNpcs = save.metIds(IslandersGroup.Archive).toHashSet(),
            photoArchiveNpcs = save.photoIds(IslandersGroup.Archive)
                .filterTo(HashSet()) { NpcPhotoSources.hasPhoto(it) },
            villagerMeta = catalog.villagerMeta,
            speciesOptions = loaded.speciesOptions,
            personalityOptions = loaded.personalityOptions,
            genderOptions = loaded.genderOptions,
            hobbyOptions = loaded.hobbyOptions,
            activeNpcCategories = loaded.activeNpcCategories,
            archivePlatforms = loaded.archivePlatforms,
            npcFlow = catalog.npcFlow,
            villagerFlow = catalog.villagerFlow,
            npcAccess = catalog.npcAccess,
            eventGuide = catalog.eventGuide,
            friendshipMeterScore = friendshipMeterScore,
        )
    }

    private fun distinctOptions(values: List<String>, labels: Map<String, String>): List<NamedFilterOption> =
        values.distinct()
            .sortedBy { labels[it] ?: it }
            .map { value -> NamedFilterOption(value = value, label = labels[value] ?: value) }

    private fun toggleId(existing: List<String>, id: String): List<String> =
        if (id in existing) existing - id else existing + id

    private companion object {
        const val KEY_TAB = "islanders_tab"
    }
}
