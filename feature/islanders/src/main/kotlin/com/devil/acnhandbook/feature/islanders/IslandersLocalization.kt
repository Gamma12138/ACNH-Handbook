package com.devil.acnhandbook.feature.islanders

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.devil.acnhandbook.domain.ZodiacSign
import com.devil.acnhandbook.domain.islanders.ArchiveNpcScope
import com.devil.acnhandbook.domain.islanders.EventStatus
import com.devil.acnhandbook.domain.islanders.NpcPhotoSource
import com.devil.acnhandbook.domain.save.TurnipPattern
import com.devil.acnhandbook.domain.turnip.TurnipAdvice
import com.devil.acnhandbook.domain.turnip.TurnipHeadline
import com.devil.acnhandbook.domain.turnip.TurnipSlotForecast
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun currentUiLocale(): Locale = LocalLocale.current.platformLocale

@Composable
internal fun formatIslanderMonthShort(month1To12: Int): String {
    val months = stringArrayResource(R.array.islanders_months_short)
    return months.getOrElse(month1To12 - 1) { month1To12.toString() }
}

@Composable
internal fun formatScheduleSpec(spec: String): String {
    val trimmed = spec.trim()
    return if (
        trimmed == "全天" ||
        trimmed.equals("ALL_DAY", ignoreCase = true) ||
        trimmed.equals("All day", ignoreCase = true)
    ) {
        stringResource(R.string.islanders_schedule_all_day)
    } else {
        trimmed
    }
}

internal fun formatIslanderBells(amount: Int): String =
    NumberFormat.getIntegerInstance(Locale.US).format(amount)

@StringRes
internal fun ArchiveNpcScope.labelRes(): Int = when (this) {
    ArchiveNpcScope.All -> R.string.islanders_archive_scope_all
    ArchiveNpcScope.Cameo -> R.string.islanders_archive_scope_cameo
    ArchiveNpcScope.Absent -> R.string.islanders_archive_scope_absent
}

@StringRes
internal fun EventStatus.labelRes(): Int = when (this) {
    EventStatus.Live -> R.string.islanders_event_status_live
    EventStatus.Upcoming -> R.string.islanders_event_status_upcoming
    EventStatus.Ended -> R.string.islanders_event_status_ended
}

@StringRes
internal fun NpcPhotoSource.labelRes(): Int = when (this) {
    NpcPhotoSource.HappyHomeParadise -> R.string.islanders_npc_source_hhp
    NpcPhotoSource.BlathersRoost -> R.string.islanders_npc_source_roost
    NpcPhotoSource.NookLinkApp -> R.string.islanders_npc_source_nooklink
    NpcPhotoSource.ToyDayStockings -> R.string.islanders_npc_source_toyday
    NpcPhotoSource.MayDay -> R.string.islanders_npc_source_mayday
}

@StringRes
internal fun TurnipPattern.labelRes(): Int = when (this) {
    TurnipPattern.Fluctuating -> R.string.islanders_turnip_pattern_fluctuating
    TurnipPattern.LargeSpike -> R.string.islanders_turnip_pattern_large_spike
    TurnipPattern.Decreasing -> R.string.islanders_turnip_pattern_decreasing
    TurnipPattern.SmallSpike -> R.string.islanders_turnip_pattern_small_spike
}

@Composable
internal fun formatTurnipSlotLabel(slotIndex: Int): String {
    val days = stringArrayResource(R.array.islanders_turnip_days)
    val dayIndex = (slotIndex / 2).coerceIn(0, days.lastIndex)
    val isAm = slotIndex % 2 == 0
    return stringResource(
        if (isAm) R.string.islanders_turnip_slot_am else R.string.islanders_turnip_slot_pm,
        days[dayIndex],
    )
}

@Composable
internal fun formatTurnipSlotLabel(slot: TurnipSlotForecast): String =
    formatTurnipSlotLabel(slot.slotIndex)

@Composable
internal fun formatTurnipHeadline(headline: TurnipHeadline): String = when (headline) {
    TurnipHeadline.Inconsistent -> stringResource(R.string.islanders_turnip_headline_inconsistent)
    is TurnipHeadline.HighConfidence -> stringResource(
        R.string.islanders_turnip_headline_high,
        stringResource(headline.pattern.labelRes()),
        headline.percent,
    )
    is TurnipHeadline.MostLikely -> stringResource(
        R.string.islanders_turnip_headline_most_likely,
        stringResource(headline.pattern.labelRes()),
        headline.percent,
    )
}

@Composable
internal fun formatTurnipAdvice(advice: TurnipAdvice): String = when (advice) {
    TurnipAdvice.Inconsistent -> stringResource(R.string.islanders_turnip_advice_inconsistent)
    TurnipAdvice.NoData -> stringResource(R.string.islanders_turnip_advice_no_data)
    TurnipAdvice.Decreasing -> stringResource(R.string.islanders_turnip_advice_decreasing)
    is TurnipAdvice.LargeSpikePeak -> stringResource(
        R.string.islanders_turnip_advice_large_spike,
        formatTurnipSlotLabel(advice.peakSlotIndex),
        advice.potentialMax,
    )
    is TurnipAdvice.GuaranteedAndPeak -> stringResource(
        R.string.islanders_turnip_advice_guaranteed_peak,
        advice.guaranteedMin,
        formatTurnipSlotLabel(advice.peakSlotIndex),
        advice.potentialMax,
    )
    is TurnipAdvice.Summary -> stringResource(
        R.string.islanders_turnip_advice_summary,
        advice.potentialMax,
        advice.guaranteedMin,
    )
}

@StringRes
internal fun ZodiacSign.labelRes(): Int = when (this) {
    ZodiacSign.Aries -> R.string.zodiac_aries
    ZodiacSign.Taurus -> R.string.zodiac_taurus
    ZodiacSign.Gemini -> R.string.zodiac_gemini
    ZodiacSign.Cancer -> R.string.zodiac_cancer
    ZodiacSign.Leo -> R.string.zodiac_leo
    ZodiacSign.Virgo -> R.string.zodiac_virgo
    ZodiacSign.Libra -> R.string.zodiac_libra
    ZodiacSign.Scorpio -> R.string.zodiac_scorpio
    ZodiacSign.Sagittarius -> R.string.zodiac_sagittarius
    ZodiacSign.Capricorn -> R.string.zodiac_capricorn
    ZodiacSign.Aquarius -> R.string.zodiac_aquarius
    ZodiacSign.Pisces -> R.string.zodiac_pisces
}
