package com.devil.acnhandbook.domain.turnip

import com.devil.acnhandbook.domain.save.TurnipPattern
import com.devil.acnhandbook.domain.save.TurnipWeekSave
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class TurnipSlotForecast(
    val slotIndex: Int,
    val dayIndex: Int,
    val isAm: Boolean,
    val observedPrice: Int?,
    val minPrice: Int,
    val maxPrice: Int,
)

data class TurnipPatternForecast(
    val pattern: TurnipPattern,
    val probability: Double,
    val minPrice: Int,
    val maxPrice: Int,
)

sealed interface TurnipHeadline {
    data object Inconsistent : TurnipHeadline
    data class HighConfidence(val pattern: TurnipPattern, val percent: Int) : TurnipHeadline
    data class MostLikely(val pattern: TurnipPattern, val percent: Int) : TurnipHeadline
}

sealed interface TurnipAdvice {
    data object Inconsistent : TurnipAdvice
    data object NoData : TurnipAdvice
    data object Decreasing : TurnipAdvice
    data class LargeSpikePeak(val peakSlotIndex: Int, val potentialMax: Int) : TurnipAdvice
    data class GuaranteedAndPeak(val guaranteedMin: Int, val peakSlotIndex: Int, val potentialMax: Int) : TurnipAdvice
    data class Summary(val potentialMax: Int, val guaranteedMin: Int) : TurnipAdvice
}

data class TurnipForecastResult(
    val isConsistent: Boolean,
    val sundayBuyRange: IntRange,
    val slotForecasts: List<TurnipSlotForecast>,
    val patternForecasts: List<TurnipPatternForecast>,
    val guaranteedMinPrice: Int,
    val potentialMaxPrice: Int,
    val peakSlots: List<Int>,
    val headline: TurnipHeadline,
    val advice: TurnipAdvice,
)

/**
 * Pure local Bayesian forecaster for Animal Crossing: New Horizons turnip stalk market prices.
 * Evaluates all valid phase splits across the four weekly patterns and computes per-slot min/max
 * bounds, pattern posteriors, guaranteed minimum sell price, and peak timing.
 */
object TurnipCalculator {
    private const val MIN_BUY_PRICE = 90
    private const val MAX_BUY_PRICE = 110

    private data class CandidateHypothesis(
        val pattern: TurnipPattern,
        val weight: Double,
        val mins: IntArray,
        val maxs: IntArray,
    )

