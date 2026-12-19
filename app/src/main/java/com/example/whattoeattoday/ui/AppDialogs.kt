@file:OptIn(ExperimentalLayoutApi::class)

package com.example.whattoeattoday.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.whattoeattoday.WhatToEatUiState
import com.example.whattoeattoday.data.BudgetTag
import com.example.whattoeattoday.data.MAX_TABOO_KEYWORD_LENGTH
import com.example.whattoeattoday.data.MenuImportResult
import com.example.whattoeattoday.data.PermanentTabooPreset
import com.example.whattoeattoday.data.PermanentTabooProfile
import com.example.whattoeattoday.data.buildMenuShareJson
import com.example.whattoeattoday.data.Dish
import com.example.whattoeattoday.data.MAX_DISH_NAME_LENGTH
import com.example.whattoeattoday.data.MAX_REASON_LENGTH
import com.example.whattoeattoday.data.MealCategory
import com.example.whattoeattoday.data.MealScene
import com.example.whattoeattoday.data.TasteTag
import com.example.whattoeattoday.data.dishNameError
import com.example.whattoeattoday.data.formatHistoryTime
import com.example.whattoeattoday.data.reasonError

@Composable
internal fun FineFilterPanel(
    state: WhatToEatUiState,
    onExcludeSpicy: (Boolean) -> Unit = {},
    onBudgetFilter: (BudgetTag?) -> Unit = {},
    onFollowMealTime: (Boolean) -> Unit = {},
    onClearFineFilters: () -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    val filters = state.fineFilters
    val enabled = !state.isRolling
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = "只做排除，不会放宽条件",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = glass.ink
            )
            Spacer(Modifier.height(8.dp))
            WarmFilterChip(
                selected = filters.excludeSpicy,
                enabled = enabled,
                onClick = { onExcludeSpicy(!filters.excludeSpicy) },
                text = "不吃辣（也排除微辣、重辣）"
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "预算 · ${filters.budget?.let { "${it.label} · ${it.hint}" } ?: "不限"}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = glass.inkSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                WarmFilterChip(
                    selected = filters.budget == null,
                    enabled = enabled,
                    onClick = { onBudgetFilter(null) },
                    text = "不限"
                )
                BudgetTag.entries.forEach { budget ->
                    WarmFilterChip(
                        selected = filters.budget == budget,
                        enabled = enabled,
                        onClick = {
                            onBudgetFilter(if (filters.budget == budget) null else budget)
                        },
                        text = budget.label
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            WarmFilterChip(
                selected = filters.followMealTime,
                enabled = enabled,
                onClick = { onFollowMealTime(!filters.followMealTime) },
                text = "跟着当前餐段选 · ${state.currentMealScene.label}"
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "按设备时间判断餐段：05–09 早餐 · 10–15 午餐 · 16–20 晚餐 · 其余夜宵",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = glass.inkSecondary
            )
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "已启用 ${filters.activeCount} 项",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.inkSecondary
                )
                GlassChip(
                    text = "清空精滤",
                    selected = false,
                    onClick = onClearFineFilters,
                    enabled = enabled && filters.activeCount > 0
                )
            }
        }
    }
}
@Composable
internal fun ExcludedDishesDialog(
    state: WhatToEatUiState,
    onDismiss: () -> Unit,
    onClearExcluded: () -> Unit,
    onGoToMenu: () -> Unit,
    onUnblockDish: (String) -> Unit = {},
    onUnblockPermanent: (String) -> Unit = {},
    onOpenTaboo: () -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    val excluded = state.dishes.filter { it.id in state.excludedIds }
    val blocked = state.activeBlockedDishes
    val permanentBlocked = state.dishes.filter { it.id in state.permanentBlockedIds }
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .background(glass.background.copy(alpha = 0.94f), RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp),
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    text = "今日已排除 ${state.totalExcludedCount} 道",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = glass.ink
                )
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "这些菜不会进入候选池。今日忌口按设备本地日期保存，明天自动失效；7 天屏蔽到期后自动恢复；永久不吃的菜会一直保留，可随时在这里恢复。",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = glass.inkSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    if (excluded.isEmpty()) {
                        Text(
                            text = if (state.excludedIds.isEmpty()) {
                                "今天还没有忌口的菜。"
                            } else {
                                "今天忌口的菜已经不在菜单里了。"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.ink
                        )
                    } else {
                        excluded.forEach { dish ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(glass.danger)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = dish.name,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = glass.ink
                                )
                                Text(
                                    text = dish.category.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.inkSecondary
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(glass.ink.copy(alpha = 0.12f))
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "7 天屏蔽中 · ${blocked.size} 道",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(6.dp))
                    if (blocked.isEmpty()) {
                        Text(
                            text = "没有已屏蔽的菜。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.inkSecondary
                        )
                    } else {
                        blocked.forEach { block ->
                            val dish = state.dishes.firstOrNull { it.id == block.dishId }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = dish?.name ?: "已不在菜单里的菜",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        color = glass.ink
                                    )
                                    Text(
                                        text = "屏蔽至 ${formatHistoryTime(block.untilMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.inkSecondary
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                GlassChip(
                                    text = "恢复",
                                    selected = false,
                                    onClick = { onUnblockDish(block.dishId) }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(glass.ink.copy(alpha = 0.12f))
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "永久不吃 · ${permanentBlocked.size} 道",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(6.dp))
                    if (permanentBlocked.isEmpty()) {
                        Text(
                            text = "没有永久不吃的菜。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.inkSecondary
                        )
                    } else {
                        permanentBlocked.forEach { dish ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dish.name,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = glass.ink
                                )
                                Spacer(Modifier.width(8.dp))
                                GlassChip(
                                    text = "恢复",
                                    selected = false,
                                    onClick = { onUnblockPermanent(dish.id) }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                GlassSecondaryButton(
                    text = "去菜单管理调整菜品",
                    onClick = onGoToMenu,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                GlassSecondaryButton(
                    text = "常驻忌口 · 已启用 ${state.permanentTaboos.activeCount} 项",
                    onClick = onOpenTaboo,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                GlassPrimaryButton(
                    text = "清除今日忌口",
                    onClick = onClearExcluded,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.excludedIds.isNotEmpty()
                )
                Spacer(Modifier.height(8.dp))
                GlassSecondaryButton(
                    text = "关闭",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
internal fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true
) {
    val glass = rememberWarmGlassColors()
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .background(glass.background.copy(alpha = 0.94f), RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp),
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = glass.ink
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = glass.inkSecondary
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassSecondaryButton(
                        text = "取消",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    GlassPrimaryButton(
                        text = confirmLabel,
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
@Composable
internal fun BackLink(label: String = "返回", onClick: () -> Unit) {
    GlassChip(
        text = label,
        selected = false,
        onClick = onClick
    )
}
@Composable
internal fun PermanentTabooDialog(
    state: WhatToEatUiState,
    onDismiss: () -> Unit,
    onTogglePreset: (PermanentTabooPreset) -> Unit,
    onAddKeyword: (String) -> String?,
    onRemoveKeyword: (String) -> Unit,
    onClearAll: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val profile = state.permanentTaboos
    var keyword by rememberSaveable { mutableStateOf("") }
    var keywordError by rememberSaveable { mutableStateOf<String?>(null) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.32f))
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 690.dp)
                    .background(glass.background.copy(alpha = 0.94f), RoundedCornerShape(30.dp)),
                shape = RoundedCornerShape(30.dp),
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "常驻忌口",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "这些设置会永久保存，不分日期。菜名、标签或食材命中的菜会从抽签、盲盒和 PK 的候选里排除。",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = glass.inkSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "已启用 ${profile.activeCount} 项",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = glass.primaryStart
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "常见忌口 · 可多选",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = glass.inkSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PermanentTabooPreset.entries.forEach { preset ->
                            GlassChip(
                                text = preset.label,
                                selected = preset in profile.presets,
                                onClick = { onTogglePreset(preset) },
                                enabled = !state.isRolling
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "自定义关键词 · 菜名 / 标签 / 食材",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = glass.inkSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = keyword,
                        onValueChange = {
                            keyword = it
                            keywordError = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("例如：香菜、花生、牛奶") },
                        singleLine = true,
                        isError = keywordError != null,
                        supportingText = {
                            Text(keywordError ?: "最多 $MAX_TABOO_KEYWORD_LENGTH 个字符")
                        },
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    GlassPrimaryButton(
                        text = "添加关键词",
                        onClick = {
                            val error = onAddKeyword(keyword)
                            if (error == null) {
                                keyword = ""
                                keywordError = null
                            } else {
                                keywordError = error
                            }
                        },
                        enabled = !state.isRolling,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (profile.customKeywords.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            profile.customKeywords.forEach { word ->
                                GlassChip(
                                    text = "$word  ×",
                                    selected = true,
                                    onClick = { onRemoveKeyword(word) },
                                    enabled = !state.isRolling
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    GlassSecondaryButton(
                        text = "清空常驻忌口",
                        onClick = onClearAll,
                        enabled = profile.activeCount > 0 && !state.isRolling,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    GlassSecondaryButton(
                        text = "完成",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
internal fun MenuExportDialog(
    dishes: List<Dish>,
    taboos: PermanentTabooProfile,
    onDismiss: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val context = LocalContext.current
    val shareJson = remember(dishes, taboos) { buildMenuShareJson(dishes, taboos) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.32f))
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 690.dp)
                    .background(glass.background.copy(alpha = 0.94f), RoundedCornerShape(30.dp)),
                shape = RoundedCornerShape(30.dp),
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Text(
                        text = "导出菜单",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "JSON 会携带自定义菜品、收藏的菜名和常驻忌口。内置菜不重复导出；导入时可按菜名去重合并。",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = glass.inkSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    GlassCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        SelectionContainer {
                            Text(
                                text = shareJson,
                                modifier = Modifier.fillMaxWidth().heightIn(max = 270.dp).padding(12.dp).verticalScroll(rememberScrollState()),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = glass.ink
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassPrimaryButton(
                            text = "复制 JSON",
                            onClick = {
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                runCatching {
                                    clipboard?.setPrimaryClip(ClipData.newPlainText("今天吃什么 · 菜单导出", shareJson))
                                }
                                Toast.makeText(context, "菜单 JSON 已复制到剪贴板", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f)
                            )
                        GlassSecondaryButton(
                            text = "分享菜单",
                            onClick = {
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "今天吃什么 · 菜单导出")
                                    putExtra(Intent.EXTRA_TEXT, shareJson)
                                }
                                try {
                                    context.startActivity(Intent.createChooser(send, "分享菜单 JSON"))
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(context, "没有找到可用的分享应用。", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    GlassSecondaryButton(
                        text = "关闭",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
internal fun MenuImportDialog(
    onImport: (String) -> MenuImportResult,
    onDismiss: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val context = LocalContext.current
    var rawJson by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.32f))
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 700.dp)
                    .background(glass.background.copy(alpha = 0.94f), RoundedCornerShape(30.dp)),
                shape = RoundedCornerShape(30.dp),
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Text(
                        text = "导入菜单",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "粘贴「今天吃什么」导出的菜单 JSON。合并导入会按菜名去重：已有菜不会覆盖，新菜会加入，收藏与常驻忌口一并合并。",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = glass.inkSecondary
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = rawJson,
                        onValueChange = {
                            rawJson = it
                            error = null
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp),
                        label = { Text("菜单 JSON") },
                        placeholder = { Text("在此粘贴导出的 JSON…") },
                        minLines = 6,
                        maxLines = 10,
                        isError = error != null,
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (error != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = error ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.danger
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassSecondaryButton(
                            text = "从剪贴板粘贴",
                            onClick = {
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                val pasted = runCatching {
                                    clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                                }.getOrNull().orEmpty()
                                if (pasted.isBlank()) {
                                    Toast.makeText(context, "剪贴板里没有可粘贴的文字", Toast.LENGTH_SHORT).show()
                                } else {
                                    rawJson = pasted
                                    error = null
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        GlassSecondaryButton(
                            text = "清空",
                            onClick = {
                                rawJson = ""
                                error = null
                            },
                            enabled = rawJson.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    GlassPrimaryButton(
                        text = "合并导入",
                        onClick = {
                            val result = onImport(rawJson)
                            if (result.success) {
                                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                                onDismiss()
                            } else {
                                error = result.message
                                Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                            }
                        },
                        enabled = rawJson.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    GlassSecondaryButton(
                        text = "取消",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
internal fun DishEditorDialog(
    editingDish: Dish?,
    dishes: List<Dish>,
    onDismiss: () -> Unit,
    onSave: (
        editingDishId: String?,
        rawName: String,
        category: MealCategory,
        taste: TasteTag,
        budget: BudgetTag,
        scenes: Set<MealScene>,
        rawReason: String,
        isFavorite: Boolean
    ) -> String?
) {
    val glass = rememberWarmGlassColors()
    val formKey = editingDish?.id ?: "new-dish"
    var name by rememberSaveable(formKey) { mutableStateOf(editingDish?.name.orEmpty()) }
    var category by rememberSaveable(formKey) { mutableStateOf(editingDish?.category ?: MealCategory.RICE) }
    var taste by rememberSaveable(formKey) { mutableStateOf(editingDish?.taste ?: TasteTag.SAVORY) }
    var budget by rememberSaveable(formKey) { mutableStateOf(editingDish?.budget ?: BudgetTag.MODERATE) }
    var scenes by rememberSaveable(formKey) {
        mutableStateOf(editingDish?.scenes ?: setOf(MealScene.LUNCH, MealScene.DINNER))
    }
    var isFavorite by rememberSaveable(formKey) { mutableStateOf(editingDish?.isFavorite ?: false) }
    var reason by rememberSaveable(formKey) { mutableStateOf(editingDish?.reason.orEmpty()) }
    var attempted by rememberSaveable(formKey) { mutableStateOf(false) }
    var submitError by rememberSaveable(formKey) { mutableStateOf<String?>(null) }

    val nameProblem = dishNameError(name, editingDish?.id, dishes)
    val reasonProblem = reasonError(reason)
    val scenesProblem = if (scenes.isEmpty()) "至少选择一个用餐场景" else null
    val showNameProblem = attempted && nameProblem != null
    val showReasonProblem = attempted && reasonProblem != null
    val showScenesProblem = attempted && scenesProblem != null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.32f))
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glass.background.copy(alpha = 0.94f), RoundedCornerShape(30.dp)),
                shape = RoundedCornerShape(30.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = if (editingDish == null) "添加菜品" else "编辑菜品",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "菜名、分类、口味和预算都会保存在这台设备的菜单里。",
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = glass.inkSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("菜名") },
                        isError = showNameProblem,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        supportingText = {
                            Text(if (showNameProblem) nameProblem.orEmpty() else "最多 $MAX_DISH_NAME_LENGTH 个字符")
                        }
                    )
                    SectionLabel("分类")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        MealCategory.entries.forEach { option ->
                            WarmFilterChip(
                                selected = category == option,
                                enabled = true,
                                onClick = { category = option },
                                text = option.label
                            )
                        }
                    }
                    SectionLabel("口味")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        TasteTag.entries.forEach { option ->
                            WarmFilterChip(
                                selected = taste == option,
                                enabled = true,
                                onClick = { taste = option },
                                text = option.label
                            )
                        }
                    }
                    if (taste.isSpicy) {
                        Text(
                            text = "辣味菜在首页开启「不吃辣」时会被排除。",
                            modifier = Modifier.padding(top = 4.dp, start = 2.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.inkSecondary
                        )
                    }
                    SectionLabel("预算")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        BudgetTag.entries.forEach { option ->
                            WarmFilterChip(
                                selected = budget == option,
                                enabled = true,
                                onClick = { budget = option },
                                text = option.label
                            )
                        }
                    }
                    Text(
                        text = "${budget.label} · ${budget.hint}",
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.inkSecondary
                    )
                    SectionLabel("用餐场景 · 可多选")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        MealScene.entries.forEach { option ->
                            WarmFilterChip(
                                selected = option in scenes,
                                enabled = true,
                                onClick = {
                                    scenes = if (option in scenes) scenes - option else scenes + option
                                },
                                text = option.label
                            )
                        }
                    }
                    if (showScenesProblem) {
                        Text(
                            text = scenesProblem.orEmpty(),
                            modifier = Modifier.padding(top = 4.dp, start = 16.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.danger
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "收藏这道菜",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = glass.ink
                                )
                                Text(
                                    text = "抽签权重是普通菜的 2 倍；只是提高概率，不是保送。",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = glass.inkSecondary
                                )
                            }
                            LiquidGlassSwitch(checked = isFavorite, onCheckedChange = { isFavorite = it }, contentDescription = "收藏这道菜")
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("推荐理由") },
                        placeholder = { Text("比如：热乎又满足，忙碌一天就靠这一口。") },
                        isError = showReasonProblem,
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        supportingText = {
                            Text(
                                text = if (showReasonProblem) {
                                    reasonProblem.orEmpty()
                                } else {
                                    "抽中时显示在结果卡上 · 最多 $MAX_REASON_LENGTH 个字符"
                                }
                            )
                        }
                    )
                    if (submitError != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(glass.danger.copy(alpha = 0.14f))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = submitError.orEmpty(),
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = glass.danger
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassSecondaryButton(
                            text = "取消",
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )
                        GlassPrimaryButton(
                            text = if (editingDish == null) "添加" else "保存",
                            onClick = {
                                attempted = true
                                submitError = null
                                if (nameProblem == null && reasonProblem == null && scenes.isNotEmpty()) {
                                    val error = onSave(
                                        editingDish?.id,
                                        name,
                                        category,
                                        taste,
                                        budget,
                                        scenes,
                                        reason,
                                        isFavorite
                                    )
                                    if (error == null) onDismiss() else submitError = error
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val glass = rememberWarmGlassColors()
    Text(
        text = text,
        modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = glass.inkSecondary
    )
}
