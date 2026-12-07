package com.devil.acnhandbook.domain.museum

import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Artwork
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.Fossil
import com.devil.acnhandbook.model.ScientificNameTable
import java.util.Locale

enum class DonationFilter {
    All,
    Missing,
    Donated,
}

enum class ArtworkKindFilter(val wire: String?) {
    All(null),
    Painting("painting"),
    Statue("statue"),
}

enum class ArtworkForgeryFilter {
    All,
    HasFake,
    AlwaysGenuine,
}

enum class CritterKindFilter(val wire: String?) {
    All(null),
    Fish("fish"),
    Bug("bug"),
    Sea("sea"),
}

enum class FossilSort {
    Number,
    SellDesc,
    SellAsc,
}

object ArtworkFilter {
    fun filter(
        artworks: List<Artwork>,
        donatedIds: Set<String>,
        kind: ArtworkKindFilter = ArtworkKindFilter.All,
        forgery: ArtworkForgeryFilter = ArtworkForgeryFilter.All,
        status: DonationFilter = DonationFilter.All,
        query: String = "",
    ): List<Artwork> {
        val needle = query.trim().lowercase(Locale.ROOT)
        return artworks.filter { artwork ->
            if (kind.wire != null && artwork.kind != kind.wire) return@filter false
            when (forgery) {
                ArtworkForgeryFilter.All -> Unit
                ArtworkForgeryFilter.HasFake -> if (artwork.isAlwaysGenuine) return@filter false
                ArtworkForgeryFilter.AlwaysGenuine -> if (!artwork.isAlwaysGenuine) return@filter false
            }
            val isDonated = artwork.id in donatedIds
            when (status) {
                DonationFilter.All -> Unit
                DonationFilter.Donated -> if (!isDonated) return@filter false
                DonationFilter.Missing -> if (isDonated) return@filter false
            }
            if (needle.isNotEmpty()) {
                val haystacks = listOfNotNull(
                    artwork.name,
                    artwork.nameEn,
                    artwork.originalTitle,
                    artwork.originalTitleZh,
                    artwork.artist,
                    artwork.forgeryClue,
                )
                if (haystacks.none { it.lowercase(Locale.ROOT).contains(needle) }) return@filter false
            }
            true
        }
    }
}

object CritterSchedule {
    private val RANGE_REGEX = Regex("""(\d{1,2}):\d{2}\s*[–-]\s*(\d{1,2}):\d{2}""")

    fun scheduleFor(critter: Critter, hemisphere: Hemisphere): List<String> =
        when (hemisphere) {
            Hemisphere.North -> critter.north
            Hemisphere.South -> critter.south
        }

    fun isActiveInMonth(critter: Critter, hemisphere: Hemisphere, month1to12: Int): Boolean {
        if (month1to12 !in 1..12) return false
        return scheduleFor(critter, hemisphere).getOrNull(month1to12 - 1)?.isNotBlank() == true
    }

    fun isAllDay(timeSpec: String): Boolean {
        val trimmed = timeSpec.trim()
        return trimmed == "全天" || trimmed.equals("ALL_DAY", ignoreCase = true) || trimmed.equals("All day", ignoreCase = true)
    }

    fun isActiveAtHour(timeSpec: String, hour0to23: Int): Boolean {
        val trimmed = timeSpec.trim()
        if (trimmed.isEmpty()) return false
        if (isAllDay(trimmed)) return true
        return parseHourRanges(trimmed).any { range -> hour0to23 in range }
    }

    fun isActive(
        critter: Critter,
        hemisphere: Hemisphere,
        month1to12: Int?,
        hour0to23: Int?,
    ): Boolean {
        val schedule = scheduleFor(critter, hemisphere)
        if (month1to12 != null) {
            val spec = schedule.getOrNull(month1to12 - 1).orEmpty()
            if (spec.isBlank()) return false
            return hour0to23 == null || isActiveAtHour(spec, hour0to23)
        }
        if (hour0to23 == null) return schedule.any { it.isNotBlank() }
        return schedule.any { spec -> spec.isNotBlank() && isActiveAtHour(spec, hour0to23) }
    }