    fun forecast(save: TurnipWeekSave): TurnipForecastResult {
        val observed = List(TurnipWeekSave.SLOT_COUNT) { idx ->
            save.prices.getOrNull(idx)?.takeIf { it in 1..999 }
        }
        val invalidSundayPrice = save.sundayBuyPrice != null &&
            save.sundayBuyPrice !in MIN_BUY_PRICE..MAX_BUY_PRICE
        val buyRange = save.sundayBuyPrice?.takeIf { it in MIN_BUY_PRICE..MAX_BUY_PRICE }
            ?.let { it..it }
            ?: (MIN_BUY_PRICE..MAX_BUY_PRICE)

        val priors = patternPriors(save.previousPattern)
        val matching = mutableListOf<CandidateHypothesis>()

        if (!invalidSundayPrice) {
            for (buy in buyRange) {
                val buyWeight = 1.0 / (buyRange.last - buyRange.first + 1)
                for (hyp in enumerateHypothesesForBuy(buy, priors, buyWeight)) {
                    if (matchesObserved(hyp, observed)) {
                        matching += hyp
                    }
                }
            }
        }

        if (matching.isEmpty()) {
            val fallbackSlots = List(TurnipWeekSave.SLOT_COUNT) { idx ->
                TurnipSlotForecast(
                    slotIndex = idx,
                    dayIndex = idx / 2,
                    isAm = idx % 2 == 0,
                    observedPrice = observed[idx],
                    minPrice = observed[idx] ?: 0,
                    maxPrice = observed[idx] ?: 0,
                )
            }
            return TurnipForecastResult(
                isConsistent = false,
                sundayBuyRange = buyRange,
                slotForecasts = fallbackSlots,
                patternForecasts = TurnipPattern.entries.map {
                    TurnipPatternForecast(it, 0.0, 0, 0)
                },
                guaranteedMinPrice = 0,
                potentialMaxPrice = 0,
                peakSlots = emptyList(),
                headline = TurnipHeadline.Inconsistent,
                advice = TurnipAdvice.Inconsistent,
            )
        }

        val totalWeight = matching.sumOf { it.weight }.coerceAtLeast(1e-9)
        val slotMins = IntArray(TurnipWeekSave.SLOT_COUNT) { Int.MAX_VALUE }
        val slotMaxs = IntArray(TurnipWeekSave.SLOT_COUNT) { Int.MIN_VALUE }

        for (hyp in matching) {
            for (slot in 0 until TurnipWeekSave.SLOT_COUNT) {
                val obs = observed[slot]
                if (obs != null) {
                    slotMins[slot] = obs
                    slotMaxs[slot] = obs
                } else {
                    slotMins[slot] = min(slotMins[slot], hyp.mins[slot])
                    slotMaxs[slot] = max(slotMaxs[slot], hyp.maxs[slot])
                }
            }
        }

        val slotForecasts = List(TurnipWeekSave.SLOT_COUNT) { idx ->
            TurnipSlotForecast(
                slotIndex = idx,
                dayIndex = idx / 2,
                isAm = idx % 2 == 0,
                observedPrice = observed[idx],
                minPrice = slotMins[idx],
                maxPrice = slotMaxs[idx],
            )
        }

        val patternForecasts = TurnipPattern.entries.map { pattern ->
            val group = matching.filter { it.pattern == pattern }
            if (group.isEmpty()) {
                TurnipPatternForecast(pattern, 0.0, 0, 0)
            } else {
                val prob = group.sumOf { it.weight } / totalWeight
                val patMin = group.minOf { hyp ->
                    (0 until TurnipWeekSave.SLOT_COUNT).maxOf { slot ->
                        observed[slot] ?: hyp.mins[slot]
                    }
                }
                val patMax = group.maxOf { hyp ->
                    (0 until TurnipWeekSave.SLOT_COUNT).maxOf { slot ->
                        observed[slot] ?: hyp.maxs[slot]
                    }
                }
                TurnipPatternForecast(pattern, prob, patMin, patMax)
            }
        }.sortedByDescending { it.probability }

        val guaranteedMin = matching.minOf { hyp ->
            (0 until TurnipWeekSave.SLOT_COUNT).maxOf { slot ->
                observed[slot] ?: hyp.mins[slot]
            }
        }
        val potentialMax = slotMaxs.max()
        val futurePeakSlots = slotForecasts
            .filter { it.observedPrice == null && it.maxPrice == potentialMax && potentialMax > 0 }
            .map { it.slotIndex }

        val topPattern = patternForecasts.first()
        val topPercent = (topPattern.probability * 100).roundToInt()
        val headline = if (topPattern.probability >= 0.85) {
            TurnipHeadline.HighConfidence(topPattern.pattern, topPercent)
        } else {
            TurnipHeadline.MostLikely(topPattern.pattern, topPercent)
        }
        val advice = buildAdvice(
            top = topPattern,
            guaranteedMin = guaranteedMin,
            potentialMax = potentialMax,
            futurePeakSlots = futurePeakSlots,
            observedCount = observed.count { it != null },
        )

        return TurnipForecastResult(
            isConsistent = true,
            sundayBuyRange = buyRange,
            slotForecasts = slotForecasts,
            patternForecasts = patternForecasts,
            guaranteedMinPrice = guaranteedMin,
            potentialMaxPrice = potentialMax,
            peakSlots = futurePeakSlots,
            headline = headline,
            advice = advice,
        )
    }

    private fun buildAdvice(
        top: TurnipPatternForecast,
        guaranteedMin: Int,
        potentialMax: Int,
        futurePeakSlots: List<Int>,
        observedCount: Int,
    ): TurnipAdvice {
        if (observedCount == 0) return TurnipAdvice.NoData
        val peakSlot = futurePeakSlots.firstOrNull()
        return when {
            top.pattern == TurnipPattern.Decreasing && top.probability >= 0.85 ->
                TurnipAdvice.Decreasing
            top.pattern == TurnipPattern.LargeSpike && peakSlot != null ->
                TurnipAdvice.LargeSpikePeak(peakSlot, potentialMax)
            peakSlot != null ->
                TurnipAdvice.GuaranteedAndPeak(guaranteedMin, peakSlot, potentialMax)
            else ->
                TurnipAdvice.Summary(potentialMax, guaranteedMin)
        }
    }

