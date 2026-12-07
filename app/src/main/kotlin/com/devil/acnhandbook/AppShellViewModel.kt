package com.devil.acnhandbook

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devil.acnhandbook.data.ContentDataSource
import com.devil.acnhandbook.data.store.ProgressRepository
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.domain.save.IslandersGroup
import com.devil.acnhandbook.model.AppDesignStyle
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
    val label: String,
    val defaultFileName: String,
) {
    All("全部合集", "acnh-handbook-backup.json"),
    Museum("博物馆", "acnh-museum-save.json"),
    Songs("K.K. 唱片", "acnh-songs-save.json"),
    Islanders("岛民与 NPC", "acnh-islanders-save.json"),
    Cooking("料理食谱", "acnh-cooking-save.json"),
    Birthday("玩家生日", "acnh-birthday-save.json"),
}

data class BackupFeedback(
    val isError: Boolean,
    val message: String,
)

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

@HiltViewModel
class AppShellViewModel @Inject constructor(
    private val contentRepository: ContentDataSource,
    private val progressRepository: ProgressRepository,
) : ViewModel() {
    private val totals = MutableStateFlow(ContentTotals())
    private val _backupFeedback = MutableStateFlow<BackupFeedback?>(null)
    val backupFeedback: StateFlow<BackupFeedback?> = _backupFeedback.asStateFlow()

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

    fun saveBirthday(month: Int, day: Int) {
        viewModelScope.launch {
            progressRepository.saveBirthday(BirthdaySave(month = month, day = day))
            _backupFeedback.value = BackupFeedback(
                isError = false,
                message = "已保存玩家生日：$month 月 $day 日",
            )
        }
    }

    fun clearBirthday() {
        viewModelScope.launch {
            progressRepository.clearBirthday()
            _backupFeedback.value = BackupFeedback(
                isError = false,
                message = "已清除玩家生日记录",
            )
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            progressRepository.clearAllProgress()
            _backupFeedback.value = BackupFeedback(
                isError = false,
                message = "已从头开始：全部小岛收集记录与进度已清空",
            )
        }
    }

    fun notifyBirthdayRequiredForExport() {
        _backupFeedback.value = BackupFeedback(
            isError = true,
            message = "尚未设置玩家生日，可先在上方设置后再导出",
        )
    }

    fun notifyClipboardUnavailable() {
        _backupFeedback.value = BackupFeedback(
            isError = true,
            message = "当前系统剪贴板不可用，请改用导出 JSON 文件",
        )
    }

    fun exportToUri(module: BackupModule, uri: Uri, contentResolver: ContentResolver) {
        viewModelScope.launch {
            try {
                val json = prepareExportJson(module) ?: return@launch
                withContext(Dispatchers.IO) {
                    contentResolver.openOutputStream(uri, "wt")?.bufferedWriter()?.use { writer ->
                        writer.write(json)
                    } ?: error("无法写入目标文件")
                }
                _backupFeedback.value = BackupFeedback(
                    isError = false,
                    message = "已导出${module.label} JSON 备份文件",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                _backupFeedback.value = BackupFeedback(
                    isError = true,
                    message = error.message ?: "导出${module.label}备份失败",
                )
            }
        }
    }

    fun importFromUri(module: BackupModule, uri: Uri, contentResolver: ContentResolver) {
        viewModelScope.launch {
            try {
                val rawText = withContext(Dispatchers.IO) {
                    contentResolver.openInputStream(uri)?.use { stream ->
                        val buffer = ByteArray(8 * 1024)
                        val out = ByteArrayOutputStream()
                        var total = 0
                        while (true) {
                            val read = stream.read(buffer)
                            if (read <= 0) break
                            total += read
                            if (total > MAX_IMPORT_BYTES) {
                                error("所选文件体积超过 5 MB 上限，请确认选择了正确的 JSON 备份文件")
                            }
                            out.write(buffer, 0, read)
                        }
                        out.toString(Charsets.UTF_8.name())
                    } ?: error("无法读取所选文件")
                }
                applyImportedJson(module, rawText)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                _backupFeedback.value = BackupFeedback(
                    isError = true,
                    message = error.message ?: "无法识别该${module.label} JSON 备份文件",
                )
            }
        }
    }

    fun exportToClipboard(module: BackupModule, onReadyCopy: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val json = prepareExportJson(module) ?: return@launch
                onReadyCopy(json)
                _backupFeedback.value = BackupFeedback(
                    isError = false,
                    message = "已复制${module.label} JSON 到剪贴板",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                _backupFeedback.value = BackupFeedback(
                    isError = true,
                    message = error.message ?: "复制${module.label}备份失败",
                )
            }
        }
    }

    fun importFromRawText(module: BackupModule, rawText: String?) {
        if (rawText.isNullOrBlank()) {
            _backupFeedback.value = BackupFeedback(
                isError = true,
                message = "剪贴板中没有可导入的 JSON 内容",
            )
            return
        }
        viewModelScope.launch {
            try {
                applyImportedJson(module, rawText)
            } catch (e: CancellationException) {
                throw e
            } catch (error: Throwable) {
                _backupFeedback.value = BackupFeedback(
                    isError = true,
                    message = error.message ?: "无法识别剪贴板中的${module.label} JSON 内容",
                )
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
        _backupFeedback.value = BackupFeedback(
            isError = false,
            message = "已成功恢复${module.label}收集进度",
        )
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

    fun formatShareSummary(summary: ArchiveSummaryUiState): String = buildString {
        val hemi = if (summary.hemisphere == Hemisphere.North) "北半球" else "南半球"
        appendLine("动森小手册进度概览 ($hemi)")
        appendLine("博物馆：${summary.museumDonatedCount} / ${summary.museumTotalCount}（生物 ${summary.crittersDonated}/${summary.crittersTotal} · 艺术品 ${summary.artworksDonated}/${summary.artworksTotal} · 化石 ${summary.fossilsDonated}/${summary.fossilsTotal}）")
        appendLine("K.K. 唱片：${summary.songsOwned} / ${summary.songsTotal}")
        appendLine("岛民档案：已相遇 ${summary.villagersMet}/${summary.villagersTotal} · 已获照片 ${summary.villagerPhotos}/${summary.villagersTotal}")
        appendLine("料理食谱：已学会 ${summary.cookingLearned} / ${summary.recipesTotal}")
        summary.birthday?.let { append("玩家生日：${it.month} 月 ${it.day} 日") }
    }.trim()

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
