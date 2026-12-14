package com.devil.acnhandbook

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Intent
import android.content.res.Resources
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
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAlertDialog
import com.devil.acnhandbook.designsystem.AcnhButton
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhContentContainer
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHemisphereGlobeIcon
import com.devil.acnhandbook.designsystem.AcnhHorizontalDivider
import com.devil.acnhandbook.designsystem.AcnhIconButton
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhOrdinancePickerSheet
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
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.extra.SuperSwitch
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.save.BirthdaySave
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.AppDesignStyle
import com.devil.acnhandbook.model.AppLanguage
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.ThemeColorMode
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    themeColorMode: ThemeColorMode,
    appDesignStyle: AppDesignStyle,
    dynamicColor: Boolean,
    appLanguage: AppLanguage = AppLanguage.System,
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
    summary: ArchiveSummaryUiState,
    feedback: BackupFeedback?,
    pendingImport: PendingBackupImport? = null,
    canUndoImport: Boolean = false,
    onSelectThemeColorMode: (ThemeColorMode) -> Unit,
    onSelectAppDesignStyle: (AppDesignStyle) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectAppLanguage: (AppLanguage) -> Unit = {},
    onSelectIslandOrdinance: (IslandOrdinance) -> Unit = {},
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
    onConfirmPendingImport: () -> Unit = {},
    onDismissPendingImport: () -> Unit = {},
    onUndoLastImport: () -> Unit = {},
    onBuildShareText: () -> String,
    onResetAllData: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    nestedScrollConnection: NestedScrollConnection? = null,
) {
    val context = LocalContext.current
    val activeLocale = AppLocaleManager.currentLocale(context)
    val haptic = LocalHapticFeedback.current
    val isMiuix = LocalAppDesignStyle.current == AppDesignStyle.Miuix
    var selectedModule by rememberSaveable { mutableStateOf(BackupModule.All) }
    var showLanguageSheet by rememberSaveable { mutableStateOf(false) }
    var showOrdinanceSheet by rememberSaveable { mutableStateOf(false) }
    var showBirthdayDialog by rememberSaveable { mutableStateOf(false) }
    var showResetConfirmDialog by rememberSaveable { mutableStateOf(false) }
    val systemResolvedLanguageLabel = resolveSystemNativeLanguageLabel()
    val currentLanguageValue = when (appLanguage) {
        AppLanguage.System -> stringResource(
            R.string.settings_language_system_resolved,
            stringResource(R.string.settings_language_system),
            systemResolvedLanguageLabel,
        )
        else -> appLanguage.displayLabel()
    }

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
            val rowPadding = if (isMiuix) Modifier.padding(horizontal = 16.dp) else Modifier
            item(key = "section_appearance") {
                SettingsSectionCard(
                    title = stringResource(R.string.settings_section_appearance),
                    icon = AcnhIcons.Palette,
                    fullWidthRows = true,
                ) {
                    Text(
                        text = stringResource(R.string.settings_color_mode),
                        modifier = rowPadding,
                        style = if (isMiuix) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AcnhSegmentedTabs(
                        options = ThemeColorMode.entries.map { stringResource(it.labelRes()) },
                        selectedIndex = ThemeColorMode.entries.indexOf(themeColorMode),
                        onSelect = { index ->
                            val mode = ThemeColorMode.entries[index]
                            if (themeColorMode != mode) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectThemeColorMode(mode)
                            }
                        },
                        leadingIcons = ThemeColorMode.entries.map { it.iconVector() },
                        modifier = rowPadding.fillMaxWidth(),
                    )

                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (isMiuix) {
                        SuperArrow(
                            title = stringResource(R.string.settings_language),
                            summary = currentLanguageValue,
                            onClick = { showLanguageSheet = true },
                            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            modifier = Modifier.testTag(AcnhTestTags.SETTINGS_LANGUAGE_ACTION),
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(acnhRoundedShape(12.dp))
                                .clickable(role = Role.Button) { showLanguageSheet = true }
                                .heightIn(min = 48.dp)
                                .padding(vertical = 4.dp)
                                .testTag(AcnhTestTags.SETTINGS_LANGUAGE_ACTION),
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
                                    text = stringResource(R.string.settings_language),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = currentLanguageValue,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = AcnhIcons.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        if (isMiuix) {
                            SuperSwitch(
                                checked = false,
                                onCheckedChange = {},
                                enabled = false,
                                title = stringResource(R.string.settings_dynamic_color),
                                summary = stringResource(R.string.settings_dynamic_color_miuix_summary),
                                summaryColor = BasicComponentDefaults.summaryColor(
                                    disabledColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                ),
                                insideMargin = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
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
                                        text = stringResource(R.string.settings_dynamic_color),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = stringResource(R.string.settings_dynamic_color_md3_summary),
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

                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(modifier = rowPadding, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.settings_design_style),
                            style = if (isMiuix) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        AcnhStyleRegistry.renderers.forEach { renderer ->
                            UiStyleOptionRow(
                                displayName = renderer.displayName,
                                summary = stringResource(renderer.summaryRes),
                                badgeText = when {
                                    appDesignStyle == renderer.style -> stringResource(R.string.settings_style_active)
                                    !renderer.isAvailable -> stringResource(R.string.settings_style_reserved)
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
                                    text = stringResource(
                                        R.string.settings_style_fallback_notice,
                                        activeRenderer.displayName,
                                    ),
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
                    title = stringResource(R.string.settings_section_island),
                    icon = AcnhIcons.CalendarToday,
                    fullWidthRows = true,
                ) {
                    Column(modifier = rowPadding, verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    text = stringResource(R.string.settings_hemisphere),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(R.string.settings_hemisphere_summary),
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
                                        contentDescription = stringResource(
                                            if (summary.hemisphere == Hemisphere.North) {
                                                R.string.settings_hemisphere_toggle_to_south
                                            } else {
                                                R.string.settings_hemisphere_toggle_to_north
                                            },
                                        ),
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                        }
                        AcnhSegmentedTabs(
                            options = listOf(
                                stringResource(R.string.hemisphere_north),
                                stringResource(R.string.hemisphere_south),
                            ),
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

                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    val birthdaySummaryText = summary.birthday?.let {
                        BirthdayCalculator.formatMonthDay(it.month, it.day, activeLocale)
                    } ?: stringResource(R.string.settings_birthday_unset)
                    if (isMiuix) {
                        SuperArrow(
                            title = stringResource(R.string.settings_birthday),
                            summary = birthdaySummaryText,
                            onClick = { showBirthdayDialog = true },
                            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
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
                                    text = stringResource(R.string.settings_birthday),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = birthdaySummaryText,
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
                                        Text(stringResource(R.string.settings_birthday_clear))
                                    }
                                }
                                AcnhOutlinedButton(
                                    onClick = { showBirthdayDialog = true },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag(AcnhTestTags.SETTINGS_BIRTHDAY_ACTION),
                                ) {
                                    Text(
                                        stringResource(
                                            if (summary.birthday == null) {
                                                R.string.settings_birthday_set
                                            } else {
                                                R.string.settings_birthday_edit
                                            },
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    val ordinanceSummaryText = stringResource(islandOrdinance.labelRes())
                    if (isMiuix) {
                        SuperArrow(
                            title = stringResource(R.string.settings_ordinance),
                            summary = ordinanceSummaryText,
                            onClick = { showOrdinanceSheet = true },
                            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            modifier = Modifier.testTag(AcnhTestTags.SETTINGS_ORDINANCE_ACTION),
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(acnhRoundedShape(12.dp))
                                .clickable(role = Role.Button) { showOrdinanceSheet = true }
                                .heightIn(min = 48.dp)
                                .padding(vertical = 4.dp)
                                .testTag(AcnhTestTags.SETTINGS_ORDINANCE_ACTION),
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
                                    text = stringResource(R.string.settings_ordinance),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = ordinanceSummaryText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = AcnhIcons.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            item(key = "section_backup") {
                val hemiLabel = stringResource(
                    if (summary.hemisphere == Hemisphere.North) R.string.hemisphere_north else R.string.hemisphere_south,
                )
                val shareChooserTitle = stringResource(R.string.settings_share_chooser)
                SettingsSectionCard(
                    title = stringResource(R.string.settings_section_backup),
                    icon = AcnhIcons.Archive,
                    fullWidthRows = false,
                ) {
                    ProgressRow(
                        label = stringResource(R.string.settings_progress_museum, hemiLabel),
                        current = summary.museumDonatedCount,
                        total = summary.museumTotalCount,
                        detail = stringResource(
                            R.string.settings_progress_museum_detail,
                            summary.crittersDonated,
                            summary.crittersTotal,
                            summary.artworksDonated,
                            summary.artworksTotal,
                            summary.fossilsDonated,
                            summary.fossilsTotal,
                        ),
                    )
                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProgressRow(
                        label = stringResource(R.string.settings_progress_songs),
                        current = summary.songsOwned,
                        total = summary.songsTotal,
                    )
                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProgressRow(
                        label = stringResource(R.string.settings_progress_islanders),
                        current = summary.villagersMet,
                        total = summary.villagersTotal,
                        detail = stringResource(
                            R.string.settings_progress_islanders_detail,
                            summary.villagersMet,
                            summary.villagersTotal,
                            summary.villagerPhotos,
                            summary.villagersTotal,
                        ),
                    )
                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProgressRow(
                        label = stringResource(R.string.settings_progress_cooking),
                        current = summary.cookingLearned,
                        total = summary.recipesTotal,
                    )

                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.settings_backup_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.settings_backup_summary),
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
                                    label = { Text(stringResource(module.labelRes)) },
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
                                Text(stringResource(R.string.settings_backup_export_file))
                            }
                            AcnhOutlinedButton(
                                onClick = {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.settings_backup_import_file))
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
                                Text(stringResource(R.string.settings_backup_copy_json))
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
                                Text(stringResource(R.string.settings_backup_paste_json))
                            }
                        }

                        AcnhTextButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, onBuildShareText())
                                }
                                runCatching {
                                    context.startActivity(Intent.createChooser(sendIntent, shareChooserTitle))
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
                            Text(stringResource(R.string.settings_share_button))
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
                                    text = stringResource(R.string.settings_reset_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                            Text(
                                text = stringResource(R.string.settings_reset_summary),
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
                                Text(
                                    stringResource(R.string.settings_reset_button),
                                    color = MaterialTheme.colorScheme.onError,
                                )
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
                                Text(stringResource(R.string.settings_reset_button))
                            }
                        }
                    }
                }
            }

            item(key = "section_about") {
                SettingsSectionCard(
                    title = stringResource(R.string.settings_section_about),
                    icon = AcnhIcons.Info,
                    fullWidthRows = false,
                ) {
                    AboutKeyValueRow(
                        label = stringResource(R.string.settings_about_app_label),
                        value = stringResource(R.string.settings_about_app_value),
                    )
                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    AboutKeyValueRow(
                        label = stringResource(R.string.settings_about_author_label),
                        value = "Gamma12138",
                    )
                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    AboutKeyValueRow(
                        label = stringResource(R.string.settings_about_version_label),
                        value = "v${BuildConfig.VERSION_NAME}",
                    )
                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    AboutKeyValueRow(
                        label = stringResource(R.string.settings_about_snapshot_label),
                        value = summary.sourceCommit,
                    )
                    AcnhHorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = stringResource(
                            R.string.settings_about_footer,
                            summary.crittersTotal,
                            summary.artworksTotal,
                            summary.fossilsTotal,
                            summary.songsTotal,
                            summary.villagersTotal,
                            summary.recipesTotal,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(Modifier.height(12.dp))
            }
        }

            val motionScheme = MaterialTheme.motionScheme
            LaunchedEffect(feedback) {
                val fb = feedback ?: return@LaunchedEffect
                if (!fb.isError) {
                    delay(4_500L)
                    onDismissFeedback()
                }
            }
            AnimatedVisibility(
                visible = feedback != null,
                enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                    slideInVertically(motionScheme.defaultSpatialSpec()) { it / 2 },
                exit = fadeOut(motionScheme.fastEffectsSpec()) +
                    slideOutVertically(motionScheme.fastSpatialSpec()) { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                feedback?.let { fb ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(AcnhTestTags.SETTINGS_SNACKBAR)
                            .semantics { liveRegion = LiveRegionMode.Polite },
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
                                text = fb.resolveMessage(context),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                            )
                            if (canUndoImport && fb is BackupFeedback.ImportSuccess) {
                                AcnhTextButton(onClick = onUndoLastImport) {
                                    Text(
                                        text = stringResource(R.string.settings_feedback_undo),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            AcnhIconButton(onClick = onDismissFeedback) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.settings_dismiss_feedback),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLanguageSheet) {
        LanguagePickerSheet(
            selectedLanguage = appLanguage,
            systemResolvedLanguageLabel = systemResolvedLanguageLabel,
            onDismiss = { showLanguageSheet = false },
            onSelect = { language ->
                showLanguageSheet = false
                if (appLanguage != language) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectAppLanguage(language)
                }
            },
        )
    }

    if (showOrdinanceSheet) {
        AcnhOrdinancePickerSheet(
            selectedOrdinance = islandOrdinance,
            onSelect = { ordinance ->
                showOrdinanceSheet = false
                if (islandOrdinance != ordinance) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectIslandOrdinance(ordinance)
                }
            },
            onDismiss = { showOrdinanceSheet = false },
        )
    }

    pendingImport?.let { pending ->
        val moduleName = stringResource(pending.module.labelRes)
        val confirmSummary = if (pending.module == BackupModule.Birthday && pending.incomingBirthday != null) {
            stringResource(
                R.string.settings_import_confirm_birthday_summary,
                BirthdayCalculator.formatMonthDay(
                    pending.incomingBirthday.month,
                    pending.incomingBirthday.day,
                    activeLocale,
                ),
            )
        } else {
            pluralStringResource(
                R.plurals.settings_import_confirm_summary,
                pending.incomingRecordCount,
                moduleName,
                pending.incomingRecordCount,
            )
        }
        AcnhAlertDialog(
            onDismissRequest = onDismissPendingImport,
            title = stringResource(R.string.settings_import_confirm_title, moduleName),
            summary = confirmSummary,
            confirmLabel = stringResource(R.string.settings_import_confirm_action),
            onConfirm = onConfirmPendingImport,
            dismissLabel = stringResource(R.string.settings_dialog_cancel),
            isDestructive = true,
        )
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
    fullWidthRows: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (LocalAppDesignStyle.current == AppDesignStyle.Miuix) {
        Column(modifier = Modifier.fillMaxWidth()) {
            MiuixSmallTitle(
                text = title,
                insideMargin = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
            )
            MiuixCard(
                insideMargin = if (fullWidthRows) PaddingValues(vertical = 16.dp) else PaddingValues(16.dp),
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
        border = if (isMiuix) null else BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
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
    val context = LocalContext.current
    val activeLocale = AppLocaleManager.currentLocale(context)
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
                    text = stringResource(R.string.settings_birthday_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (initial != null) {
                    AcnhTextButton(
                        onClick = onClear,
                        isDestructive = true,
                    ) {
                        Text(stringResource(R.string.settings_birthday_clear_record))
                    }
                }
            }

            Text(
                text = stringResource(R.string.settings_birthday_month),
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
                                label = { Text(formatShortMonth(m, activeLocale)) },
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
                text = stringResource(R.string.settings_birthday_day_header, maxDay),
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
                Text(
                    stringResource(
                        R.string.settings_birthday_save_action,
                        BirthdayCalculator.formatMonthDay(month, day, activeLocale),
                    ),
                )
            }
        }
    }
}

@Composable
private fun LanguagePickerSheet(
    selectedLanguage: AppLanguage,
    systemResolvedLanguageLabel: String,
    onDismiss: () -> Unit,
    onSelect: (AppLanguage) -> Unit,
) {
    AcnhModalBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.settings_language),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_language_summary),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val summary = when (lang) {
                        AppLanguage.System -> stringResource(
                            R.string.settings_language_system_subtitle,
                            systemResolvedLanguageLabel,
                        )
                        AppLanguage.ZhHans -> stringResource(R.string.settings_language_sub_zh_hans)
                        AppLanguage.ZhHant -> stringResource(R.string.settings_language_sub_zh_hant)
                        AppLanguage.Japanese -> stringResource(R.string.settings_language_sub_ja)
                        AppLanguage.English -> stringResource(R.string.settings_language_sub_en)
                    }
                    UiStyleOptionRow(
                        displayName = lang.displayLabel(),
                        summary = summary,
                        badgeText = null,
                        selected = selectedLanguage == lang,
                        onClick = { onSelect(lang) },
                        modifier = Modifier.testTag(AcnhTestTags.settingsLanguageOption(lang.wire)),
                    )
                }
            }
        }
    }
}

private fun resolveSystemNativeLanguageLabel(): String {
    val systemLocale = Resources.getSystem().configuration.locales.let { list ->
        if (!list.isEmpty) list[0] else Locale.getDefault()
    }
    return when (AppLanguage.resolveOverlayKey(systemLocale)) {
        "zh-Hans" -> "简体中文"
        "zh-Hant" -> "繁體中文"
        "ja" -> "日本語"
        else -> "English"
    }
}

@Composable
private fun ResetProgressConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AcnhAlertDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.settings_reset_dialog_title),
        summary = stringResource(R.string.settings_reset_dialog_summary),
        confirmLabel = stringResource(R.string.settings_reset_dialog_confirm),
        onConfirm = onConfirm,
        dismissLabel = stringResource(R.string.settings_dialog_cancel),
        isDestructive = true,
    )
}

private fun maxDayOfMonth(month: Int): Int = when (month) {
    2 -> 29
    4, 6, 9, 11 -> 30
    else -> 31
}

private fun formatShortMonth(month: Int, locale: Locale): String {
    val lang = locale.language.lowercase(Locale.ROOT)
    return if (lang == "zh" || lang == "ja") "${month}月" else Month.of(month).getDisplayName(TextStyle.SHORT, locale)
}

private fun ThemeColorMode.labelRes(): Int = when (this) {
    ThemeColorMode.System -> R.string.settings_theme_system
    ThemeColorMode.Light -> R.string.settings_theme_light
    ThemeColorMode.Dark -> R.string.settings_theme_dark
}

@Composable
private fun AppLanguage.displayLabel(): String = when (this) {
    AppLanguage.System -> stringResource(R.string.settings_language_system)
    AppLanguage.ZhHans -> "简体中文"
    AppLanguage.ZhHant -> "繁體中文"
    AppLanguage.Japanese -> "日本語"
    AppLanguage.English -> "English"
}

private fun ThemeColorMode.iconVector(): ImageVector = when (this) {
    ThemeColorMode.System -> AcnhIcons.BrightnessAuto
    ThemeColorMode.Light -> AcnhIcons.LightMode
    ThemeColorMode.Dark -> AcnhIcons.DarkMode
}

private fun IslandOrdinance.labelRes(): Int = when (this) {
    IslandOrdinance.None -> R.string.settings_ordinance_none
    IslandOrdinance.EarlyBird -> R.string.settings_ordinance_early_bird
    IslandOrdinance.NightOwl -> R.string.settings_ordinance_night_owl
    IslandOrdinance.BeautifulIsland -> R.string.settings_ordinance_beautiful
    IslandOrdinance.BellBoom -> R.string.settings_ordinance_bell_boom
}
