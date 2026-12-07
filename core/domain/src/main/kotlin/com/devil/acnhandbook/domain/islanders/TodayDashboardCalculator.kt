package com.devil.acnhandbook.domain.islanders

import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.museum.CritterSchedule
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.EventGuide
import com.devil.acnhandbook.model.Festival
import com.devil.acnhandbook.model.ScientificNameTable
import com.devil.acnhandbook.model.ShoppingEvent
import com.devil.acnhandbook.model.Villager
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class TodayBirthdayHighlight(
    val id: String,
    val title: String,
    val iconAsset: String?,
    val month: Int,
    val day: Int,
    val daysUntil: Int,
    val isPlayer: Boolean,
    val isResident: Boolean,
    val villager: Villager? = null,
)

data class ResidentGiftGuide(
    val villager: Villager,
    val colorsSummary: String,
    val stylesSummary: String,
    val safeGiftHint: String,
)

data class UrgentCritterItem(
    val critter: Critter,
    val kindLabel: String,
    val scientificName: String?,
    val monthSchedule: String,
    val leavingSoon: Boolean,
)

data class TodayDashboardData(
    val residentVillagers: List<Villager>,
    val birthdayHighlights: List<TodayBirthdayHighlight>,
    val residentGiftGuides: List<ResidentGiftGuide>,
    val urgentCritters: List<UrgentCritterItem>,
    val urgentLeavingSoonCount: Int,
    val urgentCatchableNowCount: Int,
    val liveFestivals: List<Festival>,
    val liveShoppingEvents: List<ShoppingEvent>,
)

/**
 * Pure domain aggregator for the "Today on Island" dashboard and Glance app widget summary.
 */
object TodayDashboardCalculator {

    private const val UPCOMING_BIRTHDAY_WINDOW_DAYS = 14

    fun compute(
        today: LocalDate,
        currentHour: Int,
        hemisphere: Hemisphere,
        residentIds: List<String>,
        playerBirthday: BirthdaySave?,
        donatedCritterIds: Set<String>,
        villagers: List<Villager>,
        critters: List<Critter>,
        eventGuide: EventGuide,
        scientificNames: ScientificNameTable = ScientificNameTable(),
    ): TodayDashboardData {
        val villagerById = villagers.associateBy { it.id }
        val residentSet = residentIds.toHashSet()
        val residentVillagers = residentIds.mapNotNull { villagerById[it] }

        val birthdays = mutableListOf<TodayBirthdayHighlight>()
        playerBirthday?.let { bday ->
            val next = BirthdayCalculator.nextBirthday(today, bday.month, bday.day)
            val daysUntil = ChronoUnit.DAYS.between(today, next).toInt()
            if (daysUntil in 0..UPCOMING_BIRTHDAY_WINDOW_DAYS) {
                birthdays += TodayBirthdayHighlight(
                    id = "player-birthday",
                    title = "你的生日",
                    iconAsset = null,
                    month = bday.month,
                    day = bday.day,
                    daysUntil = daysUntil,
                    isPlayer = true,
                    isResident = false,
                )
            }
        }
        villagers.forEach { villager ->
            val next = BirthdayCalculator.nextBirthday(today, villager.birthdayMonth, villager.birthdayDay)
            val daysUntil = ChronoUnit.DAYS.between(today, next).toInt()
            val isResident = villager.id in residentSet
            val maxDays = if (isResident) 30 else UPCOMING_BIRTHDAY_WINDOW_DAYS
            if (daysUntil in 0..maxDays) {
                birthdays += TodayBirthdayHighlight(
                    id = villager.id,
                    title = villager.name,
                    iconAsset = villager.icon,
                    month = villager.birthdayMonth,
                    day = villager.birthdayDay,
                    daysUntil = daysUntil,
                    isPlayer = false,
                    isResident = isResident,
                    villager = villager,
                )
            }
        }
        val sortedBirthdays = birthdays.sortedWith(
            compareBy<TodayBirthdayHighlight> { it.daysUntil }
                .thenByDescending { it.isPlayer }
                .thenByDescending { it.isResident }
                .thenBy { it.title },
        )

        val giftGuides = residentVillagers.map { villager ->
            val colors = villager.colors.ifEmpty { villager.colorsEn }.joinToString(" / ").ifEmpty { "不限颜色" }
            val styles = villager.styles.ifEmpty { villager.stylesEn }.joinToString(" / ").ifEmpty { "不限风格" }
            ResidentGiftGuide(
                villager = villager,
                colorsSummary = colors,
                stylesSummary = styles,
                safeGiftHint = "非特产水果、大化石或铁壁挂灯，稳涨好感不改家中陈设",
            )
        }

        val currentMonth = today.monthValue
        val missingActiveNow = critters.filter { critter ->
            critter.id !in donatedCritterIds &&
                CritterSchedule.isActive(critter, hemisphere, currentMonth, currentHour)
        }
        val leavingSoonItems = missingActiveNow.mapNotNull { critter ->
            val leaving = CritterSchedule.isLeavingNextMonth(critter, hemisphere, currentMonth)
            val kindLabel = when (critter.kind) {
                "fish" -> "鱼类"
                "bug" -> "昆虫"
                "sea" -> "海洋"
                else -> critter.kind
            }
            val spec = CritterSchedule.scheduleFor(critter, hemisphere).getOrNull(currentMonth - 1).orEmpty()
            UrgentCritterItem(
                critter = critter,
                kindLabel = kindLabel,
                scientificName = scientificNames.forCritter(critter.kind, critter.num),
                monthSchedule = spec,
                leavingSoon = leaving,
            )
        }.sortedWith(
            compareByDescending<UrgentCritterItem> { it.leavingSoon }
                .thenByDescending { it.critter.sell }
                .thenBy { it.critter.name },
        )

        val year = today.year
        val liveFestivals = eventGuide.festivals.filter { festival ->
            val resolved = EventCalendar.resolveFestival(festival, year)
            val ranges = if (hemisphere == Hemisphere.North) resolved.northern else resolved.southern
            EventCalendar.statusOf(ranges, today, year) == EventStatus.Live
        }
        val liveShopping = eventGuide.shoppingEvents.filter { event ->
            val resolved = EventCalendar.resolveShopping(event, year)
            val ranges = if (hemisphere == Hemisphere.North) resolved.northern else resolved.southern
            EventCalendar.statusOf(ranges, today, year) == EventStatus.Live
        }

        return TodayDashboardData(
            residentVillagers = residentVillagers,
            birthdayHighlights = sortedBirthdays,
            residentGiftGuides = giftGuides,
            urgentCritters = leavingSoonItems,
            urgentLeavingSoonCount = leavingSoonItems.count { it.leavingSoon },
            urgentCatchableNowCount = leavingSoonItems.size,
            liveFestivals = liveFestivals,
            liveShoppingEvents = liveShopping,
        )
    }
}
