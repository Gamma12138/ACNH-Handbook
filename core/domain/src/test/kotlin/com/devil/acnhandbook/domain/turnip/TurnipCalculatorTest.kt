package com.devil.acnhandbook.domain.turnip

import com.devil.acnhandbook.domain.save.TurnipPattern
import com.devil.acnhandbook.domain.save.TurnipWeekSave
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TurnipCalculatorTest {

    @Test
    fun `detects large spike when observed price exceeds 200 percent of buy price`() {
        val result = TurnipCalculator.forecast(
            TurnipWeekSave(
                sundayBuyPrice = 100,
                prices = listOf(88, 84, 120, 175, 480, null, null, null, null, null, null, null),
                previousPattern = TurnipPattern.Decreasing,
            ),
        )
        assertTrue(result.isConsistent)
        assertEquals(TurnipPattern.LargeSpike, result.patternForecasts.first().pattern)
        assertEquals(1.0, result.patternForecasts.first().probability, 0.001)
        assertTrue(result.guaranteedMinPrice >= 480)
        assertEquals(480, result.slotForecasts[4].minPrice)
        assertEquals(480, result.slotForecasts[4].maxPrice)
    }

    @Test
    fun `predicts decreasing floor cleanly when prices steadily decline below fluctuating floor`() {
        // Strictly decreasing from 88 -> 84 -> 80 -> 76 -> 72 -> 68 -> 64 -> 60 keeps Decreasing viable.
        val result = TurnipCalculator.forecast(
            TurnipWeekSave(
                sundayBuyPrice = 100,
                prices = listOf(88, 84, 80, 76, 72, 68, 64, 60, null, null, null, null),
                previousPattern = TurnipPattern.Fluctuating,
            ),
        )
        assertTrue(result.isConsistent)
        assertTrue(result.patternForecasts.any { it.pattern == TurnipPattern.Decreasing && it.probability > 0.0 })
    }

    @Test
    fun `reports inconsistency for impossible price inputs`() {
        val result = TurnipCalculator.forecast(
            TurnipWeekSave(
                sundayBuyPrice = 100,
                prices = listOf(950, null, null, null, null, null, null, null, null, null, null, null),
            ),
        )
        assertFalse(result.isConsistent)
        assertEquals(TurnipHeadline.Inconsistent, result.headline)
        assertEquals(TurnipAdvice.Inconsistent, result.advice)
    }

    @Test
    fun `rejects out of range sunday buy prices`() {
        val tooLow = TurnipCalculator.forecast(TurnipWeekSave(sundayBuyPrice = 89))
        val tooHigh = TurnipCalculator.forecast(TurnipWeekSave(sundayBuyPrice = 111))
        assertFalse(tooLow.isConsistent)
        assertFalse(tooHigh.isConsistent)
    }

    @Test
    fun `accepts small spike minus-one edge price at peakStart plus 2 and plus 4`() {
        // For buyPrice = 100, small spike peakStart=2 -> slots 2,3 ramp; slot 4 is peakStart+2 (min ceil(1.4*100)-1 = 139);
        // slot 5 is peak (140..200); slot 6 is peakStart+4 (min 139).
        val result = TurnipCalculator.forecast(
            TurnipWeekSave(
                sundayBuyPrice = 100,
                prices = listOf(88, 84, 110, 125, 139, 170, 139, null, null, null, null, null),
                previousPattern = null,
            ),
        )
        assertTrue(result.isConsistent)
        assertTrue(result.patternForecasts.any { it.pattern == TurnipPattern.SmallSpike && it.probability > 0.0 })
    }

    @Test
    fun `supports unknown sunday buy price and detects fluctuating pattern`() {
        // High -> 2-slot decreasing phase -> High can only belong to Fluctuating.
        val unknownBuy = TurnipCalculator.forecast(
            TurnipWeekSave(
                sundayBuyPrice = null,
                prices = listOf(125, 70, 65, 130, 128, null, null, null, null, null, null, null),
            ),
        )
        assertTrue(unknownBuy.isConsistent)
        assertEquals(TurnipPattern.Fluctuating, unknownBuy.patternForecasts.first().pattern)
    }

    @Test
    fun `exact upper bounds match 600 for buy 100 and 660 for buy 110`() {
        val at100 = TurnipCalculator.forecast(TurnipWeekSave(sundayBuyPrice = 100))
        val at110 = TurnipCalculator.forecast(TurnipWeekSave(sundayBuyPrice = 110))
        val unknown = TurnipCalculator.forecast(TurnipWeekSave(sundayBuyPrice = null))
        assertEquals(600, at100.potentialMaxPrice)
        assertEquals(660, at110.potentialMaxPrice)
        assertEquals(660, unknown.potentialMaxPrice)
    }

    @Test
    fun `rejects flat non-dropping prices in decreasing pattern`() {
        // In a decreasing week each slot drops 3%-5% of buy price, so 88 -> 88 -> 88 cannot be Decreasing.
        val result = TurnipCalculator.forecast(
            TurnipWeekSave(
                sundayBuyPrice = 100,
                prices = listOf(88, 88, 88, 88, 88, null, null, null, null, null, null, null),
            ),
        )
        assertTrue(result.patternForecasts.none { it.pattern == TurnipPattern.Decreasing && it.probability > 0.0 })
    }
}
