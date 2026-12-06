package com.devil.acnhandbook.feature.islanders

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.rememberAcnhModalSheetState
import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.islanders.NpcPhotoSources
import com.devil.acnhandbook.domain.islanders.VillagerFilterState
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.NpcAccessEntry
import com.devil.acnhandbook.model.Villager
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun VillagerDetailSheet(
    villager: Villager,
    today: LocalDate,
    met: Boolean,
    hasPhoto: Boolean,
    onToggleMet: () -> Unit,
    onTogglePhoto: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    val haptic = LocalHapticFeedback.current
    var showHouse by remember(villager.id) { mutableStateOf(false) }

    val daysUntilBirthday = remember(villager.id, today) {
        if (BirthdayCalculator.isValid(villager.birthdayMonth, villager.birthdayDay)) {
            val next = BirthdayCalculator.nextBirthday(today, villager.birthdayMonth, villager.birthdayDay)
            ChronoUnit.DAYS.between(today, next).toInt()
        } else {
            null
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(72.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = villager.icon,
                        contentDescription = "${villager.name}头像",
                        modifier = Modifier.padding(6.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AcnhStatusTag(
                            text = listOfNotNull(villager.species, villager.personality).joinToString(" · "),
                            tone = AcnhTagTone.Accent,
                        )
                        villager.versionAdded?.let { ver ->
                            AcnhStatusTag(text = "Ver. $ver")
                        }
                    }
                    Text(
                        text = villager.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    villager.nameEn?.let { nameEn ->
                        Text(
                            text = nameEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (villager.photo != null || villager.house != null) {
                if (villager.photo != null && villager.house != null) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = !showHouse,
                            onClick = { showHouse = false },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        ) {
                            Text("居民照片")
                        }
                        SegmentedButton(
                            selected = showHouse,
                            onClick = { showHouse = true },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        ) {
                            Text("房屋外观")
                        }
                    }
                }

                val assetToShow = if (showHouse) villager.house ?: villager.photo else villager.photo ?: villager.house
                val showcaseCaption = when {
                    showHouse -> "岛上住宅外观"
                    hasPhoto -> "照片已归档"
                    else -> null
                }
                assetToShow?.let { assetPath ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    start = 10.dp,
                                    top = 10.dp,
                                    end = 10.dp,
                                    bottom = if (showcaseCaption != null) 10.dp else 18.dp,
                                ),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AnimatedContent(
                                    targetState = assetPath,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "villager_sheet_showcase",
                                ) { path ->
                                    Box(
                                        modifier = Modifier
                                            .size(176.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        AcnhAssetImage(
                                            assetPath = path,
                                            contentDescription = if (showHouse) "${villager.name}房屋外观" else "${villager.name}照片",
                                            modifier = Modifier
                                                .size(176.dp)
                                                .then(if (showHouse) Modifier.padding(10.dp) else Modifier),
                                            contentScale = ContentScale.Fit,
                                        )
                                    }
                                }
                                if (showcaseCaption != null) {
                                    Text(
                                        text = showcaseCaption,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val birthdayLabel = buildString {
                        append(villager.birthday ?: "${villager.birthdayMonth}月${villager.birthdayDay}日")
                        daysUntilBirthday?.let { days ->
                            when (days) {
                                0 -> append(" · 今天生日")
                                in 1..30 -> append(" · 还有 $days 天")
                                else -> Unit
                            }
                        }
                    }
                    DetailKeyValueRow("生日", birthdayLabel)
                    DetailKeyValueRow("性别", villager.gender ?: "未知")
                    DetailKeyValueRow("爱好", villager.hobby ?: "未知")
                    val catchphraseText = listOfNotNull(
                        villager.catchphraseZh?.let { "“$it”" },
                        villager.catchphrase,
                    ).joinToString(" · ")
                    if (catchphraseText.isNotEmpty()) {
                        DetailKeyValueRow("口头禅", catchphraseText)
                    }
                    val songText = listOfNotNull(villager.favoriteSong, villager.favoriteSongEn).joinToString(" · ")
                    if (songText.isNotEmpty()) {
                        DetailKeyValueRow("喜欢的歌", songText)
                    }
                }
            }

            if (villager.styles.isNotEmpty() || villager.colors.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    villager.styles.forEach { style ->
                        AcnhStatusTag(text = "风格 · $style", tone = AcnhTagTone.Accent, large = true)
                    }
                    villager.colors.forEach { color ->
                        AcnhStatusTag(text = "偏好 · $color", tone = AcnhTagTone.Neutral, large = true)
                    }
                }
            }

            villager.favoriteSaying?.let { saying ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "写真座右铭",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "“$saying”",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val metModifier = Modifier.weight(1f).heightIn(min = 48.dp)
                if (met) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleMet()
                        },
                        modifier = metModifier,
                    ) {
                        Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("已相遇")
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleMet()
                        },
                        modifier = metModifier,
                    ) {
                        Icon(AcnhIcons.Islanders, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("标记相遇")
                    }
                }

                val photoModifier = Modifier.weight(1f).heightIn(min = 48.dp)
                if (hasPhoto) {
                    FilledTonalButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePhoto()
                        },
                        modifier = photoModifier,
                    ) {
                        Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("已有照片")
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePhoto()
                        },
                        modifier = photoModifier,
                    ) {
                        Icon(AcnhIcons.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("获得照片")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun NpcDetailSheet(
    npc: Npc,
    accessEntry: NpcAccessEntry?,
    met: Boolean,
    hasPhoto: Boolean,
    onToggleMet: () -> Unit,
    onTogglePhoto: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    val haptic = LocalHapticFeedback.current
    val canTrack = npc.isActive || npc.archiveStatus == Npc.ARCHIVE_CAMEO
    val photoSources = remember(npc.id) { NpcPhotoSources.sourcesFor(npc.id) }
    val canTrackPhoto = photoSources.isNotEmpty()
    val currentStatusText = npc.currentStatus?.replace("amiibo", "联动卡片", ignoreCase = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(72.dp),
                ) {
                    AcnhAssetImage(
                        assetPath = npc.icon,
                        contentDescription = "${npc.name}角色图",
                        modifier = Modifier.padding(6.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (npc.isArchive) {
                            AcnhStatusTag(
                                text = if (npc.archiveStatus == Npc.ARCHIVE_CAMEO) "可短暂重逢" else "本作完全缺席",
                                tone = if (npc.archiveStatus == Npc.ARCHIVE_CAMEO) AcnhTagTone.Positive else AcnhTagTone.Caution,
                            )
                        } else {
                            npc.category?.let { cat ->
                                AcnhStatusTag(text = cat, tone = AcnhTagTone.Accent)
                            }
                        }
                        accessEntry?.version?.let { ver ->
                            AcnhStatusTag(text = "Ver. $ver")
                        }
                    }
                    Text(
                        text = npc.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    npc.nameEn?.takeIf { it != npc.name }?.let { nameEn ->
                        Text(
                            text = nameEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            npc.photo?.let { photoPath ->
                val photoCaption = when {
                    hasPhoto -> "照片已归档"
                    npc.isArchive && !canTrack -> "旧日档案"
                    else -> null
                }
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                start = 10.dp,
                                top = 10.dp,
                                end = 10.dp,
                                bottom = if (photoCaption != null) 10.dp else 18.dp,
                            ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(168.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center,
                            ) {
                                AcnhAssetImage(
                                    assetPath = photoPath,
                                    contentDescription = "${npc.name}照片",
                                    modifier = Modifier
                                        .size(168.dp)
                                        .then(if (canTrackPhoto) Modifier else Modifier.padding(12.dp)),
                                    contentScale = ContentScale.Fit,
                                )
                            }
                            if (photoCaption != null) {
                                Text(
                                    text = photoCaption,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    npc.role?.let { DetailKeyValueRow("职责", it) }
                    npc.location?.let { DetailKeyValueRow("地点", it) }
                    npc.species?.let { DetailKeyValueRow("种族", it) }
                    DetailKeyValueRow("生日", npc.birthday ?: "生日不明")
                    currentStatusText?.let { DetailKeyValueRow("本作现状", it) }
                    npc.description
                        ?.replace("amiibo", "联动卡片", ignoreCase = true)
                        ?.takeIf { it != currentStatusText }
                        ?.let { DetailKeyValueRow("服务内容", it) }
                }
            }

            if (canTrackPhoto) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "照片来源",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = photoSources.joinToString("、"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            accessEntry?.unlock?.let { unlock ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "首次相遇与解锁条件",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = unlock,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            accessEntry?.tip?.let { tip ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = tip.title ?: "机制提示",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold,
                        )
                        tip.text?.let { text ->
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            if (npc.functionalHistory.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "历代作品档案",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        npc.functionalHistory.forEach { entry ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "${entry.platform} · ${entry.game}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = entry.role,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (canTrack) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val metMod = Modifier.weight(1f).heightIn(min = 48.dp)
                    if (met) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleMet()
                            },
                            modifier = metMod,
                        ) {
                            Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("已相遇")
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleMet()
                            },
                            modifier = metMod,
                        ) {
                            Icon(AcnhIcons.Islanders, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("标记相遇")
                        }
                    }

                    if (canTrackPhoto) {
                        val photoMod = Modifier.weight(1f).heightIn(min = 48.dp)
                        if (hasPhoto) {
                            FilledTonalButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTogglePhoto()
                                },
                                modifier = photoMod,
                            ) {
                                Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("已有照片")
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTogglePhoto()
                                },
                                modifier = photoMod,
                            ) {
                                Icon(AcnhIcons.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("获得照片")
                            }
                        }
                    }
                }
                if (!canTrackPhoto) {
                    AcnhStatusTag(
                        text = "该角色在本作无官方照片道具，仅可记录相遇",
                        tone = AcnhTagTone.Neutral,
                        large = true,
                    )
                }
            } else {
                AcnhStatusTag(
                    text = "该角色仅在早期主机作品登场，本作无法记录相遇与照片",
                    tone = AcnhTagTone.Caution,
                    large = true,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun VillagerFilterSheet(
    filters: VillagerFilterState,
    resultCount: Int,
    speciesOptions: List<NamedFilterOption>,
    personalityOptions: List<NamedFilterOption>,
    genderOptions: List<NamedFilterOption>,
    hobbyOptions: List<NamedFilterOption>,
    onPersonalityChange: (String?) -> Unit,
    onGenderChange: (String?) -> Unit,
    onHobbyChange: (String?) -> Unit,
    onBirthdayMonthChange: (Int?) -> Unit,
    onSpeciesChange: (String?) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
                    text = "筛选岛民条件",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (filters.hasAnyFilter) {
                    TextButton(onClick = onReset) {
                        Text("全部重置")
                    }
                }
            }

            FilterSectionLabel("性格")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                personalityOptions.forEach { opt ->
                    val selected = filters.personalityEn == opt.value
                    FilterChip(
                        selected = selected,
                        onClick = { onPersonalityChange(if (selected) null else opt.value) },
                        label = { Text(opt.label) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterSectionLabel("性别")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        genderOptions.forEach { opt ->
                            val selected = filters.genderEn == opt.value
                            FilterChip(
                                selected = selected,
                                onClick = { onGenderChange(if (selected) null else opt.value) },
                                label = { Text(opt.label) },
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(2f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterSectionLabel("爱好")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        hobbyOptions.forEach { opt ->
                            val selected = filters.hobbyEn == opt.value
                            FilterChip(
                                selected = selected,
                                onClick = { onHobbyChange(if (selected) null else opt.value) },
                                label = { Text(opt.label) },
                            )
                        }
                    }
                }
            }

            FilterSectionLabel("生日月份")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..12).chunked(4).forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowMonths.forEach { month ->
                            val selected = filters.birthdayMonth == month
                            FilterChip(
                                selected = selected,
                                onClick = { onBirthdayMonthChange(if (selected) null else month) },
                                label = {
                                    Text(
                                        text = "${month}月",
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            FilterSectionLabel("种族 (${speciesOptions.size} 种)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                speciesOptions.forEach { opt ->
                    val selected = filters.speciesEn == opt.value
                    FilterChip(
                        selected = selected,
                        onClick = { onSpeciesChange(if (selected) null else opt.value) },
                        label = { Text(opt.label) },
                    )
                }
            }

            HorizontalDivider()
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text("查看匹配结果 ($resultCount 位)")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BirthdayPickerSheet(
    initialMonth: Int,
    initialDay: Int?,
    onSave: (month: Int, day: Int) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    val haptic = LocalHapticFeedback.current
    var month by remember(initialMonth) { mutableIntStateOf(initialMonth.coerceIn(1, 12)) }
    val maxDay = when (month) {
        2 -> 29
        4, 6, 9, 11 -> 30
        else -> 31
    }
    var day by remember(initialDay, month) {
        mutableIntStateOf((initialDay ?: 1).coerceIn(1, maxDay))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
                    text = "设置你的生日",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(
                    onClick = {
                        onClear()
                        onDismiss()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text("清除记录")
                }
            }

            FilterSectionLabel("月份")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..12).chunked(4).forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowMonths.forEach { m ->
                            FilterChip(
                                selected = month == m,
                                onClick = {
                                    month = m
                                    val newMax = when (m) {
                                        2 -> 29
                                        4, 6, 9, 11 -> 30
                                        else -> 31
                                    }
                                    if (day > newMax) day = newMax
                                },
                                label = { Text("${m}月") },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            FilterSectionLabel("日期 (${month}月共 $maxDay 天)")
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
                                    .height(40.dp),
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

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave(month, day)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text("保存为 ${month} 月 ${day} 日")
            }
        }
    }
}

@Composable
private fun FilterSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(68.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}
