package com.devil.acnhandbook.domain.save

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private val KNOWN = KnownIds(
    villagers = setOf("villager-cat15", "villager-pig17"),
    npcs = setOf("npc-owl", "npc-bey"),
    archiveNpcs = setOf("npc-mka"),
    critters = setOf("fish-2215", "bug-1"),
    artworks = setOf("art-2"),
    fossils = setOf("fossil-4664"),
    songs = setOf("song-2405"),
    recipes = setOf("recipe-1", "recipe-2"),
)

class MuseumSaveCodecTest {
    @Test
    fun `parses the current version`() {
        val save = MuseumSaveCodec.parse(
            """{"version":3,"hemisphere":"south","donated":{"critters":["fish-2215"],"artworks":["art-2"],"fossils":["fossil-4664"]}}""",
            KNOWN,
        )
        assertEquals(Hemisphere.South, save.hemisphere)
        assertEquals(listOf("fish-2215"), save.critters)
        assertEquals(listOf("art-2"), save.artworks)
        assertEquals(listOf("fossil-4664"), save.fossils)
    }

    @Test
    fun `migrates version 1 critter lists`() {
        val save = MuseumSaveCodec.parse(
            """{"version":1,"hemisphere":"north","donated":["fish-2215","bug-1"]}""",
            KNOWN,
        )
        assertEquals(listOf("fish-2215", "bug-1"), save.critters)
        assertTrue(save.artworks.isEmpty())
        assertTrue(save.fossils.isEmpty())
    }

    @Test
    fun `migrates version 2 without fossils`() {
        val save = MuseumSaveCodec.parse(
            """{"version":2,"hemisphere":"north","donated":{"critters":["fish-2215"],"artworks":["art-2"]}}""",
            KNOWN,
        )
        assertEquals(listOf("fish-2215"), save.critters)
        assertEquals(listOf("art-2"), save.artworks)
        assertTrue(save.fossils.isEmpty())
    }

    @Test
    fun `rejects unknown ids`() {
        val error = assertFailsWith<SaveFormatException> {
            MuseumSaveCodec.parse(
                """{"version":3,"hemisphere":"north","donated":{"critters":["fish-9999"],"artworks":[],"fossils":[]}}""",
                KNOWN,
            )
        }
        assertEquals(SaveErrorCode.InvalidIds, error.code)
        assertEquals(SaveField.Critters, error.field)
    }

    @Test
    fun `rejects duplicated ids`() {
        assertFailsWith<SaveFormatException> {
            MuseumSaveCodec.parse(
                """{"version":3,"hemisphere":"north","donated":{"critters":["fish-2215","fish-2215"],"artworks":[],"fossils":[]}}""",
                KNOWN,
            )
        }
    }

    @Test
    fun `rejects an unknown hemisphere`() {
        assertFailsWith<SaveFormatException> {
            MuseumSaveCodec.parse(
                """{"version":3,"hemisphere":"east","donated":{"critters":[],"artworks":[],"fossils":[]}}""",
                KNOWN,
            )
        }
    }

    @Test
    fun `rejects unknown versions and broken json`() {
        assertFailsWith<SaveFormatException> {
            MuseumSaveCodec.parse("""{"version":9,"hemisphere":"north","donated":{}}""", KNOWN)
        }
        assertFailsWith<SaveFormatException> { MuseumSaveCodec.parse("not json", KNOWN) }
    }

    @Test
    fun `parses valid json prefixed with utf8 bom`() {
        val bomJson = "\uFEFF" + """{"version":3,"hemisphere":"south","donated":{"critters":["fish-2215"],"artworks":[],"fossils":[]}}"""
        val save = MuseumSaveCodec.parse(bomJson, KNOWN)
        assertEquals(Hemisphere.South, save.hemisphere)
        assertEquals(listOf("fish-2215"), save.critters)
    }

