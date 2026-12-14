package com.devil.acnhandbook.domain.save

import com.devil.acnhandbook.domain.islanders.IslandRatingInput
import com.devil.acnhandbook.model.IslandOrdinance
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Museum backup protocol. Version 3 is current; version 1 (critters only, flat list) and version 2
 * (critters plus artworks) are migrated on import, matching the web handbook.
 */
object MuseumSaveCodec {
    fun parse(text: String, known: KnownIds): MuseumSave {
        val root = parseObject(text, SaveErrorCode.InvalidMuseum)
        val hemisphere = hemisphereOf(root)
        return when (val version = root.int("version")) {
            1 -> migrateV1(root, hemisphere, known)
            2 -> migrateV2(root, hemisphere, known)
            3 -> current(root, hemisphere, known)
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

    private fun migrateV1(root: JsonObject, hemisphere: Hemisphere, known: KnownIds): MuseumSave {
        val donated = root["donated"] ?: throw SaveFormatException(SaveErrorCode.InvalidMuseum)
        return MuseumSave(
            hemisphere = hemisphere,
            critters = validate(asStringList(donated), known.critters, SaveField.Critters),
        )
    }

    private fun migrateV2(root: JsonObject, hemisphere: Hemisphere, known: KnownIds): MuseumSave {
        val donated = root["donated"] as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidMuseum)
        return MuseumSave(
            hemisphere = hemisphere,
            critters = validate(asStringList(donated.required("critters")), known.critters, SaveField.Critters),
            artworks = validate(asStringList(donated.required("artworks")), known.artworks, SaveField.Artworks),
        )
    }

    private fun current(root: JsonObject, hemisphere: Hemisphere, known: KnownIds): MuseumSave {
        val donated = root["donated"] as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidMuseum)
        return MuseumSave(
            hemisphere = hemisphere,
            critters = validate(asStringList(donated.required("critters")), known.critters, SaveField.Critters),
            artworks = validate(asStringList(donated.required("artworks")), known.artworks, SaveField.Artworks),
            fossils = validate(asStringList(donated.required("fossils")), known.fossils, SaveField.Fossils),
        )
    }
}

/** K.K. records backup, version 1. */
object MusicSaveCodec {
    fun parse(text: String, known: KnownIds): MusicSave {
        val root = parseObject(text, SaveErrorCode.InvalidMusic)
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
        return MusicSave(owned = validate(asStringList(owned), known.songs, SaveField.Songs))
    }

    fun encode(save: MusicSave): String = SOURCE_JSON.encodeToString(
        MusicDto.serializer(),
        MusicDto(version = MusicSave.VERSION, owned = save.owned),
    )

    fun empty(): String = encode(MusicSave.empty())
}

/** Islanders backup, version 1: met and photo progress for villagers, NPCs and archive entries. */
object IslandersSaveCodec {
    fun parse(text: String, known: KnownIds): IslandersSave {
        val root = parseObject(text, SaveErrorCode.InvalidIslanders)
        when (val version = root.int("version")) {
            null -> throw SaveFormatException(SaveErrorCode.InvalidIslanders)
            IslandersSave.VERSION -> Unit
            else -> throw SaveFormatException(
                code = SaveErrorCode.UnsupportedIslandersVersion,
                version = version,
                message = "Unsupported islanders save version: $version",
            )
        }
        val residents = root["residents"]?.let {
            validate(asStringList(it), known.villagers, SaveField.Residents)
        }.orEmpty()
        if (residents.size > IslandersSave.MAX_RESIDENTS) {
            throw SaveFormatException(
                code = SaveErrorCode.TooManyResidents,
                message = "At most ${IslandersSave.MAX_RESIDENTS} current residents are allowed",
            )
        }
        return IslandersSave(
            met = parseTrack(root["met"], isPhotos = false, known = known),
            photos = parseTrack(root["photos"], isPhotos = true, known = known),
            residents = residents,
        )
    }

