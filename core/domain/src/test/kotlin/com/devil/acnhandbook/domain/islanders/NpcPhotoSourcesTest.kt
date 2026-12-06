package com.devil.acnhandbook.domain.islanders

import com.devil.acnhandbook.model.ContentCodec
import com.devil.acnhandbook.model.Npc
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NpcPhotoSourcesTest {

    @Test
    fun `npc photo sources cover every npc and match wiki availability counts`() {
        val npcs = loadNpcs()
        assertEquals(71, npcs.size)
        for (npc in npcs) {
            assertTrue(npc.id in NpcPhotoSources.all, "missing photo source for ${npc.id}")
            assertFalse(
                NpcPhotoSources.sourcesFor(npc.id).joinToString("").any { it in 'A'..'Z' || it in 'a'..'z' },
                "non-Chinese label found for ${npc.id}",
            )
        }

        val active = npcs.filter { it.isActive }
        val archive = npcs.filter { it.isArchive }
        val absent = archive.filter { it.archiveStatus != Npc.ARCHIVE_CAMEO }

        assertEquals(46, active.count { NpcPhotoSources.hasPhoto(it.id) })
        assertEquals(6, active.count { !NpcPhotoSources.hasPhoto(it.id) })
        assertEquals(15, archive.count { NpcPhotoSources.hasPhoto(it.id) })
        assertEquals(0, absent.count { NpcPhotoSources.hasPhoto(it.id) })

        assertEquals(listOf("傅达（解锁鸽巢）", "快乐家乐园"), NpcPhotoSources.sourcesFor("npc-pge"))
        assertEquals(emptyList(), NpcPhotoSources.sourcesFor("npc-dnk"))
    }

    private fun loadNpcs(): List<Npc> {
        val candidates = listOf(
            Path.of("core/data/src/main/assets/content/npcs.json"),
            Path.of("../../core/data/src/main/assets/content/npcs.json"),
        )
        val path = candidates.firstOrNull { Files.exists(it) }
            ?: error("Could not locate npcs.json from ${Path.of("").toAbsolutePath()}")
        return ContentCodec.decode(Files.readString(path))
    }
}
