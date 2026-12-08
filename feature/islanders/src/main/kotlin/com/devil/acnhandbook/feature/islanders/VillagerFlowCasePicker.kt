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

    // Canonical IDs of ACNH festival, seasonal, tournament, and special event NPC hosts.
    private val EVENT_NPC_IDS: Set<String> = setOf(
        "npc-pyn", // Zipper (Bunny Day)
        "npc-pkn", // Jack (Halloween)
        "npc-tuk", // Franklin (Turkey Day)
        "npc-rei", // Jingle (Toy Day)
        "npc-pck", // Pavé (Festivale)
        "npc-dnk", // Cornimer (Acorn season)
        "npc-snw", // Snowboy (Winter)
        "npc-bey", // C.J. (Fishing Tourney)
        "npc-chy", // Flick (Bug-Off)
        "npc-xct", // Rover (May Day)
    )

    private const val SALT_FLOW_CASE = 0x11L
    private const val SALT_VILLAGERS_HERO = 0x22L
    private const val SALT_ACTIVE_NPC_HERO = 0x33L
    private const val SALT_ARCHIVE_NPC_HERO = 0x44L
    private const val SALT_EVENT_NPC_HERO = 0x55L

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
        val pool = if (residents.isNotEmpty()) residents else allVillagers
        return pickDailyById(pool, today, SALT_FLOW_CASE) { it.id }
            ?: allVillagers.firstOrNull { it.id == fallbackId }
            ?: allVillagers.first()
    }

    /** Daily rotation for the Villagers directory hero spotlight across all 417 villagers. */
    fun pickDailyVillagerHero(allVillagers: List<Villager>, today: LocalDate): Villager? =
        pickDailyById(allVillagers, today, SALT_VILLAGERS_HERO) { it.id }

    /** Daily rotation for the NPC directory hero spotlight across active (or archive) NPCs. */
    fun pickDailyNpcHero(
        npcs: List<com.devil.acnhandbook.model.Npc>,
        today: LocalDate,
        isArchive: Boolean,
    ): com.devil.acnhandbook.model.Npc? = pickDailyById(
        items = npcs,
        today = today,
        salt = if (isArchive) SALT_ARCHIVE_NPC_HERO else SALT_ACTIVE_NPC_HERO,
    ) { it.id }

    /** Daily rotation for the Events hero spotlight across festival and special-event NPCs. */
    fun pickDailyEventNpcHero(
        activeNpcs: List<com.devil.acnhandbook.model.Npc>,
        today: LocalDate,
    ): com.devil.acnhandbook.model.Npc? {
        val eventPool = activeNpcs.filter { it.id in EVENT_NPC_IDS }
        val pool = eventPool.ifEmpty { activeNpcs }
        return pickDailyById(pool, today, SALT_EVENT_NPC_HERO) { it.id }
    }

    private fun <T> pickDailyById(
        items: List<T>,
        today: LocalDate,
        salt: Long,
        idOf: (T) -> String,
    ): T? {
        if (items.isEmpty()) return null
        val sorted = items.sortedBy(idOf)
        val seed = mixEpochDay(today.toEpochDay() xor salt)
        val index = Math.floorMod(seed, sorted.size.toLong()).toInt()
        return sorted.getOrNull(index) ?: sorted.first()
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
