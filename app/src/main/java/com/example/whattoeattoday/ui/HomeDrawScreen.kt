@file:OptIn(ExperimentalLayoutApi::class)

package com.example.whattoeattoday.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.whattoeattoday.WhatToEatUiState
import com.example.whattoeattoday.data.BudgetTag
import com.example.whattoeattoday.data.DrinkCategory
import com.example.whattoeattoday.data.Dish
import com.example.whattoeattoday.data.MealCategory
import com.example.whattoeattoday.data.recipeForDish

@Composable
internal fun HomeScreen(
    state: WhatToEatUiState,
    drinkTint: Float = 0f,
    hasAccelerometer: Boolean = true,
    onDraw: () -> Unit = {},
    onDrawAgain: () -> Unit = {},
    onAccept: () -> Unit = {},
    onBan: () -> Unit = {},
    onSelectCategory: (MealCategory?) -> Unit = {},
    onExcludeSpicy: (Boolean) -> Unit = {},
    onBudgetFilter: (BudgetTag?) -> Unit = {},
    onFollowMealTime: (Boolean) -> Unit = {},
    onClearFineFilters: () -> Unit = {},
    onAntiRepeatChange: (Boolean) -> Unit = {},
    onShakeChange: (Boolean) -> Unit = {},
    onToggleFavorite: (String) -> Unit = {},
    onClearExcluded: () -> Unit = {},
    onOpenMenu: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onStartPk: () -> Unit = {},
    onBlock: () -> Unit = {},
    onOpenBlindBox: () -> Unit = {},
    onToggleDrinkMode: () -> Unit = {},
    onUnblockDish: (String) -> Unit = {},
    onOpenTaboo: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onBlockForever: () -> Unit = {},
    onUnblockPermanent: (String) -> Unit = {},
    onPickDish: (String) -> Unit = {},
    onAbandon: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {}
) {
    var fineFiltersExpanded by rememberSaveable { mutableStateOf(false) }
    var showExcludedDialog by rememberSaveable { mutableStateOf(false) }
    // 当前打开菜谱的菜品 id（只有「自己做」分类的菜才有菜谱）。
    var recipeDishId by rememberSaveable { mutableStateOf<String?>(null) }
    // 「自己点一道」弹窗（本顿换菜额度用尽后解锁）。
    var handPickOpen by rememberSaveable { mutableStateOf(false) }
    val glass = rememberWarmGlassColors()

    WarmGlassScaffold(
        glowPulseKey = if (!state.isRolling) state.displayedDish?.id else null,
        drinkTint = drinkTint,
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            HomeHeader(
                shakeEnabled = state.settings.shakeEnabled,
                hasAccelerometer = hasAccelerometer,
                isRolling = state.isRolling,
                onShakeEnabledChange = onShakeChange,
                onOpenSettings = onOpenSettings,
                titleTint = drinkTint
            )
            Spacer(Modifier.height(12.dp))
            GlassModeSegmentedControl(
                drinkSelected = false,
                onToggle = onToggleDrinkMode,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isRolling
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(end = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "all") {
                    WarmFilterChip(
                        selected = state.selectedCategory == null,
                        enabled = !state.isRolling,
                        onClick = { onSelectCategory(null) },
                        text = "全部"
                    )
                }
                items(MealCategory.entries, key = { it.name }) { category ->
                    WarmFilterChip(
                        selected = state.selectedCategory == category,
                        enabled = !state.isRolling,
                        onClick = { onSelectCategory(category) },
                        text = category.label
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeFilterCount = state.fineFilters.activeCount
                WarmFilterChip(
                    selected = activeFilterCount > 0 || fineFiltersExpanded,
                    enabled = !state.isRolling,
                    onClick = { fineFiltersExpanded = !fineFiltersExpanded },
                    text = if (activeFilterCount > 0) "精细筛选 · $activeFilterCount" else "精细筛选"
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${state.currentMealScene.label} · 可抽 ${state.availableDishes.size} 道",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = glass.inkSecondary
                )
            }
            AnimatedVisibility(
                visible = fineFiltersExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(Modifier.height(8.dp))
                    FineFilterPanel(
                        state = state,
                        onExcludeSpicy = onExcludeSpicy,
                        onBudgetFilter = onBudgetFilter,
                        onFollowMealTime = onFollowMealTime,
                        onClearFineFilters = onClearFineFilters
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            DrawCard(
                state = state,
                onToggleFavorite = onToggleFavorite,
                onClearFineFilters = onClearFineFilters,
                onClearExcluded = onClearExcluded,
                onAntiRepeatChange = onAntiRepeatChange,
                onSelectAllCategories = { onSelectCategory(null) },
                onBlock = onBlock,
                onBlockForever = onBlockForever,
                onOpenTaboo = onOpenTaboo,
                onOpenRecipe = { dish -> recipeDishId = dish.id },
                pickReason = state.lastPickReason
            )
            Spacer(Modifier.height(12.dp))
            HomeActionButtons(
                state = state,
                onDraw = onDraw,
                onDrawAgain = onDrawAgain,
                onAccept = onAccept,
                onBan = onBan,
                onOpenHandPick = { handPickOpen = true },
                onAbandon = onAbandon
            )
            Spacer(Modifier.height(10.dp))
            HomeQuickPills(
                state = state,
                onOpenBlindBox = onOpenBlindBox,
                onShowExcluded = { showExcludedDialog = true }
            )
            Spacer(Modifier.height(12.dp))
            AntiRepeatCard(
                state = state,
                onAntiRepeatChange = onAntiRepeatChange
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "菜单、历史和设置只保存在这台设备上。",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = glass.inkSecondary.copy(alpha = 0.75f)
            )
            // 给悬浮底栏留足滚动空间：「开始抽签」永远能滚到完全露出。
            Spacer(Modifier.height(116.dp))
        }
    }

    if (showExcludedDialog) {
        ExcludedDishesDialog(
            state = state,
            onDismiss = { showExcludedDialog = false },
            onClearExcluded = {
                onClearExcluded()
                showExcludedDialog = false
            },
            onGoToMenu = {
                showExcludedDialog = false
                onOpenMenu()
            },
            onUnblockDish = onUnblockDish,
            onUnblockPermanent = onUnblockPermanent,
            onOpenTaboo = {
                showExcludedDialog = false
                onOpenTaboo()
            }
        )
    }

    if (handPickOpen) {
        HandPickDishDialog(
            dishes = state.todayAvailableDishes,
            onPick = { dishId ->
                onPickDish(dishId)
                handPickOpen = false
            },
            onDismiss = { handPickOpen = false }
        )
    }

    // 家常菜谱面板：抽中的菜有菜谱时才能打开。
    val recipeDish = recipeDishId?.let { id -> state.dishes.firstOrNull { it.id == id } }
    val recipe = recipeDish?.let { recipeForDish(it) }
    if (recipeDish != null && recipe != null) {
        RecipeSheet(
            dish = recipeDish,
            recipe = recipe,
            onDismiss = { recipeDishId = null }
        )
    }
}

@Composable
private fun HomeHeader(
    shakeEnabled: Boolean,
    hasAccelerometer: Boolean,
    isRolling: Boolean,
    onShakeEnabledChange: (Boolean) -> Unit,
    onOpenSettings: () -> Unit = {},
    title: String = "今天吃什么",
    titleTint: Float = 0f
) {
    val glass = rememberWarmGlassColors()
    // 顶部大标题用利落的深黑灰（#1C1C1E）；饮品模式只做一点冷调偏移，对比度不受影响。
    val titleColor = if (glass.isDark) {
        glass.ink
    } else {
        lerp(glass.ink, Color(0xFF3A3A3F), titleTint.coerceIn(0f, 1f))
    }
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 23.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = titleColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            // 右侧两个等大圆形浅玻璃图标按钮：摇一摇（开启时图标高亮强调色）+ 设置。
            ShakeIconButton(
                active = shakeEnabled && hasAccelerometer,
                enabled = hasAccelerometer && !isRolling,
                onClick = { onShakeEnabledChange(!(shakeEnabled && hasAccelerometer)) }
            )
            Spacer(Modifier.width(10.dp))
            SettingsIconButton(onClick = onOpenSettings)
        }
        if (!hasAccelerometer) {
            Spacer(Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "这台设备没有加速度传感器，摇一摇抽签暂时用不了，点按钮抽签就可以。",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = glass.ink
                )
            }
        }
    }
}

