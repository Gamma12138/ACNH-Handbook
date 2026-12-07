package com.devil.acnhandbook.model

import java.util.Locale
import kotlinx.serialization.Serializable

@Serializable
data class VillagerLocalization(
    val name: String,
    val catchphrase: String = "",
    val species: String = "",
    val gender: String = "",
    val personality: String = "",
    val hobby: String = "",
    val styles: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val favoriteSong: String = "",
)

@Serializable
data class NpcLocalization(
    val name: String,
    val category: String = "",
    val role: String = "",
    val location: String = "",
    val description: String = "",
    val species: String? = null,
    val currentStatus: String? = null,
    val historyRoles: List<String> = emptyList(),
)

@Serializable
data class CritterLocalization(
    val name: String,
    val nameEn: String? = null,
    val place: String? = null,
    val shadow: String? = null,
    val weather: String? = null,
    val speed: String? = null,
)

@Serializable
data class ArtworkLocalization(
    val name: String,
    val originalTitle: String = "",
    val artist: String = "",
    val forgeryClue: String? = null,
)

@Serializable
data class FossilLocalization(
    val name: String,
    val group: String = "",
)

@Serializable
data class CookingGroupsLocalization(
    val categoryLabels: Map<String, String> = emptyMap(),
    val ingredientCategoryLabels: Map<String, String> = emptyMap(),
    val atlasCategoryLabels: Map<String, String> = emptyMap(),
    val sortLabels: Map<String, String> = emptyMap(),
)

@Serializable
data class VillagerMetaLocalization(
    val statusLabels: Map<String, Map<String, String>> = emptyMap(),
    val fieldLabels: Map<String, Map<String, String>> = emptyMap(),
)

@Serializable
data class FestivalRecipeLocalization(
    val name: String,
    val baseNorth: String,
    val baseSouth: String,
    val secret: String,
    val baseReward: String,
    val secretReward: String,
)

@Serializable
data class FestivalRecipeGuideLocalization(
    val intro: String? = null,
    val recipes: List<FestivalRecipeLocalization> = emptyList(),
    val notes: List<String> = emptyList(),
)

@Serializable
data class FestivalLocalization(
    val name: String,
    val tag: String = "",
    val summary: String = "",
    val time: String = "",
    val place: String = "",
    val steps: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
    val recipeGuide: FestivalRecipeGuideLocalization? = null,
)

@Serializable
data class RequestItemLocalization(
    val title: String,
    val trigger: String = "",
    val reward: String = "",
    val steps: List<String> = emptyList(),
)

@Serializable
data class RequestGroupLocalization(
    val title: String,
    val summary: String = "",
    val requests: Map<String, RequestItemLocalization> = emptyMap(),
)

@Serializable
data class NpcFlowStepLocalization(
    val title: String,
    val condition: String = "",
)

@Serializable
data class NpcFlowPhaseLocalization(
    val title: String,
    val summary: String = "",
    val steps: Map<String, NpcFlowStepLocalization> = emptyMap(),
)

@Serializable
data class NpcFlowLocalization(
    val phases: Map<String, NpcFlowPhaseLocalization> = emptyMap(),
)

@Serializable
data class VillagerFlowPhaseLocalization(
    val title: String,
    val summary: String = "",
    val steps: List<VillagerFlowStep> = emptyList(),
    val caseNote: String = "",
)

@Serializable
data class VillagerFlowLocalization(
    val intro: VillagerFlowIntro? = null,
    val phases: Map<String, VillagerFlowPhaseLocalization> = emptyMap(),
    val stages: List<VillagerStage> = emptyList(),
    val gifts: List<VillagerGift> = emptyList(),
    val dailyRoutine: List<VillagerFlowStep> = emptyList(),
    val cautions: List<String> = emptyList(),
)

@Serializable
data class NpcAccessLocalization(
    val unlock: String = "",
    val tipTitle: String? = null,
    val tipText: String? = null,
)

/**
 * Per-locale official Nintendo entity names and curated regional editorial copy layered onto the
 * canonical base [ContentCatalog]. Entity IDs and save schemas remain completely unchanged.
 */
