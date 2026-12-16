package com.devil.acnhandbook.feature.songs

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.SongSpectrumDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.save.MusicSave
import com.devil.acnhandbook.model.ContentCatalog
import com.devil.acnhandbook.model.Song
import com.devil.acnhandbook.model.SongMood
import com.devil.acnhandbook.model.SongSpectrum
import com.devil.acnhandbook.model.Villager
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SongStatusFilter(@get:StringRes val labelRes: Int) {
    All(R.string.songs_status_all),
    Owned(R.string.songs_status_owned),
    Missing(R.string.songs_status_missing),
}

enum class SongSortOrder(@get:StringRes val labelRes: Int) {
    Default(R.string.songs_sort_default),
    DurationDesc(R.string.songs_sort_duration_desc),
    NameZh(R.string.songs_sort_name),
}

data class SongsFilterState(
    val query: String = "",
    val status: SongStatusFilter = SongStatusFilter.All,
    val mood: SongMood? = null,
    val sort: SongSortOrder = SongSortOrder.Default,
) {
    val hasAnyFilter: Boolean
        get() = query.isNotBlank() ||
            status != SongStatusFilter.All ||
            mood != null ||
            sort != SongSortOrder.Default
}

sealed interface SongSpectrumUiState {
    data object Idle : SongSpectrumUiState
    data object Loading : SongSpectrumUiState
    data class Ready(val spectrum: SongSpectrum) : SongSpectrumUiState
    data object Unavailable : SongSpectrumUiState
}

sealed interface SongsUiState {
    data object Loading : SongsUiState
    data class Error(val message: String?) : SongsUiState
    data class Ready(
        val filters: SongsFilterState,
        val ownedCount: Int,
        val totalCount: Int,
        val songs: List<Song>,
        val allSongs: List<Song>,
        val ownedIds: Set<String>,
        val moodCounts: Map<SongMood, Int>,
        val fansBySongId: Map<String, List<Villager>>,
    ) : SongsUiState
}