@Composable
internal fun WarmFilterChip(
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier
) {
    GlassChip(
        text = text,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled
    )
}

@Composable
private fun DrawCard(
    state: WhatToEatUiState,
    onToggleFavorite: (String) -> Unit = {},
    onClearFineFilters: () -> Unit = {},
    onClearExcluded: () -> Unit = {},
    onAntiRepeatChange: (Boolean) -> Unit = {},
    onSelectAllCategories: () -> Unit = {},
    onBlock: () -> Unit = {},
    onBlockForever: () -> Unit = {},
    onOpenTaboo: () -> Unit = {},
    onOpenRecipe: (Dish) -> Unit = {},
    pickReason: String? = null
) {
    val dish = state.displayedDish
    val glass = rememberWarmGlassColors()
    GlassCard(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(32.dp),
        settlePulseKey = if (!state.isRolling && dish != null) dish.id else null
    ) {
        // 不再放固定的装饰圆片：背景的暖色光斑会直接从斜向半透明玻璃后面透出来。
        if (dish != null && !state.isRolling) {
            IconButton(
                onClick = { onToggleFavorite(dish.id) },
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
            ) {
                Icon(
                    imageVector = if (dish.isFavorite) AppIcons.HeartFilled else AppIcons.HeartOutline,
                    contentDescription = if (dish.isFavorite) "取消收藏${dish.name}" else "收藏${dish.name}",
                    tint = if (dish.isFavorite) glass.primaryStart else glass.inkSecondary,
                    modifier = Modifier.size(25.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .defaultMinSize(minHeight = 262.dp)
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                state.isRolling && dish != null -> DrawRollingContent(dish)
                !state.isRolling && dish != null -> DrawResultContent(
                    dish = dish,
                    committed = state.isCommitted,
                    onBlock = onBlock,
                    onBlockForever = onBlockForever,
                    onOpenRecipe = { onOpenRecipe(dish) },
                    pickReason = pickReason
                )
                !state.isRolling && state.availableDishes.isEmpty() -> EmptyPoolContent(
                    state = state,
                    onClearFineFilters = onClearFineFilters,
                    onClearExcluded = onClearExcluded,
                    onAntiRepeatChange = onAntiRepeatChange,
                    onSelectAllCategories = onSelectAllCategories,
                    onOpenTaboo = onOpenTaboo
                )
                else -> DrawIdleContent()
            }
        }
    }
}

@Composable
private fun DrawIdleContent() {
    val glass = rememberWarmGlassColors()
    DrawPill("今日选择")
    Spacer(Modifier.height(14.dp))
    // 10% 强调色柔和淡圆底 + 清晰主题色问号，无任何边框。
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(glass.primaryStart.copy(alpha = 0.10f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "?",
            fontSize = 46.sp,
            fontWeight = FontWeight.Black,
            // selectedText 经过调色板 / 自定义色对比度保护，浅色主题也不会看不清。
            color = glass.selectedText
        )
    }
    Spacer(Modifier.height(8.dp))
    Text(
        text = "今天吃点什么？",
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold
        ),
        color = glass.ink
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = "点一下，把这一餐交给运气",
        textAlign = TextAlign.Center,
        maxLines = 1,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
        color = glass.inkSecondary
    )
}

@Composable
private fun DrawRollingContent(dish: Dish) {
    val glass = rememberWarmGlassColors()
    val fontSize = when {
        dish.name.length <= 7 -> 42.sp
        dish.name.length <= 12 -> 34.sp
        else -> 27.sp
    }
    DrawPill("• 正在挑选…")
    Spacer(Modifier.height(18.dp))
    Text(
        text = dish.name,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = fontSize,
            lineHeight = (fontSize.value * 1.17f).sp,
            fontWeight = FontWeight.Black
        ),
        color = glass.ink,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = "菜单翻得飞快，答案马上揭晓…",
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
        color = glass.inkSecondary
    )
}

