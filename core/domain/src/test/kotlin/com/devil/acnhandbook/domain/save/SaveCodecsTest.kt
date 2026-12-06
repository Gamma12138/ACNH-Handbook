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
        assertEquals("无法识别备份中的生物记录。", error.message)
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
        assertEquals("无法识别备份中的历代 NPC 相遇记录。", error.message)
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
            ),
            birthday = BirthdaySave(month = 5, day = 20),
        )
        val raw = FullBackupCodec.encode(bundle)
        assertEquals(bundle, FullBackupCodec.parse(raw, KNOWN))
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
}
