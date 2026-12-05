package com.devil.acnhandbook.testing

import com.devil.acnhandbook.model.ContentManifest

/** Fixtures shared by JVM and Android unit tests. */
object TestFixtures {
    fun manifest(
        contentVersion: Int = 1,
        sourceCommit: String = "c003505",
    ): ContentManifest = ContentManifest(
        contentVersion = contentVersion,
        sourceRepo = "Gamma12138/acnh-island-handbook",
        sourceCommit = sourceCommit,
        counts = mapOf("villagers" to 417, "critters" to 200, "songs" to 107),
        files = emptyMap(),
    )
}