@Composable
private fun DrawResultContent(
    dish: Dish,
    committed: Boolean,
    onBlock: () -> Unit = {},
    onBlockForever: () -> Unit = {},
    onOpenRecipe: () -> Unit = {},
    pickReason: String? = null
) {
    val glass = rememberWarmGlassColors()
    val context = LocalContext.current
    val fontSize = dishNameSize(dish.name)
    DrawPill("• ${dish.category.label}")
    Spacer(Modifier.height(12.dp))
    Text(
        text = dish.name,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = fontSize,
            lineHeight = (fontSize.value * 1.17f).sp,
            fontWeight = FontWeight.Black
        ),
        color = glass.ink,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
    )
    Spacer(Modifier.height(10.dp))
    Text(
        text = dish.reason,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
        color = glass.inkSecondary
    )
    if (pickReason != null) {
        Spacer(Modifier.height(6.dp))
        Text(
            text = "为什么是它 · " + pickReason,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = glass.selectedText.copy(alpha = 0.85f)
        )
    }
    if (dish.category == MealCategory.HOMEMADE && dish.ingredients.isNotEmpty()) {
        Spacer(Modifier.height(6.dp))
        Text(
            text = "主要食材 · ${dish.ingredients.joinToString("、")}",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Medium
            ),
            color = glass.ink
        )
    }
    Spacer(Modifier.height(12.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        MetaBadge(dish.taste.label)
        MetaBadge("${dish.budget.label} · ${dish.budget.hint}")
        dish.scenes.forEach { scene -> MetaBadge(scene.label) }
        if (dish.isFavorite) MetaBadge("已收藏")
    }
    Spacer(Modifier.height(10.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 只有「自己做」分类里有菜谱的菜才显示「查看菜谱」。
        if (recipeForDish(dish) != null) {
            GlassChip(
                text = "查看菜谱",
                selected = false,
                onClick = onOpenRecipe
            )
        }
        GlassChip(
            text = "搜附近",
            selected = false,
            onClick = { openNearbySearch(context, dish.name) }
        )
        GlassChip(
            text = "7 天屏蔽",
            selected = false,
            enabled = !committed,
            onClick = onBlock
        )
        GlassChip(
            text = "永久不吃",
            selected = false,
            enabled = !committed,
            onClick = onBlockForever
        )
    }
    if (committed) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "好，今天就吃它。",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = glass.primaryStart
        )
    }
}