    private fun patternPriors(prev: TurnipPattern?): Map<TurnipPattern, Double> = when (prev) {
        TurnipPattern.Fluctuating -> mapOf(
            TurnipPattern.Fluctuating to 0.20,
            TurnipPattern.LargeSpike to 0.30,
            TurnipPattern.Decreasing to 0.15,
            TurnipPattern.SmallSpike to 0.35,
        )
        TurnipPattern.LargeSpike -> mapOf(
            TurnipPattern.Fluctuating to 0.50,
            TurnipPattern.LargeSpike to 0.05,
            TurnipPattern.Decreasing to 0.20,
            TurnipPattern.SmallSpike to 0.25,
        )
        TurnipPattern.Decreasing -> mapOf(
            TurnipPattern.Fluctuating to 0.25,
            TurnipPattern.LargeSpike to 0.45,
            TurnipPattern.Decreasing to 0.05,
            TurnipPattern.SmallSpike to 0.25,
        )
        TurnipPattern.SmallSpike -> mapOf(
            TurnipPattern.Fluctuating to 0.45,
            TurnipPattern.LargeSpike to 0.25,
            TurnipPattern.Decreasing to 0.15,
            TurnipPattern.SmallSpike to 0.15,
        )
        null -> mapOf(
            TurnipPattern.Fluctuating to 0.346,
            TurnipPattern.LargeSpike to 0.248,
            TurnipPattern.Decreasing to 0.148,
            TurnipPattern.SmallSpike to 0.258,
        )
    }

    private fun enumerateHypothesesForBuy(
        buy: Int,
        priors: Map<TurnipPattern, Double>,
        buyWeight: Double,
    ): List<CandidateHypothesis> {
        val list = mutableListOf<CandidateHypothesis>()

        // Pattern 0: Fluctuating (5 phases: hi1, dec1, hi2, dec2, hi3 summing to 12, with dec=5, hi=7)
        val fluctSplits = mutableListOf<IntArray>()
        for (dec1 in 2..3) {
            val dec2 = 5 - dec1
            for (hi1 in 0..6) {
                val remainHi = 7 - hi1
                for (hi3 in 0 until remainHi) {
                    val hi2 = remainHi - hi3
                    fluctSplits += intArrayOf(hi1, dec1, hi2, dec2, hi3)
                }
            }
        }
        val fluctSplitWeight = (priors.getValue(TurnipPattern.Fluctuating) * buyWeight) / fluctSplits.size
        for (s in fluctSplits) {
            val (mins, maxs) = buildFluctuatingBounds(buy, s[0], s[1], s[2], s[3], s[4])
            list += CandidateHypothesis(TurnipPattern.Fluctuating, fluctSplitWeight, mins, maxs)
        }

        // Pattern 1: Large Spike (peakStart in 1..7)
        val largeWeight = (priors.getValue(TurnipPattern.LargeSpike) * buyWeight) / 7.0
        for (peakStart in 1..7) {
            val (mins, maxs) = buildLargeSpikeBounds(buy, peakStart)
            list += CandidateHypothesis(TurnipPattern.LargeSpike, largeWeight, mins, maxs)
        }

        // Pattern 2: Decreasing
        val decWeight = priors.getValue(TurnipPattern.Decreasing) * buyWeight
        val (dMins, dMaxs) = buildDecreasingBounds(buy)
        list += CandidateHypothesis(TurnipPattern.Decreasing, decWeight, dMins, dMaxs)

        // Pattern 3: Small Spike (peakStart in 0..7)
        val smallWeight = (priors.getValue(TurnipPattern.SmallSpike) * buyWeight) / 8.0
        for (peakStart in 0..7) {
            val (mins, maxs) = buildSmallSpikeBounds(buy, peakStart)
            list += CandidateHypothesis(TurnipPattern.SmallSpike, smallWeight, mins, maxs)
        }

        return list
    }

    private fun buildFluctuatingBounds(
        buy: Int,
        hi1: Int,
        dec1: Int,
        hi2: Int,
        dec2: Int,
        hi3: Int,
    ): Pair<IntArray, IntArray> {
        val mins = IntArray(12)
        val maxs = IntArray(12)
        var idx = 0
        repeat(hi1) {
            mins[idx] = priceMin(0.90, buy); maxs[idx] = priceMax(1.40, buy); idx++
        }
        var decMin = 0.60
        var decMax = 0.80
        repeat(dec1) {
            mins[idx] = priceMin(decMin, buy); maxs[idx] = priceMax(decMax, buy); idx++
            decMin -= 0.10; decMax -= 0.04
        }
        repeat(hi2) {
            mins[idx] = priceMin(0.90, buy); maxs[idx] = priceMax(1.40, buy); idx++
        }
        decMin = 0.60
        decMax = 0.80
        repeat(dec2) {
            mins[idx] = priceMin(decMin, buy); maxs[idx] = priceMax(decMax, buy); idx++
            decMin -= 0.10; decMax -= 0.04
        }
        repeat(hi3) {
            mins[idx] = priceMin(0.90, buy); maxs[idx] = priceMax(1.40, buy); idx++
        }
        return mins to maxs
    }

