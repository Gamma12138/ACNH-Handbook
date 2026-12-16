package com.devil.acnhandbook.domain.save

import com.devil.acnhandbook.domain.islanders.IslandRatingInput
import com.devil.acnhandbook.model.IslandOrdinance
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Museum backup protocol. Version 3 is current; version 1 (critters only, flat list) and version 2
 * (critters plus artworks) are migrated on import, matching the web handbook.
 */
object MuseumSaveCodec {
    fun parse(text: String, known: KnownIds, lenientIds: Boolean = false): MuseumSave =
        parseObjectElement(parseObject(text, SaveErrorCode.InvalidMuseum), known, lenientIds)

    internal fun parseObjectElement(root: JsonObject, known: KnownIds, lenientIds: Boolean = false): MuseumSave {
        val hemisphere = hemisphereOf(root)
        return when (val version = root.int("version")) {
            1 -> migrateV1(root, hemisphere, known, lenientIds)
            2 -> migrateV2(root, hemisphere, known, lenientIds)
            3 -> current(root, hemisphere, known, lenientIds)
            null -> throw SaveFormatException(SaveErrorCode.InvalidMuseum)
            else -> throw SaveFormatException(
                code = SaveErrorCode.UnsupportedMuseumVersion,
                version = version,
                message = "Unsupported museum save version: $version",
            )
        }
    }

    fun encode(save: MuseumSave): String = SOURCE_JSON.encodeToString(
        MuseumV3Dto.serializer(),
        MuseumV3Dto(
            version = MuseumSave.VERSION,
            hemisphere = save.hemisphere.wire,
            donated = DonatedDto(
                critters = save.critters,
                artworks = save.artworks,
                fossils = save.fossils,
            ),
        ),
    )

    fun empty(): String = encode(MuseumSave.empty())

    private fun migrateV1(root: JsonObject, hemisphere: Hemisphere, known: KnownIds, lenientIds: Boolean): MuseumSave {
        val donated = root["donated"] ?: throw SaveFormatException(SaveErrorCode.InvalidMuseum)
        return MuseumSave(
            hemisphere = hemisphere,
            critters = validate(asStringList(donated), known.critters, SaveField.Critters, lenientIds),
        )
    }

    private fun migrateV2(root: JsonObject, hemisphere: Hemisphere, known: KnownIds, lenientIds: Boolean): MuseumSave {
        val donated = root["donated"] as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidMuseum)
        return MuseumSave(
            hemisphere = hemisphere,
            critters = validate(asStringList(donated.required("critters")), known.critters, SaveField.Critters, lenientIds),
            artworks = validate(asStringList(donated.required("artworks")), known.artworks, SaveField.Artworks, lenientIds),
        )
    }

    private fun current(root: JsonObject, hemisphere: Hemisphere, known: KnownIds, lenientIds: Boolean): MuseumSave {
        val donated = root["donated"] as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidMuseum)
        return MuseumSave(
            hemisphere = hemisphere,
            critters = validate(asStringList(donated.required("critters")), known.critters, SaveField.Critters, lenientIds),
            artworks = validate(asStringList(donated.required("artworks")), known.artworks, SaveField.Artworks, lenientIds),
            fossils = validate(asStringList(donated.required("fossils")), known.fossils, SaveField.Fossils, lenientIds),
        )
    }
}

/** K.K. records backup, version 1. */
object MusicSaveCodec {
    fun parse(text: String, known: KnownIds, lenientIds: Boolean = false): MusicSave =
        parseObjectElement(parseObject(text, SaveErrorCode.InvalidMusic), known, lenientIds)

    internal fun parseObjectElement(root: JsonObject, known: KnownIds, lenientIds: Boolean = false): MusicSave {
        when (val version = root.int("version")) {
            null -> throw SaveFormatException(SaveErrorCode.InvalidMusic)
            MusicSave.VERSION -> Unit
            else -> throw SaveFormatException(
                code = SaveErrorCode.UnsupportedMusicVersion,
                version = version,
                message = "Unsupported music save version: $version",
            )
        }
        val owned = root["owned"] ?: throw SaveFormatException(SaveErrorCode.InvalidMusic)
        return MusicSave(owned = validate(asStringList(owned), known.songs, SaveField.Songs, lenientIds))
    }

    fun encode(save: MusicSave): String = SOURCE_JSON.encodeToString(
        MusicDto.serializer(),
        MusicDto(version = MusicSave.VERSION, owned = save.owned),
    )

    fun empty(): String = encode(MusicSave.empty())
}