private fun openNearbySearch(context: Context, dishName: String) {
    val searchUri = Uri.parse("geo:0,0?q=" + Uri.encode(dishName))
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, searchUri))
    } catch (notFound: ActivityNotFoundException) {
        Toast.makeText(context, "没有找到可用的地图应用，附近暂时搜不了。", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun EmptyPoolContent(
    state: WhatToEatUiState,
    onClearFineFilters: () -> Unit,
    onClearExcluded: () -> Unit,
    onAntiRepeatChange: (Boolean) -> Unit,
    onSelectAllCategories: () -> Unit,
    onOpenTaboo: () -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    val activeFine = state.fineFilters.activeCount
    DrawPill("• 候选为空")
    Spacer(Modifier.height(10.dp))
    Text(
        text = "这次真的没得挑",
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        color = glass.ink
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "按当前条件没有可抽的菜，抽签不会偷偷放宽条件。",
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
        color = glass.inkSecondary
    )
    if (activeFine > 0) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = "精细筛选正在生效（$activeFine 项）。",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = glass.inkSecondary
        )
    }
    if (state.excludedIds.isNotEmpty()) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = "今天已忌口 ${state.excludedIds.size} 道菜。",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = glass.inkSecondary
        )
    }
    if (state.blockedDishIds.isNotEmpty()) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = "另有 ${state.blockedDishIds.size} 道菜正在 7 天屏蔽中，可在「今日已排除」里恢复。",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = glass.inkSecondary
        )
    }
    if (state.permanentTabooSkippedCount > 0) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = "常驻忌口已排除 ${state.permanentTabooSkippedCount} 道菜。",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = glass.primaryStart
        )
    }
    Spacer(Modifier.height(4.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (state.settings.antiRepeatEnabled) {
            GlassChip(
                text = "关闭近三天不重复",
                selected = false,
                onClick = { onAntiRepeatChange(false) }
            )
        }
        if (activeFine > 0) {
            GlassChip(
                text = "清空精细筛选",
                selected = false,
                onClick = onClearFineFilters
            )
        }
        if (state.excludedIds.isNotEmpty()) {
            GlassChip(
                text = "清除今日忌口",
                selected = false,
                onClick = onClearExcluded
            )
        }
        if (state.selectedCategory != null) {
            GlassChip(
                text = "查看全部分类",
                selected = false,
                onClick = onSelectAllCategories
            )
        }
        GlassChip(
            text = "去调整忌口",
            selected = false,
            onClick = onOpenTaboo
        )
    }
    Spacer(Modifier.height(4.dp))
    Text(
        text = "也可以到「菜单管理」里添加几道菜，或调整上面的条件。",
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodySmall,
        color = glass.inkSecondary
    )
}

