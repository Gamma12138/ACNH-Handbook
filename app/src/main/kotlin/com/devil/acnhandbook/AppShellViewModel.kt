package com.devil.acnhandbook

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.domain.save.SaveFormatException
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.AppLanguage
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.ThemeColorMode
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class BackupModule(
    @get:StringRes val labelRes: Int,
    val defaultFileName: String,
) {
    All(R.string.backup_module_all, "acnh-handbook-backup.json"),
    Museum(R.string.backup_module_museum, "acnh-museum-save.json"),
    Songs(R.string.backup_module_songs, "acnh-songs-save.json"),
    Islanders(R.string.backup_module_islanders, "acnh-islanders-save.json"),
    Cooking(R.string.backup_module_cooking, "acnh-cooking-save.json"),
    Birthday(R.string.backup_module_birthday, "acnh-birthday-save.json"),
}

sealed interface BackupFeedback {
    val isError: Boolean

    data class BirthdaySaved(val month: Int, val day: Int) : BackupFeedback {
        override val isError: Boolean = false
    }

    data object BirthdayCleared : BackupFeedback {
        override val isError: Boolean = false
    }

    data object ResetDone : BackupFeedback {
        override val isError: Boolean = false
    }

    data object BirthdayRequiredForExport : BackupFeedback {
        override val isError: Boolean = true
    }

    data object ClipboardUnavailable : BackupFeedback {
        override val isError: Boolean = true
    }

    data object ClipboardEmpty : BackupFeedback {
        override val isError: Boolean = true
    }

    data object ExportWriteFailed : BackupFeedback {
        override val isError: Boolean = true
    }

    data object ImportTooLarge : BackupFeedback {
        override val isError: Boolean = true
    }

    data object ImportReadFailed : BackupFeedback {
        override val isError: Boolean = true
    }

    data class ExportFileSuccess(val module: BackupModule) : BackupFeedback {
        override val isError: Boolean = false
    }

    data class ExportFileFailure(val module: BackupModule) : BackupFeedback {
        override val isError: Boolean = true
    }

    data class CopySuccess(val module: BackupModule) : BackupFeedback {
        override val isError: Boolean = false
    }

    data class CopyFailure(val module: BackupModule) : BackupFeedback {
        override val isError: Boolean = true
    }

    data class ImportSuccess(val module: BackupModule) : BackupFeedback {
        override val isError: Boolean = false
    }

    data class ImportUndone(val module: BackupModule) : BackupFeedback {
        override val isError: Boolean = false
    }

    data class ImportFailure(val module: BackupModule, val fromClipboard: Boolean) : BackupFeedback {
        override val isError: Boolean = true
    }

    data class SaveError(val error: SaveFormatException) : BackupFeedback {
        override val isError: Boolean = true
    }
}

fun BackupFeedback.resolveMessage(context: Context): String {
    val locale = AppLocaleManager.currentLocale(context)
    return when (this) {
        is BackupFeedback.BirthdaySaved -> context.getString(
            R.string.feedback_birthday_saved,
            BirthdayCalculator.formatMonthDay(month, day, locale),
        )
        BackupFeedback.BirthdayCleared -> context.getString(R.string.feedback_birthday_cleared)
        BackupFeedback.ResetDone -> context.getString(R.string.feedback_reset_done)
        BackupFeedback.BirthdayRequiredForExport -> context.getString(R.string.feedback_birthday_required)
        BackupFeedback.ClipboardUnavailable -> context.getString(R.string.feedback_clipboard_unavailable)
        BackupFeedback.ClipboardEmpty -> context.getString(R.string.feedback_clipboard_empty)
        BackupFeedback.ExportWriteFailed -> context.getString(R.string.feedback_export_write_fail)
        BackupFeedback.ImportTooLarge -> context.getString(R.string.feedback_import_too_large)
        BackupFeedback.ImportReadFailed -> context.getString(R.string.feedback_import_read_fail)
        is BackupFeedback.ExportFileSuccess -> context.getString(
            R.string.feedback_export_file_ok,
            context.getString(module.labelRes),
        )
        is BackupFeedback.ExportFileFailure -> context.getString(
            R.string.feedback_export_file_fail,
            context.getString(module.labelRes),
        )
        is BackupFeedback.CopySuccess -> context.getString(
            R.string.feedback_copy_ok,
            context.getString(module.labelRes),
        )
        is BackupFeedback.CopyFailure -> context.getString(
            R.string.feedback_copy_fail,
            context.getString(module.labelRes),
        )
        is BackupFeedback.ImportSuccess -> context.getString(
            R.string.feedback_import_ok,
            context.getString(module.labelRes),
        )
        is BackupFeedback.ImportUndone -> context.getString(
            R.string.feedback_import_undone,
            context.getString(module.labelRes),
        )
        is BackupFeedback.ImportFailure -> context.getString(
            if (fromClipboard) R.string.feedback_clipboard_import_fail else R.string.feedback_import_fail,
            context.getString(module.labelRes),
        )
        is BackupFeedback.SaveError -> AppLocaleManager.formatSaveFormatError(context, error)
    }
}

