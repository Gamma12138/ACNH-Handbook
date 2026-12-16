package com.devil.acnhandbook.data.di

import android.content.Context
import com.devil.acnhandbook.data.AcnhTimeSource
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.ContentRepository
import com.devil.acnhandbook.data.SongSpectrumDataSource
import com.devil.acnhandbook.data.SongSpectrumRepository
import com.devil.acnhandbook.data.SystemAcnhTimeSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.data.store.progressDataStore
import com.devil.acnhandbook.domain.save.KnownIds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideContentRepository(
        @ApplicationContext context: Context,
    ): ContentRepository = ContentRepository(context.assets)

    @Provides
    @Singleton
    fun provideContentDataSource(
        repository: ContentRepository,
    ): ContentDataSource = repository

    @Provides
    @Singleton
    fun provideSongSpectrumRepository(
        @ApplicationContext context: Context,
    ): SongSpectrumRepository = SongSpectrumRepository(context.assets)

    @Provides
    @Singleton
    fun provideSongSpectrumDataSource(
        repository: SongSpectrumRepository,
    ): SongSpectrumDataSource = repository

    @Provides
    @Singleton
    fun provideAcnhTimeSource(): AcnhTimeSource = SystemAcnhTimeSource()

    @Provides
    @Singleton
    fun provideProgressRepository(
        @ApplicationContext context: Context,
        contentRepository: ContentDataSource,
    ): ProgressRepository {
        var cachedKnownIds: KnownIds? = null
        return ProgressRepository(
            dataStore = context.progressDataStore,
            knownIds = {
                cachedKnownIds ?: contentRepository.loadBaseCatalog().let { catalog ->
                    KnownIds(
                        villagers = catalog.villagerIds,
                        npcs = catalog.npcIds,
                        archiveNpcs = catalog.archiveIds,
                        critters = catalog.critterIds,
                        artworks = catalog.artworkIds,
                        fossils = catalog.fossilIds,
                        songs = catalog.songIds,
                        recipes = catalog.recipeIds,
                    ).also { cachedKnownIds = it }
                }
            },
            decodeDispatcher = kotlinx.coroutines.Dispatchers.Default,
        )
    }
}