/** Islanders backup, version 1: met and photo progress for villagers, NPCs and archive entries. */
object IslandersSaveCodec {
    fun parse(text: String, known: KnownIds, lenientIds: Boolean = false): IslandersSave =
        parseObjectElement(parseObject(text, SaveErrorCode.InvalidIslanders), known, lenientIds)

    internal fun parseObjectElement(root: JsonObject, known: KnownIds, lenientIds: Boolean = false): IslandersSave {
        when (val version = root.int("version")) {
            null -> throw SaveFormatException(SaveErrorCode.InvalidIslanders)
            IslandersSave.VERSION -> Unit
            else -> throw SaveFormatException(
                code = SaveErrorCode.UnsupportedIslandersVersion,
                version = version,
                message = "Unsupported islanders save version: $version",
            )
        }
        val residentsElement = root["residents"]
        val residents = if (residentsElement.isPresent()) {
            validate(asStringList(residentsElement!!), known.villagers, SaveField.Residents, lenientIds)
        } else {
            emptyList()
        }
        if (residents.size > IslandersSave.MAX_RESIDENTS) {
            throw SaveFormatException(
                code = SaveErrorCode.TooManyResidents,
                message = "At most ${IslandersSave.MAX_RESIDENTS} current residents are allowed",
            )
        }
        return IslandersSave(
            met = parseTrack(root["met"], isPhotos = false, known = known, lenientIds = lenientIds),
            photos = parseTrack(root["photos"], isPhotos = true, known = known, lenientIds = lenientIds),
            residents = residents,
        )
    }

    fun encode(save: IslandersSave): String = SOURCE_JSON.encodeToString(
        IslandersDto.serializer(),
        IslandersDto(
            version = IslandersSave.VERSION,
            met = IslandersGroup.entries.associate { it.wire to save.metIds(it) },
            photos = IslandersGroup.entries.associate { it.wire to save.photoIds(it) },
            residents = save.residents.ifEmpty { null },
        ),
    )

    fun empty(): String = encode(IslandersSave.empty())

    private fun parseTrack(
        element: JsonElement?,
        isPhotos: Boolean,
        known: KnownIds,
        lenientIds: Boolean,
    ): Map<IslandersGroup, List<String>> {
        val trackField = if (isPhotos) SaveField.PhotosTrack else SaveField.MetTrack
        val track = element as? JsonObject ?: throw SaveFormatException(
            code = SaveErrorCode.MissingTrack,
            field = trackField,
        )
        return IslandersGroup.entries.associateWith { group ->
            val ids = track[group.wire] ?: throw SaveFormatException(
                code = SaveErrorCode.MissingTrack,
                field = trackField,
            )
            validate(asStringList(ids), known.forGroup(group), groupField(group, isPhotos), lenientIds)
        }
    }

    private fun groupField(group: IslandersGroup, isPhotos: Boolean): SaveField = when (group) {
        IslandersGroup.Villagers -> if (isPhotos) SaveField.VillagersPhotos else SaveField.VillagersMet
        IslandersGroup.Npcs -> if (isPhotos) SaveField.NpcsPhotos else SaveField.NpcsMet
        IslandersGroup.Archive -> if (isPhotos) SaveField.ArchivePhotos else SaveField.ArchiveMet
    }
}

/** Cooking learned recipes backup, version 1. */
object CookingSaveCodec {
    fun parse(text: String, known: KnownIds, lenientIds: Boolean = false): CookingSave =
        parseObjectElement(parseObject(text, SaveErrorCode.InvalidCooking), known, lenientIds)

    internal fun parseObjectElement(root: JsonObject, known: KnownIds, lenientIds: Boolean = false): CookingSave {
        when (val version = root.int("version")) {
            null -> throw SaveFormatException(SaveErrorCode.InvalidCooking)
            CookingSave.VERSION -> Unit
            else -> throw SaveFormatException(
                code = SaveErrorCode.UnsupportedCookingVersion,
                version = version,
                message = "Unsupported cooking save version: $version",
            )
        }
        val learned = root["learned"] ?: throw SaveFormatException(SaveErrorCode.InvalidCooking)
        return CookingSave(learned = validate(asStringList(learned), known.recipes, SaveField.Recipes, lenientIds))
    }

    fun encode(save: CookingSave): String = SOURCE_JSON.encodeToString(
        CookingDto.serializer(),
        CookingDto(version = CookingSave.VERSION, learned = save.learned),
    )

    fun empty(): String = encode(CookingSave.empty())
}

/** Local flower breeding route step completion & notes codec, version 1. */
object FlowerProgressSaveCodec {
    fun parse(text: String): FlowerProgressSave =
        parseObjectElement(parseObject(text, SaveErrorCode.InvalidFlowers))

