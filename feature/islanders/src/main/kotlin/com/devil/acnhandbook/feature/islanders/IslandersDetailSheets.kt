package com.devil.acnhandbook.feature.islanders

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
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
import com.devil.acnhandbook.domain.save.IslandersSave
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
    resident: Boolean,
    residentCount: Int,
    residentsOrdered: List<String>,
    allVillagers: List<Villager>,
    met: Boolean,
    hasPhoto: Boolean,
    onToggleResident: (String?) -> Unit,
    onToggleMet: () -> Unit,
    onTogglePhoto: () -> Unit,
    onOpenFavoriteSong: ((String) -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberAcnhModalSheetState()
    val haptic = LocalHapticFeedback.current
    var showHouse by remember(villager.id) { mutableStateOf(false) }
    var showReplaceDialog by remember(villager.id) { mutableStateOf(false) }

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
                    val villagerZodiac = remember(villager.birthdayMonth, villager.birthdayDay) {
                        BirthdayCalculator.zodiacSign(villager.birthdayMonth, villager.birthdayDay)
                    }
                    val birthdayLabel = buildString {
                        append(villager.birthday ?: BirthdayCalculator.formatMonthDayZh(villager.birthdayMonth, villager.birthdayDay))
                        daysUntilBirthday?.let { days ->
                            when (days) {
                                0 -> append(" · 今天生日")
                                in 1..30 -> append(" · 还有 $days 天")
                                else -> Unit
                            }
                        }
                    }
                    BirthdayDetailRow(
                        label = "生日",
                        dateText = birthdayLabel,
                        zodiacSign = villagerZodiac,
                    )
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
                        val jumpSongQuery = villager.favoriteSong ?: villager.favoriteSongEn
                        if (jumpSongQuery != null && onOpenFavoriteSong != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "喜欢的歌",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(68.dp),
                                )
                                Surface(
                                    onClick = { onOpenFavoriteSong(jumpSongQuery) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = AcnhIcons.Songs,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = songText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = "查看唱片 ›",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        } else {
                            DetailKeyValueRow("喜欢的歌", songText)
                        }
                    }
                    if (villager.styles.isNotEmpty()) {
                        DetailKeyValueRow("风格", villager.styles.joinToString("  "))
                    }
                    if (villager.colors.isNotEmpty()) {
                        VillagerPreferenceColorsRow(colors = villager.colors)
                    }
                }
            }

            val sayingZh = villager.favoriteSayingZh?.takeIf { it.isNotBlank() }
            val sayingEn = villager.favoriteSaying?.takeIf { it.isNotBlank() }
            if (sayingZh != null || sayingEn != null) {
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
                        if (sayingZh != null) {
                            Text(
                                text = "“$sayingZh”",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (sayingEn != null) {
                            Text(
                                text = "“$sayingEn”",
                                style = if (sayingZh != null) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = if (sayingZh != null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            if (resident) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleResident(null)
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("现居岛上 ($residentCount / ${IslandersSave.MAX_RESIDENTS}) · 点击移出")
                }
            } else if (residentCount < IslandersSave.MAX_RESIDENTS) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleResident(null)
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(AcnhIcons.Islanders, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("设为现居邻居 ($residentCount / ${IslandersSave.MAX_RESIDENTS})")
                }
            } else {
                OutlinedButton(
                    onClick = { showReplaceDialog = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(AcnhIcons.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("替换现居邻居 (已满 ${IslandersSave.MAX_RESIDENTS} / ${IslandersSave.MAX_RESIDENTS})")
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

    if (showReplaceDialog) {
        val villagerById = remember(allVillagers) { allVillagers.associateBy { it.id } }
        val currentResidents = remember(residentsOrdered, villagerById) {
            residentsOrdered.mapNotNull { villagerById[it] }
        }
        AlertDialog(
            onDismissRequest = { showReplaceDialog = false },
            title = { Text("小岛已住满 10 位邻居") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "选择一位要搬走的现居岛民，为 ${villager.name} 腾出空位",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    currentResidents.forEach { current ->
                        Surface(
                            onClick = {
                                showReplaceDialog = false
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleResident(current.id)
                            },
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AcnhAssetImage(
                                    assetPath = current.icon,
                                    contentDescription = current.name,
                                    modifier = Modifier.size(32.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = current.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = listOfNotNull(current.species, current.personality).joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = "替换",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showReplaceDialog = false }) {
                    Text("取消")
                }
            },
        )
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
                                text = if (npc.archiveStatus == Npc.ARCHIVE_CAMEO) "amiibo 客串" else "本作完全缺席",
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
                    val npcBirthdayText = remember(npc.birthday) {
                        BirthdayCalculator.formatMonthDayZh(npc.birthday) ?: npc.birthday ?: "生日不明"
                    }
                    val npcZodiac = remember(npc.birthday) {
                        BirthdayCalculator.zodiacSign(npc.birthday)
                    }
                    BirthdayDetailRow(
                        label = "生日",
                        dateText = npcBirthdayText,
                        zodiacSign = npcZodiac,
                    )
                    npc.currentStatus?.let { DetailKeyValueRow("本作现状", it) }
                    npc.description
                        ?.takeIf { it != npc.currentStatus }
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
private fun BirthdayDetailRow(
    label: String,
    dateText: String,
    zodiacSign: com.devil.acnhandbook.domain.ZodiacSign?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(68.dp),
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = dateText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (zodiacSign != null) {
                ZodiacBadge(sign = zodiacSign)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VillagerPreferenceColorsRow(colors: List<String>) {
    val darkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "偏好",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(68.dp),
        )
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            colors.forEach { colorName ->
                VillagerColorTextBadge(colorName = colorName, darkTheme = darkTheme)
            }
        }
    }
}

@Composable
private fun VillagerColorTextBadge(
    colorName: String,
    darkTheme: Boolean,
) {
    val palette = villagerColorStyle(colorName = colorName, darkTheme = darkTheme)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = palette.container,
        border = palette.border?.let { BorderStroke(1.dp, it) },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (palette.rainbowBrush != null) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.rainbowBrush),
                )
                Text(
                    text = colorName,
                    style = MaterialTheme.typography.bodyMedium.merge(
                        TextStyle(
                            brush = palette.rainbowBrush,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    ),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.dot)
                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                )
                Text(
                    text = colorName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.text,
                )
            }
        }
    }
}

private data class VillagerColorPalette(
    val text: Color,
    val dot: Color,
    val container: Color,
    val border: Color? = null,
    val rainbowBrush: Brush? = null,
)

private fun villagerColorStyle(colorName: String, darkTheme: Boolean): VillagerColorPalette {
    val rainbow = if (darkTheme) {
        listOf(Color(0xFFFF7B7B), Color(0xFFFFB74D), Color(0xFF81C784), Color(0xFF64B5F6), Color(0xFFCE93D8))
    } else {
        listOf(Color(0xFFD32F2F), Color(0xFFE65100), Color(0xFF2E7D32), Color(0xFF1565C0), Color(0xFF7B1FA2))
    }
    return when (colorName) {
        "粉色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFFF96BC) else Color(0xFFC2185B),
            dot = Color(0xFFF06292),
            container = if (darkTheme) Color(0xFF3E222E) else Color(0xFFFCE4EC),
        )
        "红色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFFF8686) else Color(0xFFC62828),
            dot = Color(0xFFE53935),
            container = if (darkTheme) Color(0xFF412121) else Color(0xFFFFEBEE),
        )
        "橙色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFFFAE5C) else Color(0xFFC65102),
            dot = Color(0xFFFB8C00),
            container = if (darkTheme) Color(0xFF402B19) else Color(0xFFFFF3E0),
        )
        "黄色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFFFDC5E) else Color(0xFF9C6900),
            dot = Color(0xFFFBC02D),
            container = if (darkTheme) Color(0xFF3C3318) else Color(0xFFFFF8E1),
        )
        "绿色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFF7FE394) else Color(0xFF1E7E34),
            dot = Color(0xFF43A047),
            container = if (darkTheme) Color(0xFF1D3824) else Color(0xFFE8F5E9),
        )
        "蓝色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFF80BEFF) else Color(0xFF1565C0),
            dot = Color(0xFF1E88E5),
            container = if (darkTheme) Color(0xFF1D3044) else Color(0xFFE3F2FD),
        )
        "紫色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFD69EFF) else Color(0xFF6A1B9A),
            dot = Color(0xFF8E24AA),
            container = if (darkTheme) Color(0xFF332140) else Color(0xFFF3E5F5),
        )
        "棕色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFD6A891) else Color(0xFF6D4C41),
            dot = Color(0xFF8D6E63),
            container = if (darkTheme) Color(0xFF382A24) else Color(0xFFEFEBE9),
        )
        "米色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFEBD2A9) else Color(0xFF85653B),
            dot = Color(0xFFD7BC91),
            container = if (darkTheme) Color(0xFF383227) else Color(0xFFF7F0E2),
        )
        "灰色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFC2C9D2) else Color(0xFF525A64),
            dot = Color(0xFF8C949E),
            container = if (darkTheme) Color(0xFF2D3136) else Color(0xFFECEFF2),
        )
        "黑色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFE6EAF0) else Color(0xFF1E2329),
            dot = Color(0xFF181B20),
            container = if (darkTheme) Color(0xFF23272D) else Color(0xFFE4E7EB),
            border = if (darkTheme) Color(0xFF525A65) else Color(0xFFBDC3CB),
        )
        "白色" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFF8FAFC) else Color(0xFF475569),
            dot = Color(0xFFFFFFFF),
            container = if (darkTheme) Color(0xFF353A42) else Color(0xFFF8FAFC),
            border = if (darkTheme) Color(0xFF646D7A) else Color(0xFFCBD5E1),
        )
        "彩色" -> VillagerColorPalette(
            text = rainbow.first(),
            dot = rainbow.first(),
            container = if (darkTheme) Color(0xFF2D2835) else Color(0xFFF5EFFA),
            rainbowBrush = Brush.linearGradient(rainbow),
        )
        else -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFDCE0E5) else Color(0xFF374151),
            dot = Color(0xFF9CA3AF),
            container = if (darkTheme) Color(0xFF2E3238) else Color(0xFFF3F4F6),
        )
    }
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
