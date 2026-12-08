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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAlertDialog
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhButton
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhModalBottomSheet
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.AcnhSegmentedTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.AcnhTestTags
import com.devil.acnhandbook.designsystem.AcnhTextButton
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.islanders.NpcPhotoSources
import com.devil.acnhandbook.domain.islanders.VillagerDailySchedule
import com.devil.acnhandbook.domain.islanders.VillagerFilterState
import com.devil.acnhandbook.domain.islanders.VillagerSchedule
import com.devil.acnhandbook.domain.save.IslandersSave
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.NpcAccessEntry
import com.devil.acnhandbook.model.Villager
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun VillagerDetailSheet(
    villager: Villager,
    today: LocalDate,
    currentTime: LocalTime,
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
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

    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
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
                        contentDescription = stringResource(R.string.islanders_detail_avatar_cd, villager.name),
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
                    villager.nameEn
                        ?.takeIf { !it.equals(villager.name, ignoreCase = true) }
                        ?.let { nameEn ->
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
                    AcnhSegmentedTabs(
                        options = listOf(
                            stringResource(R.string.islanders_detail_tab_photo),
                            stringResource(R.string.islanders_detail_tab_house),
                        ),
                        selectedIndex = if (showHouse) 1 else 0,
                        onSelect = { showHouse = it == 1 },
                        modifier = Modifier.fillMaxWidth(),
                        compact = true,
                    )
                }

                val assetToShow = if (showHouse) villager.house ?: villager.photo else villager.photo ?: villager.house
                val showcaseCaption = when {
                    showHouse -> stringResource(R.string.islanders_detail_caption_house)
                    hasPhoto -> stringResource(R.string.islanders_detail_caption_photo_owned)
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
                                            contentDescription = stringResource(
                                                if (showHouse) R.string.islanders_detail_house_cd else R.string.islanders_detail_photo_cd,
                                                villager.name,
                                            ),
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
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val locale = currentUiLocale()
                    val villagerZodiac = remember(villager.birthdayMonth, villager.birthdayDay) {
                        BirthdayCalculator.zodiacSign(villager.birthdayMonth, villager.birthdayDay)
                    }
                    val formattedBaseDate = if (BirthdayCalculator.isValid(villager.birthdayMonth, villager.birthdayDay)) {
                        BirthdayCalculator.formatMonthDay(villager.birthdayMonth, villager.birthdayDay, locale)
                    } else {
                        villager.birthday.orEmpty()
                    }
                    val birthdaySuffix = when (daysUntilBirthday) {
                        0 -> stringResource(R.string.islanders_detail_bday_today_suffix)
                        in 1..30 -> stringResource(R.string.islanders_detail_bday_days_suffix, daysUntilBirthday ?: 0)
                        else -> ""
                    }
                    BirthdayDetailRow(
                        label = stringResource(R.string.islanders_detail_label_birthday),
                        dateText = "$formattedBaseDate$birthdaySuffix",
                        zodiacSign = villagerZodiac,
                    )
                    DetailKeyValueRow(
                        stringResource(R.string.islanders_detail_label_gender),
                        villager.gender ?: stringResource(R.string.islanders_detail_unknown),
                    )
                    DetailKeyValueRow(
                        stringResource(R.string.islanders_detail_label_hobby),
                        villager.hobby ?: stringResource(R.string.islanders_detail_unknown),
                    )
                    val villagerSchedule = remember(villager.personalityEn) {
                        VillagerSchedule.forPersonality(villager.personalityEn)
                    }
                    if (villagerSchedule != null) {
                        VillagerScheduleDetailRow(
                            label = stringResource(R.string.islanders_detail_label_schedule),
                            schedule = villagerSchedule,
                            currentTime = currentTime,
                            islandOrdinance = islandOrdinance,
                        )
                    }
                    val localizedPhrase = villager.catchphraseZh?.takeIf { it.isNotBlank() }
                    val rawPhrase = villager.catchphrase?.takeIf {
                        it.isNotBlank() && !it.equals(localizedPhrase, ignoreCase = true)
                    }
                    val catchphraseText = listOfNotNull(
                        localizedPhrase?.let { stringResource(R.string.islanders_quote_format, it) },
                        rawPhrase,
                    ).joinToString(" · ")
                    if (catchphraseText.isNotEmpty()) {
                        DetailKeyValueRow(stringResource(R.string.islanders_detail_label_catchphrase), catchphraseText)
                    }
                    val songText = listOfNotNull(
                        villager.favoriteSong,
                        villager.favoriteSongEn?.takeIf { !it.equals(villager.favoriteSong, ignoreCase = true) },
                    ).joinToString(" · ")
                    if (songText.isNotEmpty()) {
                        val jumpSongQuery = villager.favoriteSong ?: villager.favoriteSongEn
                        if (jumpSongQuery != null && onOpenFavoriteSong != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.islanders_detail_label_song),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(68.dp),
                                )
                                Surface(
                                    onClick = { onOpenFavoriteSong(jumpSongQuery) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag(AcnhTestTags.VILLAGER_FAVORITE_SONG_BUTTON),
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
                                            text = stringResource(R.string.islanders_detail_open_song),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        } else {
                            DetailKeyValueRow(stringResource(R.string.islanders_detail_label_song), songText)
                        }
                    }
                    if (villager.styles.isNotEmpty()) {
                        DetailKeyValueRow(
                            stringResource(R.string.islanders_detail_label_style),
                            villager.styles.joinToString("  "),
                        )
                    }
                    if (villager.colors.isNotEmpty()) {
                        VillagerPreferenceColorsRow(colors = villager.colors)
                    }
                }
            }

            val isChineseLocale = currentUiLocale().language.equals("zh", ignoreCase = true)
            val sayingZh = if (isChineseLocale) {
                villager.favoriteSayingZh?.takeIf { it.isNotBlank() }
            } else {
                null
            }
            val sayingEn = villager.favoriteSaying?.takeIf {
                it.isNotBlank() && !it.equals(sayingZh, ignoreCase = true)
            }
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
                            text = stringResource(R.string.islanders_detail_saying_title),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (sayingZh != null) {
                            Text(
                                text = stringResource(R.string.islanders_quote_format, sayingZh),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (sayingEn != null) {
                            Text(
                                text = stringResource(R.string.islanders_quote_format, sayingEn),
                                style = if (sayingZh != null) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = if (sayingZh != null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            if (resident) {
                AcnhButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleResident(null)
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(
                            R.string.islanders_detail_resident_remove,
                            residentCount,
                            IslandersSave.MAX_RESIDENTS,
                        ),
                    )
                }
            } else if (residentCount < IslandersSave.MAX_RESIDENTS) {
                AcnhOutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleResident(null)
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(AcnhIcons.Islanders, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(
                            R.string.islanders_detail_resident_add,
                            residentCount,
                            IslandersSave.MAX_RESIDENTS,
                        ),
                    )
                }
            } else {
                AcnhOutlinedButton(
                    onClick = { showReplaceDialog = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(AcnhIcons.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(
                            R.string.islanders_detail_resident_replace,
                            IslandersSave.MAX_RESIDENTS,
                            IslandersSave.MAX_RESIDENTS,
                        ),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val metModifier = Modifier.weight(1f).heightIn(min = 48.dp)
                if (met) {
                    AcnhButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleMet()
                        },
                        modifier = metModifier,
                    ) {
                        Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.islanders_detail_btn_met))
                    }
                } else {
                    AcnhOutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleMet()
                        },
                        modifier = metModifier,
                    ) {
                        Icon(AcnhIcons.Islanders, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.islanders_detail_btn_mark_met))
                    }
                }

                val photoModifier = Modifier.weight(1f).heightIn(min = 48.dp)
                if (hasPhoto) {
                    AcnhButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePhoto()
                        },
                        modifier = photoModifier,
                    ) {
                        Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.islanders_detail_btn_has_photo))
                    }
                } else {
                    AcnhOutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePhoto()
                        },
                        modifier = photoModifier,
                    ) {
                        Icon(AcnhIcons.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.islanders_detail_btn_mark_photo))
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
        AcnhAlertDialog(
            onDismissRequest = { showReplaceDialog = false },
            title = stringResource(R.string.islanders_replace_dialog_title),
            confirmLabel = stringResource(R.string.islanders_replace_dialog_cancel),
            onConfirm = { showReplaceDialog = false },
            isNeutralConfirm = true,
            body = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .acnhVerticalScroll()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.islanders_replace_dialog_prompt, villager.name),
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
                                    text = stringResource(R.string.islanders_replace_dialog_action),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    val haptic = LocalHapticFeedback.current
    val canTrack = npc.isActive || npc.archiveStatus == Npc.ARCHIVE_CAMEO
    val photoSources = remember(npc.id) { NpcPhotoSources.sourcesFor(npc.id) }
    val canTrackPhoto = photoSources.isNotEmpty()

    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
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
                        contentDescription = stringResource(R.string.islanders_npc_portrait_cd, npc.name),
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
                                text = stringResource(
                                    if (npc.archiveStatus == Npc.ARCHIVE_CAMEO) {
                                        R.string.islanders_tag_amiibo_cameo
                                    } else {
                                        R.string.islanders_tag_absent_acnh
                                    },
                                ),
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
                    npc.nameEn?.takeIf { !it.equals(npc.name, ignoreCase = true) }?.let { nameEn ->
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
                    hasPhoto -> stringResource(R.string.islanders_detail_caption_photo_owned)
                    npc.isArchive && !canTrack -> stringResource(R.string.islanders_detail_caption_legacy)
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
                                    contentDescription = stringResource(R.string.islanders_detail_photo_cd, npc.name),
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
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val locale = currentUiLocale()
                    npc.role?.let { DetailKeyValueRow(stringResource(R.string.islanders_npc_label_role), it) }
                    npc.location?.let { DetailKeyValueRow(stringResource(R.string.islanders_npc_label_location), it) }
                    npc.species?.let { DetailKeyValueRow(stringResource(R.string.islanders_npc_label_species), it) }
                    val npcBirthdayText = BirthdayCalculator.formatMonthDay(npc.birthday, locale)
                        ?: npc.birthday
                        ?: stringResource(R.string.islanders_npc_bday_unknown)
                    val npcZodiac = remember(npc.birthday) {
                        BirthdayCalculator.zodiacSign(npc.birthday)
                    }
                    BirthdayDetailRow(
                        label = stringResource(R.string.islanders_detail_label_birthday),
                        dateText = npcBirthdayText,
                        zodiacSign = npcZodiac,
                    )
                    npc.currentStatus?.let { DetailKeyValueRow(stringResource(R.string.islanders_npc_label_status), it) }
                    npc.description
                        ?.takeIf { it != npc.currentStatus }
                        ?.let { DetailKeyValueRow(stringResource(R.string.islanders_npc_label_services), it) }
                }
            }

            if (canTrackPhoto) {
                val sep = stringResource(R.string.islanders_npc_photo_source_sep)
                val sourceLabels = photoSources.map { stringResource(it.labelRes()) }.joinToString(sep)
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
                            text = stringResource(R.string.islanders_npc_label_photo_source),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = sourceLabels,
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
                            text = stringResource(R.string.islanders_npc_unlock_title),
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
                            text = tip.title ?: stringResource(R.string.islanders_npc_tip_default_title),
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
                        text = stringResource(R.string.islanders_npc_history_title),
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
                        AcnhButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleMet()
                            },
                            modifier = metMod,
                        ) {
                            Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.islanders_detail_btn_met))
                        }
                    } else {
                        AcnhOutlinedButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleMet()
                            },
                            modifier = metMod,
                        ) {
                            Icon(AcnhIcons.Islanders, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.islanders_detail_btn_mark_met))
                        }
                    }

                    if (canTrackPhoto) {
                        val photoMod = Modifier.weight(1f).heightIn(min = 48.dp)
                        if (hasPhoto) {
                            AcnhButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTogglePhoto()
                                },
                                modifier = photoMod,
                            ) {
                                Icon(AcnhIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.islanders_detail_btn_has_photo))
                            }
                        } else {
                            AcnhOutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onTogglePhoto()
                                },
                                modifier = photoMod,
                            ) {
                                Icon(AcnhIcons.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.islanders_detail_btn_mark_photo))
                            }
                        }
                    }
                }
                if (!canTrackPhoto) {
                    AcnhStatusTag(
                        text = stringResource(R.string.islanders_npc_no_photo_note),
                        tone = AcnhTagTone.Neutral,
                        large = true,
                    )
                }
            } else {
                AcnhStatusTag(
                    text = stringResource(R.string.islanders_npc_absent_note),
                    tone = AcnhTagTone.Caution,
                    large = true,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    AcnhModalBottomSheet(onDismissRequest = onDismiss) {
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
                    text = stringResource(R.string.islanders_filter_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (filters.hasAnyFilter) {
                    AcnhTextButton(onClick = onReset) {
                        Text(stringResource(R.string.islanders_filter_sheet_reset))
                    }
                }
            }

            FilterSectionLabel(stringResource(R.string.islanders_filter_sheet_personality))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                personalityOptions.forEach { opt ->
                    val selected = filters.personalityEn == opt.value
                    AcnhFilterChip(
                        selected = selected,
                        onClick = { onPersonalityChange(if (selected) null else opt.value) },
                        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        label = { Text(opt.label) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterSectionLabel(stringResource(R.string.islanders_filter_sheet_gender))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        genderOptions.forEach { opt ->
                            val selected = filters.genderEn == opt.value
                            AcnhFilterChip(
                                selected = selected,
                                onClick = { onGenderChange(if (selected) null else opt.value) },
                                unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                label = { Text(opt.label) },
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(2f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterSectionLabel(stringResource(R.string.islanders_filter_sheet_hobby))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        hobbyOptions.forEach { opt ->
                            val selected = filters.hobbyEn == opt.value
                            AcnhFilterChip(
                                selected = selected,
                                onClick = { onHobbyChange(if (selected) null else opt.value) },
                                unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                label = { Text(opt.label) },
                            )
                        }
                    }
                }
            }

            FilterSectionLabel(stringResource(R.string.islanders_filter_sheet_birthday_month))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..12).chunked(4).forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowMonths.forEach { month ->
                            val selected = filters.birthdayMonth == month
                            AcnhFilterChip(
                                selected = selected,
                                onClick = { onBirthdayMonthChange(if (selected) null else month) },
                                unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                label = {
                                    Text(
                                        text = formatIslanderMonthShort(month),
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            FilterSectionLabel(stringResource(R.string.islanders_filter_sheet_species, speciesOptions.size))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                speciesOptions.forEach { opt ->
                    val selected = filters.speciesEn == opt.value
                    AcnhFilterChip(
                        selected = selected,
                        onClick = { onSpeciesChange(if (selected) null else opt.value) },
                        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        label = { Text(opt.label) },
                    )
                }
            }

            HorizontalDivider()
            AcnhButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.islanders_filter_sheet_apply, resultCount))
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
private fun VillagerScheduleDetailRow(
    label: String,
    schedule: VillagerDailySchedule,
    currentTime: LocalTime,
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
) {
    val effectiveSchedule = remember(schedule, islandOrdinance) {
        schedule.withHourOffset(islandOrdinance.scheduleOffsetHours)
    }
    val isAwake = effectiveSchedule.isAwakeAt(currentTime)
    val rangeText = stringResource(
        if (effectiveSchedule.crossesMidnight) {
            R.string.islanders_detail_schedule_next_day
        } else {
            R.string.islanders_detail_schedule_same_day
        },
        effectiveSchedule.formatWake24h(),
        effectiveSchedule.formatSleep24h(),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .width(68.dp)
                .padding(top = 2.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = rangeText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (isAwake) {
                    AcnhStatusTag(
                        text = stringResource(R.string.islanders_detail_schedule_awake),
                        tone = AcnhTagTone.Positive,
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(
                            width = 0.75.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.islanders_detail_schedule_asleep),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(
                text = stringResource(
                    when (islandOrdinance) {
                        IslandOrdinance.EarlyBird -> R.string.islanders_detail_schedule_ordinance_early_bird
                        IslandOrdinance.NightOwl -> R.string.islanders_detail_schedule_ordinance_night_owl
                        else -> R.string.islanders_detail_schedule_ordinance_note
                    },
                ),
                style = MaterialTheme.typography.labelSmall,
                color = if (islandOrdinance.scheduleOffsetHours != 0) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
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
            text = stringResource(R.string.islanders_detail_label_colors),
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
        "粉色", "ピンク", "Pink" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFFF96BC) else Color(0xFFC2185B),
            dot = Color(0xFFF06292),
            container = if (darkTheme) Color(0xFF3E222E) else Color(0xFFFCE4EC),
        )
        "红色", "紅色", "レッド", "Red" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFFF8686) else Color(0xFFC62828),
            dot = Color(0xFFE53935),
            container = if (darkTheme) Color(0xFF412121) else Color(0xFFFFEBEE),
        )
        "橙色", "橘色", "オレンジ", "Orange" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFFFAE5C) else Color(0xFFC65102),
            dot = Color(0xFFFB8C00),
            container = if (darkTheme) Color(0xFF402B19) else Color(0xFFFFF3E0),
        )
        "黄色", "黃色", "イエロー", "Yellow" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFFFDC5E) else Color(0xFF9C6900),
            dot = Color(0xFFFBC02D),
            container = if (darkTheme) Color(0xFF3C3318) else Color(0xFFFFF8E1),
        )
        "绿色", "綠色", "グリーン", "Green" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFF7FE394) else Color(0xFF1E7E34),
            dot = Color(0xFF43A047),
            container = if (darkTheme) Color(0xFF1D3824) else Color(0xFFE8F5E9),
        )
        "浅蓝", "水蓝色", "水藍色", "みずいろ", "Aqua" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFF7DE2F5) else Color(0xFF00798C),
            dot = Color(0xFF26C6DA),
            container = if (darkTheme) Color(0xFF1A353B) else Color(0xFFE0F7FA),
        )
        "蓝色", "藍色", "ブルー", "Blue" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFF80BEFF) else Color(0xFF1565C0),
            dot = Color(0xFF1E88E5),
            container = if (darkTheme) Color(0xFF1D3044) else Color(0xFFE3F2FD),
        )
        "紫色", "パープル", "Purple" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFD69EFF) else Color(0xFF6A1B9A),
            dot = Color(0xFF8E24AA),
            container = if (darkTheme) Color(0xFF332140) else Color(0xFFF3E5F5),
        )
        "棕色", "ブラウン", "Brown" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFD6A891) else Color(0xFF6D4C41),
            dot = Color(0xFF8D6E63),
            container = if (darkTheme) Color(0xFF382A24) else Color(0xFFEFEBE9),
        )
        "米色", "ベージュ", "Beige" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFEBD2A9) else Color(0xFF85653B),
            dot = Color(0xFFD7BC91),
            container = if (darkTheme) Color(0xFF383227) else Color(0xFFF7F0E2),
        )
        "灰色", "グレー", "Gray" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFC2C9D2) else Color(0xFF525A64),
            dot = Color(0xFF8C949E),
            container = if (darkTheme) Color(0xFF2D3136) else Color(0xFFECEFF2),
        )
        "黑色", "ブラック", "Black" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFE6EAF0) else Color(0xFF1E2329),
            dot = Color(0xFF181B20),
            container = if (darkTheme) Color(0xFF23272D) else Color(0xFFE4E7EB),
            border = if (darkTheme) Color(0xFF525A65) else Color(0xFFBDC3CB),
        )
        "白色", "ホワイト", "White" -> VillagerColorPalette(
            text = if (darkTheme) Color(0xFFF8FAFC) else Color(0xFF475569),
            dot = Color(0xFFFFFFFF),
            container = if (darkTheme) Color(0xFF353A42) else Color(0xFFF8FAFC),
            border = if (darkTheme) Color(0xFF646D7A) else Color(0xFFCBD5E1),
        )
        "彩色", "カラフル", "Colorful" -> VillagerColorPalette(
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
