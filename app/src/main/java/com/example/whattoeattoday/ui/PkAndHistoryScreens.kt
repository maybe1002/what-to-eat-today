@file:OptIn(ExperimentalLayoutApi::class)

package com.example.whattoeattoday.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whattoeattoday.WhatToEatUiState
import com.example.whattoeattoday.data.Dish
import com.example.whattoeattoday.data.MealHistoryEntry
import com.example.whattoeattoday.data.MealStatistics
import com.example.whattoeattoday.data.PkState
import com.example.whattoeattoday.data.formatHistoryTime
import com.example.whattoeattoday.data.resolvedCategory

@Composable
internal fun HistoryScreen(
    state: WhatToEatUiState,
    onBack: () -> Unit,
    onClearHistory: () -> Unit,
    bottomBar: @Composable () -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }
    WarmGlassScaffold(glowPulseKey = state.history.size, bottomBar = bottomBar) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            BackLink(label = "返回", onClick = onBack)
            Text(
                text = "历史记录",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.Black
                ),
                color = glass.ink
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "最近 10 次「就吃这个」的选择，最新在前。",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.inkSecondary
            )
            Spacer(Modifier.height(16.dp))
            StatisticsCard(stats = state.weeklyStatistics)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(glass.glassFillStart)
                        .border(1.dp, glass.glassBorderStart, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "共 ${state.history.size} 条",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = glass.ink
                    )
                }
                Spacer(Modifier.weight(1f))
                GlassChip(
                    text = "清空历史",
                    selected = false,
                    onClick = { showClearConfirm = true },
                    enabled = state.history.isNotEmpty()
                )
            }
            if (state.visibleHistory.isEmpty()) {
                EmptyHistoryState()
            } else {
                state.visibleHistory.forEachIndexed { index, entry ->
                    HistoryRow(
                        index = index + 1,
                        entry = entry,
                        dishes = state.dishes
                    )
                    Spacer(Modifier.height(10.dp))
                }
                if (state.history.size > state.visibleHistory.size) {
                    val hiddenCount = state.history.size - state.visibleHistory.size
                    Text(
                        text = "还有 $hiddenCount 条更早的选择只参与统计和「近三天不重复」，不在列表中展示。",
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = glass.inkSecondary
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }

    if (showClearConfirm) {
        ConfirmDialog(
            title = "清空历史记录？",
            message = "会删除全部 ${state.history.size} 条历史记录，包括界面没有展示的较早记录；菜单、今日忌口和设置不受影响，统计也会归零。",
            confirmLabel = "清空",
            onDismiss = { showClearConfirm = false },
            onConfirm = {
                showClearConfirm = false
                onClearHistory()
            }
        )
    }
}

@Composable
private fun StatisticsCard(stats: MealStatistics) {
    val glass = rememberWarmGlassColors()
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = "本周小结",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = glass.ink
            )
            Text(
                text = "本周次数从周一 00:00 起算；另外两项按全部历史统计。",
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                color = glass.inkSecondary
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatCell(
                    label = "本周次数",
                    value = if (stats.weeklyMealCount > 0) "${stats.weeklyMealCount} 次" else "—",
                    modifier = Modifier.weight(0.85f)
                )
                StatDivider()
                StatCell(
                    label = "最常宠幸",
                    value = stats.topDishName ?: "—",
                    modifier = Modifier.weight(1.4f)
                )
                StatDivider()
                StatCell(
                    label = "最爱分类",
                    value = stats.topCategoryLabel ?: "—",
                    modifier = Modifier.weight(1.2f)
                )
            }
        }
    }
}

