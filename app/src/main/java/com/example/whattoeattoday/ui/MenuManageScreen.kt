package com.example.whattoeattoday.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whattoeattoday.WhatToEatUiState
import com.example.whattoeattoday.data.BudgetTag
import com.example.whattoeattoday.data.DEFAULT_DISHES
import com.example.whattoeattoday.data.MenuImportResult
import com.example.whattoeattoday.data.Dish
import com.example.whattoeattoday.data.MealCategory
import com.example.whattoeattoday.data.MealScene
import com.example.whattoeattoday.data.TasteTag
import com.example.whattoeattoday.data.recipeForDish

@Composable
internal fun MenuManagementScreen(
    state: WhatToEatUiState,
    onBack: () -> Unit,
    onSaveDish: (
        editingDishId: String?,
        rawName: String,
        category: MealCategory,
        taste: TasteTag,
        budget: BudgetTag,
        scenes: Set<MealScene>,
        rawReason: String,
        isFavorite: Boolean
    ) -> String?,
    onDeleteDish: (String) -> Unit,
    onRestoreDefaults: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSyncBuiltInDishes: () -> Int,
    onOpenTaboo: () -> Unit = {},
    onDrawSoundChange: (Boolean) -> Unit = {},
    onImportMenu: (String) -> MenuImportResult = { MenuImportResult(false, "当前不可用") },
    bottomBar: @Composable () -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    val context = LocalContext.current
    val dishes = state.dishes
    var editorVisible by rememberSaveable { mutableStateOf(false) }
    var editingDishId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var showRestoreConfirm by rememberSaveable { mutableStateOf(false) }
    var showExportDialog by rememberSaveable { mutableStateOf(false) }
    var showImportDialog by rememberSaveable { mutableStateOf(false) }
    // 当前打开菜谱的菜品 id（只有「自己做」分类有菜谱）。
    var recipeDishId by rememberSaveable { mutableStateOf<String?>(null) }
    val editingDish = editingDishId?.let { id -> dishes.firstOrNull { it.id == id } }
    val pendingDelete = pendingDeleteId?.let { id -> dishes.firstOrNull { it.id == id } }
    val missingBuiltIns = DEFAULT_DISHES.count { builtIn -> dishes.none { it.id == builtIn.id } }

    WarmGlassScaffold(glowPulseKey = dishes.size, bottomBar = bottomBar) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column {
                    BackLink(label = "返回", onClick = onBack)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "菜单管理",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 36.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "共 ${dishes.size} 道菜 · 今日已排除 ${state.excludedIds.size} 道",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.inkSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "点爱心收藏，抽签时收藏的菜权重是普通菜的 2 倍。",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = glass.inkSecondary
                    )
                }
            }
            item {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassSecondaryButton(
                            text = "常驻忌口 · ${state.permanentTaboos.activeCount} 项",
                            onClick = onOpenTaboo,
                            enabled = !state.isRolling,
                            modifier = Modifier.weight(1f)
                        )
                        GlassSecondaryButton(
                            text = if (state.settings.drawSoundEnabled) "抽签音效 · 开" else "抽签音效 · 关",
                            onClick = { onDrawSoundChange(!state.settings.drawSoundEnabled) },
                            enabled = !state.isRolling,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassSecondaryButton(
                            text = "导出菜单",
                            onClick = { showExportDialog = true },
                            enabled = !state.isRolling,
                            modifier = Modifier.weight(1f)
                        )
                        GlassSecondaryButton(
                            text = "导入菜单",
                            onClick = { showImportDialog = true },
                            enabled = !state.isRolling,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        text = "常驻忌口跨天保留，也会过滤抽签、盲盒和 PK；导出会把自定义菜品、收藏和忌口写成 JSON。",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = glass.inkSecondary
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassPrimaryButton(
                        text = "添加菜品",
                        onClick = {
                            editingDishId = null
                            editorVisible = true
                        },
                        enabled = !state.isRolling,
                        modifier = Modifier.weight(1f)
                    )
                    GlassSecondaryButton(
                        text = "恢复默认菜单",
                        onClick = { showRestoreConfirm = true },
                        enabled = !state.isRolling,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Column(Modifier.fillMaxWidth()) {
                    GlassSecondaryButton(
                        text = if (missingBuiltIns > 0) {
                            "同步内置菜品 · 补入 $missingBuiltIns 道"
                        } else {
                            "内置菜品已齐全"
                        },
                        onClick = {
                            val added = onSyncBuiltInDishes()
                            val message = if (added > 0) {
                                "已补入 $added 道内置菜"
                            } else {
                                "内置菜品已经齐全"
                            }
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        },
                        enabled = missingBuiltIns > 0 && !state.isRolling,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (missingBuiltIns > 0) {
                            "只添加缺少的内置菜，不覆盖已有菜、收藏或历史；已有同名菜也不会被删除。"
                        } else {
                            "80 道内置菜都在菜单里；同步不会覆盖你改过的名字、分类或收藏。"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = glass.inkSecondary
                    )
                }
            }
            if (dishes.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "菜单空空如也",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = glass.ink
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "点「添加菜品」写一道，或用「同步内置菜品」补入内置菜单。",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.inkSecondary
                            )
                        }
                    }
                }
            }
            MealCategory.entries.forEach { category ->
                val categoryDishes = dishes.filter { it.category == category }
                if (categoryDishes.isNotEmpty()) {
                    item(key = "menu-header-${category.name}") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = glass.primaryStart
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${categoryDishes.size} 道",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.inkSecondary
                            )
                        }
                    }
                    items(items = categoryDishes, key = { "dish-${it.id}" }) { dish ->
                        DishRow(
                            dish = dish,
                            isExcluded = dish.id in state.excludedIds,
                            enabled = !state.isRolling,
                            onToggleFavorite = { onToggleFavorite(dish.id) },
                            onEdit = {
                                editingDishId = dish.id
                                editorVisible = true
                            },
                            onDelete = { pendingDeleteId = dish.id },
                            onOpenRecipe = { recipeDishId = dish.id }
                        )
                    }
                }
            }
        }
    }

    if (editorVisible && (editingDishId == null || editingDish != null)) {
        DishEditorDialog(
            editingDish = editingDish,
            dishes = dishes,
            onDismiss = {
                editorVisible = false
                editingDishId = null
            },
            onSave = onSaveDish
        )
    }

    if (pendingDelete != null) {
        ConfirmDialog(
            title = "删除「${pendingDelete.name}」？",
            message = "删除后，这道菜会从菜单中移除。历史记录不会受影响。",
            confirmLabel = "删除",
            onDismiss = { pendingDeleteId = null },
            onConfirm = {
                val id = pendingDelete.id
                pendingDeleteId = null
                onDeleteDish(id)
            }
        )
    }

    if (showRestoreConfirm) {
        ConfirmDialog(
            title = "恢复默认菜单？",
            message = "菜单会恢复成 ${DEFAULT_DISHES.size} 道内置菜，已有的自定义菜品和收藏会被替换；今日忌口与当前结果也会清空。历史记录和设置会保留。",
            confirmLabel = "恢复默认",
            onDismiss = { showRestoreConfirm = false },
            onConfirm = {
                showRestoreConfirm = false
                onRestoreDefaults()
            }
        )
    }
    if (showExportDialog) {
        MenuExportDialog(dishes = dishes, taboos = state.permanentTaboos, onDismiss = { showExportDialog = false })
    }

    if (showImportDialog) {
        MenuImportDialog(onImport = onImportMenu, onDismiss = { showImportDialog = false })
    }

    // 家常菜谱面板
    val recipeDish = recipeDishId?.let { id -> dishes.firstOrNull { it.id == id } }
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
private fun DishRow(
    dish: Dish,
    isExcluded: Boolean,
    enabled: Boolean,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenRecipe: () -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${dish.taste.label} · ${dish.budget.label} · ${dish.scenes.joinToString(" / ") { it.label }}",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = glass.inkSecondary
                    )
                    Text(
                        text = dish.reason,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = glass.inkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isExcluded) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "今日已排除",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = glass.danger
                        )
                    }
                }
                IconButton(onClick = onToggleFavorite, enabled = enabled) {
                    Icon(
                        imageVector = if (dish.isFavorite) AppIcons.HeartFilled else AppIcons.HeartOutline,
                        contentDescription = if (dish.isFavorite) "取消收藏${dish.name}" else "收藏${dish.name}",
                        modifier = Modifier.size(24.dp),
                        tint = if (dish.isFavorite) glass.primaryStart else glass.inkSecondary
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 「自己做」分类里有菜谱的菜，多一枚小巧的「菜谱」按钮。
                if (dish.category == MealCategory.HOMEMADE && recipeForDish(dish) != null) {
                    GlassChip(
                        text = "菜谱",
                        selected = false,
                        onClick = onOpenRecipe,
                        enabled = enabled
                    )
                }
                GlassChip(
                    text = "编辑",
                    selected = false,
                    onClick = onEdit,
                    enabled = enabled,
                    contentColor = glass.primaryStart
                )
                GlassChip(
                    text = "删除",
                    selected = false,
                    onClick = onDelete,
                    enabled = enabled,
                    contentColor = glass.danger
                )
            }
        }
    }
}
