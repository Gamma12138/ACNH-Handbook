package com.devil.acnhandbook.model

import kotlinx.serialization.Serializable

/** Attribution links kept from the source snapshot. */
@Serializable
data class SourceUrls(
    val icon: String? = null,
    val photo: String? = null,
    val house: String? = null,
    val profile: String? = null,
)

@Serializable
data class Villager(
    val id: String,
    val filename: String? = null,
    val name: String,
    val nameEn: String? = null,
    val species: String? = null,
    val speciesEn: String? = null,
    val gender: String? = null,
    val genderEn: String? = null,
    val personality: String? = null,
    val personalityEn: String? = null,
    val hobby: String? = null,
    val hobbyEn: String? = null,
    val birthday: String? = null,
    val birthdayMonth: Int,
    val birthdayDay: Int,
    val catchphrase: String? = null,
    val catchphraseZh: String? = null,
    val favoriteSong: String? = null,
    val favoriteSongEn: String? = null,
    val favoriteSaying: String? = null,
    val favoriteSayingZh: String? = null,
    val styles: List<String> = emptyList(),
    val stylesEn: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val colorsEn: List<String> = emptyList(),
    val versionAdded: String? = null,
    val icon: String,
    val photo: String? = null,
    val house: String? = null,
    val sourceUrls: SourceUrls? = null,
)

@Serializable
data class NpcHistoryEntry(
    val platform: String,
    val game: String,
    val role: String,
)

@Serializable
data class Npc(
    val id: String,
    val gameId: String? = null,
    val name: String,
    val nameEn: String? = null,
    val category: String? = null,
    val role: String? = null,
    val location: String? = null,
    val description: String? = null,
    val birthday: String? = null,
    val group: String,
    val icon: String,
    val photo: String? = null,
    val sourceUrls: SourceUrls? = null,
    val species: String? = null,
    val archiveStatus: String? = null,
    val currentStatus: String? = null,
    val functionalHistory: List<NpcHistoryEntry> = emptyList(),
) {
    val isActive: Boolean get() = group == GROUP_ACTIVE
    val isArchive: Boolean get() = group == GROUP_ARCHIVE

    companion object {
        const val GROUP_ACTIVE = "active"
        const val GROUP_ARCHIVE = "archive"
        const val ARCHIVE_CAMEO = "amiibo-cameo"
    }
}

@Serializable
data class Critter(
    val id: String,
    val kind: String,
    val num: Int,
    val name: String,
    val nameEn: String? = null,
    val sell: Int = 0,
    val place: String? = null,
    val weather: String? = null,
    val unlock: Int = 0,
    val shadow: String? = null,
    val speed: String? = null,
    val north: List<String> = emptyList(),
    val south: List<String> = emptyList(),
)

@Serializable
data class Artwork(
    val id: String,
    val gameId: Int? = null,
    val name: String,
    val nameEn: String? = null,
    val kind: String,
    val icon: String,
    val fakeIcon: String? = null,
    val originalTitle: String? = null,
    val originalTitleZh: String? = null,
    val artist: String? = null,
    val forgeryClue: String? = null,
    val forgeryVariants: Int? = null,
    val detailIcon: String? = null,
    val fakeDetailIcon: String? = null,
    val fakeDetailIcons: List<String> = emptyList(),
) {
    val isAlwaysGenuine: Boolean get() = fakeIcon == null
    val allFakeDetailIcons: List<String>
        get() = when {
            fakeDetailIcons.isNotEmpty() -> fakeDetailIcons
            fakeDetailIcon != null -> listOf(fakeDetailIcon)
            else -> emptyList()
        }
}

@Serializable
data class Fossil(
    val id: String,
    val num: Int? = null,
    val gameId: Int? = null,
    val name: String,
    val nameEn: String? = null,
    val group: String? = null,
    val icon: String,
    val sell: Int = 0,
)

@Serializable
data class Song(
    val id: String,
    val gameId: Int? = null,
    val name: String,
    val nameEn: String? = null,
    val durationSeconds: Int? = null,
    val duration: String? = null,
    val icon: String,
    val mood: String? = null,
) {
    fun resolvedMood(): SongMood? = SongMood.fromWireValue(mood)
}

/**
 * Saturday K.K. request mood or special acquisition category for each song.
 */
enum class SongMood(
    val wireValue: String,
    val isSaturdayMood: Boolean,
) {
    Good(wireValue = "good", isSaturdayMood = true),
    Grumpy(wireValue = "grumpy", isSaturdayMood = true),
    Lazy(wireValue = "lazy", isSaturdayMood = true),
    Blue(wireValue = "blue", isSaturdayMood = true),
    Unsure(wireValue = "unsure", isSaturdayMood = true),
    HiddenRequest(wireValue = "hidden_request", isSaturdayMood = false),
    FirstLive(wireValue = "first_live", isSaturdayMood = false),
    Birthday(wireValue = "birthday", isSaturdayMood = false),
    ;

    companion object {
        private val byWireValue = entries.associateBy { it.wireValue }

        fun fromWireValue(value: String?): SongMood? = value?.let { byWireValue[it] }
    }
}
