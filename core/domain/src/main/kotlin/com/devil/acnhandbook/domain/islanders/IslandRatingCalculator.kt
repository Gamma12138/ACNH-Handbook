package com.devil.acnhandbook.domain.islanders

import kotlin.math.floor
import kotlin.math.min
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Pure JVM estimator for Animal Crossing: New Horizons (Ver. 2.0) island evaluations (1★–5★),
 * using the datamined Development and Scenery point formulas, tree cap (190), population caps,
 * and 5-star hard blockers.
 */
object IslandRatingCalculator {
    const val FIVE_STAR_DEV_TARGET = 665
    const val FIVE_STAR_SCENERY_TARGET = 450
    const val TREE_POINTS_CAP = 190
    const val TREE_OVERABUNDANCE_LIMIT = 220
    const val MIN_VILLAGERS_FOR_HIGH_STARS = 8
    const val WEED_BONUS_POINTS = 30

    private val DEV_THRESHOLDS = intArrayOf(0, 80, 160, 400, FIVE_STAR_DEV_TARGET)
    private val SCENERY_THRESHOLDS = intArrayOf(0, 200, 270, 350, FIVE_STAR_SCENERY_TARGET)

    fun presetThreeStar(villagers: Int = 8): IslandRatingInput = IslandRatingInput(
        villagers = villagers.coerceIn(0, 10),
        hasMuseum = true,
        hasUpgradedNooks = false,
        hasAbleSisters = true,
        bridges = 2,
        inclines = 1,
        fences = 50,
        standardFurniture = 30,
        expensiveFurniture = 10,
        diyFurniture = 20,
        trees = 110,
        flowersAndCrops = 150,
        shrubs = 20,
        under100Weeds = true,
        hasExcessDroppedItems = false,
        hasClutteredBlock = false,
    )

    fun presetFiveStar(villagers: Int = 10): IslandRatingInput = IslandRatingInput(
        villagers = villagers.coerceIn(0, 10),
        hasMuseum = true,
        hasUpgradedNooks = true,
        hasAbleSisters = true,
        bridges = 6,
        inclines = 6,
        fences = 120,
        standardFurniture = 150,
        expensiveFurniture = 110,
        diyFurniture = 80,
        trees = 180,
        flowersAndCrops = 240,
        shrubs = 40,
        under100Weeds = true,
        hasExcessDroppedItems = false,
        hasClutteredBlock = false,
    )

    fun evaluate(raw: IslandRatingInput): IslandRatingResult {
        val input = raw.clamped()

        val buildingPoints = (if (input.hasMuseum) 15 else 0) +
            (if (input.hasUpgradedNooks) 15 else 0) +
            (if (input.hasAbleSisters) 15 else 0)
        val infraPoints = (input.bridges + input.inclines) * 15
        val villagerBonus = when {
            input.villagers >= 10 -> 30
            input.villagers == 9 -> 15
            else -> 0
        }
        val weedBonus = if (input.under100Weeds) WEED_BONUS_POINTS else 0
        val fencePoints = input.fences * 0.2
        val furnitureDevPoints = input.standardFurniture * 1.0 +
            input.expensiveFurniture * 2.0 +
            input.diyFurniture * 1.0

        val developmentPoints = floor(
            buildingPoints + infraPoints + villagerBonus + weedBonus + fencePoints + furnitureDevPoints,
        ).toInt()

        val treePoints = min(input.trees, TREE_POINTS_CAP).toDouble()
        val flowerPoints = input.flowersAndCrops * 1.0
        val shrubPoints = input.shrubs * 0.5
        val diySceneryPoints = input.diyFurniture * 0.25

        val sceneryPoints = floor(
            treePoints + flowerPoints + shrubPoints + diySceneryPoints,
        ).toInt()

        val devStar = starForScore(developmentPoints, DEV_THRESHOLDS)
        val sceneryStar = starForScore(sceneryPoints, SCENERY_THRESHOLDS)
        var stars = min(devStar, sceneryStar)

        val villagerCapStar = when {
            input.villagers <= 6 -> 1
            input.villagers == 7 -> 2
            else -> null
        }
        if (villagerCapStar != null) {
            stars = min(stars, villagerCapStar)
        }

        val blockers = buildList {
            if (input.hasExcessDroppedItems) add(IslandRatingBlocker.ExcessDroppedItems)
            if (input.trees > TREE_OVERABUNDANCE_LIMIT) add(IslandRatingBlocker.TooManyTrees)
            if (input.hasClutteredBlock) add(IslandRatingBlocker.ClutteredBlock)
        }
        if (blockers.isNotEmpty()) {
            stars = min(stars, 4)
        }

        val nextStar = if (stars < 5) stars + 1 else null
        val devNextTarget = nextStar?.let { DEV_THRESHOLDS[it - 1] } ?: FIVE_STAR_DEV_TARGET
        val sceneryNextTarget = nextStar?.let { SCENERY_THRESHOLDS[it - 1] } ?: FIVE_STAR_SCENERY_TARGET

        return IslandRatingResult(
            stars = stars,
            developmentPoints = developmentPoints,
            sceneryPoints = sceneryPoints,
            developmentStar = devStar,
            sceneryStar = sceneryStar,
            devNeededForFiveStar = (FIVE_STAR_DEV_TARGET - developmentPoints).coerceAtLeast(0),
            sceneryNeededForFiveStar = (FIVE_STAR_SCENERY_TARGET - sceneryPoints).coerceAtLeast(0),
            nextStar = nextStar,
            devNeededForNextStar = (devNextTarget - developmentPoints).coerceAtLeast(0),
            sceneryNeededForNextStar = (sceneryNextTarget - sceneryPoints).coerceAtLeast(0),
            villagerCapStar = villagerCapStar,
            activeBlockers = blockers,
            treesCappedAt190 = input.trees > TREE_POINTS_CAP,
        )
    }

