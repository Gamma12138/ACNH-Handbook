package com.devil.acnhandbook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.IslandersGroup
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ArchiveSummaryUiState(
    val hemisphere: Hemisphere = Hemisphere.North,
    val museumDonatedCount: Int = 0,
    val museumTotalCount: Int = 316,
    val crittersDonated: Int = 0,
    val crittersTotal: Int = 200,
    val artworksDonated: Int = 0,
    val artworksTotal: Int = 43,
    val fossilsDonated: Int = 0,
    val fossilsTotal: Int = 73,
    val songsOwned: Int = 0,
    val songsTotal: Int = 107,
    val villagersMet: Int = 0,
    val villagersTotal: Int = 417,
    val villagerPhotos: Int = 0,
    val birthday: BirthdaySave? = null,
    val sourceCommit: String = "c003505",
)

@HiltViewModel
class AppShellViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    progressRepository: ProgressRepository,
) : ViewModel() {
    private val totals = MutableStateFlow(ContentTotals())

    init {
        viewModelScope.launch {
            runCatching {
                val manifest = contentRepository.loadManifest()
                ContentTotals(
                    critters = manifest.counts["critters"] ?: 200,
                    artworks = manifest.counts["artworks"] ?: 43,
                    fossils = manifest.counts["fossils"] ?: 73,
                    songs = manifest.counts["songs"] ?: 107,
                    villagers = manifest.counts["villagers"] ?: 417,
                    sourceCommit = manifest.sourceCommit,
                )
            }.onSuccess { totals.value = it }
        }
    }

    val archiveSummary: StateFlow<ArchiveSummaryUiState> = combine(
        progressRepository.museum,
        progressRepository.songs,
        progressRepository.islanders,
        progressRepository.birthday,
        totals,
    ) { museum, songs, islanders, birthday, counts ->
        val museumTotal = counts.critters + counts.artworks + counts.fossils
        val museumDonated = museum.critters.size + museum.artworks.size + museum.fossils.size
        ArchiveSummaryUiState(
            hemisphere = museum.hemisphere,
            museumDonatedCount = museumDonated,
            museumTotalCount = museumTotal,
            crittersDonated = museum.critters.size,
            crittersTotal = counts.critters,
            artworksDonated = museum.artworks.size,
            artworksTotal = counts.artworks,
            fossilsDonated = museum.fossils.size,
            fossilsTotal = counts.fossils,
            songsOwned = songs.owned.size,
            songsTotal = counts.songs,
            villagersMet = islanders.metIds(IslandersGroup.Villagers).size,
            villagersTotal = counts.villagers,
            villagerPhotos = islanders.photoIds(IslandersGroup.Villagers).size,
            birthday = birthday,
            sourceCommit = counts.sourceCommit,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ArchiveSummaryUiState(),
    )

    private data class ContentTotals(
        val critters: Int = 200,
        val artworks: Int = 43,
        val fossils: Int = 73,
        val songs: Int = 107,
        val villagers: Int = 417,
        val sourceCommit: String = "c003505",
    )
}
