package com.devil.acnhandbook.data

import android.content.res.AssetManager
import com.devil.acnhandbook.model.ContentFiles
import com.devil.acnhandbook.model.ContentManifest
import kotlinx.serialization.json.Json

/** Reads the bundled content assets. Assets are the only source of truth at runtime. */
class ContentAssetReader(
    private val assets: AssetManager,
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun readContentFile(fileName: String): String =
        assets.open("${ContentFiles.DIRECTORY}/$fileName").bufferedReader().use { it.readText() }

    fun readManifest(): ContentManifest =
        json.decodeFromString(ContentManifest.serializer(), readContentFile(ContentFiles.MANIFEST))
}
