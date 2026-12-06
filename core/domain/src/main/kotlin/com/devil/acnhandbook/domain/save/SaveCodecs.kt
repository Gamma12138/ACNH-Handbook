package com.devil.acnhandbook.domain.save

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.Serializable

/**
 * Museum backup protocol. Version 3 is current; version 1 (critters only, flat list) and version 2
 * (critters plus artworks) are migrated on import, matching the web handbook.
 */
object MuseumSaveCodec {
    fun parse(text: String, known: KnownIds): MuseumSave {
        val root = parseObject(text, MUSEUM_MESSAGE)
        val hemisphere = hemisphereOf(root)
        return when (val version = root.int("version")) {
            1 -> migrateV1(root, hemisphere, known)
            2 -> migrateV2(root, hemisphere, known)
            3 -> current(root, hemisphere, known)
            null -> throw SaveFormatException(MUSEUM_MESSAGE)
            else -> throw SaveFormatException("不支持的博物馆存档版本：$version")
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
        val donated = root["donated"] ?: throw SaveFormatException(MUSEUM_MESSAGE)
        return MuseumSave(
            hemisphere = hemisphere,
            critters = validate(asStringList(donated), known.critters, "生物"),
        )
    }

    private fun migrateV2(root: JsonObject, hemisphere: Hemisphere, known: KnownIds): MuseumSave {
        val donated = root["donated"] as? JsonObject ?: throw SaveFormatException(MUSEUM_MESSAGE)
        return MuseumSave(
            hemisphere = hemisphere,
            critters = validate(asStringList(donated.required("critters")), known.critters, "生物"),
            artworks = validate(asStringList(donated.required("artworks")), known.artworks, "艺术品"),
        )
    }

    private fun current(root: JsonObject, hemisphere: Hemisphere, known: KnownIds): MuseumSave {
        val donated = root["donated"] as? JsonObject ?: throw SaveFormatException(MUSEUM_MESSAGE)
        return MuseumSave(
            hemisphere = hemisphere,
            critters = validate(asStringList(donated.required("critters")), known.critters, "生物"),
            artworks = validate(asStringList(donated.required("artworks")), known.artworks, "艺术品"),
            fossils = validate(asStringList(donated.required("fossils")), known.fossils, "化石"),
        )
    }
}

/** K.K. records backup, version 1. */
object MusicSaveCodec {
    fun parse(text: String, known: KnownIds): MusicSave {
        val root = parseObject(text, "无法识别这份 K.K. 唱片存档。")
        when (val version = root.int("version")) {
            null -> throw SaveFormatException("无法识别这份 K.K. 唱片存档。")
            MusicSave.VERSION -> Unit
            else -> throw SaveFormatException("不支持的唱片存档版本：$version")
        }
        val owned = root["owned"] ?: throw SaveFormatException("无法识别这份 K.K. 唱片存档。")
        return MusicSave(owned = validate(asStringList(owned), known.songs, "唱片"))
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
        val root = parseObject(text, "无法识别这份岛民存档的版本。")
        when (val version = root.int("version")) {
            null -> throw SaveFormatException("无法识别这份岛民存档的版本。")
            IslandersSave.VERSION -> Unit
            else -> throw SaveFormatException("不支持的岛民存档版本：$version")
        }
        return IslandersSave(
            met = parseTrack(root["met"], "相遇", known),
            photos = parseTrack(root["photos"], "照片", known),
        )
    }

    fun encode(save: IslandersSave): String = SOURCE_JSON.encodeToString(
        IslandersDto.serializer(),
        IslandersDto(
            version = IslandersSave.VERSION,
            met = save.met.mapKeys { it.key.wire },
            photos = save.photos.mapKeys { it.key.wire },
        ),
    )

    fun empty(): String = encode(IslandersSave.empty())

    private fun parseTrack(
        element: JsonElement?,
        label: String,
        known: KnownIds,
    ): Map<IslandersGroup, List<String>> {
        val track = element as? JsonObject ?: throw SaveFormatException("备份缺少${label}记录。")
        return IslandersGroup.entries.associateWith { group ->
            val ids = track[group.wire] ?: throw SaveFormatException("备份缺少${label}记录。")
            validate(asStringList(ids), known.forGroup(group), groupLabel(group) + label)
        }
    }