data class ArchiveSummaryUiState(
    val hemisphere: Hemisphere = Hemisphere.North,
    val museumDonatedCount: Int = 0,
    val museumTotalCount: Int = 316,
    val crittersDonated: Int = 0,
    val crittersTotal: Int = 200,
    val artworksDonated: Int = 0,
    val artworksTotal: Int = 43,
    val fossilsDonated: Int = 0,
    val fossilsTotal: Int = 73,
    val songsOwned: Int = 0,
    val songsTotal: Int = 107,
    val villagersMet: Int = 0,
    val villagersTotal: Int = 417,
    val villagerPhotos: Int = 0,
    val cookingLearned: Int = 0,
    val recipesTotal: Int = 141,
    val birthday: BirthdaySave? = null,
    val sourceCommit: String = "b4710f5",
)

data class PendingBackupImport(
    val module: BackupModule,
    val rawText: String,
    val incomingRecordCount: Int,
    val incomingBirthday: BirthdaySave? = null,
    val fromClipboard: Boolean = false,
)

private data class UndoImportSnapshot(
    val module: BackupModule,
    val previousJson: String?,
)

@HiltViewModel
class AppShellViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    private val progressRepository: ProgressRepository,
) : ViewModel() {
    private val totals = MutableStateFlow(ContentTotals())
    private val _backupFeedback = MutableStateFlow<BackupFeedback?>(null)
    val backupFeedback: StateFlow<BackupFeedback?> = _backupFeedback.asStateFlow()
    private val _pendingImport = MutableStateFlow<PendingBackupImport?>(null)
    val pendingImport: StateFlow<PendingBackupImport?> = _pendingImport.asStateFlow()
    private val _lastImportSnapshot = MutableStateFlow<UndoImportSnapshot?>(null)
    val canUndoImport: StateFlow<Boolean> = _lastImportSnapshot
        .combine(_backupFeedback) { snapshot, feedback ->
            snapshot != null && feedback is BackupFeedback.ImportSuccess && feedback.module == snapshot.module
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    val themeColorMode: StateFlow<ThemeColorMode> = progressRepository.themeColorMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ThemeColorMode.System,
    )

    val appDesignStyle: StateFlow<AppDesignStyle> = progressRepository.appDesignStyle.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppDesignStyle.Material3,
    )

    val dynamicColor: StateFlow<Boolean> = progressRepository.dynamicColor.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = false,
    )

    val appLanguage: StateFlow<AppLanguage> = progressRepository.appLanguage.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppLanguage.System,
    )

    val islandOrdinance: StateFlow<IslandOrdinance> = progressRepository.islandOrdinance.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = IslandOrdinance.None,
    )

    init {
        viewModelScope.launch {
            try {
                contentRepository.loadCatalog()
                val manifest = contentRepository.loadManifest()
                totals.value = ContentTotals(
                    critters = manifest.counts["critters"] ?: 200,
                    artworks = manifest.counts["artworks"] ?: 43,
                    fossils = manifest.counts["fossils"] ?: 73,
                    songs = manifest.counts["songs"] ?: 107,
                    villagers = manifest.counts["villagers"] ?: 417,
                    recipes = manifest.counts["recipes"] ?: 141,
                    sourceCommit = manifest.sourceCommit,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Keep defaults when optional manifest summary lookup fails.
            }
        }
    }

    private val progressCombined = combine(
        progressRepository.museum,
        progressRepository.songs,
        progressRepository.islanders,
        progressRepository.cooking,
        progressRepository.birthday,
    ) { museum, songs, islanders, cooking, birthday ->
        ArchiveProgressTuple(museum, songs, islanders, cooking, birthday)
    }

    val archiveSummary: StateFlow<ArchiveSummaryUiState> = combine(
        progressCombined,
        totals,
    ) { progress, counts ->
        val museumTotal = counts.critters + counts.artworks + counts.fossils
        val museumDonated = progress.museum.critters.size + progress.museum.artworks.size + progress.museum.fossils.size
        ArchiveSummaryUiState(
            hemisphere = progress.museum.hemisphere,
            museumDonatedCount = museumDonated,
            museumTotalCount = museumTotal,
            crittersDonated = progress.museum.critters.size,
            crittersTotal = counts.critters,
            artworksDonated = progress.museum.artworks.size,
            artworksTotal = counts.artworks,
            fossilsDonated = progress.museum.fossils.size,
            fossilsTotal = counts.fossils,
            songsOwned = progress.songs.owned.size,
            songsTotal = counts.songs,
            villagersMet = progress.islanders.metIds(IslandersGroup.Villagers).size,
            villagersTotal = counts.villagers,
            villagerPhotos = progress.islanders.photoIds(IslandersGroup.Villagers).size,
            cookingLearned = progress.cooking.learned.size,
            recipesTotal = counts.recipes,
            birthday = progress.birthday,
            sourceCommit = counts.sourceCommit,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ArchiveSummaryUiState(),
    )

    fun setHemisphere(hemisphere: Hemisphere) {
        viewModelScope.launch {
            progressRepository.updateMuseum { current ->
                if (current.hemisphere == hemisphere) current else current.copy(hemisphere = hemisphere)
            }
        }
    }

    fun setThemeColorMode(mode: ThemeColorMode) {
        viewModelScope.launch {
            progressRepository.saveThemeColorMode(mode)
        }
    }

    fun setAppDesignStyle(style: AppDesignStyle) {
        viewModelScope.launch {
            progressRepository.saveAppDesignStyle(style)
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            progressRepository.saveDynamicColor(enabled)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            progressRepository.saveAppLanguage(language)
        }
    }

    fun setIslandOrdinance(ordinance: IslandOrdinance) {
        viewModelScope.launch {
            progressRepository.saveIslandOrdinance(ordinance)
        }
    }

    fun saveBirthday(month: Int, day: Int) {
        viewModelScope.launch {
            progressRepository.saveBirthday(BirthdaySave(month = month, day = day))
            _backupFeedback.value = BackupFeedback.BirthdaySaved(month, day)
        }
    }

    fun clearBirthday() {
        viewModelScope.launch {
            progressRepository.clearBirthday()
            _backupFeedback.value = BackupFeedback.BirthdayCleared
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            progressRepository.clearAllProgress()
            _backupFeedback.value = BackupFeedback.ResetDone
        }
    }

    fun notifyBirthdayRequiredForExport() {
        _backupFeedback.value = BackupFeedback.BirthdayRequiredForExport
    }

    fun notifyClipboardUnavailable() {
        _backupFeedback.value = BackupFeedback.ClipboardUnavailable
    }

    fun exportToUri(module: BackupModule, uri: Uri, contentResolver: ContentResolver) {
        viewModelScope.launch {
            try {
                val json = prepareExportJson(module) ?: return@launch
                val wrote = withContext(Dispatchers.IO) {
                    val stream = contentResolver.openOutputStream(uri, "wt") ?: return@withContext false
                    stream.bufferedWriter().use { writer -> writer.write(json) }
                    true
                }
                _backupFeedback.value = if (wrote) {
                    BackupFeedback.ExportFileSuccess(module)
                } else {
                    BackupFeedback.ExportWriteFailed
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                _backupFeedback.value = BackupFeedback.ExportFileFailure(module)
            }
        }
    }

    fun stageImportFromUri(module: BackupModule, uri: Uri, contentResolver: ContentResolver) {
        viewModelScope.launch {
            try {
                val readResult = withContext(Dispatchers.IO) {
                    val stream = contentResolver.openInputStream(uri) ?: return@withContext ImportReadResult.ReadError
                    stream.use { input ->
                        val buffer = ByteArray(8 * 1024)
                        val out = ByteArrayOutputStream()
                        var total = 0
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            total += read
                            if (total > MAX_IMPORT_BYTES) {
                                return@withContext ImportReadResult.TooLarge
                            }
                            out.write(buffer, 0, read)
                        }
                        ImportReadResult.Success(out.toString(Charsets.UTF_8.name()))
                    }
                }
                when (readResult) {
                    ImportReadResult.TooLarge -> _backupFeedback.value = BackupFeedback.ImportTooLarge
                    ImportReadResult.ReadError -> _backupFeedback.value = BackupFeedback.ImportReadFailed
                    is ImportReadResult.Success -> _pendingImport.value = validatePendingImport(
                        module = module,
                        rawText = readResult.text,
                        fromClipboard = false,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: SaveFormatException) {
                _backupFeedback.value = BackupFeedback.SaveError(error)
            } catch (_: Throwable) {
                _backupFeedback.value = BackupFeedback.ImportFailure(module, fromClipboard = false)
            }
        }
    }

    fun stageImportFromRawText(module: BackupModule, rawText: String?) {
        if (rawText.isNullOrBlank()) {
            _backupFeedback.value = BackupFeedback.ClipboardEmpty
            return
        }
        viewModelScope.launch {
            try {
                _pendingImport.value = validatePendingImport(
                    module = module,
                    rawText = rawText,
                    fromClipboard = true,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (error: SaveFormatException) {
                _backupFeedback.value = BackupFeedback.SaveError(error)
            } catch (_: Throwable) {
                _backupFeedback.value = BackupFeedback.ImportFailure(module, fromClipboard = true)
            }
        }
    }

    fun dismissPendingImport() {
        _pendingImport.value = null
    }

    fun confirmPendingImport() {
        val pending = _pendingImport.value ?: return
        _pendingImport.value = null
        viewModelScope.launch {
            try {
                val previousJson = snapshotCurrentModuleJson(pending.module)
                applyImportedJson(pending.module, pending.rawText)
                _lastImportSnapshot.value = UndoImportSnapshot(
                    module = pending.module,
                    previousJson = previousJson,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (error: SaveFormatException) {
                _backupFeedback.value = BackupFeedback.SaveError(error)
            } catch (_: Throwable) {
                _backupFeedback.value = BackupFeedback.ImportFailure(pending.module, fromClipboard = pending.fromClipboard)
            }
        }
    }

    fun undoLastImport() {
        val snapshot = _lastImportSnapshot.value ?: return
        _lastImportSnapshot.value = null
        viewModelScope.launch {
            try {
                when (snapshot.module) {
                    BackupModule.All -> snapshot.previousJson?.let { progressRepository.importFullBundle(it) }
                    BackupModule.Museum -> snapshot.previousJson?.let { progressRepository.importMuseum(it) }
                    BackupModule.Songs -> snapshot.previousJson?.let { progressRepository.importSongs(it) }
                    BackupModule.Islanders -> snapshot.previousJson?.let { progressRepository.importIslanders(it) }
                    BackupModule.Cooking -> snapshot.previousJson?.let { progressRepository.importCooking(it) }
                    BackupModule.Birthday -> {
                        val prev = snapshot.previousJson
                        if (prev == null) {
                            progressRepository.clearBirthday()
                        } else {
                            progressRepository.importBirthday(prev)
                        }
                    }
                }
                _backupFeedback.value = BackupFeedback.ImportUndone(snapshot.module)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                _backupFeedback.value = BackupFeedback.ImportFailure(snapshot.module, fromClipboard = false)
            }
        }
    }

    private suspend fun validatePendingImport(
        module: BackupModule,
        rawText: String,
        fromClipboard: Boolean,
    ): PendingBackupImport = when (module) {
        BackupModule.All -> {
            val bundle = progressRepository.parseFullBundleImport(rawText)
            val count = bundle.museum.artworks.size +
                bundle.museum.critters.size +
                bundle.museum.fossils.size +
                bundle.songs.owned.size +
                bundle.islanders.metIds(IslandersGroup.Villagers).size +
                bundle.islanders.photoIds(IslandersGroup.Villagers).size +
                bundle.cooking.learned.size
            PendingBackupImport(
                module = module,
                rawText = rawText,
                incomingRecordCount = count,
                incomingBirthday = bundle.birthday,
                fromClipboard = fromClipboard,
            )
        }
        BackupModule.Museum -> {
            val save = progressRepository.parseMuseumImport(rawText)
            PendingBackupImport(
                module = module,
                rawText = rawText,
                incomingRecordCount = save.artworks.size + save.critters.size + save.fossils.size,
                fromClipboard = fromClipboard,
            )
        }
        BackupModule.Songs -> {
            val save = progressRepository.parseSongsImport(rawText)
            PendingBackupImport(
                module = module,
                rawText = rawText,
                incomingRecordCount = save.owned.size,
                fromClipboard = fromClipboard,
            )
        }
        BackupModule.Islanders -> {
            val save = progressRepository.parseIslandersImport(rawText)
            val count = save.metIds(IslandersGroup.Villagers).size +
                save.photoIds(IslandersGroup.Villagers).size +
                save.residents.size
            PendingBackupImport(
                module = module,
                rawText = rawText,
                incomingRecordCount = count,
                fromClipboard = fromClipboard,
            )
        }
        BackupModule.Cooking -> {
            val save = progressRepository.parseCookingImport(rawText)
            PendingBackupImport(
                module = module,
                rawText = rawText,
                incomingRecordCount = save.learned.size,
                fromClipboard = fromClipboard,
            )
        }
        BackupModule.Birthday -> {
            val save = progressRepository.parseBirthdayImport(rawText)
            PendingBackupImport(
                module = module,
                rawText = rawText,
                incomingRecordCount = 1,
                incomingBirthday = save,
                fromClipboard = fromClipboard,
            )
        }
    }

    private suspend fun snapshotCurrentModuleJson(module: BackupModule): String? = when (module) {
        BackupModule.All -> progressRepository.exportFullBundle()
        BackupModule.Museum -> progressRepository.exportMuseum()
        BackupModule.Songs -> progressRepository.exportSongs()
        BackupModule.Islanders -> progressRepository.exportIslanders()
        BackupModule.Cooking -> progressRepository.exportCooking()
        BackupModule.Birthday -> progressRepository.exportBirthday()
    }

    fun importFromUri(module: BackupModule, uri: Uri, contentResolver: ContentResolver) {
        viewModelScope.launch {
            try {
                val readResult = withContext(Dispatchers.IO) {
                    val stream = contentResolver.openInputStream(uri) ?: return@withContext ImportReadResult.ReadError
                    stream.use { input ->
                        val buffer = ByteArray(8 * 1024)
                        val out = ByteArrayOutputStream()
                        var total = 0
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            total += read
                            if (total > MAX_IMPORT_BYTES) {
                                return@withContext ImportReadResult.TooLarge
                            }
                            out.write(buffer, 0, read)
                        }
                        ImportReadResult.Success(out.toString(Charsets.UTF_8.name()))
                    }
                }
                when (readResult) {
                    ImportReadResult.TooLarge -> _backupFeedback.value = BackupFeedback.ImportTooLarge
                    ImportReadResult.ReadError -> _backupFeedback.value = BackupFeedback.ImportReadFailed
                    is ImportReadResult.Success -> applyImportedJson(module, readResult.text)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (error: SaveFormatException) {
                _backupFeedback.value = BackupFeedback.SaveError(error)
            } catch (_: Throwable) {
                _backupFeedback.value = BackupFeedback.ImportFailure(module, fromClipboard = false)
            }
        }
    }

    fun exportToClipboard(module: BackupModule, onReadyCopy: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val json = prepareExportJson(module) ?: return@launch
                onReadyCopy(json)
                _backupFeedback.value = BackupFeedback.CopySuccess(module)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                _backupFeedback.value = BackupFeedback.CopyFailure(module)
            }
        }
    }

    fun importFromRawText(module: BackupModule, rawText: String?) {
        if (rawText.isNullOrBlank()) {
            _backupFeedback.value = BackupFeedback.ClipboardEmpty
            return
        }
        viewModelScope.launch {
            try {
                applyImportedJson(module, rawText)
            } catch (e: CancellationException) {
                throw e
            } catch (error: SaveFormatException) {
                _backupFeedback.value = BackupFeedback.SaveError(error)
            } catch (_: Throwable) {
                _backupFeedback.value = BackupFeedback.ImportFailure(module, fromClipboard = true)
            }
        }
    }

    private suspend fun applyImportedJson(module: BackupModule, rawText: String) {
        when (module) {
            BackupModule.All -> progressRepository.importFullBundle(rawText)
            BackupModule.Museum -> progressRepository.importMuseum(rawText)
            BackupModule.Songs -> progressRepository.importSongs(rawText)
            BackupModule.Islanders -> progressRepository.importIslanders(rawText)
            BackupModule.Cooking -> progressRepository.importCooking(rawText)
            BackupModule.Birthday -> progressRepository.importBirthday(rawText)
        }
        _backupFeedback.value = BackupFeedback.ImportSuccess(module)
    }

    private suspend fun prepareExportJson(module: BackupModule): String? {
        return when (module) {
            BackupModule.All -> progressRepository.exportFullBundle()
            BackupModule.Museum -> progressRepository.exportMuseum()
            BackupModule.Songs -> progressRepository.exportSongs()
            BackupModule.Islanders -> progressRepository.exportIslanders()
            BackupModule.Cooking -> progressRepository.exportCooking()
            BackupModule.Birthday -> {
                val raw = progressRepository.exportBirthday()
                if (raw == null) {
                    notifyBirthdayRequiredForExport()
                }
                raw
            }
        }
    }

    fun clearBackupFeedback() {
        _backupFeedback.value = null
    }

    fun formatShareSummary(context: Context, summary: ArchiveSummaryUiState): String = buildString {
        val locale = AppLocaleManager.currentLocale(context)
        val hemi = context.getString(
            if (summary.hemisphere == Hemisphere.North) R.string.hemisphere_north else R.string.hemisphere_south,
        )
        appendLine(context.getString(R.string.share_header, hemi))
        appendLine(
            context.getString(
                R.string.share_museum,
                summary.museumDonatedCount,
                summary.museumTotalCount,
                summary.crittersDonated,
                summary.crittersTotal,
                summary.artworksDonated,
                summary.artworksTotal,
                summary.fossilsDonated,
                summary.fossilsTotal,
            ),
        )
        appendLine(context.getString(R.string.share_songs, summary.songsOwned, summary.songsTotal))
        appendLine(
            context.getString(
                R.string.share_islanders,
                summary.villagersMet,
                summary.villagersTotal,
                summary.villagerPhotos,
                summary.villagersTotal,
            ),
        )
        appendLine(context.getString(R.string.share_cooking, summary.cookingLearned, summary.recipesTotal))
        summary.birthday?.let {
            append(
                context.getString(
                    R.string.share_birthday,
                    BirthdayCalculator.formatMonthDay(it.month, it.day, locale),
                ),
            )
        }
    }.trim()

    private sealed interface ImportReadResult {
        data class Success(val text: String) : ImportReadResult
        data object TooLarge : ImportReadResult
        data object ReadError : ImportReadResult
    }

    private data class ArchiveProgressTuple(
        val museum: com.devil.acnhandbook.domain.save.MuseumSave,
        val songs: com.devil.acnhandbook.domain.save.MusicSave,
        val islanders: com.devil.acnhandbook.domain.save.IslandersSave,
        val cooking: com.devil.acnhandbook.domain.save.CookingSave,
        val birthday: BirthdaySave?,
    )

    private data class ContentTotals(
        val critters: Int = 200,
        val artworks: Int = 43,
        val fossils: Int = 73,
        val songs: Int = 107,
        val villagers: Int = 417,
        val recipes: Int = 141,
        val sourceCommit: String = "b4710f5",
    )

    companion object {
        private const val MAX_IMPORT_BYTES = 5 * 1024 * 1024
    }
}
