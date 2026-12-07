package com.devil.acnhandbook.model

import java.io.File
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.Test

class LocalizedCatalogOverlayTest {

    @Test
    fun `resolves system locales to the four supported overlay keys`() {
        assertEquals("zh-Hans", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("zh-CN")))
        assertEquals("zh-Hans", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("zh-SG")))
        assertEquals("zh-Hans", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("zh-Hans-US")))
        assertEquals("zh-Hant", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("zh-TW")))
        assertEquals("zh-Hant", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("zh-HK")))
        assertEquals("zh-Hant", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("zh-MO")))
        assertEquals("zh-Hant", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("zh-Hant-US")))
        assertEquals("ja", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("ja-JP")))
        assertEquals("en", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("en-US")))
        assertEquals("en", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("en-GB")))
        assertEquals("en", AppLanguage.resolveOverlayKey(Locale.forLanguageTag("fr-FR")))

        assertEquals(AppLanguage.System, AppLanguage.fromLanguageTag(null))
        assertEquals(AppLanguage.ZhHans, AppLanguage.fromLanguageTag("zh-CN"))
        assertEquals(AppLanguage.ZhHant, AppLanguage.fromLanguageTag("zh-TW"))
        assertEquals(AppLanguage.Japanese, AppLanguage.fromLanguageTag("ja"))
        assertEquals(AppLanguage.English, AppLanguage.fromLanguageTag("en"))
    }

    @Test
    fun `projects official Nintendo names across all four bundled locale overlays`() {
        val contentDir = locateContentDir()
        val baseCatalog = loadBaseCatalog(contentDir)

        val catalogs = ContentFiles.SUPPORTED_LOCALES.associateWith { localeKey ->
            val overlayFile = File(contentDir, ContentFiles.overlayPath(localeKey))
            assertTrue(overlayFile.isFile, "Missing overlay file: ${overlayFile.path}")
            val overlay = ContentCodec.decodeOverlay(overlayFile.readText(Charsets.UTF_8))
            assertEquals(localeKey, overlay.locale)
            baseCatalog.localized(overlay)
        }

        // Entity IDs and counts must remain 100% invariant across every locale.
        for ((localeKey, catalog) in catalogs) {
            assertEquals(baseCatalog.villagerIds, catalog.villagerIds, "Villager IDs drifted in $localeKey")
            assertEquals(baseCatalog.npcIds, catalog.npcIds, "NPC IDs drifted in $localeKey")
            assertEquals(baseCatalog.critterIds, catalog.critterIds, "Critter IDs drifted in $localeKey")
            assertEquals(baseCatalog.artworkIds, catalog.artworkIds, "Artwork IDs drifted in $localeKey")
            assertEquals(baseCatalog.fossilIds, catalog.fossilIds, "Fossil IDs drifted in $localeKey")
            assertEquals(baseCatalog.songIds, catalog.songIds, "Song IDs drifted in $localeKey")
            assertEquals(baseCatalog.recipeIds, catalog.recipeIds, "Recipe IDs drifted in $localeKey")
        }

        // Verify authentic official Nintendo localized names across zh-Hans, zh-Hant, ja, en.
        val expectedNpcs = mapOf(
            "zh-Hans" to Triple("狸克", "西施惠", "傅达"),
            "zh-Hant" to Triple("狸克", "西施惠", "傅達"),
            "ja" to Triple("たぬきち", "しずえ", "フータ"),
            "en" to Triple("Tom Nook", "Isabelle", "Blathers"),
        )
        for ((localeKey, expected) in expectedNpcs) {
            val catalog = catalogs.getValue(localeKey)
            val tomNook = catalog.npcs.firstOrNull { it.nameEn == "Tom Nook" }
            val isabelle = catalog.npcs.firstOrNull { it.nameEn == "Isabelle" }
            val blathers = catalog.npcs.firstOrNull { it.nameEn == "Blathers" }
            assertEquals(expected.first, tomNook?.name, "Tom Nook name mismatch in $localeKey")
            assertEquals(expected.second, isabelle?.name, "Isabelle name mismatch in $localeKey")
            assertEquals(expected.third, blathers?.name, "Blathers name mismatch in $localeKey")
        }

        // Verify Marshal (official villager name across all 4 locales).
        val expectedMarshal = mapOf(
            "zh-Hans" to "小润",
            "zh-Hant" to "小潤",
            "ja" to "ジュン",
            "en" to "Marshal",
        )
        for ((localeKey, expectedName) in expectedMarshal) {
            val marshal = catalogs.getValue(localeKey).villagers.firstOrNull { it.nameEn == "Marshal" }
            assertNotNull(marshal, "Marshal missing in $localeKey")
            assertEquals(expectedName, marshal.name, "Marshal name mismatch in $localeKey")
        }

        // Verify K.K. Chorale official song title across all 4 locales.
        val expectedSong = mapOf(
            "zh-Hans" to "K.K.赞美诗歌",
            "zh-Hant" to "K.K.讚美詩歌",
            "ja" to "けけさんびか",
            "en" to "K.K. Chorale",
        )
        for ((localeKey, expectedTitle) in expectedSong) {
            val song = catalogs.getValue(localeKey).songs.firstOrNull { it.nameEn == "K.K. Chorale" }
            assertNotNull(song, "K.K. Chorale missing in $localeKey")
            assertEquals(expectedTitle, song.name, "Song title mismatch in $localeKey")
        }

        // English catalog entity display names must not leak Chinese characters.
        val cjkRegex = Regex("[\\u4E00-\\u9FFF]")
        val enCatalog = catalogs.getValue("en")
        assertFalse(enCatalog.villagers.any { cjkRegex.containsMatchIn(it.name) }, "CJK leaked in en villagers")
        assertFalse(enCatalog.npcs.any { cjkRegex.containsMatchIn(it.name) }, "CJK leaked in en npcs")
        assertFalse(enCatalog.critters.any { cjkRegex.containsMatchIn(it.name) }, "CJK leaked in en critters")
        assertFalse(enCatalog.artworks.any { cjkRegex.containsMatchIn(it.name) }, "CJK leaked in en artworks")
        assertFalse(enCatalog.fossils.any { cjkRegex.containsMatchIn(it.name) }, "CJK leaked in en fossils")
        assertFalse(enCatalog.songs.any { cjkRegex.containsMatchIn(it.name) }, "CJK leaked in en songs")
        assertFalse(enCatalog.cooking.recipes.any { cjkRegex.containsMatchIn(it.nameZh) }, "CJK leaked in en recipes")
        assertFalse(enCatalog.flowers.species.values.any { cjkRegex.containsMatchIn(it.name) }, "CJK leaked in en flowers")
    }

    private fun locateContentDir(): File {
        val candidates = listOf(
            File("../data/src/main/assets/content"),
            File("core/data/src/main/assets/content"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate bundled assets/content from ${File(".").absolutePath}")
    }

    private fun loadBaseCatalog(contentDir: File): ContentCatalog =
        ContentCodec.decodeCatalog { name ->
            File(contentDir, name).readText(Charsets.UTF_8)
        }
}