    private fun groupLabel(group: IslandersGroup): String = when (group) {
        IslandersGroup.Villagers -> "岛民"
        IslandersGroup.Npcs -> "固定 NPC "
        IslandersGroup.Archive -> "历代 NPC "
    }
}

/** Player birthday backup, version 1. */
object BirthdaySaveCodec {
    fun parse(text: String): BirthdaySave {
        val root = parseObject(text, "无法识别玩家生日存档。")
        when (val version = root.int("version")) {
            null -> throw SaveFormatException("无法识别玩家生日存档。")
            BirthdaySave.VERSION -> Unit
            else -> throw SaveFormatException("不支持的玩家生日存档版本：$version")
        }
        val month = root.int("month")
        val day = root.int("day")
        if (month == null || day == null || !isValidBirthday(month, day)) {
            throw SaveFormatException("无法识别玩家生日存档。")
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
        val root = parseObject(text, FULL_BACKUP_MESSAGE)
        when (val version = root.int("version")) {
            null -> throw SaveFormatException(FULL_BACKUP_MESSAGE)
            FullBackupBundle.VERSION -> Unit
            else -> throw SaveFormatException("不支持的完整备份版本：$version")
        }
        val museumObj = root["museum"] as? JsonObject ?: throw SaveFormatException(FULL_BACKUP_MESSAGE)
        val songsObj = root["songs"] as? JsonObject ?: throw SaveFormatException(FULL_BACKUP_MESSAGE)
        val islandersObj = root["islanders"] as? JsonObject ?: throw SaveFormatException(FULL_BACKUP_MESSAGE)
        val birthdayElement = root["birthday"]
        val birthday = if (birthdayElement == null || birthdayElement.toString() == "null") {
            null
        } else {
            val obj = birthdayElement as? JsonObject ?: throw SaveFormatException(FULL_BACKUP_MESSAGE)
            BirthdaySaveCodec.parse(obj.toString())
        }
        return FullBackupBundle(
            museum = MuseumSaveCodec.parse(museumObj.toString(), known),
            songs = MusicSaveCodec.parse(songsObj.toString(), known),
            islanders = IslandersSaveCodec.parse(islandersObj.toString(), known),
            birthday = birthday,
        )
    }

    fun encode(bundle: FullBackupBundle): String = SOURCE_JSON.encodeToString(
        FullBackupDto.serializer(),
        FullBackupDto(
            version = FullBackupBundle.VERSION,
            app = FullBackupBundle.APP_ID,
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
            ),
            birthday = bundle.birthday?.let {
                BirthdayDto(version = BirthdaySave.VERSION, month = it.month, day = it.day)
            },
        ),
    )
}

private const val MUSEUM_MESSAGE = "无法识别这份博物馆存档的版本、半球或收藏记录。"
private const val FULL_BACKUP_MESSAGE = "无法识别这份完整进度备份文件的格式或版本。"

private val JSON = Json { ignoreUnknownKeys = true; explicitNulls = false }
private val SOURCE_JSON = Json { encodeDefaults = true; explicitNulls = false }

private fun parseObject(text: String, message: String): JsonObject =
    runCatching { JSON.parseToJsonElement(text) as? JsonObject }.getOrNull()
        ?: throw SaveFormatException(message)

private fun JsonObject.int(name: String): Int? =
    (this[name] as? JsonPrimitive)?.contentOrNull?.toIntOrNull()

private fun JsonObject.required(name: String): JsonElement =
    this[name] ?: throw SaveFormatException(MUSEUM_MESSAGE)

private fun hemisphereOf(root: JsonObject): Hemisphere =
    Hemisphere.fromWire((root["hemisphere"] as? JsonPrimitive)?.contentOrNull)
        ?: throw SaveFormatException(MUSEUM_MESSAGE)

private fun asStringList(element: JsonElement): List<String> =
    runCatching {
        JSON.decodeFromJsonElement(ListSerializer(String.serializer()), element)
    }.getOrElse { throw SaveFormatException("备份中的记录格式无法识别。") }

private fun validate(ids: List<String>, valid: Set<String>, label: String): List<String> {
    if (ids.any { it !in valid } || ids.distinct().size != ids.size) {
        throw SaveFormatException("无法识别备份中的${label}记录。")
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
    val birthday: BirthdayDto? = null,
)
