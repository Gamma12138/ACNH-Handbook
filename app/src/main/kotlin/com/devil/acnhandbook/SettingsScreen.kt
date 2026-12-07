package com.devil.acnhandbook

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAlertDialog
import com.devil.acnhandbook.designsystem.AcnhButton
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhContentContainer
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHemisphereGlobeIcon
import com.devil.acnhandbook.designsystem.AcnhIconButton
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.AcnhProgressBar
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhStyleRegistry
import com.devil.acnhandbook.designsystem.AcnhSwitch
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.AcnhTextButton
import com.devil.acnhandbook.designsystem.LocalAppDesignStyle
import com.devil.acnhandbook.designsystem.acnhRoundedShape
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.extra.SuperSwitch
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.ThemeColorMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    themeColorMode: ThemeColorMode,
    appDesignStyle: AppDesignStyle,
    dynamicColor: Boolean,
    summary: ArchiveSummaryUiState,
    feedback: BackupFeedback?,
    onSelectThemeColorMode: (ThemeColorMode) -> Unit,
    onSelectAppDesignStyle: (AppDesignStyle) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectHemisphere: (Hemisphere) -> Unit,
    onSaveBirthday: (Int, Int) -> Unit,
    onClearBirthday: () -> Unit,
    onNotifyBirthdayRequiredForExport: () -> Unit,
    onNotifyClipboardUnavailable: () -> Unit = {},
    onDismissFeedback: () -> Unit = {},
    onExportToUri: (BackupModule, Uri, ContentResolver) -> Unit,
    onImportFromUri: (BackupModule, Uri, ContentResolver) -> Unit,
    onExportToClipboard: (BackupModule, (String) -> Unit) -> Unit,
    onImportFromRawText: (BackupModule, String?) -> Unit,
    onBuildShareText: () -> String,
    onResetAllData: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    nestedScrollConnection: NestedScrollConnection? = null,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    var selectedModule by rememberSaveable { mutableStateOf(BackupModule.All) }
    var showBirthdayDialog by rememberSaveable { mutableStateOf(false) }
    var showResetConfirmDialog by rememberSaveable { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            onExportToUri(selectedModule, uri, context.contentResolver)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onImportFromUri(selectedModule, uri, context.contentResolver)
        }
    }

    AcnhContentContainer {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(AcnhTestTags.SETTINGS_LIST)
                    .then(nestedScrollConnection?.let { Modifier.nestedScroll(it) } ?: Modifier)
                    .acnhVerticalScroll(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = if (feedback != null) 96.dp else 14.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
            item(key = "section_appearance") {
                SettingsSectionCard(
                    title = "外观与风格",
                    icon = AcnhIcons.Palette,
                ) {
                    Text(
                        text = "颜色模式",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AcnhSegmentedTabs(
                        options = ThemeColorMode.entries.map { it.label() },
                        selectedIndex = ThemeColorMode.entries.indexOf(themeColorMode),
                        onSelect = { index ->
                            val mode = ThemeColorMode.entries[index]
                            if (themeColorMode != mode) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectThemeColorMode(mode)
                            }
                        },
                        leadingIcons = ThemeColorMode.entries.map { it.iconVector() },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        if (isMiuix) {
                            SuperSwitch(
                                checked = false,
                                onCheckedChange = {},
                                enabled = false,
                                title = "Material You 动态配色",
                                summary = "Miuix 风格固定使用 HyperOS 中性画布与品牌绿，仅在 Material Design 3 下生效",
                                insideMargin = PaddingValues(vertical = 4.dp),
                                modifier = Modifier
                                    .testTag(AcnhTestTags.SETTINGS_DYNAMIC_COLOR)
                                    .semantics { disabled() },
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "Material You 动态配色",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "提取当前系统壁纸色系，关闭后恢复默认动森绿主题",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                AcnhSwitch(
                                    checked = dynamicColor,
                                    onCheckedChange = { enabled ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleDynamicColor(enabled)
                                    },
                                    modifier = Modifier.testTag(AcnhTestTags.SETTINGS_DYNAMIC_COLOR),
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "应用界面风格",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        AcnhStyleRegistry.renderers.forEach { renderer ->
                            UiStyleOptionRow(
                                displayName = renderer.displayName,
                                summary = renderer.summary,
                                badgeText = when {
                                    appDesignStyle == renderer.style -> "当前使用"
                                    !renderer.isAvailable -> "接口预留"
                                    else -> null
                                },
                                selected = appDesignStyle == renderer.style,
                                onClick = {
                                    if (appDesignStyle != renderer.style) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectAppDesignStyle(renderer.style)
                                    }
                                },
                                modifier = Modifier.testTag(AcnhTestTags.settingsStyleOption(renderer.style.wire)),
                            )
                        }

                        val activeRenderer = AcnhStyleRegistry.resolve(appDesignStyle)
                        AnimatedVisibility(visible = !activeRenderer.isAvailable) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = "已选中 ${activeRenderer.displayName} 风格接口；当前未引入外部组件库，暂以 Material Design 3 兼容渲染",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                )
                            }
                        }
                    }
                }
            }

            item(key = "section_island") {
                SettingsSectionCard(
                    title = "小岛与玩家偏好",
                    icon = AcnhIcons.CalendarToday,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "所在半球",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "同步作用于图鉴可抓时段与岛民活动日历",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Surface(
                                onClick = {
                                    val next = if (summary.hemisphere == Hemisphere.North) {
                                        Hemisphere.South
                                    } else {
                                        Hemisphere.North
                                    }
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectHemisphere(next)
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AcnhHemisphereGlobeIcon(
                                        isNorth = summary.hemisphere == Hemisphere.North,
                                        tint = MaterialTheme.colorScheme.primary,
                                        contentDescription = if (summary.hemisphere == Hemisphere.North) {
                                            "当前北半球，点按切换为南半球"
                                        } else {
                                            "当前南半球，点按切换为北半球"
                                        },
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                        }
                        AcnhSegmentedTabs(
                            options = listOf("北半球", "南半球"),
                            selectedIndex = if (summary.hemisphere == Hemisphere.North) 0 else 1,
                            onSelect = { index ->
                                val hemisphere = Hemisphere.entries[index]
                                if (summary.hemisphere != hemisphere) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectHemisphere(hemisphere)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (isMiuix) {
                        SuperArrow(
                            title = "玩家生日",
                            summary = summary.birthday?.let { "${it.month} 月 ${it.day} 日" } ?: "未设置（用于岛民生日日历倒计时）",
                            onClick = { showBirthdayDialog = true },
                            insideMargin = PaddingValues(vertical = 4.dp),
                            modifier = Modifier.testTag(AcnhTestTags.SETTINGS_BIRTHDAY_ACTION),
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "玩家生日",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = summary.birthday?.let { "${it.month} 月 ${it.day} 日" } ?: "未设置（用于岛民生日日历倒计时）",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (summary.birthday != null) {
                                    AcnhTextButton(
                                        onClick = onClearBirthday,
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text("清除")
                                    }
                                }
                                AcnhOutlinedButton(
                                    onClick = { showBirthdayDialog = true },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag(AcnhTestTags.SETTINGS_BIRTHDAY_ACTION),
                                ) {
                                    Text(if (summary.birthday == null) "设置" else "修改")
                                }
                            }
                        }
                    }
                }
            }

            item(key = "section_backup") {
                SettingsSectionCard(
                    title = "存档概览与导入导出",
                    icon = AcnhIcons.Archive,
                ) {
                    ProgressRow(
                        label = "博物馆收集 (${if (summary.hemisphere == Hemisphere.North) "北半球" else "南半球"})",
                        current = summary.museumDonatedCount,
                        total = summary.museumTotalCount,
                        detail = "生物 ${summary.crittersDonated}/${summary.crittersTotal} · 艺术品 ${summary.artworksDonated}/${summary.artworksTotal} · 化石 ${summary.fossilsDonated}/${summary.fossilsTotal}",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProgressRow(
                        label = "K.K. 唱片",
                        current = summary.songsOwned,
                        total = summary.songsTotal,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProgressRow(
                        label = "岛民档案",
                        current = summary.villagersMet,
                        total = summary.villagersTotal,
                        detail = "已相遇 ${summary.villagersMet}/${summary.villagersTotal} · 已获照片 ${summary.villagerPhotos}/${summary.villagersTotal}",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProgressRow(
                        label = "料理食谱",
                        current = summary.cookingLearned,
                        total = summary.recipesTotal,
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "JSON 备份导出与恢复",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "支持导出全部进度合集，或单独导出与网页版互通的分模块 JSON 文件",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            BackupModule.entries.forEach { module ->
                                AcnhFilterChip(
                                    selected = selectedModule == module,
                                    onClick = { selectedModule = module },
                                    label = { Text(module.label) },
                                    unselectedContainerColor = if (isMiuix) {
                                        MiuixTheme.colorScheme.surfaceContainerHigh
                                    } else {
                                        null
                                    },
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AcnhButton(
                                onClick = {
                                    if (selectedModule == BackupModule.Birthday && summary.birthday == null) {
                                        onNotifyBirthdayRequiredForExport()
                                    } else {
                                        exportLauncher.launch(selectedModule.defaultFileName)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Text("导出 JSON")
                            }
                            AcnhOutlinedButton(
                                onClick = {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Text("导入恢复")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AcnhOutlinedButton(
                                onClick = {
                                    if (selectedModule == BackupModule.Birthday && summary.birthday == null) {
                                        onNotifyBirthdayRequiredForExport()
                                    } else {
                                        val clipManager = context.getSystemService(ClipboardManager::class.java)
                                        if (clipManager == null) {
                                            onNotifyClipboardUnavailable()
                                        } else {
                                            onExportToClipboard(selectedModule) { json ->
                                                clipManager.setPrimaryClip(
                                                    ClipData.newPlainText(
                                                        "acnh_backup_${selectedModule.name.lowercase()}",
                                                        json,
                                                    ),
                                                )
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Text("复制 JSON")
                            }
                            AcnhOutlinedButton(
                                onClick = {
                                    val clipManager = context.getSystemService(ClipboardManager::class.java)
                                    val clipText = clipManager?.primaryClip
                                        ?.takeIf { it.itemCount > 0 }
                                        ?.getItemAt(0)
                                        ?.coerceToText(context)
                                        ?.toString()
                                    onImportFromRawText(selectedModule, clipText)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Text("剪贴板导入")
                            }
                        }

                        AcnhTextButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, onBuildShareText())
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(sendIntent, "分享小岛图鉴进度"))
                                }
                            },
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Icon(
                                imageVector = AcnhIcons.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.size(6.dp))
                            Text("分享小岛进度摘要")
                        }
                    }
                }
            }

            item(key = "section_reset") {
                AcnhCard(
                    cornerRadius = 18.dp,
                    shape = MaterialTheme.shapes.large,
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = if (isMiuix) 0.92f else 0.55f),
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    border = if (isMiuix) null else BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    tonalElevation = 0.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = AcnhIcons.RestartAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "从头开始",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                            Text(
                                text = "清空博物馆、唱片、岛民、料理食谱、花卉进度、大头菜报价、好感度与生日，并重置为北半球",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.88f),
                            )
                        }
                        if (isMiuix) {
                            MiuixButton(
                                onClick = { showResetConfirmDialog = true },
                                cornerRadius = 16.dp,
                                colors = MiuixButtonDefaults.buttonColors(
                                    color = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ),
                                insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag(AcnhTestTags.SETTINGS_RESET_BUTTON),
                            ) {
                                Text("清空数据", color = MaterialTheme.colorScheme.onError)
                            }
                        } else {
                            Button(
                                onClick = { showResetConfirmDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag(AcnhTestTags.SETTINGS_RESET_BUTTON),
                            ) {
                                Text("清空数据")
                            }
                        }
                    }
                }
            }

            item(key = "section_about") {
                SettingsSectionCard(
                    title = "关于动森小手册",
                    icon = AcnhIcons.Info,
                ) {
                    AboutKeyValueRow(label = "应用名称", value = "动森小手册 · Island Field Notes")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    AboutKeyValueRow(label = "作者", value = "Gamma12138")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    AboutKeyValueRow(label = "应用版本", value = "v${BuildConfig.VERSION_NAME}")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    AboutKeyValueRow(label = "数据快照", value = summary.sourceCommit)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "已内置 ${summary.crittersTotal} 种生物、${summary.artworksTotal} 件艺术品、${summary.fossilsTotal} 件化石、${summary.songsTotal} 张唱片、${summary.villagersTotal} 位岛民与 ${summary.recipesTotal} 道料理食谱；全本地运行且零网络权限，你的进度仅保存于本机 DataStore",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(Modifier.height(12.dp))
            }
        }

            AnimatedVisibility(
                visible = feedback != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                feedback?.let { fb ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(AcnhTestTags.SETTINGS_SNACKBAR),
                        shape = acnhRoundedShape(16.dp),
                        shadowElevation = 6.dp,
                        color = if (fb.isError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        contentColor = if (fb.isError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = fb.message,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                            )
                            AcnhIconButton(onClick = onDismissFeedback) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "关闭提示",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBirthdayDialog) {
        BirthdayPickerSheet(
            initial = summary.birthday,
            onDismiss = { showBirthdayDialog = false },
            onSave = { month, day ->
                showBirthdayDialog = false
                onSaveBirthday(month, day)
            },
            onClear = {
                showBirthdayDialog = false
                onClearBirthday()
            },
        )
    }

    if (showResetConfirmDialog) {
        ResetProgressConfirmDialog(
            onDismiss = { showResetConfirmDialog = false },
            onConfirm = {
                showResetConfirmDialog = false
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onResetAllData()
            },
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        Column(modifier = Modifier.fillMaxWidth()) {
            MiuixSmallTitle(
                text = title,
                insideMargin = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
            )
            MiuixCard(
                insideMargin = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    content = content,
                )
            }
        }
    } else {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                content()
            }
        }
    }
}

@Composable
private fun UiStyleOptionRow(
    displayName: String,
    summary: String,
    badgeText: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    val containerColor = when {
        selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        isMiuix -> MiuixTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surfaceContainer
    }
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }

    Surface(
        shape = acnhRoundedShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isMiuix) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        )
                        .border(
                            width = if (selected) 0.dp else 1.5.dp,
                            color = if (selected) Color.Transparent else MaterialTheme.colorScheme.outline,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = AcnhIcons.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            } else {
                RadioButton(
                    selected = selected,
                    onClick = null,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (badgeText != null) {
                        AcnhStatusTag(
                            text = badgeText,
                            tone = if (selected) AcnhTagTone.Positive else AcnhTagTone.Neutral,
                        )
                    }
                }
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProgressRow(
    label: String,
    current: Int,
    total: Int,
    detail: String? = null,
) {
    val progress = if (total > 0) current.toFloat() / total.toFloat() else 0f
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "$current / $total",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        AcnhProgressBar(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth(),
        )
        if (detail != null) {
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AboutKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun BirthdayPickerSheet(
    initial: BirthdaySave?,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit,
    onClear: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var month by rememberSaveable(initial?.month) { mutableIntStateOf((initial?.month ?: 1).coerceIn(1, 12)) }
    val maxDay = maxDayOfMonth(month)
    var day by rememberSaveable(initial?.month, initial?.day) {
        val initialMonth = (initial?.month ?: 1).coerceIn(1, 12)
        mutableIntStateOf((initial?.day ?: 1).coerceIn(1, maxDayOfMonth(initialMonth)))
    }

    AcnhModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .acnhVerticalScroll()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "设置玩家生日",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (initial != null) {
                    AcnhTextButton(
                        onClick = onClear,
                        isDestructive = true,
                    ) {
                        Text("清除记录")
                    }
                }
            }

            Text(
                text = "月份",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..12).chunked(4).forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowMonths.forEach { m ->
                            AcnhFilterChip(
                                selected = month == m,
                                onClick = {
                                    month = m
                                    val newMax = maxDayOfMonth(m)
                                    if (day > newMax) day = newMax
                                },
                                label = { Text("${m}月") },
                                unselectedContainerColor = if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
                                    MiuixTheme.colorScheme.surfaceContainerHigh
                                } else {
                                    null
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Text(
                text = "日期 (${month}月共 $maxDay 天)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..maxDay).chunked(7).forEach { rowDays ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowDays.forEach { d ->
                            val selected = day == d
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    day = d
                                },
                                shape = MaterialTheme.shapes.small,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$d",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                }
                            }
                        }
                        repeat(7 - rowDays.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            AcnhButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave(month, day)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text("保存为 ${month} 月 ${day} 日")
            }
        }
    }
}

@Composable
private fun ResetProgressConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AcnhAlertDialog(
        onDismissRequest = onDismiss,
        title = "确定要从头开始吗",
        summary = "此操作将清空博物馆捐赠、K.K. 唱片收集、岛民与 NPC 相遇及照片记录、料理食谱已学会记录、花卉培育进度、大头菜报价、玩家生日与好感度模拟记录，并将半球重置为北半球；清空后无法撤销，建议先在上方导出 JSON 备份",
        confirmLabel = "确认从头开始",
        onConfirm = onConfirm,
        dismissLabel = "取消",
        isDestructive = true,
    )
}

private fun maxDayOfMonth(month: Int): Int = when (month) {
    2 -> 29
    4, 6, 9, 11 -> 30
    else -> 31
}

private fun ThemeColorMode.label(): String = when (this) {
    ThemeColorMode.System -> "跟随系统"
    ThemeColorMode.Light -> "亮色"
    ThemeColorMode.Dark -> "深色"
}

private fun ThemeColorMode.iconVector(): ImageVector = when (this) {
    ThemeColorMode.System -> AcnhIcons.BrightnessAuto
    ThemeColorMode.Light -> AcnhIcons.LightMode
    ThemeColorMode.Dark -> AcnhIcons.DarkMode
}