    internal fun parseObjectElement(root: JsonObject): FlowerProgressSave {
        when (val version = root.int("version")) {
            null -> throw SaveFormatException(SaveErrorCode.InvalidFlowers)
            FlowerProgressSave.VERSION -> Unit
            else -> throw SaveFormatException(
                code = SaveErrorCode.UnsupportedFlowersVersion,
                version = version,
                message = "Unsupported flower progress version: $version",
            )
        }
        val dto = runCatching { JSON.decodeFromJsonElement(FlowerProgressDto.serializer(), root) }
            .getOrElse { throw SaveFormatException(SaveErrorCode.InvalidFlowers, cause = it) }
        val normalizedSteps = dto.completedRouteSteps.mapValues { (_, list) ->
            list.filter { it >= 1 }.distinct().sorted()
        }.filterValues { it.isNotEmpty() }
        val normalizedNotes = dto.routeNotes.mapValues { (_, note) ->
            note.trim().take(MAX_NOTE_LENGTH)
        }.filterValues { it.isNotEmpty() }
        return FlowerProgressSave(
            completedRouteSteps = normalizedSteps,
            routeNotes = normalizedNotes,
        )
    }

    fun encode(save: FlowerProgressSave): String = SOURCE_JSON.encodeToString(
        FlowerProgressDto.serializer(),
        FlowerProgressDto(
            version = FlowerProgressSave.VERSION,
            completedRouteSteps = save.completedRouteSteps,
            routeNotes = save.routeNotes,
        ),
    )

    private const val MAX_NOTE_LENGTH = 120
}

/** Weekly turnip market input codec, version 1. */
object TurnipWeekSaveCodec {
    fun parse(text: String): TurnipWeekSave =
        parseObjectElement(parseObject(text, SaveErrorCode.InvalidTurnips))

    internal fun parseObjectElement(root: JsonObject): TurnipWeekSave {
        when (val version = root.int("version")) {
            null -> throw SaveFormatException(SaveErrorCode.InvalidTurnips)
            TurnipWeekSave.VERSION -> Unit
            else -> throw SaveFormatException(
                code = SaveErrorCode.UnsupportedTurnipsVersion,
                version = version,
                message = "Unsupported turnip save version: $version",
            )
        }
        val dto = runCatching { JSON.decodeFromJsonElement(TurnipWeekDto.serializer(), root) }
            .getOrElse { throw SaveFormatException(SaveErrorCode.InvalidTurnips, cause = it) }
        val normalizedPrices = List(TurnipWeekSave.SLOT_COUNT) { idx ->
            dto.prices.getOrNull(idx)?.takeIf { it in 1..999 }
        }
        return TurnipWeekSave(
            sundayBuyPrice = dto.sundayBuyPrice?.takeIf { it in 90..110 },
            prices = normalizedPrices,
            previousPattern = TurnipPattern.fromWire(dto.previousPattern),
        )
    }

    fun encode(save: TurnipWeekSave): String = SOURCE_JSON.encodeToString(
        TurnipWeekDto.serializer(),
        TurnipWeekDto(
            version = TurnipWeekSave.VERSION,
            sundayBuyPrice = save.sundayBuyPrice,
            prices = List(TurnipWeekSave.SLOT_COUNT) { idx -> save.prices.getOrNull(idx) },
            previousPattern = save.previousPattern?.wire,
        ),
    )
}

/** Player birthday backup, version 1. */
object BirthdaySaveCodec {
    fun parse(text: String): BirthdaySave =
        parseObjectElement(parseObject(text, SaveErrorCode.InvalidBirthday))

    internal fun parseObjectElement(root: JsonObject): BirthdaySave {
        when (val version = root.int("version")) {
            null -> throw SaveFormatException(SaveErrorCode.InvalidBirthday)
            BirthdaySave.VERSION -> Unit
            else -> throw SaveFormatException(
                code = SaveErrorCode.UnsupportedBirthdayVersion,
                version = version,
                message = "Unsupported birthday save version: $version",
            )
        }
        val month = root.int("month")
        val day = root.int("day")
        if (month == null || day == null || !isValidBirthday(month, day)) {
            throw SaveFormatException(SaveErrorCode.InvalidBirthday)
        }
        return BirthdaySave(month = month, day = day)
    }

    fun encode(save: BirthdaySave): String = SOURCE_JSON.encodeToString(
        BirthdayDto.serializer(),
        BirthdayDto(version = BirthdaySave.VERSION, month = save.month, day = save.day),
    )