@Composable
private fun StatDivider() {
    val glass = rememberWarmGlassColors()
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .width(1.dp)
            .height(42.dp)
            .background(glass.ink.copy(alpha = 0.16f))
    )
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val glass = rememberWarmGlassColors()
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = glass.inkSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Bold
            ),
            color = glass.ink,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HistoryRow(
    index: Int,
    entry: MealHistoryEntry,
    dishes: List<Dish>
) {
    val glass = rememberWarmGlassColors()
    val categoryLabel = entry.resolvedCategory(dishes)?.label
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(glass.primaryStart.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = index.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = glass.primaryStart
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = entry.dishName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = glass.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append(formatHistoryTime(entry.timestamp))
                        if (categoryLabel != null) append(" · $categoryLabel")
                    },
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = glass.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun EmptyHistoryState() {
    val glass = rememberWarmGlassColors()
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 48.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(glass.primaryStart.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "食",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = glass.primaryStart
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "还没有历史记录",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = glass.ink
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "点「就吃这个」，这里会记下日期和菜名。",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.inkSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun PkScreen(
    state: WhatToEatUiState,
    onBack: () -> Unit,
    onPickWinner: (String) -> Unit,
    onAcceptChampion: () -> Unit,
    onRestartPk: () -> Unit,
    bottomBar: @Composable () -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    WarmGlassScaffold(
        glowPulseKey = state.pk?.let { "${it.round}-${it.streakCount}-${it.isFinished}" } ?: "pk-intro",
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(4.dp))
            BackLink(label = "返回首页", onClick = onBack)
            Text(
                text = "二选一 PK",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.Black
                ),
                color = glass.ink
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "同一套筛选下的两道菜正面交锋。点你更想吃的，赢家留场，连赢 3 轮就是今天的赢家。",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = glass.inkSecondary
            )
            Spacer(Modifier.height(16.dp))
            val pk = state.pk
            when {
                pk == null -> PkIntroContent(state = state, onStartPk = onRestartPk, onBack = onBack)
                pk.isFinished -> PkChampionContent(
                    state = state,
                    pk = pk,
                    onAcceptChampion = onAcceptChampion,
                    onRestartPk = onRestartPk,
                    onBack = onBack
                )
                else -> PkMatchContent(
                    state = state,
                    pk = pk,
                    onPickWinner = onPickWinner,
                    onRestartPk = onRestartPk,
                    onBack = onBack
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PkIntroContent(
    state: WhatToEatUiState,
    onStartPk: () -> Unit,
    onBack: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val enough = state.availableDishes.size >= 2
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                text = "准备好开始了吗？",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = glass.ink
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "每轮随机端上两道当前可抽的菜。选中的菜成为擂主，下一轮再随机请一位对手；换人就从 1 胜重新数，同一道菜连赢 3 轮就出线。",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = glass.inkSecondary
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = if (enough) {
                    "当前可抽 ${state.availableDishes.size} 道菜，可以开局。"
                } else {
                    "当前只有 ${state.availableDishes.size} 道可抽，至少要 2 道才能开启 PK。请回首页调整筛选或补充菜单。"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = glass.ink
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    GlassPrimaryButton(
        text = if (enough) "开始二选一" else "可抽的菜不足 2 道",
        onClick = onStartPk,
        enabled = enough,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    GlassSecondaryButton(
        text = "返回首页调整条件",
        onClick = onBack,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PkMatchContent(
    state: WhatToEatUiState,
    pk: PkState,
    onPickWinner: (String) -> Unit,
    onRestartPk: () -> Unit,
    onBack: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val left = state.dishes.firstOrNull { it.id == pk.leftDishId }
    val right = state.dishes.firstOrNull { it.id == pk.rightDishId }
    if (left == null || right == null) {
        PkUnavailableContent(
            message = "有一道对阵的菜已经不在菜单里了，再开一局重新选对手吧。",
            canRestart = state.availableDishes.size >= 2,
            onRestart = onRestartPk,
            onBack = onBack
        )
        return
    }
    val streakDish = pk.streakDishId?.let { id -> state.dishes.firstOrNull { it.id == id } }
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "第 ${pk.round} 轮",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = glass.ink
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "连赢 ${pk.streakCount} / 3 轮",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = glass.primaryStart
            )
        }
    }
    Spacer(Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(3) { index ->
            val won = index < pk.streakCount
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(if (won) glass.primaryStart else glass.ink.copy(alpha = 0.14f))
            )
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        text = if (streakDish != null && pk.streakCount > 0) {
            "${streakDish.name} 已连赢 ${pk.streakCount} 轮，再赢 ${3 - pk.streakCount} 轮就是今天的赢家。"
        } else {
            "这一轮，两道菜你更想选谁？"
        },
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, lineHeight = 22.sp),
        color = glass.ink
    )
    Spacer(Modifier.height(14.dp))
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PkDishCard(
            dish = left,
            side = "A",
            isStreakHolder = pk.streakDishId == left.id && pk.streakCount > 0,
            onClick = { onPickWinner(left.id) },
            modifier = Modifier.weight(1f).fillMaxHeight()
        )
        PkDishCard(
            dish = right,
            side = "B",
            isStreakHolder = pk.streakDishId == right.id && pk.streakCount > 0,
            onClick = { onPickWinner(right.id) },
            modifier = Modifier.weight(1f).fillMaxHeight()
        )
    }
    Spacer(Modifier.height(14.dp))
    Text(
        text = "点卡片就是投票，选中的那道菜会留在下一轮。",
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall,
        color = glass.inkSecondary
    )
}

@Composable
private fun PkDishCard(
    dish: Dish,
    side: String,
    isStreakHolder: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = rememberWarmGlassColors()
    val nameSize = when {
        dish.name.length <= 4 -> 26.sp
        dish.name.length <= 8 -> 22.sp
        else -> 19.sp
    }
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick)
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(glass.primaryStart.copy(alpha = 0.18f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = side,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = glass.primaryStart
                        )
                    }
                    if (isStreakHolder) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "擂主",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = glass.primaryStart
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = nameSize,
                        lineHeight = (nameSize.value * 1.2f).sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = glass.ink,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = dish.reason,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 18.sp),
                    color = glass.inkSecondary,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${dish.taste.label} · ${dish.budget.label}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.inkSecondary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = dish.scenes.joinToString(" / ") { it.label },
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(CircleShape)
                    .background(glass.primaryStart.copy(alpha = 0.20f))
                    .border(1.dp, glass.primaryStart.copy(alpha = 0.36f), CircleShape)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "就选它",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = glass.primaryStart
                )
            }
        }
    }
}

