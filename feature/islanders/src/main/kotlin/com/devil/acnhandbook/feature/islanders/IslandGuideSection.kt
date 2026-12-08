package com.devil.acnhandbook.feature.islanders

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhOrdinanceBookmarkTag
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.Npc

internal enum class IslandGuideTopic {
    Ordinances,
    Facilities,
    HarvsPlaza,
    Katrina,
    FiveStar,
    HouseLoans,
    ToolDurability,
}

internal fun LazyListScope.islandGuideItems(
    activeOrdinance: IslandOrdinance,
    currentHour: Int,
    isabelleNpc: Npc?,
    activeNpcsByNameEn: Map<String, Npc>,
    expandedTopics: Set<String>,
    onToggleTopic: (IslandGuideTopic) -> Unit,
    onExpandTopic: (IslandGuideTopic) -> Unit,
    onSelectOrdinance: (IslandOrdinance) -> Unit,
    onOpenNpcDetail: (Npc) -> Unit,
) {
    item(key = "ig_hero") {
        val ordinancePill = if (activeOrdinance == IslandOrdinance.None) {
            stringResource(R.string.islanders_guide_pill_ordinance_none)
        } else {
            stringResource(
                R.string.islanders_guide_pill_ordinance_active,
                stringResource(activeOrdinance.guideTitleRes()),
            )
        }
        IslandersHeroIllustrationCard(
            kicker = stringResource(R.string.islanders_guide_eyebrow),
            title = stringResource(R.string.islanders_guide_title),
            description = stringResource(R.string.islanders_guide_subtitle),
            pills = listOf(
                ordinancePill,
                stringResource(R.string.islanders_guide_pill_topics, IslandGuideTopic.entries.size),
            ),
            imagePath = isabelleNpc?.icon,
            imageDescription = isabelleNpc?.name,
            onImageClick = isabelleNpc?.let { npc -> { onOpenNpcDetail(npc) } },
        )
    }

    item(key = "ig_topic_ordinances") {
        IslandGuideAccordionCard(
            title = stringResource(R.string.islanders_guide_ordinance_title),
            badge = if (activeOrdinance != IslandOrdinance.None) {
                stringResource(activeOrdinance.guideTitleRes())
            } else {
                null
            },
            badgeTone = AcnhTagTone.Positive,
            expanded = IslandGuideTopic.Ordinances.name in expandedTopics,
            onToggle = { onToggleTopic(IslandGuideTopic.Ordinances) },
        ) {
            OrdinancesTopicContent(
                activeOrdinance = activeOrdinance,
                onSelectOrdinance = onSelectOrdinance,
            )
        }
    }

    item(key = "ig_topic_facilities") {
        IslandGuideAccordionCard(
            title = stringResource(R.string.islanders_guide_hours_title),
            badge = if (activeOrdinance.scheduleOffsetHours != 0) {
                stringResource(
                    R.string.islanders_guide_hours_shifted_badge,
                    stringResource(activeOrdinance.guideTitleRes()),
                )
            } else {
                null
            },
            badgeTone = AcnhTagTone.Accent,
            expanded = IslandGuideTopic.Facilities.name in expandedTopics,
            onToggle = { onToggleTopic(IslandGuideTopic.Facilities) },
        ) {
            FacilitiesHoursContent(
                activeOrdinance = activeOrdinance,
                currentHour = currentHour,
                onOpenHarvsPlaza = { onExpandTopic(IslandGuideTopic.HarvsPlaza) },
            )
        }
    }

    item(key = "ig_topic_harvs_plaza") {
        val harvLive = harvsPlazaLiveStatus(currentHour)
        IslandGuideAccordionCard(
            title = stringResource(R.string.islanders_guide_harv_title),
            badge = stringResource(harvLive.statusBadgeRes),
            badgeTone = if (harvLive.openCount > 0) AcnhTagTone.Positive else AcnhTagTone.Neutral,
            expanded = IslandGuideTopic.HarvsPlaza.name in expandedTopics,
            onToggle = { onToggleTopic(IslandGuideTopic.HarvsPlaza) },
        ) {
            HarvsPlazaContent(
                currentHour = currentHour,
                activeNpcsByNameEn = activeNpcsByNameEn,
                onOpenNpcDetail = onOpenNpcDetail,
            )
        }
    }

    item(key = "ig_topic_katrina") {
        IslandGuideAccordionCard(
            title = stringResource(R.string.islanders_guide_katrina_title),
            expanded = IslandGuideTopic.Katrina.name in expandedTopics,
            onToggle = { onToggleTopic(IslandGuideTopic.Katrina) },
        ) {
            KatrinaFortunesContent()
        }
    }

    item(key = "ig_topic_five_star") {
        IslandGuideAccordionCard(
            title = stringResource(R.string.islanders_guide_five_star_title),
            expanded = IslandGuideTopic.FiveStar.name in expandedTopics,
            onToggle = { onToggleTopic(IslandGuideTopic.FiveStar) },
        ) {
            FiveStarEvalContent()
        }
    }

    item(key = "ig_topic_house_loans") {
        IslandGuideAccordionCard(
            title = stringResource(R.string.islanders_guide_house_title),
            expanded = IslandGuideTopic.HouseLoans.name in expandedTopics,
            onToggle = { onToggleTopic(IslandGuideTopic.HouseLoans) },
        ) {
            HouseLoansContent()
        }
    }

    item(key = "ig_topic_tools") {
        IslandGuideAccordionCard(
            title = stringResource(R.string.islanders_guide_tools_title),
            expanded = IslandGuideTopic.ToolDurability.name in expandedTopics,
            onToggle = { onToggleTopic(IslandGuideTopic.ToolDurability) },
        ) {
            ToolDurabilityContent()
        }
    }
}