    fun isValidBirthday(month: Int, day: Int): Boolean {
        if (month !in 1..12) return false
        val maxDay = when (month) {
            2 -> 29
            4, 6, 9, 11 -> 30
            else -> 31
        }
        return day in 1..maxDay
    }
}

/** Combined full-island backup codec wrapping all four web-compatible module saves. */
object FullBackupCodec {
    fun parse(text: String, known: KnownIds): FullBackupBundle {
        val root = parseObject(text, SaveErrorCode.InvalidFullBackup)
        when (val version = root.int("version")) {
            null -> throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            FullBackupBundle.VERSION -> Unit
            else -> throw SaveFormatException(
                code = SaveErrorCode.UnsupportedFullBackupVersion,
                version = version,
                message = "Unsupported full backup version: $version",
            )
        }
        val museumObj = root["museum"] as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
        val songsObj = root["songs"] as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
        val islandersObj = root["islanders"] as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
        val cookingElement = root["cooking"]
        val cooking = if (!cookingElement.isPresent()) {
            CookingSave.empty()
        } else {
            val obj = cookingElement as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            CookingSaveCodec.parseObjectElement(obj, known)
        }
        val flowersElement = root["flowers"]
        val flowers = if (!flowersElement.isPresent()) {
            null
        } else {
            val obj = flowersElement as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            FlowerProgressSaveCodec.parseObjectElement(obj)
        }
        val turnipsElement = root["turnips"]
        val turnips = if (!turnipsElement.isPresent()) {
            null
        } else {
            val obj = turnipsElement as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            TurnipWeekSaveCodec.parseObjectElement(obj)
        }
        val birthdayElement = root["birthday"]
        val birthday = if (!birthdayElement.isPresent()) {
            null
        } else {
            val obj = birthdayElement as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            BirthdaySaveCodec.parseObjectElement(obj)
        }
        val ratingElement = root["islandRating"]
        val rating = if (!ratingElement.isPresent()) {
            null
        } else {
            val input = runCatching { JSON.decodeFromJsonElement(IslandRatingInput.serializer(), ratingElement!!) }
                .getOrElse { throw SaveFormatException(SaveErrorCode.InvalidFullBackup, cause = it) }
            if (input != input.clamped()) throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            input
        }
        val scoreElement = root["friendshipMeter"]
        val score = if (!scoreElement.isPresent()) {
            null
        } else {
            root.int("friendshipMeter")?.takeIf { value -> value in 0..255 }
                ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
        }
        val ordinanceElement = root["islandOrdinance"]
        val ordinance = if (!ordinanceElement.isPresent()) {
            null
        } else {
            val wire = (ordinanceElement as? JsonPrimitive)?.contentOrNull
            IslandOrdinance.entries.firstOrNull { value -> value.wire == wire }
                ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
        }
        return FullBackupBundle(
            islandRating = rating,
            friendshipMeter = score,
            islandOrdinance = ordinance,
            museum = MuseumSaveCodec.parseObjectElement(museumObj, known),
            songs = MusicSaveCodec.parseObjectElement(songsObj, known),
            islanders = IslandersSaveCodec.parseObjectElement(islandersObj, known),
            cooking = cooking,
            flowers = flowers,
            turnips = turnips,
            birthday = birthday,
        )
    }

    fun encode(bundle: FullBackupBundle): String = SOURCE_JSON.encodeToString(
        FullBackupDto.serializer(),
        FullBackupDto(
            version = FullBackupBundle.VERSION,
            app = FullBackupBundle.APP_ID,
            islandRating = bundle.islandRating,
            friendshipMeter = bundle.friendshipMeter,
            islandOrdinance = bundle.islandOrdinance?.wire,
            museum = MuseumV3Dto(
                version = MuseumSave.VERSION,
                hemisphere = bundle.museum.hemisphere.wire,
                donated = DonatedDto(
                    critters = bundle.museum.critters,
                    artworks = bundle.museum.artworks,
                    fossils = bundle.museum.fossils,
                ),
            ),
            songs = MusicDto(
                version = MusicSave.VERSION,
                owned = bundle.songs.owned,
            ),
            islanders = IslandersDto(
                version = IslandersSave.VERSION,
                met = IslandersGroup.entries.associate { it.wire to bundle.islanders.metIds(it) },
                photos = IslandersGroup.entries.associate { it.wire to bundle.islanders.photoIds(it) },
                residents = bundle.islanders.residents.ifEmpty { null },
            ),
            cooking = CookingDto(
                version = CookingSave.VERSION,
                learned = bundle.cooking.learned,
            ),
            flowers = bundle.flowers?.takeIf {
                it.completedRouteSteps.isNotEmpty() || it.routeNotes.isNotEmpty()
            }?.let {
                FlowerProgressDto(
                    version = FlowerProgressSave.VERSION,
                    completedRouteSteps = it.completedRouteSteps,
                    routeNotes = it.routeNotes,
                )
            },
            turnips = bundle.turnips?.takeIf {
                it.sundayBuyPrice != null || it.prices.any { p -> p != null } || it.previousPattern != null
            }?.let {
                TurnipWeekDto(
                    version = TurnipWeekSave.VERSION,
                    sundayBuyPrice = it.sundayBuyPrice,
                    prices = it.prices,
                    previousPattern = it.previousPattern?.wire,
                )
            },
            birthday = bundle.birthday?.let {
                BirthdayDto(version = BirthdaySave.VERSION, month = it.month, day = it.day)
            },
        ),
    )
}

