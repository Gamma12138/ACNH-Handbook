package com.devil.acnhandbook.feature.islanders

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.devil.acnhandbook.designsystem.AcnhAssetImage
import com.devil.acnhandbook.designsystem.AcnhButton
import com.devil.acnhandbook.designsystem.AcnhCard
import com.devil.acnhandbook.designsystem.AcnhCompactSlider
import com.devil.acnhandbook.designsystem.AcnhEmptyState
import com.devil.acnhandbook.designsystem.AcnhFilterChip
import com.devil.acnhandbook.designsystem.AcnhHeroEyebrowPill
import com.devil.acnhandbook.designsystem.AcnhHeroSurface
import com.devil.acnhandbook.designsystem.AcnhIconButton
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.AcnhSecondaryTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.islanders.EventCalendar
import com.devil.acnhandbook.domain.islanders.EventStatus
import com.devil.acnhandbook.domain.islanders.IslandRatingCalculator
import com.devil.acnhandbook.domain.islanders.IslandRatingInput
import com.devil.acnhandbook.domain.islanders.VillagerSchedule
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Festival
import com.devil.acnhandbook.model.IslandOrdinance
import com.devil.acnhandbook.model.Npc
import com.devil.acnhandbook.model.RequestItem
import com.devil.acnhandbook.model.ShoppingEvent
import com.devil.acnhandbook.model.ShoppingItem
import com.devil.acnhandbook.model.Villager
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun FlowsTabContent(
    state: IslandersUiState.Ready,
    compactHeight: Boolean,
    showPinnedControls: Boolean,
    onSelectFlowMode: (FlowGuideMode) -> Unit,
    onSetFriendshipMeterScore: (Int) -> Unit,
    onSetIslandOrdinance: (IslandOrdinance) -> Unit = {},
    pendingFocusGuideTopic: String? = null,
    onConsumePendingFocusGuideTopic: () -> Unit = {},
    onOpenVillagerDetail: (Villager) -> Unit,
    onOpenNpcDetail: (Npc) -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val activeNpcsById = remember(state.allActiveNpcs) { state.allActiveNpcs.associateBy { it.id } }
    val activeNpcsByNameEn = remember(state.allActiveNpcs) {
        buildMap {
            state.allActiveNpcs.forEach { npc ->
                npc.nameEn?.lowercase()?.let { key -> put(key, npc) }
            }
        }
    }
    val isabelleNpc = activeNpcsByNameEn["isabelle"]
    var expandedGuideTopics by rememberSaveable {
        mutableStateOf(
            setOf(
                IslandGuideTopic.Ordinances.name,
                IslandGuideTopic.Facilities.name,
            ),
        )
    }
    var ratingInput by rememberSaveable(stateSaver = IslandRatingInputSaver) {
        mutableStateOf(
            IslandRatingCalculator.presetThreeStar(
                villagers = state.residentVillagers.size.coerceAtLeast(8),
            ),
        )
    }
    val ratingResult = remember(ratingInput) {
        IslandRatingCalculator.evaluate(ratingInput)
    }
    LaunchedEffect(pendingFocusGuideTopic, state.options.flowMode) {
        val targetName = pendingFocusGuideTopic ?: return@LaunchedEffect
        if (state.options.flowMode != FlowGuideMode.Guide) return@LaunchedEffect
        val targetTopic = IslandGuideTopic.entries.firstOrNull { it.name == targetName }
        if (targetTopic != null) {
            expandedGuideTopics = expandedGuideTopics + targetTopic.name
            val headerOffset = if (!showPinnedControls) 2 else 1
            listState.animateScrollToItem(headerOffset + targetTopic.ordinal)
        }
        onConsumePendingFocusGuideTopic()
    }
    var manualCaseVillagerId by rememberSaveable { mutableStateOf<String?>(null) }
    val dailyCaseVillager = remember(
        state.allVillagers,
        state.residentVillagers,
        state.today,
        state.villagerFlow.caseVillagerId,
    ) {
        VillagerFlowCasePicker.pickDaily(
            allVillagers = state.allVillagers,
            residentIds = state.residentVillagers,
            today = state.today,
            fallbackId = state.villagerFlow.caseVillagerId,
        )
    }
    val caseVillager = remember(state.allVillagers, manualCaseVillagerId, dailyCaseVillager) {
        manualCaseVillagerId?.let { id -> state.allVillagers.firstOrNull { it.id == id } }
            ?: dailyCaseVillager
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (showPinnedControls) {
            FlowModeSwitch(
                selected = state.options.flowMode,
                onSelect = onSelectFlowMode,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .acnhVerticalScroll(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = if (compactHeight) 6.dp else 8.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!showPinnedControls) {
                item(key = "flow_inline_switch") {
                    FlowModeSwitch(
                        selected = state.options.flowMode,
                        onSelect = onSelectFlowMode,
                    )
                }
            }

            when (state.options.flowMode) {
                FlowGuideMode.Villagers -> {
                item(key = "vf_hero") {
                    IslandersHeroIllustrationCard(
                        kicker = stringResource(R.string.islanders_flow_vf_eyebrow),
                        title = stringResource(R.string.islanders_flow_vf_title),
                        description = stringResource(R.string.islanders_flow_vf_desc),
                        pills = listOf(
                            stringResource(R.string.islanders_flow_vf_pill_phases, state.villagerFlow.phases.size),
                            stringResource(R.string.islanders_flow_vf_pill_gift),
                            stringResource(R.string.islanders_flow_vf_pill_photo),
                        ),
                        imagePath = caseVillager?.icon,
                        imageDescription = caseVillager?.name,
                        onImageClick = caseVillager?.let { villager -> { onOpenVillagerDetail(villager) } },
                    )
                }

                item(key = "vf_friendship_meter") {
                    FriendshipMeterCard(
                        savedScore = state.friendshipMeterScore,
                        onSaveScore = onSetFriendshipMeterScore,
                    )
                }

                if (caseVillager != null) {
                    item(key = "vf_case_villager") {
                        val isResident = caseVillager.id in state.residentVillagers
                        val colorsLabel = remember(caseVillager.colors) {
                            VillagerFlowCasePicker.formatDistinctList(caseVillager.colors)
                        }
                        val stylesLabel = remember(caseVillager.styles) {
                            VillagerFlowCasePicker.formatDistinctList(caseVillager.styles)
                        }
                        AcnhCard(
                            onClick = { onOpenVillagerDetail(caseVillager) },
                            cornerRadius = 16.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.size(64.dp),
                                ) {
                                    AcnhAssetImage(
                                        assetPath = caseVillager.photo ?: caseVillager.icon,
                                        contentDescription = caseVillager.name,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(4.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    AcnhStatusTag(
                                        text = stringResource(
                                            if (isResident) {
                                                R.string.islanders_flow_case_tag_resident
                                            } else {
                                                R.string.islanders_flow_case_tag
                                            },
                                        ),
                                        tone = if (isResident) AcnhTagTone.Positive else AcnhTagTone.Accent,
                                    )
                                    Text(
                                        text = caseVillager.nameEn
                                            ?.takeIf { it.isNotBlank() && !it.equals(caseVillager.name, ignoreCase = true) }
                                            ?.let { "${caseVillager.name} ($it)" }
                                            ?: caseVillager.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.islanders_flow_case_likes,
                                            colorsLabel,
                                            stylesLabel,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (state.allVillagers.size > 1) {
                                    AcnhIconButton(
                                        onClick = {
                                            VillagerFlowCasePicker.pickNextRandom(
                                                allVillagers = state.allVillagers,
                                                currentId = caseVillager.id,
                                            )?.let { next ->
                                                manualCaseVillagerId = next.id
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = AcnhIcons.Shuffle,
                                            contentDescription = stringResource(R.string.islanders_flow_case_shuffle),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (state.villagerFlow.dailyRoutine.isNotEmpty()) {
                    item(key = "vf_routine") {
                        AcnhCard(cornerRadius = 16.dp) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.islanders_flow_daily_routine_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                state.villagerFlow.dailyRoutine.forEachIndexed { idx, step ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        AcnhStatusTag(
                                            text = (idx + 1).toString().padStart(2, '0'),
                                            tone = AcnhTagTone.Positive,
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(step.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            step.detail?.let {
                                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                items(items = state.villagerFlow.phases, key = { it.id }) { phase ->
                    AcnhCard(cornerRadius = 16.dp) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                phase.number?.let { num ->
                                    AcnhStatusTag(text = num, tone = AcnhTagTone.Accent, large = true)
                                }
                                Column {
                                    Text(phase.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    phase.summary?.let {
                                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            phase.steps.forEach { step ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("• ${step.title}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    step.detail?.let {
                                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            val dynamicCaseNote = resolveDynamicCaseNote(
                                phaseId = phase.id,
                                fallbackNote = phase.caseNote,
                                caseVillager = caseVillager,
                                islandOrdinance = state.islandOrdinance,
                            )
                            dynamicCaseNote?.let { note ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                ) {
                                    Text(
                                        text = stringResource(
                                            R.string.islanders_flow_case_note,
                                            caseVillager?.name.orEmpty(),
                                            note,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.villagerFlow.gifts.isNotEmpty()) {
                    item(key = "vf_gifts") {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.islanders_flow_gifts_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                state.villagerFlow.gifts.forEach { gift ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        AcnhStatusTag(
                                            text = formatGiftScoreLabel(gift.score),
                                            tone = AcnhTagTone.Positive,
                                            large = true,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(gift.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                            gift.detail?.let { detail ->
                                                Text(
                                                    text = detail.replace("1–3", "1~3"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (state.villagerFlow.cautions.isNotEmpty()) {
                    item(key = "vf_cautions") {
                        val penaltyRules = remember(state.villagerFlow.cautions) {
                            state.villagerFlow.cautions.mapIndexed(::parseCautionRule)
                        }
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.islanders_flow_cautions_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                penaltyRules.forEach { rule ->
                                    val scoreLabel = rule.score ?: stringResource(R.string.islanders_caution_generic_score)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        AcnhStatusTag(
                                            text = scoreLabel,
                                            tone = if (scoreLabel.startsWith("-")) AcnhTagTone.Caution else AcnhTagTone.Neutral,
                                            large = true,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(rule.labelRes),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = rule.detail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                }
                FlowGuideMode.Npcs -> {
                item(key = "nf_hero") {
                    AcnhHeroSurface { palette ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AcnhHeroEyebrowPill(
                                text = stringResource(R.string.islanders_flow_nf_eyebrow),
                                palette = palette,
                                showAccentDot = true,
                            )
                            Text(
                                text = stringResource(R.string.islanders_flow_nf_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.content,
                            )
                            Text(
                                text = stringResource(R.string.islanders_flow_nf_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.content.copy(alpha = 0.88f),
                            )
                            AcnhHeroEyebrowPill(
                                text = stringResource(R.string.islanders_flow_nf_pill_phases, state.npcFlow.phases.size),
                                palette = palette,
                            )
                        }
                    }
                }

                state.npcFlow.phases.forEachIndexed { phaseIndex, phase ->
                    item(key = "nf_phase_${phase.id}") {
                        Text(
                            text = "${(phaseIndex + 1).toString().padStart(2, '0')} · ${phase.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        phase.summary?.let { summary ->
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    itemsIndexed(items = phase.steps, key = { _, step -> step.id }) { idx, step ->
                        NpcFlowStepCard(
                            number = idx + 1,
                            title = step.title,
                            condition = step.condition,
                            version = step.version,
                            npcs = step.npcIds.mapNotNull { activeNpcsById[it] },
                            onNpcClick = onOpenNpcDetail,
                        )
                    }
                }
                }
                FlowGuideMode.Guide -> {
                    islandGuideItems(
                        activeOrdinance = state.islandOrdinance,
                        hemisphere = state.hemisphere,
                        currentMonth = state.today.monthValue,
                        currentHour = state.currentHour,
                        isabelleNpc = isabelleNpc,
                        activeNpcsByNameEn = activeNpcsByNameEn,
                        expandedTopics = expandedGuideTopics,
                        ratingInput = ratingInput,
                        ratingResult = ratingResult,
                        markedResidentsCount = state.residentVillagers.size,
                        fishDonated = state.fishDonated,
                        fishTotal = state.fishTotal,
                        bugDonated = state.bugDonated,
                        bugTotal = state.bugTotal,
                        onRatingInputChange = { ratingInput = it },
                        onToggleTopic = { topic ->
                            val key = topic.name
                            expandedGuideTopics = if (key in expandedGuideTopics) {
                                expandedGuideTopics - key
                            } else {
                                expandedGuideTopics + key
                            }
                        },
                        onExpandTopic = { topic ->
                            expandedGuideTopics = expandedGuideTopics + topic.name
                            val headerOffset = if (!showPinnedControls) 2 else 1
                            scope.launch {
                                listState.animateScrollToItem(headerOffset + topic.ordinal)
                            }
                        },
                        onSelectOrdinance = onSetIslandOrdinance,
                        onOpenNpcDetail = onOpenNpcDetail,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FriendshipMeterCard(
    savedScore: Int,
    onSaveScore: (Int) -> Unit,
) {
    val sliderState = remember {
        SliderState(
            value = savedScore.toFloat(),
            trackRange = 0f..255f,
        )
    }
    LaunchedEffect(savedScore) {
        if (!sliderState.isDragging) {
            sliderState.value = savedScore.coerceIn(0, 255).toFloat()
        }
    }
    val score = sliderState.value.roundToInt().coerceIn(0, 255)
    val photoChanceText = if (score < 150) {
        stringResource(R.string.islanders_meter_photo_locked)
    } else {
        val pct = (6.0 + (score - 150) * 0.04).coerceAtMost(10.2)
        String.format(Locale.US, "%.2f%%", pct)
    }
    val stageTitle = stringResource(
        when {
            score < 30 -> R.string.islanders_meter_stage_0
            score < 60 -> R.string.islanders_meter_stage_30
            score < 100 -> R.string.islanders_meter_stage_60
            score < 150 -> R.string.islanders_meter_stage_100
            score < 200 -> R.string.islanders_meter_stage_150
            score < 255 -> R.string.islanders_meter_stage_200
            else -> R.string.islanders_meter_stage_255
        },
    )

    AcnhCard(cornerRadius = 16.dp) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.islanders_meter_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                AcnhStatusTag(text = "$score / 255", tone = AcnhTagTone.Positive, large = true)
            }
            Text(
                text = stageTitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AcnhCompactSlider(
                state = sliderState,
                onValueChange = { sliderState.value = it },
                onValueChangeFinished = {
                    onSaveScore(sliderState.value.roundToInt())
                },
                trackHeight = 6.dp,
                thumbSize = 16.dp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    30 to R.string.islanders_meter_preset_30,
                    150 to R.string.islanders_meter_preset_150,
                    255 to R.string.islanders_meter_preset_255,
                ).forEach { (preset, labelRes) ->
                    AcnhFilterChip(
                        selected = score == preset,
                        onClick = {
                            sliderState.value = preset.toFloat()
                            onSaveScore(preset)
                        },
                        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        label = { Text(stringResource(labelRes), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.islanders_meter_chance_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = photoChanceText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (score >= 150) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NpcFlowStepCard(
    number: Int,
    title: String,
    condition: String?,
    version: String?,
    npcs: List<Npc>,
    onNpcClick: (Npc) -> Unit,
) {
    AcnhCard(cornerRadius = 16.dp) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AcnhStatusTag(
                    text = number.toString().padStart(2, '0'),
                    tone = AcnhTagTone.Accent,
                    large = true,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                version?.let { ver ->
                    AcnhStatusTag(text = "Ver. $ver", tone = AcnhTagTone.Positive)
                }
            }
            condition?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (npcs.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    npcs.forEach { npc ->
                        NpcPersonChip(npc = npc, onClick = { onNpcClick(npc) })
                    }
                }
            }
        }
    }
}

@Composable
internal fun EventsTabContent(
    state: IslandersUiState.Ready,
    compactHeight: Boolean,
    showPinnedControls: Boolean,
    onSelectEventsMode: (EventsGuideMode) -> Unit,
    onSetFestivalMonth: (Int?) -> Unit,
    onSetShoppingMonth: (Int?) -> Unit,
    onSetShoppingType: (String?) -> Unit,
    onSetBirthdayBrowseMonth: (Int?) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVillagerDetail: (Villager) -> Unit,
    onOpenNpcDetail: (Npc) -> Unit,
) {
    val activeNpcsById = remember(state.allActiveNpcs) { state.allActiveNpcs.associateBy { it.id } }

    Column(modifier = Modifier.fillMaxSize()) {
        if (showPinnedControls) {
            EventsModeSwitch(
                selected = state.options.eventsMode,
                onSelect = onSelectEventsMode,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        when (state.options.eventsMode) {
            EventsGuideMode.Festivals -> FestivalsContent(
                state = state,
                activeNpcsById = activeNpcsById,
                compactHeight = compactHeight,
                showPinnedControls = showPinnedControls,
                onSelectEventsMode = onSelectEventsMode,
                onSetFestivalMonth = onSetFestivalMonth,
                onSetShoppingMonth = onSetShoppingMonth,
                onSetShoppingType = onSetShoppingType,
                onOpenNpcDetail = onOpenNpcDetail,
            )

            EventsGuideMode.Requests -> RequestsContent(
                state = state,
                activeNpcsById = activeNpcsById,
                compactHeight = compactHeight,
                showPinnedControls = showPinnedControls,
                onSelectEventsMode = onSelectEventsMode,
                onOpenNpcDetail = onOpenNpcDetail,
            )

            EventsGuideMode.Birthdays -> BirthdaysContent(
                state = state,
                compactHeight = compactHeight,
                showPinnedControls = showPinnedControls,
                onSelectEventsMode = onSelectEventsMode,
                onSetBirthdayBrowseMonth = onSetBirthdayBrowseMonth,
                onOpenSettings = onOpenSettings,
                onOpenVillagerDetail = onOpenVillagerDetail,
            )
        }
    }
}

@Composable
private fun FestivalsContent(
    state: IslandersUiState.Ready,
    activeNpcsById: Map<String, Npc>,
    compactHeight: Boolean,
    showPinnedControls: Boolean,
    onSelectEventsMode: (EventsGuideMode) -> Unit,
    onSetFestivalMonth: (Int?) -> Unit,
    onSetShoppingMonth: (Int?) -> Unit,
    onSetShoppingType: (String?) -> Unit,
    onOpenNpcDetail: (Npc) -> Unit,
) {
    val year = state.today.year
    val festivalMonth = state.options.festivalMonth
    val shoppingMonth = state.options.shoppingMonth
    val shoppingType = state.options.shoppingType
    val itemsById = remember(state.eventGuide.shoppingItems) {
        state.eventGuide.shoppingItems.associateBy { it.id }
    }

    val filteredFestivals = remember(state.eventGuide.festivals, festivalMonth, year, state.hemisphere) {
        state.eventGuide.festivals.filter { fest ->
            if (festivalMonth == null) {
                true
            } else {
                val resolved = EventCalendar.resolveFestival(fest, year)
                val active = if (state.hemisphere == Hemisphere.South) resolved.southern else resolved.northern
                active.any { it.intersectsMonth(year, festivalMonth) }
            }
        }
    }

    val filteredShopping = remember(state.eventGuide.shoppingEvents, shoppingMonth, shoppingType, year, state.hemisphere) {
        state.eventGuide.shoppingEvents.filter { ev ->
            val inMonth = shoppingMonth == null || run {
                val resolved = EventCalendar.resolveShopping(ev, year)
                val active = if (state.hemisphere == Hemisphere.South) resolved.southern else resolved.northern
                active.any { it.intersectsMonth(year, shoppingMonth) }
            }
            val hasType = shoppingType == null ||
                ev.itemIds.any { itemsById[it]?.type == shoppingType }
            inMonth && hasType
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .acnhVerticalScroll(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = if (compactHeight) 6.dp else 8.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!showPinnedControls) {
            item(key = "fest_inline_switch") {
                EventsModeSwitch(
                    selected = state.options.eventsMode,
                    onSelect = onSelectEventsMode,
                )
            }
        }

        item(key = "fest_hero") {
            val heroNpc = remember(state.allActiveNpcs, state.today) {
                VillagerFlowCasePicker.pickDailyEventNpcHero(state.allActiveNpcs, state.today)
                    ?: activeNpcsById["npc-pyn"]
            }
            val hemiName = stringResource(
                if (state.hemisphere == Hemisphere.North) R.string.islanders_hemi_north else R.string.islanders_hemi_south,
            )
            IslandersHeroIllustrationCard(
                kicker = stringResource(R.string.islanders_events_hero_eyebrow, year),
                title = stringResource(R.string.islanders_events_hero_title),
                description = stringResource(R.string.islanders_events_hero_desc, year, hemiName),
                pills = listOf(
                    stringResource(R.string.islanders_events_pill_festivals, state.eventGuide.festivals.size),
                    stringResource(R.string.islanders_events_pill_shopping, state.eventGuide.shoppingEvents.size),
                ),
                imagePath = heroNpc?.icon,
                imageDescription = heroNpc?.name,
                onImageClick = heroNpc?.let { npc -> { onOpenNpcDetail(npc) } },
            )
        }

        item(key = "fest_month_filter") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.islanders_events_festivals_header, filteredFestivals.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                MonthFilterBar(
                    selectedMonth = festivalMonth,
                    includeAll = true,
                    onSelect = onSetFestivalMonth,
                )
            }
        }

        if (filteredFestivals.isEmpty()) {
            item(key = "fest_empty") {
                AcnhEmptyState(
                    title = stringResource(R.string.islanders_events_festivals_empty_title),
                    subtitle = stringResource(R.string.islanders_events_festivals_empty_subtitle),
                    icon = AcnhIcons.CalendarToday,
                    actionLabel = if (festivalMonth != null) stringResource(R.string.islanders_events_view_full_year) else null,
                    onAction = if (festivalMonth != null) { { onSetFestivalMonth(null) } } else null,
                )
            }
        } else {
            itemsIndexed(items = filteredFestivals, key = { _, fest -> fest.id }) { idx, festival ->
                FestivalCard(
                    index = idx + 1,
                    festival = festival,
                    year = year,
                    today = state.today,
                    hemisphere = state.hemisphere,
                    npcs = festival.npcIds.mapNotNull { activeNpcsById[it] },
                    onNpcClick = onOpenNpcDetail,
                )
            }
        }

        item(key = "shop_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider(modifier = Modifier.padding(top = 6.dp))
                Text(
                    text = stringResource(R.string.islanders_events_shopping_header, filteredShopping.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                MonthFilterBar(
                    selectedMonth = shoppingMonth,
                    includeAll = true,
                    onSelect = onSetShoppingMonth,
                )
                val types = listOf(
                    null to R.string.islanders_shop_type_all,
                    "furniture" to R.string.islanders_shop_type_furniture,
                    "clothing" to R.string.islanders_shop_type_clothing,
                    "interior" to R.string.islanders_shop_type_interior,
                    "tool" to R.string.islanders_shop_type_tool,
                    "other" to R.string.islanders_shop_type_other,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    types.forEach { (key, labelRes) ->
                        AcnhFilterChip(
                            selected = shoppingType == key,
                            onClick = { onSetShoppingType(key) },
                            label = { Text(stringResource(labelRes)) },
                        )
                    }
                }
            }
        }

        if (filteredShopping.isEmpty()) {
            item(key = "shop_empty") {
                AcnhEmptyState(
                    title = stringResource(R.string.islanders_events_shopping_empty_title),
                    subtitle = stringResource(R.string.islanders_events_shopping_empty_subtitle),
                    icon = AcnhIcons.CalendarToday,
                    actionLabel = if (shoppingMonth != null || shoppingType != null) stringResource(R.string.islanders_reset_filters) else null,
                    onAction = if (shoppingMonth != null || shoppingType != null) {
                        {
                            onSetShoppingMonth(null)
                            onSetShoppingType(null)
                        }
                    } else {
                        null
                    },
                )
            }
        } else {
            items(items = filteredShopping, key = { "shop_${it.id}" }) { event ->
                ShoppingEventCard(
                    event = event,
                    year = year,
                    today = state.today,
                    hemisphere = state.hemisphere,
                    items = event.itemIds
                        .mapNotNull { itemsById[it] }
                        .filter { shoppingType == null || it.type == shoppingType },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FestivalCard(
    index: Int,
    festival: Festival,
    year: Int,
    today: java.time.LocalDate,
    hemisphere: Hemisphere,
    npcs: List<Npc>,
    onNpcClick: (Npc) -> Unit,
) {
    var expanded by rememberSaveable(festival.id) { mutableStateOf(false) }
    val resolved = remember(festival.id, year) { EventCalendar.resolveFestival(festival, year) }
    val activeRanges = if (hemisphere == Hemisphere.South) resolved.southern else resolved.northern
    val status = EventCalendar.statusOf(activeRanges, today, year)
    val statusTone = when (status) {
        EventStatus.Live -> AcnhTagTone.Positive
        EventStatus.Upcoming -> AcnhTagTone.Accent
        EventStatus.Ended -> AcnhTagTone.Neutral
    }

    AcnhCard(
        onClick = { expanded = !expanded },
        cornerRadius = 16.dp,
        modifier = Modifier.animateContentSize(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AcnhStatusTag(text = index.toString().padStart(2, '0'), tone = AcnhTagTone.Neutral)
                festival.tag?.let { tag ->
                    AcnhStatusTag(text = tag, tone = AcnhTagTone.Accent)
                }
                Spacer(Modifier.weight(1f))
                AcnhStatusTag(text = stringResource(status.labelRes()), tone = statusTone)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = festival.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    festival.nameEn
                        ?.takeIf { !it.equals(festival.name, ignoreCase = true) }
                        ?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                }
                Icon(
                    imageVector = if (expanded) AcnhIcons.ExpandLess else AcnhIcons.ExpandMore,
                    contentDescription = stringResource(if (expanded) R.string.islanders_collapse else R.string.islanders_expand),
                )
            }

            val locale = currentUiLocale()
            val formattedRanges = EventCalendar.formatRanges(activeRanges, year, locale)
            val dateText = if (resolved.differsByHemisphere) {
                val hemiLabel = stringResource(
                    if (hemisphere == Hemisphere.South) R.string.islanders_hemi_south else R.string.islanders_hemi_north,
                )
                "$hemiLabel · $formattedRanges"
            } else {
                formattedRanges
            }
            Text(
                text = listOfNotNull(dateText, festival.time, festival.place).joinToString(" · "),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            festival.summary?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (npcs.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    npcs.forEach { npc ->
                        NpcPersonChip(npc = npc, onClick = { onNpcClick(npc) })
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    HorizontalDivider()
                    if (festival.steps.isNotEmpty()) {
                        Text(
                            stringResource(R.string.islanders_festival_steps_title),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        festival.steps.forEachIndexed { i, step ->
                            Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    festival.recipeGuide?.let { guide ->
                        guide.intro?.let { intro ->
                            Text(intro, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        val hemiShort = stringResource(
                            if (hemisphere == Hemisphere.South) {
                                R.string.islanders_hemi_south_short
                            } else {
                                R.string.islanders_hemi_north_short
                            },
                        )
                        guide.recipes.forEach { dish ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    dish.image?.let { img ->
                                        AcnhAssetImage(
                                            assetPath = img,
                                            contentDescription = dish.name,
                                            modifier = Modifier.size(48.dp),
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(dish.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = stringResource(
                                                R.string.islanders_festival_recipe_base,
                                                hemiShort,
                                                if (hemisphere == Hemisphere.South) dish.baseSouth else dish.baseNorth,
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                        Text(
                                            text = stringResource(
                                                R.string.islanders_festival_recipe_secret,
                                                dish.secret,
                                                dish.secretReward,
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (festival.tips.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = AcnhIcons.Warning,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                    Text(
                                        text = stringResource(R.string.islanders_festival_tips_title),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                                festival.tips.forEach { tip ->
                                    Text(
                                        text = "• $tip",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShoppingEventCard(
    event: ShoppingEvent,
    year: Int,
    today: java.time.LocalDate,
    hemisphere: Hemisphere,
    items: List<ShoppingItem>,
) {
    val resolved = remember(event.id, year) { EventCalendar.resolveShopping(event, year) }
    val activeRanges = if (hemisphere == Hemisphere.South) resolved.southern else resolved.northern
    val status = EventCalendar.statusOf(activeRanges, today, year)
    val locale = currentUiLocale()
    val formattedRanges = EventCalendar.formatRanges(activeRanges, year, locale)
    val dateLabel = if (resolved.differsByHemisphere) {
        val hemiLabel = stringResource(
            if (hemisphere == Hemisphere.South) R.string.islanders_hemi_south else R.string.islanders_hemi_north,
        )
        "$hemiLabel $formattedRanges"
    } else {
        formattedRanges
    }

    AcnhCard(cornerRadius = 16.dp) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(event.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    event.nameEn
                        ?.takeIf { !it.equals(event.name, ignoreCase = true) }
                        ?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                }
                AcnhStatusTag(
                    text = stringResource(status.labelRes()),
                    tone = when (status) {
                        EventStatus.Live -> AcnhTagTone.Positive
                        EventStatus.Upcoming -> AcnhTagTone.Accent
                        EventStatus.Ended -> AcnhTagTone.Neutral
                    },
                )
            }
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            if (items.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items.forEach { item ->
                        AcnhStatusTag(text = item.name, tone = AcnhTagTone.Neutral)
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestsContent(
    state: IslandersUiState.Ready,
    activeNpcsById: Map<String, Npc>,
    compactHeight: Boolean,
    showPinnedControls: Boolean,
    onSelectEventsMode: (EventsGuideMode) -> Unit,
    onOpenNpcDetail: (Npc) -> Unit,
) {
    val totalRequests = remember(state.eventGuide.requestGroups) {
        state.eventGuide.requestGroups.sumOf { it.requests.size }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .acnhVerticalScroll(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = if (compactHeight) 6.dp else 8.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!showPinnedControls) {
            item(key = "req_inline_switch") {
                EventsModeSwitch(
                    selected = state.options.eventsMode,
                    onSelect = onSelectEventsMode,
                )
            }
        }

        item(key = "req_hero") {
            val heroNpc = remember(activeNpcsById) { activeNpcsById["npc-gul"] }
            IslandersHeroIllustrationCard(
                kicker = stringResource(R.string.islanders_req_eyebrow),
                title = stringResource(R.string.islanders_req_title),
                description = stringResource(R.string.islanders_req_desc),
                pills = listOf(
                    stringResource(R.string.islanders_req_pill_count, totalRequests),
                    stringResource(R.string.islanders_req_pill_groups, state.eventGuide.requestGroups.size),
                ),
                imagePath = heroNpc?.icon,
                imageDescription = heroNpc?.name,
                onImageClick = heroNpc?.let { npc -> { onOpenNpcDetail(npc) } },
            )
        }

        state.eventGuide.requestGroups.forEach { group ->
            item(key = "req_group_${group.id}") {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    group.eyebrow?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(group.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    group.summary?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            items(items = group.requests, key = { "${group.id}_${it.id}" }) { request ->
                RequestAccordionCard(
                    request = request,
                    npcs = request.npcIds.mapNotNull { activeNpcsById[it] },
                    onNpcClick = onOpenNpcDetail,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RequestAccordionCard(
    request: RequestItem,
    npcs: List<Npc>,
    onNpcClick: (Npc) -> Unit,
) {
    var expanded by rememberSaveable(request.id) { mutableStateOf(false) }

    AcnhCard(
        onClick = { expanded = !expanded },
        cornerRadius = 16.dp,
        modifier = Modifier.animateContentSize(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(request.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    request.trigger?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(
                    imageVector = if (expanded) AcnhIcons.ExpandLess else AcnhIcons.ExpandMore,
                    contentDescription = stringResource(if (expanded) R.string.islanders_collapse else R.string.islanders_expand),
                )
            }

            request.reward?.let { reward ->
                AcnhStatusTag(
                    text = stringResource(R.string.islanders_req_reward_prefix, reward),
                    tone = AcnhTagTone.Positive,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    if (npcs.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            npcs.forEach { npc ->
                                NpcPersonChip(npc = npc, onClick = { onNpcClick(npc) })
                            }
                        }
                    }
                    request.steps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun BirthdaysContent(
    state: IslandersUiState.Ready,
    compactHeight: Boolean,
    showPinnedControls: Boolean,
    onSelectEventsMode: (EventsGuideMode) -> Unit,
    onSetBirthdayBrowseMonth: (Int?) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVillagerDetail: (Villager) -> Unit,
) {
    val selectedMonth = state.options.birthdayBrowseMonth
    val browseMonth = selectedMonth ?: state.today.monthValue
    val monthVillagers = remember(state.allVillagers, browseMonth) {
        state.allVillagers
            .filter { it.birthdayMonth == browseMonth }
            .sortedWith(compareBy({ it.birthdayDay }, { it.name }))
    }
    val playerBday = state.playerBirthday
    val countdownDays = remember(playerBday, state.today) {
        if (playerBday != null && BirthdayCalculator.isValid(playerBday.month, playerBday.day)) {
            val next = BirthdayCalculator.nextBirthday(state.today, playerBday.month, playerBday.day)
            ChronoUnit.DAYS.between(state.today, next).toInt()
        } else null
    }
    val twinVillagers = remember(state.allVillagers, playerBday) {
        if (playerBday == null) emptyList()
        else state.allVillagers.filter { it.birthdayMonth == playerBday.month && it.birthdayDay == playerBday.day }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .acnhVerticalScroll(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = if (compactHeight) 6.dp else 8.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!showPinnedControls) {
            item(key = "bday_inline_switch") {
                EventsModeSwitch(
                    selected = state.options.eventsMode,
                    onSelect = onSelectEventsMode,
                )
            }
        }

        item(key = "bday_hero") {
            val locale = currentUiLocale()
            val formattedPlayerBday = playerBday?.let { BirthdayCalculator.formatMonthDay(it.month, it.day, locale) }
            AcnhHeroSurface { palette ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AcnhHeroEyebrowPill(
                        text = stringResource(R.string.islanders_bday_eyebrow),
                        palette = palette,
                        showAccentDot = true,
                    )
                    Text(
                        text = stringResource(R.string.islanders_bday_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = stringResource(R.string.islanders_bday_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AcnhHeroEyebrowPill(
                            text = stringResource(R.string.islanders_bday_pill_count, state.allVillagers.size),
                            palette = palette,
                        )
                        AcnhHeroEyebrowPill(
                            text = if (formattedPlayerBday != null) {
                                stringResource(R.string.islanders_bday_pill_mine, formattedPlayerBday)
                            } else {
                                stringResource(R.string.islanders_bday_pill_unset)
                            },
                            palette = palette,
                        )
                    }
                }
            }
        }

        item(key = "bday_player_card") {
            val locale = currentUiLocale()
            val formattedPlayerBday = playerBday?.let { BirthdayCalculator.formatMonthDay(it.month, it.day, locale) }
            AcnhCard(cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (formattedPlayerBday != null) {
                                    stringResource(R.string.islanders_bday_card_mine, formattedPlayerBday)
                                } else {
                                    stringResource(R.string.islanders_bday_card_unset)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = when (countdownDays) {
                                    null -> stringResource(R.string.islanders_bday_msg_unset)
                                    0 -> stringResource(R.string.islanders_bday_msg_today)
                                    1 -> stringResource(R.string.islanders_bday_msg_tomorrow)
                                    else -> stringResource(R.string.islanders_bday_msg_days, countdownDays)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (playerBday != null) {
                            AcnhOutlinedButton(onClick = onOpenSettings) {
                                Text(stringResource(R.string.islanders_bday_open_settings))
                            }
                        } else {
                            AcnhButton(onClick = onOpenSettings) {
                                Text(stringResource(R.string.islanders_bday_open_settings))
                            }
                        }
                    }

                    if (twinVillagers.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            text = stringResource(R.string.islanders_bday_twins_header, twinVillagers.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            twinVillagers.forEach { villager ->
                                Surface(
                                    onClick = { onOpenVillagerDetail(villager) },
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        AcnhAssetImage(
                                            assetPath = villager.icon,
                                            contentDescription = villager.name,
                                            modifier = Modifier.size(28.dp),
                                        )
                                        Text(villager.name, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "bday_month_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (selectedMonth == null) {
                            stringResource(R.string.islanders_bday_month_this)
                        } else {
                            stringResource(R.string.islanders_bday_month_other, formatIslanderMonthShort(browseMonth))
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.islanders_bday_month_count, monthVillagers.size),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                MonthFilterBar(
                    selectedMonth = selectedMonth,
                    includeAll = true,
                    allLabel = stringResource(
                        R.string.islanders_bday_all_this_month,
                        formatIslanderMonthShort(state.today.monthValue),
                    ),
                    excludeMonth = state.today.monthValue,
                    onSelect = onSetBirthdayBrowseMonth,
                )
            }
        }

        items(items = monthVillagers, key = { "bday_${it.id}" }) { villager ->
            val isToday = villager.birthdayMonth == state.today.monthValue &&
                villager.birthdayDay == state.today.dayOfMonth
            AcnhCard(
                onClick = { onOpenVillagerDetail(villager) },
                cornerRadius = 16.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(48.dp),
                    ) {
                        AcnhAssetImage(
                            assetPath = villager.icon,
                            contentDescription = villager.name,
                            modifier = Modifier.padding(4.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(villager.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            villager.nameEn
                                ?.takeIf { !it.equals(villager.name, ignoreCase = true) }
                                ?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                        }
                        Text(
                            text = listOfNotNull(villager.species, villager.personality).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AcnhStatusTag(
                        text = if (isToday) {
                            stringResource(R.string.islanders_bday_today_tag)
                        } else {
                            stringResource(R.string.islanders_bday_day_tag, villager.birthdayDay.toString())
                        },
                        tone = if (isToday) AcnhTagTone.Positive else AcnhTagTone.Accent,
                        large = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowModeSwitch(
    selected: FlowGuideMode,
    onSelect: (FlowGuideMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    AcnhSecondaryTabs(
        options = FlowGuideMode.entries.map { stringResource(it.labelRes) },
        selectedIndex = selected.ordinal,
        onSelect = { index ->
            FlowGuideMode.entries.getOrNull(index)?.let(onSelect)
        },
        horizontalPadding = 0.dp,
        modifier = modifier,
    )
}

@Composable
private fun EventsModeSwitch(
    selected: EventsGuideMode,
    onSelect: (EventsGuideMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    AcnhSecondaryTabs(
        options = EventsGuideMode.entries.map { stringResource(it.labelRes) },
        selectedIndex = selected.ordinal,
        onSelect = { index ->
            EventsGuideMode.entries.getOrNull(index)?.let(onSelect)
        },
        horizontalPadding = 0.dp,
        modifier = modifier,
    )
}

@Composable
private fun MonthFilterBar(
    selectedMonth: Int?,
    includeAll: Boolean,
    allLabel: String = stringResource(R.string.islanders_bday_all_year),
    excludeMonth: Int? = null,
    onSelect: (Int?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (includeAll) {
            AcnhFilterChip(
                selected = selectedMonth == null,
                onClick = { onSelect(null) },
                label = { Text(allLabel) },
            )
        }
        (1..12).forEach { month ->
            if (month != excludeMonth) {
                AcnhFilterChip(
                    selected = selectedMonth == month,
                    onClick = { onSelect(if (selectedMonth == month && includeAll) null else month) },
                    label = { Text(formatIslanderMonthShort(month)) },
                )
            }
        }
    }
}

@Composable
private fun NpcPersonChip(
    npc: Npc,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AcnhAssetImage(
                assetPath = npc.icon,
                contentDescription = npc.name,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = npc.name,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun IslandersHeroIllustrationCard(
    kicker: String,
    title: String,
    description: String,
    pills: List<String>,
    imagePath: String?,
    imageDescription: String?,
    onImageClick: (() -> Unit)?,
) {
    AcnhHeroSurface { palette ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AcnhHeroEyebrowPill(
                    text = kicker,
                    palette = palette,
                    showAccentDot = true,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.content,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.content.copy(alpha = 0.88f),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    pills.forEach { label ->
                        AcnhHeroEyebrowPill(text = label, palette = palette)
                    }
                }
            }

            if (imagePath != null) {
                val iconModifier = Modifier
                    .size(82.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .let { base -> if (onImageClick != null) base.clickable(onClick = onImageClick) else base }
                AcnhAssetImage(
                    assetPath = imagePath,
                    contentDescription = imageDescription,
                    modifier = iconModifier,
                )
            }
        }
    }
}

private val SCORE_RANGE_REGEX = Regex("^\\+(\\d+)[–-](\\d+)$")

private fun formatGiftScoreLabel(raw: String?): String {
    val value = raw?.trim().orEmpty()
    if (value.isEmpty()) return "+1"
    val match = SCORE_RANGE_REGEX.matchEntire(value) ?: return value
    return "+${match.groupValues[1]}~+${match.groupValues[2]}"
}

private data class CautionRule(
    val score: String?,
    @get:StringRes val labelRes: Int,
    val detail: String,
)

private val DEDUCT_POINTS_REGEX = Regex("(?:扣|subtract|deducts?|−|-)\\s*(\\d+)")

private fun parseCautionRule(index: Int, raw: String): CautionRule = when (index) {
    0 -> CautionRule(score = "-2", labelRes = R.string.islanders_caution_trash, detail = raw)
    1 -> CautionRule(score = "-1", labelRes = R.string.islanders_caution_treasure, detail = raw)
    2 -> CautionRule(score = "-3", labelRes = R.string.islanders_caution_push, detail = raw)
    3 -> CautionRule(score = "+0", labelRes = R.string.islanders_caution_repeat_chat, detail = raw)
    else -> {
        val points = DEDUCT_POINTS_REGEX.find(raw)?.groupValues?.getOrNull(1)
        CautionRule(
            score = points?.let { "-$it" },
            labelRes = R.string.islanders_caution_generic_label,
            detail = raw,
        )
    }
}

@Composable
private fun resolveDynamicCaseNote(
    phaseId: String,
    fallbackNote: String?,
    caseVillager: Villager?,
    islandOrdinance: IslandOrdinance = IslandOrdinance.None,
): String? {
    val villager = caseVillager ?: return fallbackNote
    val name = villager.name
    val personality = villager.personality?.takeIf { it.isNotBlank() }
        ?: villager.personalityEn?.takeIf { it.isNotBlank() }
    return when (phaseId) {
        "arrival" -> {
            if (personality == null) {
                fallbackNote
            } else {
                val resId = when (VillagerFlowCasePicker.arrivalRoute(villager)) {
                    VillagerArrivalRoute.SanrioAmiibo -> R.string.islanders_flow_case_arrival_sanrio
                    VillagerArrivalRoute.Starter -> R.string.islanders_flow_case_arrival_starter
                    VillagerArrivalRoute.EarlyPlots -> R.string.islanders_flow_case_arrival_early_plots
                    VillagerArrivalRoute.FirstCampsite -> R.string.islanders_flow_case_arrival_campsite
                    VillagerArrivalRoute.LaterInvite -> R.string.islanders_flow_case_arrival_later
                }
                stringResource(resId, name, personality)
            }
        }
        "greeting" -> {
            val schedule = VillagerSchedule.forPersonality(villager.personalityEn)
                ?.withHourOffset(islandOrdinance.scheduleOffsetHours)
            if (schedule != null) {
                val range = stringResource(
                    if (schedule.crossesMidnight) {
                        R.string.islanders_detail_schedule_next_day
                    } else {
                        R.string.islanders_detail_schedule_same_day
                    },
                    schedule.formatWake24h(),
                    schedule.formatSleep24h(),
                )
                stringResource(R.string.islanders_flow_case_greeting, name, range)
            } else {
                fallbackNote
            }
        }
        "gifts" -> {
            val separator = when (currentUiLocale().language.lowercase(Locale.ROOT)) {
                "zh" -> "、"
                "ja" -> "・"
                else -> " & "
            }
            val colors = VillagerFlowCasePicker.formatDistinctList(villager.colors, separator)
            val styles = VillagerFlowCasePicker.formatDistinctList(villager.styles, separator)
            val song = villager.favoriteSong?.takeIf { it.isNotBlank() }
            if (colors.isNotEmpty() && styles.isNotEmpty() && song != null) {
                stringResource(R.string.islanders_flow_case_gifts, name, colors, styles, song)
            } else {
                fallbackNote
            }
        }
        "favors" -> stringResource(R.string.islanders_flow_case_favors, name)
        "photo" -> stringResource(R.string.islanders_flow_case_photo, name)
        else -> fallbackNote
    }
}
