package com.devil.acnhandbook.feature.islanders

import com.devil.acnhandbook.model.Villager
import java.time.LocalDate
import kotlin.random.Random

internal enum class VillagerArrivalRoute {
    SanrioAmiibo,
    Starter,
    EarlyPlots,
    FirstCampsite,
    LaterInvite,
}

internal object VillagerFlowCasePicker {

    // Six Sanrio collaboration villagers that can only be invited via Sanrio amiibo cards.
    private val SANRIO_VILLAGER_IDS: Set<String> = setOf(
        "villager-shp14", // Étoile
        "villager-rbt20", // Toby
        "villager-elp11", // Chai
        "villager-gor11", // Rilla
        "villager-cbr18", // Marty
        "villager-der10", // Chelsea
    )

    /**
     * Picks the deterministic daily featured villager for the Friendship Flow guide.
     * Prioritizes the player's current residents when marked; otherwise picks across the full catalog.
     */
    fun pickDaily(
        allVillagers: List<Villager>,
        residentIds: Set<String>,
        today: LocalDate,
        fallbackId: String? = null,
    ): Villager? {
        if (allVillagers.isEmpty()) return null
        val residents = allVillagers.filter { it.id in residentIds }
        val pool = (if (residents.isNotEmpty()) residents else allVillagers).sortedBy { it.id }
        val seed = mixEpochDay(today.toEpochDay())
        val index = Math.floorMod(seed, pool.size.toLong()).toInt()
        return pool.getOrNull(index)
            ?: allVillagers.firstOrNull { it.id == fallbackId }
            ?: allVillagers.first()
    }

    /**
     * Picks a different random villager across the full catalog for the manual shuffle button.
     */
    fun pickNextRandom(
        allVillagers: List<Villager>,
        currentId: String?,
        random: Random = Random.Default,
    ): Villager? {
        if (allVillagers.isEmpty()) return null
        if (allVillagers.size == 1) return allVillagers.first()
        val candidates = if (currentId != null) {
            allVillagers.filter { it.id != currentId }
        } else {
            allVillagers
        }
        val pool = candidates.ifEmpty { allVillagers }
        return pool[random.nextInt(pool.size)]
    }

    fun arrivalRoute(villager: Villager): VillagerArrivalRoute {
        if (villager.id in SANRIO_VILLAGER_IDS) return VillagerArrivalRoute.SanrioAmiibo
        return when (villager.personalityEn?.trim()?.lowercase()) {
            "big sister", "sisterly", "uchi", "jock" -> VillagerArrivalRoute.Starter
            "lazy", "peppy", "normal" -> VillagerArrivalRoute.EarlyPlots
            "smug" -> VillagerArrivalRoute.FirstCampsite
            else -> VillagerArrivalRoute.LaterInvite
        }
    }

    fun formatDistinctList(items: List<String>, separator: String = "/"): String =
        items.map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(separator)

    private fun mixEpochDay(epochDay: Long): Long {
        // SplitMix64 finalizer so consecutive calendar days spread evenly across sorted villager IDs.
        var z = epochDay + 0x9E3779B97F4A7C15UL.toLong()
        z = (z xor (z ushr 30)) * 0xBF58476D1CE4E5B9UL.toLong()
        z = (z xor (z ushr 27)) * 0x94D049BB133111EBUL.toLong()
        return z xor (z ushr 31)
    }
}
