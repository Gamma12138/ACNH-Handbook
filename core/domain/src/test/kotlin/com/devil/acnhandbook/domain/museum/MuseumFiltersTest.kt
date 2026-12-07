package com.devil.acnhandbook.domain.museum

import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Artwork
import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.Critter
import com.devil.acnhandbook.model.Fossil
import com.devil.acnhandbook.model.ScientificNameTable
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MuseumFiltersTest {
    private val artworks: List<Artwork> by lazy {
        ContentCodec.decode(readContentAsset("artworks.json"))
    }
    private val critters: List<Critter> by lazy {
        ContentCodec.decode(readContentAsset("critters.json"))
    }
    private val fossils: List<Fossil> by lazy {
        ContentCodec.decode(readContentAsset("fossils.json"))
    }
    private val scientificNames: ScientificNameTable by lazy {
        ContentCodec.decode(readContentAsset("scientific-names.json"))
    }

    @Test
    fun `museum dataset counts and scientific names match expected snapshot`() {
        assertEquals(43, artworks.size)
        assertEquals(200, critters.size)
        assertEquals(73, fossils.size)
        assertEquals(80, scientificNames.fish.size)
        assertEquals(80, scientificNames.bug.size)
        assertEquals(40, scientificNames.sea.size)
        assertEquals("Rhodeus ocellatus", scientificNames.forCritter("fish", 1))
    }

    @Test
    fun `artwork filter handles kind, forgery status, donation status and query`() {
        val paintings = ArtworkFilter.filter(artworks, emptySet(), kind = ArtworkKindFilter.Painting)
        val statues = ArtworkFilter.filter(artworks, emptySet(), kind = ArtworkKindFilter.Statue)
        assertEquals(43, paintings.size + statues.size)

        val withFakes = ArtworkFilter.filter(artworks, emptySet(), forgery = ArtworkForgeryFilter.HasFake)
        val alwaysGenuine = ArtworkFilter.filter(artworks, emptySet(), forgery = ArtworkForgeryFilter.AlwaysGenuine)
        assertEquals(27, withFakes.size)
        assertEquals(16, alwaysGenuine.size)

        val donated = setOf("art-2")
        assertEquals(1, ArtworkFilter.filter(artworks, donated, status = DonationFilter.Donated).size)
        assertEquals(42, ArtworkFilter.filter(artworks, donated, status = DonationFilter.Missing).size)

        val clueMatches = ArtworkFilter.filter(artworks, emptySet(), query = "雪中猎人")
        assertEquals(listOf("art-2"), clueMatches.map { it.id })
    }

    @Test
    fun `critter schedule parses all day, cross-midnight and split time ranges`() {
        assertTrue(CritterSchedule.isActiveAtHour("全天", 0))
        assertTrue(CritterSchedule.isActiveAtHour("全天", 23))
        assertFalse(CritterSchedule.isActiveAtHour("", 12))

        assertTrue(CritterSchedule.isActiveAtHour("16:00–09:00", 16))
        assertTrue(CritterSchedule.isActiveAtHour("16:00–09:00", 23))
        assertTrue(CritterSchedule.isActiveAtHour("16:00–09:00", 0))
        assertTrue(CritterSchedule.isActiveAtHour("16:00–09:00", 8))
        assertFalse(CritterSchedule.isActiveAtHour("16:00–09:00", 9))
        assertFalse(CritterSchedule.isActiveAtHour("16:00–09:00", 15))

        assertTrue(CritterSchedule.isActiveAtHour("04:00–08:00、16:00–19:00", 4))
        assertTrue(CritterSchedule.isActiveAtHour("04:00–08:00、16:00–19:00", 18))
        assertFalse(CritterSchedule.isActiveAtHour("04:00–08:00、16:00–19:00", 12))
    }

    @Test
    fun `critter filter handles hemisphere, month, hour and scientific name query`() {
        val bitterling = critters.first { it.id == "fish-2215" }
        assertTrue(CritterSchedule.isActive(bitterling, Hemisphere.North, month1to12 = 12, hour0to23 = 10))
        assertFalse(CritterSchedule.isActive(bitterling, Hemisphere.South, month1to12 = 12, hour0to23 = 10))
        assertTrue(CritterSchedule.isActive(bitterling, Hemisphere.South, month1to12 = 6, hour0to23 = 10))

        val fishOnly = CritterFilter.filter(
            critters = critters,
            donatedIds = emptySet(),
            hemisphere = Hemisphere.North,
            kind = CritterKindFilter.Fish,
        )
        assertEquals(80, fishOnly.size)

        val sciMatch = CritterFilter.filter(
            critters = critters,
            donatedIds = emptySet(),
            hemisphere = Hemisphere.North,
            query = "Rhodeus",
            scientificNames = scientificNames,
        )
        assertEquals(listOf("fish-2215"), sciMatch.map { it.id })
    }

    @Test
    fun `fossil filter supports search, status and sell sorting`() {
        val sortedDesc = FossilFilter.filter(fossils, emptySet(), sort = FossilSort.SellDesc)
        assertEquals(6000, sortedDesc.first().sell)
        assertEquals(1000, sortedDesc.last().sell)

        val sortedAsc = FossilFilter.filter(fossils, emptySet(), sort = FossilSort.SellAsc)
        assertEquals(1000, sortedAsc.first().sell)
        assertEquals(6000, sortedAsc.last().sell)

        val ankylo = FossilFilter.filter(fossils, emptySet(), query = "甲龙")
        assertEquals(3, ankylo.size)

        val donated = setOf("fossil-4664")
        assertEquals(1, FossilFilter.filter(fossils, donated, status = DonationFilter.Donated).size)
        assertEquals(72, FossilFilter.filter(fossils, donated, status = DonationFilter.Missing).size)
    }

    @Test
    fun `critter leavingSoonOnly wraps December to January cleanly across hemispheres`() {
        val decOnly = Critter(
            id = "fish-dec-only",
            kind = "fish",
            num = 901,
            name = "十二月限定鱼",
            sell = 1000,
            north = List(12) { idx -> if (idx == 11) "全天" else "" },
            south = List(12) { idx -> if (idx == 5) "全天" else "" },
        )
        val decAndJan = Critter(
            id = "fish-dec-jan",
            kind = "fish",
            num = 902,
            name = "跨年鱼",
            sell = 1000,
            north = List(12) { idx -> if (idx == 11 || idx == 0) "全天" else "" },
            south = List(12) { idx -> if (idx == 5 || idx == 6) "全天" else "" },
        )

        val northDec = CritterFilter.filter(
            critters = listOf(decOnly, decAndJan),
            donatedIds = emptySet(),
            hemisphere = Hemisphere.North,
            leavingSoonOnly = true,
            month1to12 = 12,
            hour0to23 = 10,
        )
        assertEquals(listOf("fish-dec-only"), northDec.map { it.id })

        val southJun = CritterFilter.filter(
            critters = listOf(decOnly, decAndJan),
            donatedIds = emptySet(),
            hemisphere = Hemisphere.South,
            leavingSoonOnly = true,
            month1to12 = 6,
            hour0to23 = 10,
        )
        assertEquals(listOf("fish-dec-only"), southJun.map { it.id })
    }

    private fun readContentAsset(fileName: String): String {
        val candidates = listOf(
            Path.of("core/data/src/main/assets/content/$fileName"),
            Path.of("../../core/data/src/main/assets/content/$fileName"),
        )
        val found = candidates.firstOrNull { Files.exists(it) }
            ?: error("Could not find $fileName from ${Path.of("").toAbsolutePath()}")
        return Files.readString(found)
    }
}