@Composable
private fun IslandGuideAccordionCard(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    badge: String? = null,
    badgeTone: AcnhTagTone = AcnhTagTone.Positive,
    content: @Composable () -> Unit,
) {
    AcnhCard(cornerRadius = 16.dp) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onToggle)
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (badge != null) {
                    AcnhStatusTag(text = badge, tone = badgeTone)
                }
                Icon(
                    imageVector = if (expanded) AcnhIcons.ExpandLess else AcnhIcons.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    content()
                }
            }
        }
    }
}

@Composable
private fun OrdinancesTopicContent(
    activeOrdinance: IslandOrdinance,
    onSelectOrdinance: (IslandOrdinance) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Text(
        text = stringResource(R.string.islanders_guide_ordinance_intro),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        IslandOrdinance.entries.forEach { ordinance ->
            val selected = activeOrdinance == ordinance
            Surface(
                onClick = {
                    if (!selected) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectOrdinance(ordinance)
                    }
                },
                shape = MaterialTheme.shapes.medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                border = if (selected) {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(ordinance.guideTitleRes()),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        AcnhStatusTag(
                            text = stringResource(
                                if (selected) {
                                    R.string.islanders_guide_ordinance_badge_active
                                } else {
                                    R.string.islanders_guide_ordinance_badge_apply
                                },
                            ),
                            tone = if (selected) AcnhTagTone.Positive else AcnhTagTone.Neutral,
                        )
                    }
                    Text(
                        text = stringResource(ordinance.guideDescRes()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun FacilitiesHoursContent(
    activeOrdinance: IslandOrdinance,
    currentHour: Int,
    onOpenHarvsPlaza: () -> Unit,
) {
    val nooksHours = when (activeOrdinance) {
        IslandOrdinance.EarlyBird -> "07:00 – 22:00"
        IslandOrdinance.NightOwl -> "08:00 – 23:00"
        else -> "08:00 – 22:00"
    }
    val ablesHours = when (activeOrdinance) {
        IslandOrdinance.EarlyBird -> "08:00 – 21:00"
        IslandOrdinance.NightOwl -> "09:00 – 22:00"
        else -> "09:00 – 21:00"
    }
    val shifted = activeOrdinance.scheduleOffsetHours != 0
    val harvLive = harvsPlazaLiveStatus(currentHour)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FacilityHoursRow(
            name = stringResource(R.string.islanders_guide_hours_nooks_name),
            hours = nooksHours,
            note = stringResource(R.string.islanders_guide_hours_nooks_note),
            highlight = shifted,
            ordinanceBadge = activeOrdinance.takeIf { shifted },
        )
        FacilityHoursRow(
            name = stringResource(R.string.islanders_guide_hours_ables_name),
            hours = ablesHours,
            note = stringResource(R.string.islanders_guide_hours_ables_note),
            highlight = shifted,
            ordinanceBadge = activeOrdinance.takeIf { shifted },
        )
        FacilityHoursRow(
            name = stringResource(R.string.islanders_guide_hours_24h_name),
            hours = stringResource(R.string.islanders_guide_hours_24h_time),
            note = stringResource(R.string.islanders_guide_hours_24h_note),
            highlight = false,
        )
        FacilityHoursRow(
            name = stringResource(R.string.islanders_guide_hours_harv_name),
            hours = stringResource(harvLive.statusBadgeRes),
            note = stringResource(harvLive.summaryNoteRes),
            highlight = harvLive.openCount > 0,
            onClick = onOpenHarvsPlaza,
        )
    }
}

@Composable
private fun FacilityHoursRow(
    name: String,
    hours: String,
    note: String,
    highlight: Boolean,
    ordinanceBadge: IslandOrdinance? = null,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(MaterialTheme.shapes.small)
                        .clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (ordinanceBadge != null) {
                    AcnhOrdinanceBookmarkTag(
                        ordinance = ordinanceBadge,
                        shortLabel = true,
                    )
                }
                AcnhStatusTag(
                    text = hours,
                    tone = if (highlight) AcnhTagTone.Positive else AcnhTagTone.Accent,
                )
            }
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private data class HarvsPlazaLiveStatus(
    val openCount: Int,
    @get:StringRes val statusBadgeRes: Int,
    @get:StringRes val summaryNoteRes: Int,
)

private fun harvsPlazaLiveStatus(currentHour: Int): HarvsPlazaLiveStatus = when (currentHour) {
    in 5..22 -> HarvsPlazaLiveStatus(
        openCount = 7,
        statusBadgeRes = R.string.islanders_guide_hours_harv_status_all_open,
        summaryNoteRes = R.string.islanders_guide_hours_harv_note_all_open,
    )
    23 -> HarvsPlazaLiveStatus(
        openCount = 5,
        statusBadgeRes = R.string.islanders_guide_hours_harv_status_late_evening,
        summaryNoteRes = R.string.islanders_guide_hours_harv_note_late_evening,
    )
    0 -> HarvsPlazaLiveStatus(
        openCount = 2,
        statusBadgeRes = R.string.islanders_guide_hours_harv_status_midnight,
        summaryNoteRes = R.string.islanders_guide_hours_harv_note_midnight,
    )
    else -> HarvsPlazaLiveStatus(
        openCount = 0,
        statusBadgeRes = R.string.islanders_guide_hours_harv_status_closed,
        summaryNoteRes = R.string.islanders_guide_hours_harv_note_closed,
    )
}

private data class HarvVendorSpec(
    val npcNameEn: String,
    val secondaryNpcNameEn: String? = null,
    @get:StringRes val nameRes: Int,
    @get:StringRes val descRes: Int,
    val priorityUnlock: Boolean = false,
)

@Composable
private fun HarvsPlazaContent(
    currentHour: Int,
    activeNpcsByNameEn: Map<String, Npc>,
    onOpenNpcDetail: (Npc) -> Unit,
) {
    val openUntil23 = currentHour in 5..22
    val openUntil24 = currentHour in 5..23
    val openUntil01 = currentHour in 5..23 || currentHour == 0

    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            listOf(
                R.string.islanders_guide_harv_rule_access,
                R.string.islanders_guide_harv_rule_unlock,
                R.string.islanders_guide_harv_rule_refresh,
            ).forEach { ruleRes ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(ruleRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    HarvVendorGroup(
        headerRes = R.string.islanders_guide_harv_group_23,
        isOpen = openUntil23,
        vendors = listOf(
            HarvVendorSpec(
                npcNameEn = "Leif",
                nameRes = R.string.islanders_guide_harv_leif_name,
                descRes = R.string.islanders_guide_harv_leif_desc,
            ),
            HarvVendorSpec(
                npcNameEn = "Tortimer",
                nameRes = R.string.islanders_guide_harv_tortimer_name,
                descRes = R.string.islanders_guide_harv_tortimer_desc,
            ),
        ),
        activeNpcsByNameEn = activeNpcsByNameEn,
        onOpenNpcDetail = onOpenNpcDetail,
    )

    HarvVendorGroup(
        headerRes = R.string.islanders_guide_harv_group_24,
        isOpen = openUntil24,
        vendors = listOf(
            HarvVendorSpec(
                npcNameEn = "Cyrus",
                secondaryNpcNameEn = "Reese",
                nameRes = R.string.islanders_guide_harv_cyrus_name,
                descRes = R.string.islanders_guide_harv_cyrus_desc,
                priorityUnlock = true,
            ),
            HarvVendorSpec(
                npcNameEn = "Saharah",
                nameRes = R.string.islanders_guide_harv_saharah_name,
                descRes = R.string.islanders_guide_harv_saharah_desc,
            ),
            HarvVendorSpec(
                npcNameEn = "Kicks",
                nameRes = R.string.islanders_guide_harv_kicks_name,
                descRes = R.string.islanders_guide_harv_kicks_desc,
            ),
        ),
        activeNpcsByNameEn = activeNpcsByNameEn,
        onOpenNpcDetail = onOpenNpcDetail,
    )

    HarvVendorGroup(
        headerRes = R.string.islanders_guide_harv_group_01,
        isOpen = openUntil01,
        vendors = listOf(
            HarvVendorSpec(
                npcNameEn = "Redd",
                nameRes = R.string.islanders_guide_harv_redd_name,
                descRes = R.string.islanders_guide_harv_redd_desc,
            ),
            HarvVendorSpec(
                npcNameEn = "Katrina",
                nameRes = R.string.islanders_guide_harv_katrina_name,
                descRes = R.string.islanders_guide_harv_katrina_desc,
            ),
        ),
        activeNpcsByNameEn = activeNpcsByNameEn,
        onOpenNpcDetail = onOpenNpcDetail,
    )

    val harrietNpc = activeNpcsByNameEn["harriet"]
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (harrietNpc != null) {
                    Modifier
                        .clip(MaterialTheme.shapes.small)
                        .clickable(role = Role.Button) { onOpenNpcDetail(harrietNpc) }
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (harrietNpc != null) {
                AcnhAssetImage(
                    assetPath = harrietNpc.icon,
                    contentDescription = harrietNpc.name,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.islanders_guide_harv_harriet_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AcnhStatusTag(
                        text = stringResource(R.string.islanders_guide_harv_harriet_badge),
                        tone = AcnhTagTone.Positive,
                    )
                }
                Text(
                    text = stringResource(R.string.islanders_guide_harv_harriet_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HarvVendorGroup(
    @StringRes headerRes: Int,
    isOpen: Boolean,
    vendors: List<HarvVendorSpec>,
    activeNpcsByNameEn: Map<String, Npc>,
    onOpenNpcDetail: (Npc) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isOpen) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    modifier = Modifier.size(7.dp),
                ) {}
                Text(
                    text = stringResource(headerRes),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AcnhStatusTag(
                text = stringResource(
                    if (isOpen) {
                        R.string.islanders_guide_harv_vendor_open
                    } else {
                        R.string.islanders_guide_harv_vendor_closed
                    },
                ),
                tone = if (isOpen) AcnhTagTone.Positive else AcnhTagTone.Neutral,
            )
        }

        vendors.forEach { spec ->
            val primaryNpc = activeNpcsByNameEn[spec.npcNameEn.lowercase()]
            val secondaryNpc = spec.secondaryNpcNameEn?.let { activeNpcsByNameEn[it.lowercase()] }
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (primaryNpc != null) {
                            Modifier
                                .clip(MaterialTheme.shapes.small)
                                .clickable(role = Role.Button) { onOpenNpcDetail(primaryNpc) }
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (primaryNpc != null) {
                        AcnhAssetImage(
                            assetPath = primaryNpc.icon,
                            contentDescription = primaryNpc.name,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    }
                    if (secondaryNpc != null) {
                        AcnhAssetImage(
                            assetPath = secondaryNpc.icon,
                            contentDescription = secondaryNpc.name,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(spec.nameRes),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (spec.priorityUnlock) {
                                AcnhStatusTag(
                                    text = stringResource(R.string.islanders_guide_harv_vendor_priority),
                                    tone = AcnhTagTone.Accent,
                                )
                            }
                        }
                        Text(
                            text = stringResource(spec.descRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KatrinaFortunesContent() {
    Text(
        text = stringResource(R.string.islanders_guide_katrina_intro),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val rows = listOf(
        Triple(
            R.string.islanders_guide_katrina_money_title,
            R.string.islanders_guide_katrina_money_good,
            R.string.islanders_guide_katrina_money_bad,
        ),
        Triple(
            R.string.islanders_guide_katrina_items_title,
            R.string.islanders_guide_katrina_items_good,
            R.string.islanders_guide_katrina_items_bad,
        ),
        Triple(
            R.string.islanders_guide_katrina_friendship_title,
            R.string.islanders_guide_katrina_friendship_good,
            R.string.islanders_guide_katrina_friendship_bad,
        ),
        Triple(
            R.string.islanders_guide_katrina_health_title,
            R.string.islanders_guide_katrina_health_good,
            R.string.islanders_guide_katrina_health_bad,
        ),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { (titleRes, goodRes, badRes) ->
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        AcnhStatusTag(
                            text = stringResource(R.string.islanders_guide_katrina_good),
                            tone = AcnhTagTone.Positive,
                        )
                        Text(
                            text = stringResource(goodRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        AcnhStatusTag(
                            text = stringResource(R.string.islanders_guide_katrina_bad),
                            tone = AcnhTagTone.Caution,
                        )
                        Text(
                            text = stringResource(badRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FiveStarEvalContent() {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.islanders_guide_five_star_threshold_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.islanders_guide_five_star_threshold_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    Text(
        text = stringResource(R.string.islanders_guide_five_star_blockers_title),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
    )
    val blockers = listOf(
        R.string.islanders_guide_five_star_blocker_1_tag to R.string.islanders_guide_five_star_blocker_1_body,
        R.string.islanders_guide_five_star_blocker_2_tag to R.string.islanders_guide_five_star_blocker_2_body,
        R.string.islanders_guide_five_star_blocker_3_tag to R.string.islanders_guide_five_star_blocker_3_body,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        blockers.forEach { (tagRes, bodyRes) ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                AcnhStatusTag(
                    text = stringResource(tagRes),
                    tone = AcnhTagTone.Caution,
                )
                Text(
                    text = stringResource(bodyRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.islanders_guide_five_star_reward),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(10.dp),
        )
    }
}

@Composable
private fun HouseLoansContent() {
    Text(
        text = stringResource(R.string.islanders_guide_house_intro),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val stages = listOf(
        R.string.islanders_guide_house_stage_1 to R.string.islanders_guide_house_cost_1,
        R.string.islanders_guide_house_stage_2 to R.string.islanders_guide_house_cost_2,
        R.string.islanders_guide_house_stage_3 to R.string.islanders_guide_house_cost_3,
        R.string.islanders_guide_house_stage_4 to R.string.islanders_guide_house_cost_4,
        R.string.islanders_guide_house_stage_5 to R.string.islanders_guide_house_cost_5,
        R.string.islanders_guide_house_stage_6 to R.string.islanders_guide_house_cost_6,
        R.string.islanders_guide_house_stage_7 to R.string.islanders_guide_house_cost_7,
        R.string.islanders_guide_house_stage_8 to R.string.islanders_guide_house_cost_8,
    )
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            stages.forEachIndexed { idx, (stageRes, costRes) ->
                if (idx > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(stageRes),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(costRes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.islanders_guide_house_storage_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.islanders_guide_house_storage_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ToolDurabilityContent() {
    val tiers = listOf(
        R.string.islanders_guide_tools_flimsy_title to R.string.islanders_guide_tools_flimsy_body,
        R.string.islanders_guide_tools_regular_title to R.string.islanders_guide_tools_regular_body,
        R.string.islanders_guide_tools_golden_title to R.string.islanders_guide_tools_golden_body,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiers.forEach { (titleRes, bodyRes) ->
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(bodyRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(R.string.islanders_guide_tools_tip),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@StringRes
private fun IslandOrdinance.guideTitleRes(): Int = when (this) {
    IslandOrdinance.None -> R.string.islanders_guide_ordinance_none_name
    IslandOrdinance.EarlyBird -> R.string.islanders_guide_ordinance_early_name
    IslandOrdinance.NightOwl -> R.string.islanders_guide_ordinance_night_name
    IslandOrdinance.BeautifulIsland -> R.string.islanders_guide_ordinance_beautiful_name
    IslandOrdinance.BellBoom -> R.string.islanders_guide_ordinance_bell_name
}

@StringRes
private fun IslandOrdinance.guideDescRes(): Int = when (this) {
    IslandOrdinance.None -> R.string.islanders_guide_ordinance_none_desc
    IslandOrdinance.EarlyBird -> R.string.islanders_guide_ordinance_early_desc
    IslandOrdinance.NightOwl -> R.string.islanders_guide_ordinance_night_desc
    IslandOrdinance.BeautifulIsland -> R.string.islanders_guide_ordinance_beautiful_desc
    IslandOrdinance.BellBoom -> R.string.islanders_guide_ordinance_bell_desc
}
