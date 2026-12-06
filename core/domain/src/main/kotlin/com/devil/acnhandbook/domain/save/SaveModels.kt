package com.devil.acnhandbook.domain.save

/** Raised when a backup file cannot be accepted. The message is user facing and in Chinese. */
class SaveFormatException(message: String, cause: Throwable? = null) : IllegalArgumentException(message, cause)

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
        )
    }
}

enum class IslandersGroup(val wire: String) {
    Villagers("villagers"),
    Npcs("npcs"),
    Archive("archive"),
    ;

    companion object {
        fun fromWire(value: String): IslandersGroup? = entries.firstOrNull { it.wire == value }
    }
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
) {
    fun metIds(group: IslandersGroup): List<String> = met[group].orEmpty()
    fun photoIds(group: IslandersGroup): List<String> = photos[group].orEmpty()

    companion object {
        const val VERSION = 1
        fun emptyTrack(): Map<IslandersGroup, List<String>> =
            IslandersGroup.entries.associateWith { emptyList() }

        fun empty() = IslandersSave()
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

/** Combined backup bundle holding all four handbook save modules. */
data class FullBackupBundle(
    val museum: MuseumSave = MuseumSave.empty(),
    val songs: MusicSave = MusicSave.empty(),
    val islanders: IslandersSave = IslandersSave.empty(),
    val birthday: BirthdaySave? = null,
) {
    companion object {
        const val VERSION = 1
        const val APP_ID = "Island Field Notes"
    }
}