private val JSON = Json { ignoreUnknownKeys = true; explicitNulls = false }
private val SOURCE_JSON = Json { encodeDefaults = true; explicitNulls = false }

private fun parseObject(text: String, code: SaveErrorCode): JsonObject =
    runCatching { JSON.parseToJsonElement(text.removePrefix("\uFEFF")) as? JsonObject }.getOrNull()
        ?: throw SaveFormatException(code)

private fun JsonObject.int(name: String): Int? =
    (this[name] as? JsonPrimitive)?.contentOrNull?.toIntOrNull()

private fun JsonObject.required(name: String): JsonElement =
    this[name] ?: throw SaveFormatException(SaveErrorCode.InvalidMuseum)

private fun hemisphereOf(root: JsonObject): Hemisphere =
    Hemisphere.fromWire((root["hemisphere"] as? JsonPrimitive)?.contentOrNull)
        ?: throw SaveFormatException(SaveErrorCode.InvalidMuseum)

private fun asStringList(element: JsonElement): List<String> =
    runCatching {
        JSON.decodeFromJsonElement(ListSerializer(String.serializer()), element)
    }.getOrElse { throw SaveFormatException(SaveErrorCode.InvalidRecordList, cause = it) }

private fun JsonElement?.isPresent(): Boolean = this != null && this !is JsonNull

private fun validate(
    ids: List<String>,
    valid: Set<String>,
    field: SaveField,
    lenientIds: Boolean = false,
): List<String> {
    if (lenientIds) {
        return ids.filter { it in valid }.distinct()
    }
    if (ids.any { it !in valid } || ids.distinct().size != ids.size) {
        throw SaveFormatException(
            code = SaveErrorCode.InvalidIds,
            field = field,
            message = "Invalid ids in ${field.name}",
        )
    }
    return ids
}

private fun KnownIds.forGroup(group: IslandersGroup): Set<String> = when (group) {
    IslandersGroup.Villagers -> villagers
    IslandersGroup.Npcs -> npcs
    IslandersGroup.Archive -> archiveNpcs
}

@Serializable
private data class MuseumV3Dto(
    val version: Int,
    val hemisphere: String,
    val donated: DonatedDto,
)

@Serializable
private data class DonatedDto(
    val critters: List<String>,
    val artworks: List<String>,
    val fossils: List<String>,
)

@Serializable
private data class MusicDto(val version: Int, val owned: List<String>)

@Serializable
private data class IslandersDto(
    val version: Int,
    val met: Map<String, List<String>>,
    val photos: Map<String, List<String>>,
    val residents: List<String>? = null,
)

@Serializable
private data class CookingDto(val version: Int, val learned: List<String>)

@Serializable
private data class FlowerProgressDto(
    val version: Int,
    val completedRouteSteps: Map<String, List<Int>> = emptyMap(),
    val routeNotes: Map<String, String> = emptyMap(),
)

@Serializable
private data class TurnipWeekDto(
    val version: Int,
    val sundayBuyPrice: Int? = null,
    val prices: List<Int?> = emptyList(),
    val previousPattern: String? = null,
)

@Serializable
private data class BirthdayDto(val version: Int, val month: Int, val day: Int)

@Serializable
private data class FullBackupDto(
    val version: Int,
    val app: String,
    val museum: MuseumV3Dto,
    val songs: MusicDto,
    val islanders: IslandersDto,
    val cooking: CookingDto? = null,
    val flowers: FlowerProgressDto? = null,
    val turnips: TurnipWeekDto? = null,
    val birthday: BirthdayDto? = null,
    val islandRating: IslandRatingInput? = null,
    val friendshipMeter: Int? = null,
    val islandOrdinance: String? = null,
)
