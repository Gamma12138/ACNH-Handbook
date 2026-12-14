package com.devil.acnhandbook.domain.islanders

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IslandRatingCalculatorTest {
    @Test
    fun `three star preset reaches 3 stars with 8 villagers`() {
        val result = IslandRatingCalculator.evaluate(IslandRatingCalculator.presetThreeStar(8))
        assertEquals(3, result.stars)
        assertTrue(result.developmentPoints >= 160)
        assertTrue(result.sceneryPoints >= 270)
        assertNull(result.villagerCapStar)
        assertTrue(result.activeBlockers.isEmpty())
    }

    @Test
    fun `five star preset reaches 5 stars cleanly`() {
        val result = IslandRatingCalculator.evaluate(IslandRatingCalculator.presetFiveStar(10))
        assertEquals(5, result.stars)
        assertTrue(result.developmentPoints >= IslandRatingCalculator.FIVE_STAR_DEV_TARGET)
        assertTrue(result.sceneryPoints >= IslandRatingCalculator.FIVE_STAR_SCENERY_TARGET)
        assertEquals(0, result.devNeededForFiveStar)
        assertEquals(0, result.sceneryNeededForFiveStar)
        assertNull(result.nextStar)
        assertTrue(result.activeBlockers.isEmpty())
    }

    @Test
    fun `villager population caps rating at 1 or 2 stars regardless of points`() {
        val sixVillagers = IslandRatingCalculator.evaluate(IslandRatingCalculator.presetFiveStar(6))
        assertEquals(1, sixVillagers.stars)
        assertEquals(1, sixVillagers.villagerCapStar)

        val sevenVillagers = IslandRatingCalculator.evaluate(IslandRatingCalculator.presetFiveStar(7))
        assertEquals(2, sevenVillagers.stars)
        assertEquals(2, sevenVillagers.villagerCapStar)

        val eightVillagers = IslandRatingCalculator.evaluate(IslandRatingCalculator.presetFiveStar(8))
        assertEquals(5, eightVillagers.stars)
        assertNull(eightVillagers.villagerCapStar)
    }

    @Test
    fun `five star blockers cap a 5 star island at 4 stars`() {
        val base = IslandRatingCalculator.presetFiveStar(10)

        val dropped = IslandRatingCalculator.evaluate(base.copy(hasExcessDroppedItems = true))
        assertEquals(4, dropped.stars)
        assertEquals(listOf(IslandRatingBlocker.ExcessDroppedItems), dropped.activeBlockers)

        val tooManyTrees = IslandRatingCalculator.evaluate(base.copy(trees = 221))
        assertEquals(4, tooManyTrees.stars)
        assertEquals(listOf(IslandRatingBlocker.TooManyTrees), tooManyTrees.activeBlockers)
        assertTrue(tooManyTrees.treesCappedAt190)

        val cluttered = IslandRatingCalculator.evaluate(base.copy(hasClutteredBlock = true))
        assertEquals(4, cluttered.stars)
        assertEquals(listOf(IslandRatingBlocker.ClutteredBlock), cluttered.activeBlockers)
    }

    @Test
    fun `tree scenery points cap at 190 even below 220 overabundance limit`() {
        val at190 = IslandRatingCalculator.evaluate(
            IslandRatingInput(trees = 190, flowersAndCrops = 0, shrubs = 0, diyFurniture = 0),
        )
        val at210 = IslandRatingCalculator.evaluate(
            IslandRatingInput(trees = 210, flowersAndCrops = 0, shrubs = 0, diyFurniture = 0),
        )
        assertEquals(190, at190.sceneryPoints)
        assertFalse(at190.treesCappedAt190)
        assertEquals(190, at210.sceneryPoints)
        assertTrue(at210.treesCappedAt190)
        assertTrue(at210.activeBlockers.isEmpty())
    }

    @Test
    fun `weed bonus adds 30 development points when under 100 weeds`() {
        val clean = IslandRatingCalculator.evaluate(IslandRatingInput(under100Weeds = true))
        val weedy = IslandRatingCalculator.evaluate(IslandRatingInput(under100Weeds = false))
        assertEquals(30, clean.developmentPoints - weedy.developmentPoints)
    }

    @Test
    fun `island rating input codec round-trips and rejects malformed json`() {
        val sample = IslandRatingInput(
            villagers = 9,
            hasAbleSisters = true,
            hasUpgradedNooks = true,
            hasMuseum = true,
            bridges = 3,
            inclines = 3,
            fences = 120,
            standardFurniture = 42,
            expensiveFurniture = 6,
            diyFurniture = 18,
            trees = 85,
            flowersAndCrops = 140,
            shrubs = 25,
            under100Weeds = true,
            hasExcessDroppedItems = false,
            hasClutteredBlock = false,
        )
        val encoded = IslandRatingInputCodec.encode(sample)
        assertEquals(sample, IslandRatingInputCodec.parseOrNull(encoded))
        assertEquals(null, IslandRatingInputCodec.parseOrNull("not-json"))
        assertEquals(null, IslandRatingInputCodec.parseOrNull(""))
    }
}