@HiltViewModel
class SongsViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    private val songSpectrumRepository: SongSpectrumDataSource,
    private val progressRepository: ProgressRepository,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private sealed interface LoadState {
        data object Loading : LoadState
        data class Loaded(
            val songs: List<Song>,
            val moodCounts: Map<SongMood, Int>,
            val fansBySongId: Map<String, List<Villager>>,
        ) : LoadState
        data class Failed(val message: String?) : LoadState
    }

    private val loadState = MutableStateFlow<LoadState>(LoadState.Loading)
    private var loadJob: Job? = null
    private val filters = MutableStateFlow(
        SongsFilterState(
            query = savedStateHandle.get<String>(KEY_QUERY).orEmpty(),
            status = savedStateHandle.get<String>(KEY_STATUS)
                ?.let { name -> SongStatusFilter.entries.firstOrNull { it.name == name } }
                ?: SongStatusFilter.All,
            mood = savedStateHandle.get<String>(KEY_MOOD)
                ?.let { wire -> SongMood.fromWireValue(wire) },
            sort = savedStateHandle.get<String>(KEY_SORT)
                ?.let { name -> SongSortOrder.entries.firstOrNull { it.name == name } }
                ?: SongSortOrder.Default,
        ),
    )
    private val _selectedSpectrum = MutableStateFlow<SongSpectrumUiState>(SongSpectrumUiState.Idle)
    val selectedSpectrum: StateFlow<SongSpectrumUiState> = _selectedSpectrum.asStateFlow()
    private var spectrumLoadJob: Job? = null

    val uiState: StateFlow<SongsUiState> = combine(
        loadState,
        progressRepository.songs,
        filters,
    ) { catalogState, save, currentFilters ->
        when (catalogState) {
            is LoadState.Loading -> SongsUiState.Loading
            is LoadState.Failed -> SongsUiState.Error(catalogState.message)
            is LoadState.Loaded -> buildReadyState(
                allSongs = catalogState.songs,
                moodCounts = catalogState.moodCounts,
                fansBySongId = catalogState.fansBySongId,
                save = save,
                filters = currentFilters,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SongsUiState.Loading,
    )

    init {
        retryLoad()
    }

    fun retryLoad() {
        loadJob?.cancel()
        loadState.value = LoadState.Loading
        loadJob = viewModelScope.launch {
            try {
                contentRepository.observeCatalog().collect { catalog ->
                    val moodCounts = catalog.songs
                        .mapNotNull { it.resolvedMood() }
                        .groupingBy { it }
                        .eachCount()
                    loadState.value = LoadState.Loaded(
                        songs = catalog.songs,
                        moodCounts = moodCounts,
                        fansBySongId = indexSongFans(catalog),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                loadState.value = LoadState.Failed(error.message)
            }
        }
    }

    fun setQuery(query: String) {
        savedStateHandle[KEY_QUERY] = query
        filters.value = filters.value.copy(query = query)
    }

    fun setStatusFilter(status: SongStatusFilter) {
        savedStateHandle[KEY_STATUS] = status.name
        filters.value = filters.value.copy(status = status)
    }

    fun setMoodFilter(mood: SongMood?) {
        savedStateHandle[KEY_MOOD] = mood?.wireValue
        filters.value = filters.value.copy(mood = mood)
    }

    fun setSortOrder(sort: SongSortOrder) {
        savedStateHandle[KEY_SORT] = sort.name
        filters.value = filters.value.copy(sort = sort)
    }

    fun selectSongSpectrum(songId: String?) {
        spectrumLoadJob?.cancel()
        if (songId == null) {
            _selectedSpectrum.value = SongSpectrumUiState.Idle
            return
        }
        _selectedSpectrum.value = SongSpectrumUiState.Loading
        spectrumLoadJob = viewModelScope.launch {
            val loaded = songSpectrumRepository.loadSpectrum(songId)
            _selectedSpectrum.value = if (loaded != null && loaded.songId == songId) {
                SongSpectrumUiState.Ready(loaded)
            } else {
                SongSpectrumUiState.Unavailable
            }
        }
    }

    fun resetFilters() {
        savedStateHandle[KEY_QUERY] = ""
        savedStateHandle[KEY_STATUS] = SongStatusFilter.All.name
        savedStateHandle[KEY_MOOD] = null
        savedStateHandle[KEY_SORT] = SongSortOrder.Default.name
        filters.value = SongsFilterState()
    }

    fun toggleOwned(songId: String) {
        viewModelScope.launch {
            progressRepository.updateSongs { current ->
                val updatedOwned = if (songId in current.owned) {
                    current.owned - songId
                } else {
                    current.owned + songId
                }
                MusicSave(owned = updatedOwned)
            }
        }
    }

    fun batchSetOwned(songIds: Set<String>, owned: Boolean) {
        if (songIds.isEmpty()) return
        viewModelScope.launch {
            progressRepository.updateSongs { current ->
                val updatedOwned = if (owned) {
                    current.owned + songIds.filterNot { it in current.owned }
                } else {
                    current.owned.filterNot { it in songIds }
                }
                MusicSave(owned = updatedOwned)
            }
        }
    }

    private fun buildReadyState(
        allSongs: List<Song>,
        moodCounts: Map<SongMood, Int>,
        fansBySongId: Map<String, List<Villager>>,
        save: MusicSave,
        filters: SongsFilterState,
    ): SongsUiState.Ready {
        val ownedSet = save.owned.toHashSet()
        val query = filters.query.trim().lowercase(Locale.ROOT)
        val filtered = allSongs.filter { song ->
            val matchesQuery = query.isEmpty() ||
                song.name.lowercase(Locale.ROOT).contains(query) ||
                (song.nameEn?.lowercase(Locale.ROOT)?.contains(query) == true)
            val matchesStatus = when (filters.status) {
                SongStatusFilter.All -> true
                SongStatusFilter.Owned -> song.id in ownedSet
                SongStatusFilter.Missing -> song.id !in ownedSet
            }
            val matchesMood = filters.mood == null || song.resolvedMood() == filters.mood
            matchesQuery && matchesStatus && matchesMood
        }
        val sorted = when (filters.sort) {
            SongSortOrder.Default -> filtered
            SongSortOrder.DurationDesc -> filtered.sortedWith(
                compareByDescending<Song> { it.durationSeconds ?: 0 }.thenBy { it.name },
            )
            SongSortOrder.NameZh -> filtered.sortedBy { it.name }
        }
        return SongsUiState.Ready(
            filters = filters,
            ownedCount = ownedSet.size,
            totalCount = allSongs.size,
            songs = sorted,
            allSongs = allSongs,
            ownedIds = ownedSet,
            moodCounts = moodCounts,
            fansBySongId = fansBySongId,
        )
    }

    private fun indexSongFans(catalog: ContentCatalog): Map<String, List<Villager>> {
        val byEn = catalog.villagers
            .mapNotNull { v -> normalizeKey(v.favoriteSongEn).takeIf { it.isNotEmpty() }?.let { it to v } }
            .groupBy({ it.first }, { it.second })
        val byZh = catalog.villagers
            .mapNotNull { v -> normalizeKey(v.favoriteSong).takeIf { it.isNotEmpty() }?.let { it to v } }
            .groupBy({ it.first }, { it.second })
        return catalog.songs.associate { song ->
            val matched = buildList {
                normalizeKey(song.nameEn).takeIf { it.isNotEmpty() }?.let { byEn[it]?.let(::addAll) }
                normalizeKey(song.name).takeIf { it.isNotEmpty() }?.let { byZh[it]?.let(::addAll) }
            }.distinctBy { it.id }
            song.id to matched
        }
    }

    private fun normalizeKey(text: String?): String =
        text.orEmpty().lowercase(Locale.ROOT).replace(" ", "")

    private companion object {
        const val KEY_QUERY = "songs_query"
        const val KEY_STATUS = "songs_status"
        const val KEY_MOOD = "songs_mood"
        const val KEY_SORT = "songs_sort"
    }
}
