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
) {
    val isAlwaysGenuine: Boolean get() = fakeIcon == null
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
    val label: String,
    val detailTag: String,
    val promptHint: String,
    val isSaturdayMood: Boolean,
) {
    Good(
        wireValue = "good",
        label = "心情舒畅",
        detailTag = "周六点歌 · 心情舒畅",
        promptHint = "周六听 K.K. 演出时回答「心情舒畅」可随机获得",
        isSaturdayMood = true,
    ),
    Grumpy(
        wireValue = "grumpy",
        label = "不开心",
        detailTag = "周六点歌 · 不开心",
        promptHint = "周六听 K.K. 演出时回答「不开心」可随机获得",
        isSaturdayMood = true,
    ),
    Lazy(
        wireValue = "lazy",
        label = "很悠闲",
        detailTag = "周六点歌 · 很悠闲",
        promptHint = "周六听 K.K. 演出时回答「很悠闲」可随机获得",
        isSaturdayMood = true,
    ),
    Blue(
        wireValue = "blue",
        label = "忧郁",
        detailTag = "周六点歌 · 忧郁",
        promptHint = "周六听 K.K. 演出时回答「忧郁」可随机获得",
        isSaturdayMood = true,
    ),
    Unsure(
        wireValue = "unsure",
        label = "不太清楚",
        detailTag = "周六点歌 · 不太清楚",
        promptHint = "周六听 K.K. 演出时回答「不太清楚」可随机获得",
        isSaturdayMood = true,
    ),
    HiddenRequest(
        wireValue = "hidden_request",
        label = "隐藏点歌",
        detailTag = "隐藏点歌 · 需输入歌名",
        promptHint = "隐藏曲目不会随机演奏，周六需向 K.K. 输入完整歌名点播",
        isSaturdayMood = false,
    ),
    FirstLive(
        wireValue = "first_live",
        label = "首次演出",
        detailTag = "首次演出赠送",
        promptHint = "岛屿评价达到三星后，K.K. 首次登岛演出结束后赠送",
        isSaturdayMood = false,
    ),
    Birthday(
        wireValue = "birthday",
        label = "生日限定",
        detailTag = "生日演出赠送",
        promptHint = "生日当天前往广场观看 K.K. 献唱后即可获得",
        isSaturdayMood = false,
    ),
    ;

    companion object {
        private val byWireValue = entries.associateBy { it.wireValue }

        fun fromWireValue(value: String?): SongMood? = value?.let { byWireValue[it] }
    }
}