    @Test
    fun `encodes the exact web format`() {
        val encoded = MuseumSaveCodec.encode(
            MuseumSave(
                hemisphere = Hemisphere.North,
                critters = listOf("fish-2215"),
                artworks = emptyList(),
                fossils = listOf("fossil-4664"),
            ),
        )
        assertEquals(
            """{"version":3,"hemisphere":"north","donated":{"critters":["fish-2215"],"artworks":[],"fossils":["fossil-4664"]}}""",
            encoded,
        )
    }

    @Test
    fun `empty save matches the web empty state`() {
        assertEquals(
            """{"version":3,"hemisphere":"north","donated":{"critters":[],"artworks":[],"fossils":[]}}""",
            MuseumSaveCodec.empty(),
        )
    }
}

class MusicSaveCodecTest {
    @Test
    fun `parses and re-encodes version 1`() {
        val save = MusicSaveCodec.parse("""{"version":1,"owned":["song-2405"]}""", KNOWN)
        assertEquals(listOf("song-2405"), save.owned)
        assertEquals("""{"version":1,"owned":["song-2405"]}""", MusicSaveCodec.encode(save))
    }

    @Test
    fun `rejects unknown songs and wrong versions`() {
        assertFailsWith<SaveFormatException> {
            MusicSaveCodec.parse("""{"version":1,"owned":["song-1"]}""", KNOWN)
        }
        assertFailsWith<SaveFormatException> {
            MusicSaveCodec.parse("""{"version":2,"owned":[]}""", KNOWN)
        }
    }

    @Test
    fun `empty save matches the web empty state`() {
        assertEquals("""{"version":1,"owned":[]}""", MusicSaveCodec.empty())
    }
}

class IslandersSaveCodecTest {
    private val valid = """
        {"version":1,
         "met":{"villagers":["villager-cat15"],"npcs":["npc-owl"],"archive":["npc-mka"]},
         "photos":{"villagers":["villager-cat15"],"npcs":[],"archive":[]}}
    """.trimIndent()

    @Test
    fun `parses all three groups`() {
        val save = IslandersSaveCodec.parse(valid, KNOWN)
        assertEquals(listOf("villager-cat15"), save.metIds(IslandersGroup.Villagers))
        assertEquals(listOf("npc-owl"), save.metIds(IslandersGroup.Npcs))
        assertEquals(listOf("npc-mka"), save.metIds(IslandersGroup.Archive))
    }

    @Test
    fun `rejects archive progress for unknown archive ids`() {
        val error = assertFailsWith<SaveFormatException> {
            IslandersSaveCodec.parse(
                """{"version":1,"met":{"villagers":[],"npcs":[],"archive":["npc-owl"]},"photos":{"villagers":[],"npcs":[],"archive":[]}}""",
                KNOWN,
            )
        }
        assertEquals(SaveErrorCode.InvalidIds, error.code)
        assertEquals(SaveField.ArchiveMet, error.field)
    }

    @Test
    fun `rejects missing tracks`() {
        assertFailsWith<SaveFormatException> {
            IslandersSaveCodec.parse(
                """{"version":1,"met":{"villagers":[],"npcs":[],"archive":[]}}""",
                KNOWN,
            )
        }
    }

    @Test
    fun `encodes and parses residents up to 10 villagers`() {
        val save = IslandersSave(
            met = mapOf(
                IslandersGroup.Villagers to listOf("villager-cat15"),
                IslandersGroup.Npcs to emptyList(),
                IslandersGroup.Archive to emptyList(),
            ),
            photos = IslandersSave.emptyTrack(),
            residents = listOf("villager-cat15", "villager-pig17"),
        )
        val encoded = IslandersSaveCodec.encode(save)
        assertTrue(encoded.contains(""""residents":["villager-cat15","villager-pig17"]"""))
        assertEquals(save, IslandersSaveCodec.parse(encoded, KNOWN))
    }