    private fun starForScore(score: Int, thresholds: IntArray): Int {
        for (i in thresholds.lastIndex downTo 0) {
            if (score >= thresholds[i]) return i + 1
        }
        return 1
    }
}

@Serializable
data class IslandRatingInput(
    val villagers: Int = 8,
    val hasMuseum: Boolean = true,
    val hasUpgradedNooks: Boolean = true,
    val hasAbleSisters: Boolean = true,
    val bridges: Int = 2,
    val inclines: Int = 2,
    val fences: Int = 50,
    val standardFurniture: Int = 40,
    val expensiveFurniture: Int = 10,
    val diyFurniture: Int = 20,
    val trees: Int = 110,
    val flowersAndCrops: Int = 120,
    val shrubs: Int = 20,
    val under100Weeds: Boolean = true,
    val hasExcessDroppedItems: Boolean = false,
    val hasClutteredBlock: Boolean = false,
) {
    fun clamped(): IslandRatingInput = copy(
        villagers = villagers.coerceIn(0, 10),
        bridges = bridges.coerceIn(0, 10),
        inclines = inclines.coerceIn(0, 10),
        fences = fences.coerceIn(0, 500),
        standardFurniture = standardFurniture.coerceIn(0, 400),
        expensiveFurniture = expensiveFurniture.coerceIn(0, 300),
        diyFurniture = diyFurniture.coerceIn(0, 300),
        trees = trees.coerceIn(0, 250),
        flowersAndCrops = flowersAndCrops.coerceIn(0, 500),
        shrubs = shrubs.coerceIn(0, 200),
    )
}

object IslandRatingInputCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(input: IslandRatingInput): String =
        json.encodeToString(IslandRatingInput.serializer(), input.clamped())

    fun parseOrNull(text: String): IslandRatingInput? =
        runCatching {
            json.decodeFromString(IslandRatingInput.serializer(), text).clamped()
        }.getOrNull()
}

enum class IslandRatingBlocker {
    ExcessDroppedItems,
    TooManyTrees,
    ClutteredBlock,
}

data class IslandRatingResult(
    val stars: Int,
    val developmentPoints: Int,
    val sceneryPoints: Int,
    val developmentStar: Int,
    val sceneryStar: Int,
    val devNeededForFiveStar: Int,
    val sceneryNeededForFiveStar: Int,
    val nextStar: Int?,
    val devNeededForNextStar: Int,
    val sceneryNeededForNextStar: Int,
    val villagerCapStar: Int?,
    val activeBlockers: List<IslandRatingBlocker>,
    val treesCappedAt190: Boolean,
)