@Serializable
data class LocalizedCatalogOverlay(
    val locale: String,
    val villagers: Map<String, VillagerLocalization> = emptyMap(),
    val npcs: Map<String, NpcLocalization> = emptyMap(),
    val critters: Map<String, CritterLocalization> = emptyMap(),
    val artworks: Map<String, ArtworkLocalization> = emptyMap(),
    val fossils: Map<String, FossilLocalization> = emptyMap(),
    val songs: Map<String, String> = emptyMap(),
    val recipes: Map<String, String> = emptyMap(),
    val ingredients: Map<String, String> = emptyMap(),
    val flowerSpecies: Map<String, String> = emptyMap(),
    val flowerColors: Map<String, String> = emptyMap(),
    val cookingGroups: CookingGroupsLocalization = CookingGroupsLocalization(),
    val villagerMeta: VillagerMetaLocalization = VillagerMetaLocalization(),
    val festivals: Map<String, FestivalLocalization> = emptyMap(),
    val shoppingEvents: Map<String, String> = emptyMap(),
    val shoppingItems: Map<String, String> = emptyMap(),
    val requestGroups: Map<String, RequestGroupLocalization> = emptyMap(),
    val npcFlow: NpcFlowLocalization = NpcFlowLocalization(),
    val villagerFlow: VillagerFlowLocalization = VillagerFlowLocalization(),
    val npcAccess: Map<String, NpcAccessLocalization> = emptyMap(),
)

/**
 * Applies [overlay] onto this canonical [ContentCatalog], preserving every stable entity ID,
 * image asset path, English canonical key (`nameEn`, `speciesEn`, `personalityEn`, etc.), and
 * numeric rule while projecting all user-facing display fields into the target locale.
 */