@Composable
private fun PkChampionContent(
    state: WhatToEatUiState,
    pk: PkState,
    onAcceptChampion: () -> Unit,
    onRestartPk: () -> Unit,
    onBack: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val champion = state.dishes.firstOrNull { it.id == pk.championId }
    if (champion == null) {
        PkUnavailableContent(
            message = "今日赢家已经不在菜单里了，再开一局重新选出赢家吧。",
            canRestart = state.availableDishes.size >= 2,
            onRestart = onRestartPk,
            onBack = onBack
        )
        return
    }
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        settlePulseKey = champion.id
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DrawPill("今日赢家 · 连赢 3 轮")
            Spacer(Modifier.height(14.dp))
            Text(
                text = champion.name,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = dishNameSize(champion.name),
                    lineHeight = (dishNameSize(champion.name).value * 1.16f).sp,
                    fontWeight = FontWeight.Black
                ),
                color = glass.ink
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = champion.reason,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                color = glass.inkSecondary
            )
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MetaBadge("${champion.category.label}")
                MetaBadge(champion.taste.label)
                MetaBadge("${champion.budget.label} · ${champion.budget.hint}")
                champion.scenes.forEach { scene -> MetaBadge(scene.label) }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "第 ${pk.round} 轮决出 · 你连续选择了它 3 次",
                style = MaterialTheme.typography.labelMedium,
                color = glass.inkSecondary
            )
        }
    }
    Spacer(Modifier.height(18.dp))
    GlassPrimaryButton(
        text = "就吃这个",
        onClick = onAcceptChampion,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    GlassSecondaryButton(
        text = "再开一局",
        onClick = onRestartPk,
        enabled = state.availableDishes.size >= 2,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    GlassSecondaryButton(
        text = "返回首页",
        onClick = onBack,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PkUnavailableContent(
    message: String,
    canRestart: Boolean,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                text = "这一局没法继续了",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = glass.ink
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = glass.inkSecondary
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    GlassPrimaryButton(
        text = if (canRestart) "再开一局" else "可抽的菜不足 2 道",
        onClick = onRestart,
        enabled = canRestart,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    GlassSecondaryButton(
        text = "返回首页",
        onClick = onBack,
        modifier = Modifier.fillMaxWidth()
    )
}