    @Test
    fun `rejects residents referencing unknown villagers`() {
        assertFailsWith<SaveFormatException> {
            IslandersSaveCodec.parse(
                """{"version":1,"met":{"villagers":[],"npcs":[],"archive":[]},"photos":{"villagers":[],"npcs":[],"archive":[]},"residents":["unknown-villager"]}""",
                KNOWN,
            )
        }
    }

    @Test
    fun `encodes the exact web format`() {
        assertEquals(
            """{"version":1,"met":{"villagers":[],"npcs":[],"archive":[]},"photos":{"villagers":[],"npcs":[],"archive":[]}}""",
            IslandersSaveCodec.empty(),
        )
    }
}

class BirthdaySaveCodecTest {
    @Test
    fun `parses and re-encodes version 1`() {
        val save = BirthdaySaveCodec.parse("""{"version":1,"month":12,"day":10}""")
        assertEquals(BirthdaySave(12, 10), save)
        assertEquals("""{"version":1,"month":12,"day":10}""", BirthdaySaveCodec.encode(save))
    }

    @Test
    fun `rejects invalid dates and versions`() {
        assertFailsWith<SaveFormatException> {
            BirthdaySaveCodec.parse("""{"version":1,"month":2,"day":30}""")
        }
        assertFailsWith<SaveFormatException> {
            BirthdaySaveCodec.parse("""{"version":2,"month":1,"day":1}""")
        }
        assertFailsWith<SaveFormatException> { BirthdaySaveCodec.parse("[]") }
    }

    @Test
    fun `accepts february 29`() {
        assertEquals(BirthdaySave(2, 29), BirthdaySaveCodec.parse("""{"version":1,"month":2,"day":29}"""))
    }
}

class CookingAndProgressCodecsTest {
    @Test
    fun `parses and encodes cooking learned save`() {
        val save = CookingSave(learned = listOf("recipe-1"))
        val encoded = CookingSaveCodec.encode(save)
        assertEquals("""{"version":1,"learned":["recipe-1"]}""", encoded)
        assertEquals(save, CookingSaveCodec.parse(encoded, KNOWN))
    }

    @Test
    fun `rejects unknown cooking recipes`() {
        assertFailsWith<SaveFormatException> {
            CookingSaveCodec.parse("""{"version":1,"learned":["recipe-999"]}""", KNOWN)
        }
    }

    @Test
    fun `normalizes flower progress steps and notes`() {
        val save = FlowerProgressSave(
            completedRouteSteps = mapOf("rose:blue" to listOf(3, 1, 1)),
            routeNotes = mapOf("rose:blue" to "  后山斜坡花圃  "),
        )
        val decoded = FlowerProgressSaveCodec.parse(FlowerProgressSaveCodec.encode(save))
        assertEquals(listOf(1, 3), decoded.completedRouteSteps["rose:blue"])
        assertEquals("后山斜坡花圃", decoded.routeNotes["rose:blue"])
    }

    @Test
    fun `round trips turnip week prices and pattern`() {
        val week = TurnipWeekSave(
            sundayBuyPrice = 102,
            prices = listOf(92, 87, 145, null, null, null, null, null, null, null, null, null),
            previousPattern = TurnipPattern.Decreasing,
        )
        val decoded = TurnipWeekSaveCodec.parse(TurnipWeekSaveCodec.encode(week))
        assertEquals(week, decoded)
    }
}