    private fun buildLargeSpikeBounds(buy: Int, peakStart: Int): Pair<IntArray, IntArray> {
        val mins = IntArray(12)
        val maxs = IntArray(12)
        var rateMin = 0.85
        var rateMax = 0.90
        for (i in 0 until peakStart) {
            mins[i] = priceMin(rateMin, buy)
            maxs[i] = priceMax(rateMax, buy)
            rateMin -= 0.05
            rateMax -= 0.03
        }
        mins[peakStart] = priceMin(0.90, buy); maxs[peakStart] = priceMax(1.40, buy)
        mins[peakStart + 1] = priceMin(1.40, buy); maxs[peakStart + 1] = priceMax(2.00, buy)
        mins[peakStart + 2] = priceMin(2.00, buy); maxs[peakStart + 2] = priceMax(6.00, buy)
        mins[peakStart + 3] = priceMin(1.40, buy); maxs[peakStart + 3] = priceMax(2.00, buy)
        mins[peakStart + 4] = priceMin(0.90, buy); maxs[peakStart + 4] = priceMax(1.40, buy)
        for (i in (peakStart + 5) until 12) {
            mins[i] = priceMin(0.40, buy)
            maxs[i] = priceMax(0.90, buy)
        }
        return mins to maxs
    }

    private fun buildDecreasingBounds(buy: Int): Pair<IntArray, IntArray> {
        val mins = IntArray(12)
        val maxs = IntArray(12)
        var rateMin = 0.85
        var rateMax = 0.90
        for (i in 0 until 12) {
            mins[i] = priceMin(rateMin, buy)
            maxs[i] = priceMax(rateMax, buy)
            rateMin -= 0.05
            rateMax -= 0.03
        }
        return mins to maxs
    }

    private fun buildSmallSpikeBounds(buy: Int, peakStart: Int): Pair<IntArray, IntArray> {
        val mins = IntArray(12)
        val maxs = IntArray(12)
        var rateMin = 0.40
        var rateMax = 0.90
        for (i in 0 until peakStart) {
            mins[i] = priceMin(rateMin, buy)
            maxs[i] = priceMax(rateMax, buy)
            rateMin -= 0.05
            rateMax -= 0.03
        }
        mins[peakStart] = priceMin(0.90, buy); maxs[peakStart] = priceMax(1.40, buy)
        mins[peakStart + 1] = priceMin(0.90, buy); maxs[peakStart + 1] = priceMax(1.40, buy)
        mins[peakStart + 2] = (priceMin(1.40, buy) - 1).coerceAtLeast(1)
        maxs[peakStart + 2] = (priceMax(2.00, buy) - 1).coerceAtLeast(1)
        mins[peakStart + 3] = priceMin(1.40, buy); maxs[peakStart + 3] = priceMax(2.00, buy)
        mins[peakStart + 4] = (priceMin(1.40, buy) - 1).coerceAtLeast(1)
        maxs[peakStart + 4] = (priceMax(2.00, buy) - 1).coerceAtLeast(1)

        rateMin = 0.40
        rateMax = 0.90
        for (i in (peakStart + 5) until 12) {
            mins[i] = priceMin(rateMin, buy)
            maxs[i] = priceMax(rateMax, buy)
            rateMin -= 0.05
            rateMax -= 0.03
        }
        return mins to maxs
    }

    private fun matchesObserved(hyp: CandidateHypothesis, observed: List<Int?>): Boolean {
        for (slot in 0 until TurnipWeekSave.SLOT_COUNT) {
            val obs = observed[slot] ?: continue
            if (obs < hyp.mins[slot] || obs > hyp.maxs[slot]) return false
        }
        if (hyp.pattern == TurnipPattern.Decreasing) {
            var prevObs: Int? = null
            for (slot in 0 until TurnipWeekSave.SLOT_COUNT) {
                val obs = observed[slot] ?: continue
                if (prevObs != null && obs > prevObs) return false
                prevObs = obs
            }
        }
        return true
    }

    private fun priceMin(rate: Double, buy: Int): Int = ceil(rate * buy - 1e-6).toInt().coerceAtLeast(1)
    private fun priceMax(rate: Double, buy: Int): Int = ceil(rate * buy + 1e-6).toInt().coerceAtLeast(1)
}