@Composable
internal fun DrawPill(text: String) {
    val glass = rememberWarmGlassColors()
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(glass.primaryStart.copy(alpha = 0.10f), CircleShape)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = glass.selectedText,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
@Composable
internal fun MetaBadge(text: String) {
    val glass = rememberWarmGlassColors()
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(glass.chipFillStart, CircleShape)
            .border(1.dp, glass.chipBorderStart, CircleShape)
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = glass.chipText,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
        )
    }
}
internal fun dishNameSize(name: String) = when {
    name.length <= 3 -> 46.sp
    name.length <= 5 -> 40.sp
    name.length <= 8 -> 32.sp
    else -> 27.sp
}

@Composable
private fun HomeActionButtons(
    state: WhatToEatUiState,
    onDraw: () -> Unit = {},
    onDrawAgain: () -> Unit = {},
    onAccept: () -> Unit = {},
    onBan: () -> Unit = {},
    onOpenHandPick: () -> Unit = {},
    onAbandon: () -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    if (state.isRolling) {
        GlassPrimaryButton(
            text = "正在抽签…",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "抽签进行中，筛选、菜单和历史暂时锁定。",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = glass.inkSecondary
        )
    } else if (state.displayedDish != null) {
        GlassPrimaryButton(
            text = "就吃这个",
            onClick = onAccept,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isCommitted
        )
        Spacer(Modifier.height(10.dp))
        if (!state.isCommitted && state.rerollBudgetExhausted) {
            // 本顿 3 次换菜额度用完：只留三个出口（上面的「就吃这个」+ 下面两个）。
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassSecondaryButton(
                    text = "自己点一道",
                    onClick = onOpenHandPick,
                    modifier = Modifier.weight(1f)
                )
                GlassSecondaryButton(
                    text = "这顿不吃了",
                    onClick = onAbandon,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "本顿 3 次换菜已用完，选个出口吧：就吃这个 / 自己点一道 / 这顿不吃了。",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = glass.inkSecondary
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassSecondaryButton(
                    text = "再抽一次",
                    onClick = onDrawAgain,
                    modifier = Modifier.weight(1f)
                )
                GlassSecondaryButton(
                    text = "今天不吃它",
                    onClick = onBan,
                    modifier = Modifier.weight(1f),
                    enabled = !state.isCommitted,
                    contentColor = glass.danger
                )
            }
            if (!state.isCommitted) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "本顿还可换 " + state.rerollsRemaining + " 次",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.inkSecondary
                )
            }
        }
        if (state.isCommitted) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "已记为今天的选择，可在「历史记录」查看。",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = glass.primaryStart
            )
        }
    } else {
        GlassPrimaryButton(
            text = "开始抽签",
            onClick = onDraw,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.availableDishes.isNotEmpty()
        )
        if (state.availableDishes.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "先调整上面的筛选或清除一项限制，再开始抽签。",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = glass.inkSecondary
            )
        }
    }
}
/**
 * 主按钮下方的两枚扁平小玻璃胶囊：盲盒三连抽 + 今日已排除。
 * 不再是两张大卡片，竖向空间省下来给主抽签流程。
 */