fun ContentCatalog.localized(overlay: LocalizedCatalogOverlay): ContentCatalog {
    fun ingredientName(nameEn: String?, canonicalNameEn: String?, fallback: String): String {
        val primaryKey = nameEn?.trim()?.lowercase(Locale.ROOT)
        val canonicalKey = canonicalNameEn?.trim()?.lowercase(Locale.ROOT)
        return overlay.ingredients[primaryKey]
            ?: overlay.ingredients[canonicalKey]
            ?: fallback
    }

    val localizedVillagers = villagers.map { v ->
        val loc = overlay.villagers[v.id] ?: return@map v
        v.copy(
            name = loc.name.ifBlank { v.name },
            catchphraseZh = loc.catchphrase.ifBlank { v.catchphraseZh },
            species = loc.species.ifBlank { v.species },
            gender = loc.gender.ifBlank { v.gender },
            personality = loc.personality.ifBlank { v.personality },
            hobby = loc.hobby.ifBlank { v.hobby },
            styles = loc.styles.ifEmpty { v.styles },
            colors = loc.colors.ifEmpty { v.colors },
            favoriteSong = loc.favoriteSong.ifBlank { v.favoriteSong },
        )
    }

    val localizedNpcs = npcs.map { n ->
        val loc = overlay.npcs[n.id] ?: return@map n
        val localizedHistory = if (loc.historyRoles.size == n.functionalHistory.size) {
            n.functionalHistory.mapIndexed { i, h -> h.copy(role = loc.historyRoles[i]) }
        } else {
            n.functionalHistory
        }
        n.copy(
            name = loc.name.ifBlank { n.name },
            category = loc.category.ifBlank { n.category },
            role = loc.role.ifBlank { n.role },
            location = loc.location.ifBlank { n.location },
            description = loc.description.ifBlank { n.description },
            species = loc.species ?: n.species,
            currentStatus = loc.currentStatus ?: n.currentStatus,
            functionalHistory = localizedHistory,
        )
    }

    val localizedCritters = critters.map { c ->
        val loc = overlay.critters[c.id] ?: return@map c
        c.copy(
            name = loc.name.ifBlank { c.name },
            nameEn = loc.nameEn ?: c.nameEn,
            place = loc.place ?: c.place,
            shadow = loc.shadow ?: c.shadow,
            weather = loc.weather ?: c.weather,
            speed = loc.speed ?: c.speed,
        )
    }

    val localizedArtworks = artworks.map { a ->
        val loc = overlay.artworks[a.id] ?: return@map a
        a.copy(
            name = loc.name.ifBlank { a.name },
            originalTitleZh = loc.originalTitle.ifBlank { a.originalTitleZh },
            artist = loc.artist.ifBlank { a.artist },
            forgeryClue = loc.forgeryClue ?: a.forgeryClue,
        )
    }

    val localizedFossils = fossils.map { f ->
        val loc = overlay.fossils[f.id] ?: return@map f
        f.copy(
            name = loc.name.ifBlank { f.name },
            group = loc.group.ifBlank { f.group },
        )
    }

    val localizedSongs = songs.map { s ->
        val name = overlay.songs[s.id]
        if (name.isNullOrBlank()) s else s.copy(name = name)
    }

    val localizedCooking = cooking.copy(
        recipes = cooking.recipes.map { r ->
            val name = overlay.recipes[r.id]?.takeIf { it.isNotBlank() } ?: r.nameZh
            val localizedIngredients = r.ingredients.map { ri ->
                ri.copy(nameZh = ingredientName(ri.nameEn, null, ri.nameZh.orEmpty()))
            }
            r.copy(nameZh = name, ingredients = localizedIngredients)
        },
        ingredients = cooking.ingredients.map { ing ->
            ing.copy(nameZh = ingredientName(ing.nameEn, ing.canonicalNameEn, ing.nameZh))
        },
        plantIngredients = cooking.plantIngredients.map { ing ->
            ing.copy(nameZh = ingredientName(ing.nameEn, ing.canonicalNameEn, ing.nameZh))
        },
    )

    val localizedCookingGroups = cookingGroups.copy(
        categoryLabels = overlay.cookingGroups.categoryLabels.ifEmpty { cookingGroups.categoryLabels },
        ingredientCategoryLabels = overlay.cookingGroups.ingredientCategoryLabels.ifEmpty {
            cookingGroups.ingredientCategoryLabels
        },
        ingredientAtlasCategories = cookingGroups.ingredientAtlasCategories.map { cat ->
            val label = overlay.cookingGroups.atlasCategoryLabels[cat.id]
            if (label.isNullOrBlank()) cat else cat.copy(label = label)
        },
        sortLabels = overlay.cookingGroups.sortLabels.ifEmpty { cookingGroups.sortLabels },
    )

    val localizedFlowers = flowers.copy(
        colors = flowers.colors.mapValues { (key, pair) ->
            val localizedLabel = overlay.flowerColors[key]
            if (localizedLabel.isNullOrBlank() || pair.size < 2) pair else listOf(localizedLabel, pair[1])
        },
        species = flowers.species.mapValues { (id, sp) ->
            val localizedName = overlay.flowerSpecies[id]
            if (localizedName.isNullOrBlank()) sp else sp.copy(name = localizedName)
        },
    )

    val localizedVillagerMeta = villagerMeta.copy(
        statusLabels = overlay.villagerMeta.statusLabels.ifEmpty { villagerMeta.statusLabels },
        fieldLabels = overlay.villagerMeta.fieldLabels.ifEmpty { villagerMeta.fieldLabels },
    )

    val localizedEventGuide = eventGuide.copy(
        festivals = eventGuide.festivals.map { fest ->
            val loc = overlay.festivals[fest.id] ?: return@map fest
            val localizedGuide = if (fest.recipeGuide != null && loc.recipeGuide != null) {
                val baseRecipes = fest.recipeGuide.recipes
                val locRecipes = loc.recipeGuide.recipes
                val mergedRecipes = baseRecipes.mapIndexed { idx, baseR ->
                    val lr = locRecipes.getOrNull(idx) ?: return@mapIndexed baseR
                    baseR.copy(
                        name = lr.name,
                        baseNorth = lr.baseNorth,
                        baseSouth = lr.baseSouth,
                        secret = lr.secret,
                        baseReward = lr.baseReward,
                        secretReward = lr.secretReward,
                    )
                }
                fest.recipeGuide.copy(
                    intro = loc.recipeGuide.intro ?: fest.recipeGuide.intro,
                    recipes = mergedRecipes,
                    notes = loc.recipeGuide.notes.ifEmpty { fest.recipeGuide.notes },
                )
            } else {
                fest.recipeGuide
            }
            fest.copy(
                name = loc.name.ifBlank { fest.name },
                tag = loc.tag.ifBlank { fest.tag },
                summary = loc.summary.ifBlank { fest.summary },
                time = loc.time.ifBlank { fest.time },
                place = loc.place.ifBlank { fest.place },
                steps = loc.steps.ifEmpty { fest.steps },
                tips = loc.tips.ifEmpty { fest.tips },
                recipeGuide = localizedGuide,
            )
        },
        shoppingEvents = eventGuide.shoppingEvents.map { ev ->
            val name = overlay.shoppingEvents[ev.id]
            if (name.isNullOrBlank()) ev else ev.copy(name = name)
        },
        shoppingItems = eventGuide.shoppingItems.map { item ->
            val name = overlay.shoppingItems[item.id]
            if (name.isNullOrBlank()) item else item.copy(name = name)
        },
        requestGroups = eventGuide.requestGroups.map { rg ->
            val loc = overlay.requestGroups[rg.id] ?: return@map rg
            rg.copy(
                title = loc.title.ifBlank { rg.title },
                summary = loc.summary.ifBlank { rg.summary },
                requests = rg.requests.map { req ->
                    val rl = loc.requests[req.id] ?: return@map req
                    req.copy(
                        title = rl.title.ifBlank { req.title },
                        trigger = rl.trigger.ifBlank { req.trigger },
                        reward = rl.reward.ifBlank { req.reward },
                        steps = rl.steps.ifEmpty { req.steps },
                    )
                },
            )
        },
    )

    val localizedNpcFlow = npcFlow.copy(
        phases = npcFlow.phases.map { phase ->
            val pl = overlay.npcFlow.phases[phase.id] ?: return@map phase
            phase.copy(
                title = pl.title.ifBlank { phase.title },
                summary = pl.summary.ifBlank { phase.summary },
                steps = phase.steps.map { step ->
                    val sl = pl.steps[step.id] ?: return@map step
                    step.copy(
                        title = sl.title.ifBlank { step.title },
                        condition = sl.condition.ifBlank { step.condition },
                    )
                },
            )
        },
    )

    val vfLoc = overlay.villagerFlow
    val localizedVillagerFlow = villagerFlow.copy(
        intro = vfLoc.intro ?: villagerFlow.intro,
        phases = villagerFlow.phases.map { phase ->
            val pl = vfLoc.phases[phase.id] ?: return@map phase
            phase.copy(
                title = pl.title.ifBlank { phase.title },
                summary = pl.summary.ifBlank { phase.summary },
                steps = pl.steps.ifEmpty { phase.steps },
                caseNote = pl.caseNote.ifBlank { phase.caseNote },
            )
        },
        stages = vfLoc.stages.ifEmpty { villagerFlow.stages },
        gifts = vfLoc.gifts.ifEmpty { villagerFlow.gifts },
        dailyRoutine = vfLoc.dailyRoutine.ifEmpty { villagerFlow.dailyRoutine },
        cautions = vfLoc.cautions.ifEmpty { villagerFlow.cautions },
    )

    val localizedNpcAccess = npcAccess.mapValues { (id, entry) ->
        val loc = overlay.npcAccess[id] ?: return@mapValues entry
        val localizedTip = if (entry.tip != null && (loc.tipTitle != null || loc.tipText != null)) {
            entry.tip.copy(
                title = loc.tipTitle ?: entry.tip.title,
                text = loc.tipText ?: entry.tip.text,
            )
        } else {
            entry.tip
        }
        entry.copy(
            unlock = loc.unlock.ifBlank { entry.unlock },
            tip = localizedTip,
        )
    }

    return copy(
        villagers = localizedVillagers,
        npcs = localizedNpcs,
        critters = localizedCritters,
        artworks = localizedArtworks,
        fossils = localizedFossils,
        songs = localizedSongs,
        cooking = localizedCooking,
        eventGuide = localizedEventGuide,
        npcFlow = localizedNpcFlow,
        villagerFlow = localizedVillagerFlow,
        npcAccess = localizedNpcAccess,
        flowers = localizedFlowers,
        cookingGroups = localizedCookingGroups,
        villagerMeta = localizedVillagerMeta,
    )
}