class FullBackupCodecTest {
    @Test
    fun `encodes and parses full backup bundle`() {
        val bundle = FullBackupBundle(
            museum = MuseumSave(
                hemisphere = Hemisphere.South,
                critters = listOf("fish-2215"),
                artworks = listOf("art-2"),
                fossils = listOf("fossil-4664"),
            ),
            songs = MusicSave(owned = listOf("song-2405")),
            islanders = IslandersSave(
                met = mapOf(
                    IslandersGroup.Villagers to listOf("villager-cat15"),
                    IslandersGroup.Npcs to listOf("npc-owl"),
                    IslandersGroup.Archive to listOf("npc-mka"),
                ),
                photos = IslandersSave.emptyTrack(),
                residents = listOf("villager-cat15"),
            ),
            cooking = CookingSave(learned = listOf("recipe-1")),
            flowers = FlowerProgressSave(
                completedRouteSteps = mapOf("rose:blue" to listOf(1, 2)),
                routeNotes = mapOf("rose:blue" to "东侧高台"),
            ),
            turnips = TurnipWeekSave(
                sundayBuyPrice = 98,
                prices = listOf(88, 84, null, null, null, null, null, null, null, null, null, null),
                previousPattern = TurnipPattern.Fluctuating,
            ),
            birthday = BirthdaySave(month = 5, day = 20),
        )
        assertEquals(17, bundle.recordCount)
        val raw = FullBackupCodec.encode(bundle)
        assertEquals(bundle, FullBackupCodec.parse(raw, KNOWN))
    }

    @Test
    fun `rejects invalid optional island preferences`() {
        val prefix = FullBackupCodec.encode(FullBackupBundle()).dropLast(1)
        for (field in listOf(""""friendshipMeter":256""", """"islandOrdinance":"unknown"""", """"islandRating":{"trees":-1}""")) {
            assertFailsWith<SaveFormatException> { FullBackupCodec.parse("$prefix,$field}", KNOWN) }
        }
    }

    @Test
    fun `rejects bundle with unknown nested entity id`() {
        val invalid = """
            {"version":1,"app":"Island Field Notes",
             "museum":{"version":3,"hemisphere":"north","donated":{"critters":["fish-9999"],"artworks":[],"fossils":[]}},
             "songs":{"version":1,"owned":[]},
             "islanders":{"version":1,"met":{"villagers":[],"npcs":[],"archive":[]},"photos":{"villagers":[],"npcs":[],"archive":[]}}}
        """.trimIndent()
        assertFailsWith<SaveFormatException> {
            FullBackupCodec.parse(invalid, KNOWN)
        }
    }

    @Test
    fun `accepts explicit null optional fields in full backup and islanders`() {
        val withNulls = """
            {"version":1,"app":"Island Field Notes",
             "museum":{"version":3,"hemisphere":"north","donated":{"critters":[],"artworks":[],"fossils":[]}},
             "songs":{"version":1,"owned":[]},
             "islanders":{"version":1,"met":{"villagers":[],"npcs":[],"archive":[]},"photos":{"villagers":[],"npcs":[],"archive":[]},"residents":null},
             "cooking":null,"flowers":null,"turnips":null,"birthday":null,
             "islandRating":null,"friendshipMeter":null,"islandOrdinance":null}
        """.trimIndent()
        val parsed = FullBackupCodec.parse(withNulls, KNOWN)
        assertEquals(emptyList(), parsed.islanders.residents)
        assertEquals(null, parsed.islandRating)
        assertEquals(null, parsed.friendshipMeter)
        assertEquals(null, parsed.islandOrdinance)
    }

    @Test
    fun `encodes partial islanders maps with all three groups and lenient parse drops stale ids`() {
        val partial = IslandersSave(
            met = mapOf(IslandersGroup.Villagers to listOf("villager-cat15")),
            photos = emptyMap(),
        )
        val encoded = IslandersSaveCodec.encode(partial)
        val reparsed = IslandersSaveCodec.parse(encoded, KNOWN)
        assertEquals(listOf("villager-cat15"), reparsed.metIds(IslandersGroup.Villagers))
        assertEquals(emptyList(), reparsed.metIds(IslandersGroup.Npcs))
        assertEquals(emptyList(), reparsed.metIds(IslandersGroup.Archive))

        val lenient = MusicSaveCodec.parse("""{"version":1,"owned":["song-2405","obsolete-id"]}""", KNOWN, lenientIds = true)
        assertEquals(listOf("song-2405"), lenient.owned)
    }
}