@Composable
private fun HomeQuickPills(
    state: WhatToEatUiState,
    onOpenBlindBox: () -> Unit = {},
    onShowExcluded: () -> Unit = {}
) {
    val canOpenBlindBox = state.availableDishes.map { it.category }.distinct().size >= 3
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlatGlassPill(
            icon = AppIcons.Dice,
            text = if (canOpenBlindBox) "盲盒三连抽" else "盲盒 · 需 3 个分类",
            enabled = !state.isRolling && canOpenBlindBox,
            onClick = onOpenBlindBox,
            modifier = Modifier.weight(1f)
        )
        FlatGlassPill(
            icon = AppIcons.Block,
            text = "今日已排除 ${state.totalExcludedCount} 道",
            enabled = !state.isRolling,
            onClick = onShowExcluded,
            modifier = Modifier.weight(1f)
        )
    }
}

/** 扁平玻璃胶囊：图标 + 单行文字，44dp 高，无矩形按压反馈。 */
@Composable
private fun FlatGlassPill(
    icon: ImageVector,
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "flatPillPress"
    )
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.5f
            }
            .shadow(
                elevation = 5.dp,
                shape = shape,
                clip = false,
                ambientColor = glass.glassShadow,
                spotColor = glass.glassShadow
            )
            .clip(shape)
            .background(glass.chipFillStart, shape)
            .border(0.5.dp, glass.chipBorderStart, shape)
            .liquidClickable(
                interactionSource = interaction,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) glass.ink else glass.disabledText,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            color = if (enabled) glass.ink else glass.disabledText,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AntiRepeatCard(
    state: WhatToEatUiState,
    onAntiRepeatChange: (Boolean) -> Unit = {}
) {
    val enabled = state.settings.antiRepeatEnabled
    val glass = rememberWarmGlassColors()
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "刚吃过的少抽到",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = glass.ink
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (enabled && state.antiRepeatSkippedCount > 0) {
                        "最近吃过的 " + state.antiRepeatSkippedCount + " 道菜正在冷却降权，隔几顿慢慢恢复。"
                    } else {
                        "开启后，刚点过「就吃这个」的菜会冷却降权，按顿数慢慢恢复权重。"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = if (enabled && state.antiRepeatSkippedCount > 0) glass.primaryStart else glass.inkSecondary
                )
            }
            Spacer(Modifier.width(8.dp))
            LiquidGlassSwitch(
                checked = enabled,
                onCheckedChange = onAntiRepeatChange,
                enabled = !state.isRolling,
                contentDescription = "近三天不重复"
            )
        }
    }
}


/**
 * 首页顶栏右侧的设置入口：圆形玻璃按钮。
 * 同样遵守 indication = null + 轻微按压缩放，不出现矩形涟漪。
 */
/**
 * 顶栏「摇一摇」开关：圆形浅玻璃图标按钮。
 * 开启时图标高亮为当前主题强调色（支持自定义色）并带一层很淡的强调色底，关闭时是清晰深灰。
 * 同样遵守 indication = null + 轻微按压缩放，不出现矩形涟漪。
 */
@Composable
private fun ShakeIconButton(
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "shakeIconPress"
    )
    // 开启态：12% 强调色浅底 + 主题色图标（selectedText 已做对比度保护）。
    val accent = glass.selectedText
    Box(
        modifier = Modifier
            .size(38.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.5f
            }
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = glass.glassShadow,
                spotColor = glass.glassShadow
            )
            .clip(CircleShape)
            .background(
                if (active) glass.primaryStart.copy(alpha = 0.12f) else glass.chipFillStart,
                CircleShape
            )
            .border(
                0.5.dp,
                if (active) accent.copy(alpha = 0.18f) else glass.chipBorderStart,
                CircleShape
            )
            .liquidClickable(
                interactionSource = interaction,
                enabled = enabled,
                role = Role.Switch,
                onClick = onClick
            )
            .semantics { contentDescription = if (active) "摇一摇已开启" else "摇一摇已关闭" },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = AppIcons.ShakePhone,
            contentDescription = null,
            tint = if (active) accent else glass.inkSecondary,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun SettingsIconButton(onClick: () -> Unit) {
    val glass = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "settingsIconPress"
    )
    // 与摇一摇按钮等大的圆形浅玻璃钮：极淡阴影 + 0.5dp 细边。
    Box(
        modifier = Modifier
            .size(38.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = glass.glassShadow,
                spotColor = glass.glassShadow
            )
            .clip(CircleShape)
            .background(glass.chipFillStart)
            .border(0.5.dp, glass.chipBorderStart, CircleShape)
            .liquidClickable(
                interactionSource = interaction,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = AppIcons.Settings,
            contentDescription = "设置",
            tint = glass.inkSecondary,
            modifier = Modifier.size(19.dp)
        )
    }
}

