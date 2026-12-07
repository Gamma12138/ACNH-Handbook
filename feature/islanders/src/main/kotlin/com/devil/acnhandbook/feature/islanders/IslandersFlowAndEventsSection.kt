package com.devil.acnhandbook.feature.islanders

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.devil.acnhandbook.designsystem.AcnhIcons
import com.devil.acnhandbook.designsystem.AcnhOutlinedButton
import com.devil.acnhandbook.designsystem.AcnhSecondaryTabs
import com.devil.acnhandbook.designsystem.AcnhStatusTag
import com.devil.acnhandbook.designsystem.AcnhTagTone
import com.devil.acnhandbook.designsystem.acnhVerticalScroll
import com.devil.acnhandbook.domain.BirthdayCalculator
import com.devil.acnhandbook.domain.islanders.EventCalendar
import com.devil.acnhandbook.domain.islanders.EventStatus
import com.devil.acnhandbook.domain.save.Hemisphere
import com.devil.acnhandbook.model.Festival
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
    onOpenVillagerDetail: (Villager) -> Unit,
    onOpenNpcDetail: (Npc) -> Unit,
) {
    val activeNpcsById = remember(state.allActiveNpcs) { state.allActiveNpcs.associateBy { it.id } }
    val caseVillager = remember(state.allVillagers, state.villagerFlow.caseVillagerId) {
        state.allVillagers.firstOrNull { it.id == state.villagerFlow.caseVillagerId }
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

            if (state.options.flowMode == FlowGuideMode.Villagers) {
                item(key = "vf_hero") {
                    IslandersHeroIllustrationCard(
                        kicker = "NEIGHBOR FRIENDSHIP ROUTE",
                        title = "岛民相处流程",
                        description = "从初次登岛到 150 点解锁照片判定，掌握每日问候、送礼加分与避坑要点",
                        pills = listOf(
                            "${state.villagerFlow.phases.size} 个阶段",
                            "30 点可送礼",
                            "150 点抽照片",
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
                        AcnhCard(
                            onClick = { onOpenVillagerDetail(caseVillager) },
                            cornerRadius = 16.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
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
                                    AcnhStatusTag(text = "示例邻居 · 点击查看图鉴", tone = AcnhTagTone.Accent)
                                    Text(
                                        text = caseVillager.nameEn
                                            ?.takeIf { it.isNotBlank() }
                                            ?.let { "${caseVillager.name} ($it)" }
                                            ?: caseVillager.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "喜欢 ${caseVillager.colors.joinToString("/")} · ${caseVillager.styles.joinToString("/")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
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
                                    text = "每日相处节奏",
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
                            phase.caseNote?.let { note ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                ) {
                                    Text(
                                        text = "古乃欣案例 · $note",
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
                                    text = "送礼好感加分规则",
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
                            state.villagerFlow.cautions.map(::parseCautionRule)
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
                                    text = "会降低好感的做法",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                penaltyRules.forEach { rule ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        AcnhStatusTag(
                                            text = rule.score,
                                            tone = if (rule.score.startsWith("-")) AcnhTagTone.Caution else AcnhTagTone.Neutral,
                                            large = true,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rule.label,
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
            } else {
                item(key = "nf_hero") {
                    AcnhHeroSurface { palette ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AcnhHeroEyebrowPill(
                                text = "ISLAND MILESTONES",
                                palette = palette,
                                showAccentDot = true,
                            )
                            Text(
                                text = "NPC 解锁流程",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.content,
                            )
                            Text(
                                text = "沿着本体主线、免费更新与快乐家乐园 DLC 看清每一位角色何时会登场",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.content.copy(alpha = 0.88f),
                            )
                            AcnhHeroEyebrowPill(text = "${state.npcFlow.phases.size} 段解锁路线", palette = palette)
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
    val photoChanceText = remember(score) {
        when {
            score < 150 -> "0% (需先达到 150 点)"
            else -> {
                val pct = (6.0 + (score - 150) * 0.04).coerceAtMost(10.2)
                String.format(Locale.US, "%.2f%%", pct)
            }
        }
    }
    val stageTitle = when {
        score < 30 -> "点头之交 (每天首次聊天 +1)"
        score < 60 -> "解锁送礼 (包装与偏好可再加分)"
        score < 100 -> "愿意向玩家出售物品"
        score < 150 -> "可委托更改口头禅"
        score < 200 -> "写真判定与专属动作解锁"
        score < 255 -> "高阶好友 (可收购玩家物品)"
        else -> "满好感好友 (照片判定达到峰值 10.2%)"
    }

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
                    text = "好感度与照片概率模拟",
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
                listOf(30 to "30 可送礼", 150 to "150 照片", 255 to "255 上限").forEach { (preset, label) ->
                    AcnhFilterChip(
                        selected = score == preset,
                        onClick = {
                            sliderState.value = preset.toFloat()
                            onSaveScore(preset)
                        },
                        unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        label = { Text(label, maxLines = 1) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "单次回礼照片概率",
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
            val heroNpc = remember(activeNpcsById) { activeNpcsById["npc-pyn"] }
            IslandersHeroIllustrationCard(
                kicker = "ISLAND EVENT CALENDAR · ${year} 年",
                title = "节日与季节商品",
                description = "按${if (state.hemisphere == Hemisphere.North) "北半球" else "南半球"}日期自动换算 ${year} 年活动档期与 Nook Shopping 季节限定物品",
                pills = listOf(
                    "${state.eventGuide.festivals.size} 个重点活动",
                    "${state.eventGuide.shoppingEvents.size} 档限定商品",
                ),
                imagePath = heroNpc?.icon,
                imageDescription = heroNpc?.name,
                onImageClick = heroNpc?.let { npc -> { onOpenNpcDetail(npc) } },
            )
        }

        item(key = "fest_month_filter") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "重点活动 (${filteredFestivals.size})",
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
                    title = "本月暂无重点节日",
                    subtitle = "切换其他月份或点按下方恢复全年视图",
                    icon = AcnhIcons.CalendarToday,
                    actionLabel = if (festivalMonth != null) "查看全年活动" else null,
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
                    text = "季节商品档期 (${filteredShopping.size} 档)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                MonthFilterBar(
                    selectedMonth = shoppingMonth,
                    includeAll = true,
                    onSelect = onSetShoppingMonth,
                )
                val types = listOf(
                    null to "全部",
                    "furniture" to "家具",
                    "clothing" to "服饰",
                    "interior" to "室内",
                    "tool" to "工具",
                    "other" to "其他",
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    types.forEach { (key, label) ->
                        AcnhFilterChip(
                            selected = shoppingType == key,
                            onClick = { onSetShoppingType(key) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }

        if (filteredShopping.isEmpty()) {
            item(key = "shop_empty") {
                AcnhEmptyState(
                    title = "当前筛选下暂无季节限定商品",
                    subtitle = "切换月份或物品类型后即可查看完整档期",
                    icon = AcnhIcons.CalendarToday,
                    actionLabel = if (shoppingMonth != null || shoppingType != null) "重置筛选" else null,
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
                AcnhStatusTag(text = status.label, tone = statusTone)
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
                    festival.nameEn?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) AcnhIcons.ExpandLess else AcnhIcons.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                )
            }

            val dateText = if (resolved.differsByHemisphere) {
                "${if (hemisphere == Hemisphere.South) "南半球" else "北半球"} · ${EventCalendar.formatRanges(activeRanges, year)}"
            } else {
                EventCalendar.formatRanges(activeRanges, year)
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
                        Text("参与流程", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        festival.steps.forEachIndexed { i, step ->
                            Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    festival.recipeGuide?.let { guide ->
                        guide.intro?.let { intro ->
                            Text(intro, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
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
                                        Text("基础 (${if (hemisphere == Hemisphere.South) "南" else "北"}): ${if (hemisphere == Hemisphere.South) dish.baseSouth else dish.baseNorth}", style = MaterialTheme.typography.bodySmall)
                                        Text("隐藏: ${dish.secret} → ${dish.secretReward}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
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
                                        text = "容易错过",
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
    val dateLabel = if (resolved.differsByHemisphere) {
        "${if (hemisphere == Hemisphere.South) "南半球" else "北半球"} ${EventCalendar.formatRanges(activeRanges, year)}"
    } else {
        EventCalendar.formatRanges(activeRanges, year)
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
                    event.nameEn?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                AcnhStatusTag(
                    text = status.label,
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
                kicker = "ISLAND REQUEST BOARD",
                title = "NPC 委托清单",
                description = "汇总特殊来访、岛民日常与度假区任务步骤与对应奖励",
                pills = listOf(
                    "$totalRequests 条委托流程",
                    "${state.eventGuide.requestGroups.size} 类来源",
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
                    contentDescription = if (expanded) "收起" else "展开",
                )
            }

            request.reward?.let { reward ->
                AcnhStatusTag(text = "奖励 · $reward", tone = AcnhTagTone.Positive)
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
            AcnhHeroSurface { palette ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AcnhHeroEyebrowPill(text = "ISLAND BIRTHDAY CALENDAR", palette = palette, showAccentDot = true)
                    Text(
                        text = "生日日历",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.content,
                    )
                    Text(
                        text = "按月份浏览每位岛民生日，提前准备贺卡与包装礼物；设置玩家生日后还可查看倒计时与同天岛民",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.content.copy(alpha = 0.88f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AcnhHeroEyebrowPill(text = "${state.allVillagers.size} 位岛民生日", palette = palette)
                        AcnhHeroEyebrowPill(
                            text = playerBday?.let { "我的生日 ${it.month}月${it.day}日" } ?: "尚未记录我的生日",
                            palette = palette,
                        )
                    }
                }
            }
        }

        item(key = "bday_player_card") {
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
                                text = playerBday?.let { "我的生日 · ${it.month} 月 ${it.day} 日" } ?: "尚未设置玩家生日",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = when (countdownDays) {
                                    null -> "请前往设置保存你的生日，即可在此查看倒计时与同天过生日的岛民"
                                    0 -> "今天就是你的生日，记得出门赴约听 K.K. 生日歌"
                                    1 -> "距离你的生日还有 1 天 · 可前往设置调整"
                                    else -> "距离你的生日还有 $countdownDays 天 · 可前往设置调整"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (playerBday != null) {
                            AcnhOutlinedButton(onClick = onOpenSettings) {
                                Text("去设置")
                            }
                        } else {
                            AcnhButton(onClick = onOpenSettings) {
                                Text("去设置")
                            }
                        }
                    }

                    if (twinVillagers.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            text = "与你同天过生日的岛民 (${twinVillagers.size} 位)",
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
                        text = if (selectedMonth == null) "本月出生的岛民" else "${browseMonth} 月出生的岛民",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${monthVillagers.size} 位",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                MonthFilterBar(
                    selectedMonth = selectedMonth,
                    includeAll = true,
                    allLabel = "本月 (${state.today.monthValue}月)",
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
                            villager.nameEn?.let {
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
                        text = if (isToday) "今天生日" else "${villager.birthdayDay} 日",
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
        options = FlowGuideMode.entries.map { it.label },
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
        options = EventsGuideMode.entries.map { it.label },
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
    allLabel: String = "全年",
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
                    label = { Text("${month}月") },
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
private fun IslandersHeroIllustrationCard(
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
    val score: String,
    val label: String,
    val detail: String,
)

private val DEDUCT_POINTS_REGEX = Regex("扣\\s*(\\d+)\\s*点")

private fun parseCautionRule(raw: String): CautionRule = when {
    raw.contains("垃圾") -> CautionRule(score = "-2", label = "送垃圾作礼物", detail = raw)
    raw.contains("寻宝") -> CautionRule(score = "-1", label = "寻宝超时未挖出", detail = raw)
    raw.contains("推撞") || raw.contains("捕虫网") -> CautionRule(score = "-3", label = "持续推撞或网打", detail = raw)
    raw.contains("同一天反复") -> CautionRule(score = "+0", label = "同日重复搭话", detail = raw)
    else -> {
        val points = DEDUCT_POINTS_REGEX.find(raw)?.groupValues?.getOrNull(1)
        CautionRule(
            score = if (points != null) "-$points" else "扣分",
            label = "负面互动",
            detail = raw,
        )
    }
}
