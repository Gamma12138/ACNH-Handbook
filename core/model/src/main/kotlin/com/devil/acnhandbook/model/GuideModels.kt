package com.devil.acnhandbook.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** One occurrence of an nth weekday rule, for example the second Saturday of January. */
@Serializable
data class NthWeekdayOccurrence(
    val month: Int,
    val weekday: Int,
    val nth: Int,
    val hemisphere: String? = null,
    val startOffsetDays: Int? = null,
    val endOffsetDays: Int? = null,
    val durationDays: Int? = null,
)

/**
 * Date rule of a festival or a shopping event. The source snapshot uses six variants
 * (`nth-weekday`, `easter`, `fixed`, `weekly-month`, `lunar`, `moved`), so the rule keeps a
 * strongly typed field set plus the nested hemisphere variants of `moved` instead of a sealed
 * hierarchy that would break when the source adds an offset.
 */
@Serializable
data class DateRule(
    val type: String,
    val occurrences: List<NthWeekdayOccurrence> = emptyList(),
    val startOffset: Int? = null,
    val endOffset: Int? = null,
    val start: List<Int>? = null,
    val end: List<Int>? = null,
    val month: Int? = null,
    val day: Int? = null,
    val weekday: Int? = null,
    val northern: DateRule? = null,
    val southern: DateRule? = null,
)

@Serializable
data class FestivalRecipe(
    val name: String,
    val baseNorth: String,
    val baseSouth: String,
    val secret: String,
    val baseReward: String,
    val secretReward: String,
    val image: String? = null,
)

@Serializable
data class FestivalRecipeGuide(
    val intro: String? = null,
    val recipes: List<FestivalRecipe> = emptyList(),
    val notes: List<String> = emptyList(),
)

@Serializable
data class Festival(
    val id: String,
    val name: String,
    val nameEn: String? = null,
    val tag: String? = null,
    val summary: String? = null,
    val dateRule: DateRule,
    val time: String? = null,
    val place: String? = null,
    val npcIds: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
    val recipeGuide: FestivalRecipeGuide? = null,
)

@Serializable
data class ShoppingEvent(
    val id: String,
    val name: String,
    val nameEn: String? = null,
    val dateRule: DateRule,
    val itemIds: List<String> = emptyList(),
)

@Serializable
data class ShoppingItem(
    val id: String,
    val name: String,
    val nameEn: String? = null,
    val type: String? = null,
)

@Serializable
data class RequestItem(
    val id: String,
    val title: String,
    val npcIds: List<String> = emptyList(),
    val trigger: String? = null,
    val reward: String? = null,
    val steps: List<String> = emptyList(),
)

@Serializable
data class RequestGroup(
    val id: String,
    val title: String,
    val eyebrow: String? = null,
    val summary: String? = null,
    val requests: List<RequestItem> = emptyList(),
)

@Serializable
data class EventGuide(
    val festivals: List<Festival> = emptyList(),
    val shoppingEvents: List<ShoppingEvent> = emptyList(),
    val shoppingItems: List<ShoppingItem> = emptyList(),
    val requestGroups: List<RequestGroup> = emptyList(),
)

@Serializable
data class NpcFlowStep(
    val id: String,
    val title: String,
    val condition: String? = null,
    val version: String? = null,
    val npcIds: List<String> = emptyList(),
)

@Serializable
data class NpcFlowPhase(
    val id: String,
    val eyebrow: String? = null,
    val title: String,
    val summary: String? = null,
    val steps: List<NpcFlowStep> = emptyList(),
)

@Serializable
data class NpcFlow(
    val phases: List<NpcFlowPhase> = emptyList(),
    val sources: JsonElement? = null,
)

@Serializable
data class VillagerFlowIntro(
    val title: String,
    val summary: String? = null,
)

@Serializable
data class VillagerFlowStep(
    val title: String,
    val detail: String? = null,
)

@Serializable
data class VillagerFlowPhase(
    val id: String,
    val number: String? = null,
    val title: String,
    val summary: String? = null,
    val steps: List<VillagerFlowStep> = emptyList(),
    val caseNote: String? = null,
)

@Serializable
data class VillagerGift(
    val label: String,
    val score: String? = null,
    val detail: String? = null,
)

@Serializable
data class VillagerStage(
    val score: String,
    val range: String,
    val title: String,
    val detail: String,
)

@Serializable
data class VillagerFlow(
    val caseVillagerId: String? = null,
    val heroVillagerIds: List<String> = emptyList(),
    val intro: VillagerFlowIntro? = null,
    val phases: List<VillagerFlowPhase> = emptyList(),
    val gifts: List<VillagerGift> = emptyList(),
    val stages: List<VillagerStage> = emptyList(),
    val dailyRoutine: List<VillagerFlowStep> = emptyList(),
    val cautions: List<String> = emptyList(),
    val sources: JsonElement? = null,
)

@Serializable
data class NpcTip(
    val title: String? = null,
    val text: String? = null,
)

@Serializable
data class NpcAccessEntry(
    val id: String? = null,
    val version: String? = null,
    val unlock: String? = null,
    val tip: NpcTip? = null,
)