    fun encode(save: IslandersSave): String = SOURCE_JSON.encodeToString(
        IslandersDto.serializer(),
        IslandersDto(
            version = IslandersSave.VERSION,
            met = save.met.mapKeys { it.key.wire },
            photos = save.photos.mapKeys { it.key.wire },
            residents = save.residents.ifEmpty { null },
        ),
    )

    fun empty(): String = encode(IslandersSave.empty())

    private fun parseTrack(
        element: JsonElement?,
        isPhotos: Boolean,
        known: KnownIds,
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
            validate(asStringList(ids), known.forGroup(group), groupField(group, isPhotos))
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
    fun parse(text: String, known: KnownIds): CookingSave {
        val root = parseObject(text, SaveErrorCode.InvalidCooking)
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
        return CookingSave(learned = validate(asStringList(learned), known.recipes, SaveField.Recipes))
    }

    fun encode(save: CookingSave): String = SOURCE_JSON.encodeToString(
        CookingDto.serializer(),
        CookingDto(version = CookingSave.VERSION, learned = save.learned),
    )

    fun empty(): String = encode(CookingSave.empty())
}

/** Local flower breeding route step completion & notes codec, version 1. */
object FlowerProgressSaveCodec {
    fun parse(text: String): FlowerProgressSave {
        val root = parseObject(text, SaveErrorCode.InvalidFlowers)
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
    fun parse(text: String): TurnipWeekSave {
        val root = parseObject(text, SaveErrorCode.InvalidTurnips)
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
            sundayBuyPrice = dto.sundayBuyPrice?.takeIf { it in 1..999 },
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
    fun parse(text: String): BirthdaySave {
        val root = parseObject(text, SaveErrorCode.InvalidBirthday)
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
        val cooking = if (cookingElement == null || cookingElement.toString() == "null") {
            CookingSave.empty()
        } else {
            val obj = cookingElement as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            CookingSaveCodec.parse(obj.toString(), known)
        }
        val flowersElement = root["flowers"]
        val flowers = if (flowersElement == null || flowersElement.toString() == "null") {
            null
        } else {
            val obj = flowersElement as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            FlowerProgressSaveCodec.parse(obj.toString())
        }
        val turnipsElement = root["turnips"]
        val turnips = if (turnipsElement == null || turnipsElement.toString() == "null") {
            null
        } else {
            val obj = turnipsElement as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            TurnipWeekSaveCodec.parse(obj.toString())
        }
        val birthdayElement = root["birthday"]
        val birthday = if (birthdayElement == null || birthdayElement.toString() == "null") {
            null
        } else {
            val obj = birthdayElement as? JsonObject ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            BirthdaySaveCodec.parse(obj.toString())
        }
        val rating = root["islandRating"]?.let {
            val input = runCatching { JSON.decodeFromJsonElement(IslandRatingInput.serializer(), it) }
                .getOrElse { throw SaveFormatException(SaveErrorCode.InvalidFullBackup, cause = it) }
            if (input != input.clamped()) throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
            input
        }
        val score = root["friendshipMeter"]?.let {
            root.int("friendshipMeter")?.takeIf { score -> score in 0..255 }
                ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
        }
        val ordinance = root["islandOrdinance"]?.let {
            val wire = (it as? JsonPrimitive)?.contentOrNull
            IslandOrdinance.entries.firstOrNull { value -> value.wire == wire }
                ?: throw SaveFormatException(SaveErrorCode.InvalidFullBackup)
        }
        return FullBackupBundle(
            islandRating = rating,
            friendshipMeter = score,
            islandOrdinance = ordinance,
            museum = MuseumSaveCodec.parse(museumObj.toString(), known),
            songs = MusicSaveCodec.parse(songsObj.toString(), known),
            islanders = IslandersSaveCodec.parse(islandersObj.toString(), known),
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
                met = bundle.islanders.met.mapKeys { it.key.wire },
                photos = bundle.islanders.photos.mapKeys { it.key.wire },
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

private fun validate(ids: List<String>, valid: Set<String>, field: SaveField): List<String> {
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
