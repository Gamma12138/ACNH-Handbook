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
        assertTrue(result.headline.contains("超出"))
    }
}
