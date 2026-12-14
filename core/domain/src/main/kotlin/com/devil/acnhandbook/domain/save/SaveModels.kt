package com.devil.acnhandbook.domain.save

import com.devil.acnhandbook.domain.islanders.IslandRatingInput
import com.devil.acnhandbook.model.IslandOrdinance

enum class SaveErrorCode {
    InvalidMuseum,
    UnsupportedMuseumVersion,
    InvalidMusic,
    UnsupportedMusicVersion,
    InvalidIslanders,
    UnsupportedIslandersVersion,
    TooManyResidents,
    MissingTrack,
    InvalidCooking,
    UnsupportedCookingVersion,
    InvalidFlowers,
    UnsupportedFlowersVersion,
    InvalidTurnips,
    UnsupportedTurnipsVersion,
    InvalidBirthday,
    UnsupportedBirthdayVersion,
    InvalidFullBackup,
    UnsupportedFullBackupVersion,
    InvalidRecordList,
    InvalidIds,
}

enum class SaveField {
    Critters,
    Artworks,
    Fossils,
    Songs,
    Residents,
    VillagersMet,
    VillagersPhotos,
    NpcsMet,
    NpcsPhotos,
    ArchiveMet,
    ArchivePhotos,
    Recipes,
    MetTrack,
    PhotosTrack,
}

/** Raised when a backup file cannot be accepted. UI maps [code], [version], and [field] to localized text. */
class SaveFormatException(
    val code: SaveErrorCode,
    val version: Int? = null,
    val field: SaveField? = null,
    message: String = code.name,
    cause: Throwable? = null,
) : IllegalArgumentException(message, cause)

enum class Hemisphere(val wire: String) {
    North("north"),
    South("south"),
    ;

    companion object {
        fun fromWire(value: String?): Hemisphere? = entries.firstOrNull { it.wire == value }
    }
}

/** IDs of the loaded content, used to reject backups that reference unknown records. */
data class KnownIds(
    val villagers: Set<String>,
    val npcs: Set<String>,
    val archiveNpcs: Set<String>,
    val critters: Set<String>,
    val artworks: Set<String>,
    val fossils: Set<String>,
    val songs: Set<String>,
    val recipes: Set<String> = emptySet(),
) {
    companion object {
        val EMPTY = KnownIds(
            villagers = emptySet(),
            npcs = emptySet(),
            archiveNpcs = emptySet(),
            critters = emptySet(),
            artworks = emptySet(),
            fossils = emptySet(),
            songs = emptySet(),
            recipes = emptySet(),
        )
    }
}

enum class IslandersGroup(val wire: String) {
    Villagers("villagers"),
    Npcs("npcs"),
    Archive("archive"),
}

data class MuseumSave(
    val hemisphere: Hemisphere = Hemisphere.North,
    val critters: List<String> = emptyList(),
    val artworks: List<String> = emptyList(),
    val fossils: List<String> = emptyList(),
) {
    companion object {
        const val VERSION = 3
        fun empty() = MuseumSave()
    }
}

data class MusicSave(
    val owned: List<String> = emptyList(),
) {
    companion object {
        const val VERSION = 1
        fun empty() = MusicSave()
    }
}

data class IslandersSave(
    val met: Map<IslandersGroup, List<String>> = emptyTrack(),
    val photos: Map<IslandersGroup, List<String>> = emptyTrack(),
    val residents: List<String> = emptyList(),
) {
    val recordCount: Int
        get() = met.values.sumOf { it.size } + photos.values.sumOf { it.size } + residents.size

    fun metIds(group: IslandersGroup): List<String> = met[group].orEmpty()
    fun photoIds(group: IslandersGroup): List<String> = photos[group].orEmpty()

    companion object {
        const val VERSION = 1
        const val MAX_RESIDENTS = 10
        fun emptyTrack(): Map<IslandersGroup, List<String>> =
            IslandersGroup.entries.associateWith { emptyList() }

        fun empty() = IslandersSave()
    }
}

data class CookingSave(
    val learned: List<String> = emptyList(),
) {
    companion object {
        const val VERSION = 1
        fun empty() = CookingSave()
    }
}

data class FlowerProgressSave(
    val completedRouteSteps: Map<String, List<Int>> = emptyMap(),
    val routeNotes: Map<String, String> = emptyMap(),
) {
    fun completedStepsFor(speciesId: String, targetColor: String): Set<Int> =
        completedRouteSteps[routeKey(speciesId, targetColor)].orEmpty().toHashSet()

    fun noteFor(speciesId: String, targetColor: String): String =
        routeNotes[routeKey(speciesId, targetColor)].orEmpty()

    companion object {
        const val VERSION = 1
        fun routeKey(speciesId: String, targetColor: String): String = "$speciesId:$targetColor"
        fun empty() = FlowerProgressSave()
    }
}

enum class TurnipPattern(val wire: String) {
    Fluctuating("fluctuating"),
    LargeSpike("large_spike"),
    Decreasing("decreasing"),
    SmallSpike("small_spike"),
    ;

    companion object {
        fun fromWire(value: String?): TurnipPattern? = entries.firstOrNull { it.wire == value }
    }
}

data class TurnipWeekSave(
    val sundayBuyPrice: Int? = null,
    val prices: List<Int?> = List(SLOT_COUNT) { null },
    val previousPattern: TurnipPattern? = null,
) {
    companion object {
        const val VERSION = 1
        const val SLOT_COUNT = 12
        fun empty() = TurnipWeekSave()
    }
}

data class BirthdaySave(
    val month: Int,
    val day: Int,
) {
    companion object {
        const val VERSION = 1
    }
}

/** Combined backup bundle holding all handbook save modules. */
data class FullBackupBundle(
    val museum: MuseumSave = MuseumSave.empty(),
    val songs: MusicSave = MusicSave.empty(),
    val islanders: IslandersSave = IslandersSave.empty(),
    val cooking: CookingSave = CookingSave.empty(),
    val flowers: FlowerProgressSave? = null,
    val turnips: TurnipWeekSave? = null,
    val birthday: BirthdaySave? = null,
    val islandRating: IslandRatingInput? = null,
    val friendshipMeter: Int? = null,
    val islandOrdinance: IslandOrdinance? = null,
) {
    val recordCount: Int
        get() = museum.artworks.size + museum.critters.size + museum.fossils.size +
            songs.owned.size + islanders.recordCount + cooking.learned.size +
            (flowers?.completedRouteSteps?.values?.sumOf { it.size } ?: 0) +
            (flowers?.routeNotes?.size ?: 0) + (turnips?.prices?.count { it != null } ?: 0) +
            listOfNotNull(turnips?.sundayBuyPrice, turnips?.previousPattern, birthday,
                islandRating, friendshipMeter, islandOrdinance).size

    companion object {
        const val VERSION = 1
        const val APP_ID = "Island Field Notes"
    }
}