    fun isLeavingNextMonth(
        critter: Critter,
        hemisphere: Hemisphere,
        currentMonth1to12: Int,
    ): Boolean {
        val nextMonth = if (currentMonth1to12 == 12) 1 else currentMonth1to12 + 1
        return isActiveInMonth(critter, hemisphere, currentMonth1to12) &&
            !isActiveInMonth(critter, hemisphere, nextMonth)
    }

    fun isNewThisMonth(
        critter: Critter,
        hemisphere: Hemisphere,
        currentMonth1to12: Int,
    ): Boolean {
        val prevMonth = if (currentMonth1to12 == 1) 12 else currentMonth1to12 - 1
        return isActiveInMonth(critter, hemisphere, currentMonth1to12) &&
            !isActiveInMonth(critter, hemisphere, prevMonth)
    }

    fun parseHourRanges(timeSpec: String): List<IntRange> {
        val trimmed = timeSpec.trim()
        if (trimmed.isEmpty()) return emptyList()
        if (isAllDay(trimmed)) return listOf(0..23)
        val ranges = mutableListOf<IntRange>()
        for (segment in trimmed.split("、", ",")) {
            val match = RANGE_REGEX.find(segment.trim()) ?: continue
            val start = match.groupValues[1].toInt()
            val end = match.groupValues[2].toInt()
            when {
                start == end -> ranges += 0..23
                start < end -> ranges += start until end
                else -> {
                    ranges += start..23
                    if (end > 0) ranges += 0 until end
                }
            }
        }
        return ranges
    }
}

object CritterFilter {
    fun filter(
        critters: List<Critter>,
        donatedIds: Set<String>,
        hemisphere: Hemisphere,
        kind: CritterKindFilter = CritterKindFilter.All,
        month1to12: Int? = null,
        hour0to23: Int? = null,
        status: DonationFilter = DonationFilter.All,
        query: String = "",
        scientificNames: ScientificNameTable = ScientificNameTable(),
        leavingSoonOnly: Boolean = false,
        referenceMonth1to12: Int = month1to12 ?: 1,
    ): List<Critter> {
        val needle = query.trim().lowercase(Locale.ROOT)
        return critters.filter { critter ->
            if (kind.wire != null && critter.kind != kind.wire) return@filter false
            if (!CritterSchedule.isActive(critter, hemisphere, month1to12, hour0to23)) {
                return@filter false
            }
            if (leavingSoonOnly && !CritterSchedule.isLeavingNextMonth(critter, hemisphere, referenceMonth1to12)) {
                return@filter false
            }
            val isDonated = critter.id in donatedIds
            when (status) {
                DonationFilter.All -> Unit
                DonationFilter.Donated -> if (!isDonated) return@filter false
                DonationFilter.Missing -> if (isDonated) return@filter false
            }
            if (needle.isNotEmpty()) {
                val scientific = scientificNames.forCritter(critter.kind, critter.num)
                val haystacks = listOfNotNull(
                    critter.name,
                    critter.nameEn,
                    critter.place,
                    critter.shadow,
                    scientific,
                )
                if (haystacks.none { it.lowercase(Locale.ROOT).contains(needle) }) return@filter false
            }
            true
        }
    }
}

object FossilFilter {
    fun filter(
        fossils: List<Fossil>,
        donatedIds: Set<String>,
        status: DonationFilter = DonationFilter.All,
        sort: FossilSort = FossilSort.Number,
        query: String = "",
    ): List<Fossil> {
        val needle = query.trim().lowercase(Locale.ROOT)
        val filtered = fossils.filter { fossil ->
            val isDonated = fossil.id in donatedIds
            when (status) {
                DonationFilter.All -> Unit
                DonationFilter.Donated -> if (!isDonated) return@filter false
                DonationFilter.Missing -> if (isDonated) return@filter false
            }
            if (needle.isNotEmpty()) {
                val haystacks = listOfNotNull(fossil.name, fossil.nameEn, fossil.group)
                if (haystacks.none { it.lowercase(Locale.ROOT).contains(needle) }) return@filter false
            }
            true
        }
        return when (sort) {
            FossilSort.Number -> filtered
            FossilSort.SellDesc -> filtered.sortedWith(
                compareByDescending<Fossil> { it.sell }.thenBy { it.num ?: Int.MAX_VALUE },
            )
            FossilSort.SellAsc -> filtered.sortedWith(
                compareBy<Fossil> { it.sell }.thenBy { it.num ?: Int.MAX_VALUE },
            )
        }
    }
}