// ---------------------------------------------------------------------------
// 今天喝什么：独立于饭菜菜单的 36 款饮品抽签页（不写入饭后历史，不影响饭菜设置）
// ---------------------------------------------------------------------------

@Composable
internal fun DrinkHomeScreen(
    state: WhatToEatUiState,
    drinkTint: Float = 0f,
    hasAccelerometer: Boolean = true,
    onDraw: () -> Unit = {},
    onDrawAgain: () -> Unit = {},
    onAcceptDrink: () -> Unit = {},
    onSelectDrinkCategory: (DrinkCategory?) -> Unit = {},
    onShakeChange: (Boolean) -> Unit = {},
    onToggleDrinkMode: () -> Unit = {},
    onOpenMenu: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    WarmGlassScaffold(
        glowPulseKey = if (!state.isRolling) state.displayedDrink?.id ?: "drink-idle" else null,
        drinkTint = drinkTint,
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            HomeHeader(
                shakeEnabled = state.settings.shakeEnabled,
                hasAccelerometer = hasAccelerometer,
                isRolling = state.isRolling,
                onShakeEnabledChange = onShakeChange,
                onOpenSettings = onOpenSettings,
                title = "今天喝什么",
                titleTint = drinkTint
            )
            Spacer(Modifier.height(12.dp))
            GlassModeSegmentedControl(
                drinkSelected = true,
                onToggle = onToggleDrinkMode,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isRolling
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(end = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "drink-category-all") {
                    GlassChip(
                        text = "全部",
                        selected = state.selectedDrinkCategory == null,
                        onClick = { onSelectDrinkCategory(null) },
                        enabled = !state.isRolling
                    )
                }
                items(DrinkCategory.entries, key = { it.name }) { category ->
                    GlassChip(
                        text = category.label,
                        selected = state.selectedDrinkCategory == category,
                        onClick = { onSelectDrinkCategory(category) },
                        enabled = !state.isRolling
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${state.selectedDrinkCategory?.label ?: "全部"} · 可抽 ${state.availableDrinks.size} 款",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.labelMedium,
                color = glass.inkSecondary
            )
            Spacer(Modifier.height(10.dp))
            DrinkDrawCard(state)
            Spacer(Modifier.height(12.dp))
            DrinkActionButtons(state, onDraw, onDrawAgain, onAcceptDrink)
            Spacer(Modifier.height(20.dp))
            Text(
                text = "今天的这一杯，也交给一点点运气。",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = glass.inkSecondary
            )
            // 给悬浮底栏留足滚动空间。
            Spacer(Modifier.height(116.dp))
        }
    }
}

@Composable
private fun DrinkDrawCard(state: WhatToEatUiState) {
    val glass = rememberWarmGlassColors()
    val drink = state.displayedDrink
    val suggestion = state.drinkSuggestion
    GlassCard(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        shape = RoundedCornerShape(32.dp),
        settlePulseKey = if (!state.isRolling && drink != null) drink.id else null
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .defaultMinSize(minHeight = 262.dp)
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                state.isRolling && drink != null -> {
                    DrawPill("• 正在挑选…")
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = drink.name,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = dishNameSize(drink.name),
                            lineHeight = (dishNameSize(drink.name).value * 1.17f).sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = glass.ink,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "菜单翻得飞快，答案马上揭晓…",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.inkSecondary
                    )
                }
                !state.isRolling && drink != null -> {
                    DrawPill("• ${drink.category.label}")
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = drink.name,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = dishNameSize(drink.name),
                            lineHeight = (dishNameSize(drink.name).value * 1.17f).sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = glass.ink,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = drink.reason,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                        color = glass.inkSecondary
                    )
                    if (suggestion != null) {
                        Spacer(Modifier.height(14.dp))
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(glass.glassFillStart)
                                .border(1.dp, glass.glassBorderStart, RoundedCornerShape(20.dp))
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "今天的随机喝法",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = glass.inkSecondary
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = suggestion.label,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = glass.primaryStart
                            )
                        }
                    }
                    if (state.isCommitted) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "好，今天就喝它。",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = glass.primaryStart
                        )
                    }
                }
                !state.isRolling && state.availableDrinks.isEmpty() -> {
                    DrawPill("• 候选为空")
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "这个分类暂时没有可抽的饮品",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "换一个饮品类型，或者回首页选「今天吃什么」。",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.inkSecondary
                    )
                }
                else -> {
                    DrawPill("今日选择")
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(glass.primaryStart.copy(alpha = 0.10f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "?",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 46.sp,
                                lineHeight = 50.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = glass.selectedText
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "今天喝点什么？",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "点一下，把这一杯交给运气",
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
                        color = glass.inkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DrinkActionButtons(
    state: WhatToEatUiState,
    onDraw: () -> Unit,
    onDrawAgain: () -> Unit,
    onAcceptDrink: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        when {
            state.isRolling -> {
                GlassPrimaryButton("正在抽签…", {}, enabled = false, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "正在为你摇一杯，稍等一下。",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.inkSecondary
                )
            }
            state.displayedDrink != null -> {
                GlassPrimaryButton(
                    text = "就喝这个",
                    onClick = onAcceptDrink,
                    enabled = !state.isCommitted,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassSecondaryButton(
                        text = "再抽一次",
                        onClick = onDrawAgain,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (state.isCommitted) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "这杯就先记在心里，去点一杯吧。",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.inkSecondary
                    )
                }
            }
            else -> {
                GlassPrimaryButton(
                    text = "开始抽签",
                    onClick = onDraw,
                    enabled = state.availableDrinks.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "共 ${state.availableDrinks.size} 款饮品，抽到什么就喝什么。",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.inkSecondary
                )
            }
        }
    }
}


// ---------------------------------------------------------------------------
// 盲盒三连抽：从三个不同分类各抽一道菜，用户点选一道后才记入历史
// ---------------------------------------------------------------------------

@Composable
internal fun BlindBoxDialog(
    state: WhatToEatUiState,
    onDismiss: () -> Unit,
    onReshuffle: () -> Unit,
    onChoose: (String) -> Unit
) {
    val glass = rememberWarmGlassColors()
    val offers = state.blindBoxDishes
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .background(glass.background.copy(alpha = 0.94f), RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp),
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "盲盒三连抽",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = glass.ink
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "从三个不同分类各抽一道。点你更想吃的，它会直接记下今天的选择。",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                    color = glass.inkSecondary
                )
                Spacer(Modifier.height(14.dp))
                if (offers.isEmpty()) {
                    Text(
                        text = "这一组盲盒已经失效了，换一组再试试。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.inkSecondary
                    )
                } else {
                    offers.forEach { dish ->
                        BlindBoxDishOption(dish, onChoose)
                        Spacer(Modifier.height(10.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassSecondaryButton(
                        text = "换一组",
                        onClick = onReshuffle,
                        modifier = Modifier.weight(1f)
                    )
                    GlassSecondaryButton(
                        text = "先不选",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BlindBoxDishOption(dish: Dish, onChoose: (String) -> Unit) {
    val glass = rememberWarmGlassColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(glass.glassFillStart)
            .border(1.dp, glass.glassBorderStart, RoundedCornerShape(22.dp))
            .clickable { onChoose(dish.id) }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = dish.category.label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = glass.primaryStart
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "选这道",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = glass.primaryStart
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = dish.name,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = glass.ink
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = dish.reason,
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
            color = glass.inkSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${dish.taste.label} · ${dish.budget.label} · ${dish.scenes.joinToString(" / ") { it.label }}",
            style = MaterialTheme.typography.labelSmall,
            color = glass.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
