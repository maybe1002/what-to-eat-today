package com.example.whattoeattoday.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/** 界面上展示最近 10 条；底层最多保留 300 条，给防重复和本周统计用。 */
const val MAX_HISTORY_RECORDS = 300
const val VISIBLE_HISTORY_ITEMS = 10
const val MAX_DISH_NAME_LENGTH = 20
const val MAX_REASON_LENGTH = 40
const val REPEAT_LOOKBACK_MILLIS = 3L * 24L * 60L * 60L * 1000L
const val RECENT_BLOCK_MILLIS = 7L * 24L * 60L * 60L * 1000L
const val DEFAULT_CUSTOM_REASON = "熟悉的家常味道，简单又满足。"

enum class MealCategory(val label: String) {
    RICE("米饭"),
    NOODLES("粉面"),
    FAST_FOOD("快餐"),
    HOMEMADE("自己做"),
    JAPANESE_KOREAN("日韩料理"),
    HOTPOT_BBQ("火锅/烤肉"),
    LIGHT_SALAD("轻食/沙拉"),
    SOUP_SNACK("汤粥/小吃")
}

enum class TasteTag(val label: String) {
    NOT_SPICY("不辣"),
    MILD_SPICY("微辣"),
    VERY_SPICY("重辣"),
    LIGHT("清淡"),
    SWEET_SOUR("酸甜"),
    SAVORY("咸香");

    val isSpicy: Boolean
        get() = this == MILD_SPICY || this == VERY_SPICY
}

enum class BudgetTag(val label: String, val hint: String) {
    BUDGET("实惠", "¥25 以下"),
    MODERATE("适中", "¥25–50"),
    SPLURGE("小奢侈", "¥50 以上")
}

enum class MealScene(val label: String) {
    BREAKFAST("早餐"),
    LUNCH("午餐"),
    DINNER("晚餐"),
    LATE_NIGHT("夜宵")
}

data class Dish(
    val id: String,
    val name: String,
    val category: MealCategory,
    val taste: TasteTag = TasteTag.SAVORY,
    val budget: BudgetTag = BudgetTag.MODERATE,
    val scenes: Set<MealScene> = setOf(MealScene.LUNCH, MealScene.DINNER),
    val isFavorite: Boolean = false,
    val reason: String = DEFAULT_CUSTOM_REASON,
    /** 仅「自己做」的菜会填核心食材；旧数据缺省为空列表。 */
    val ingredients: List<String> = emptyList()
)

data class MealHistoryEntry(
    val timestamp: Long,
    val dishName: String,
    /** 新记录写入；旧版本历史没有这个字段，读取后为 null。 */
    val dishId: String? = null,
    val category: MealCategory? = null
)

/** 深浅色模式：SYSTEM 跟随系统，其余强制。 */
enum class ThemeMode(val label: String) {
    SYSTEM("跟随系统"),
    LIGHT("浅色"),
    DARK("深色")
}

/**
 * 强调色预设：只换色相，玻璃质感、高光描边和奶油白底一律保持不变。
 * 默认暖橘与改造前的配色完全一致。
 */
enum class AccentTone(val label: String) {
    WARM_ORANGE("暖橘"),
    MATCHA_GREEN("抹茶绿"),
    SALT_BLUE("海盐蓝"),
    SAKURA_PINK("樱花粉"),
    VIOLET("紫罗兰"),
    GRAPHITE("石墨灰"),
    /** 纯白极简预设：浅灰白 tint + 炭黑主按钮与文字，整体纯粹极简。 */
    PURE_WHITE("纯白"),
    /** 用户自选颜色，具体色值存在 MealSettings.customAccentColor 里。 */
    CUSTOM("自定义")
}

/** 自定义强调色的出厂值，等于原来的暖橘红。 */
val DEFAULT_CUSTOM_ACCENT_COLOR: Int = 0xFFC84B28.toInt()

/** 背景暖色光斑的强度。 */
enum class SpotStrength(val label: String) {
    OFF("关闭"),
    SUBTLE("弱"),
    STANDARD("标准"),
    VIVID("强")
}

/** 玻璃卡片的通透度：越通透越能透出背景光斑。 */
enum class GlassOpacity(val label: String) {
    CLEAR("通透"),
    STANDARD("标准"),
    SOLID("偏实")
}

/** 抽签滚动动画的节奏。 */
enum class RollSpeed(val label: String) {
    FAST("快"),
    STANDARD("标准"),
    SLOW("慢")
}

data class MealSettings(
    val antiRepeatEnabled: Boolean = false,
    val shakeEnabled: Boolean = true,
    /** 抽签滚动时是否播放轻量步进音；旧设置缺省视为开启。 */
    val drawSoundEnabled: Boolean = true,
    /** 抽签过程与定格的震动反馈；旧设置缺省视为开启。 */
    val hapticEnabled: Boolean = true,
    /** 深浅色模式；旧设置缺省跟随系统。 */
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** 强调色预设；旧设置缺省为暖橘。 */
    val accentTone: AccentTone = AccentTone.PURE_WHITE,
    /** 自定义强调色的 ARGB 色值；只有 accentTone 为 CUSTOM 时才生效。 */
    val customAccentColor: Int = DEFAULT_CUSTOM_ACCENT_COLOR,
    /** 背景光斑强度；旧设置缺省为标准。 */
    val spotStrength: SpotStrength = SpotStrength.STANDARD,
    /** 玻璃通透度；旧设置缺省为标准。 */
    val glassOpacity: GlassOpacity = GlassOpacity.STANDARD,
    /** 抽签滚动节奏；旧设置缺省为标准。 */
    val rollSpeed: RollSpeed = RollSpeed.STANDARD
)

data class FineFilterState(
    val excludeSpicy: Boolean = false,
    val budget: BudgetTag? = null,
    val followMealTime: Boolean = false
) {
    val activeCount: Int
        get() = (if (excludeSpicy) 1 else 0) +
            (if (budget != null) 1 else 0) +
            (if (followMealTime) 1 else 0)
}

data class PkState(
    val leftDishId: String,
    val rightDishId: String,
    val streakDishId: String? = null,
    val streakCount: Int = 0,
    val round: Int = 1,
    val usedDishIds: Set<String> = emptySet(),
    val championId: String? = null
) {
    val isFinished: Boolean
        get() = championId != null
}

data class MealStatistics(
    val weeklyMealCount: Int,
    val topDishName: String?,
    val topCategoryLabel: String?
)

private val whitespaceRegex = Regex("\\s+")

fun normalizeDishName(rawName: String): String =
    rawName.trim().replace(whitespaceRegex, " ")

fun dishNameError(rawName: String, editingDishId: String?, dishes: List<Dish>): String? {
    val normalized = normalizeDishName(rawName)
    return when {
        normalized.isEmpty() -> "请输入菜名"
        normalized.length > MAX_DISH_NAME_LENGTH ->
            "菜名最多 $MAX_DISH_NAME_LENGTH 个字符"
        dishes.any { it.id != editingDishId && it.name.equals(normalized, ignoreCase = true) } ->
            "菜单里已经有「$normalized」了"
        else -> null
    }
}

fun normalizeReason(rawReason: String): String =
    rawReason.trim().replace(whitespaceRegex, " ")

fun reasonError(rawReason: String): String? {
    val normalized = normalizeReason(rawReason)
    return when {
        normalized.isEmpty() -> "写一句推荐理由吧"
        normalized.length > MAX_REASON_LENGTH ->
            "推荐理由最多 $MAX_REASON_LENGTH 个字符"
        else -> null
    }
}

/** 单道菜的 7 天屏蔽记录。到 untilMillis 自动失效。 */
data class DishBlock(val dishId: String, val untilMillis: Long)

/** 独立于吃饭模式的饮品分类。 */
enum class DrinkCategory(val label: String) {
    MILK_TEA("奶茶"),
    COFFEE("咖啡"),
    FRUIT_TEA("果茶"),
    PURE_TEA("纯茶"),
    SODA("汽水"),
    SPECIAL("特调")
}

data class Drink(
    val id: String,
    val name: String,
    val category: DrinkCategory,
    val reason: String
)

data class DrinkSuggestion(val ice: String, val sweetness: String) {
    val label: String
        get() = "$ice · $sweetness"
}

/** 以设备本地时区生成“今天”的键，例如 2026-12-18。 */
fun dateKey(timestamp: Long = System.currentTimeMillis()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timestamp))

fun formatHistoryTime(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))

/** 05:00–09:59 早餐；10:00–15:59 午餐；16:00–20:59 晚餐；其余时间夜宵。 */
fun mealSceneForHour(hour: Int): MealScene {
    val normalized = ((hour % 24) + 24) % 24
    return when (normalized) {
        in 5..9 -> MealScene.BREAKFAST
        in 10..15 -> MealScene.LUNCH
        in 16..20 -> MealScene.DINNER
        else -> MealScene.LATE_NIGHT
    }
}

fun mealSceneForTime(timestamp: Long): MealScene {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = timestamp
    return mealSceneForHour(calendar.get(Calendar.HOUR_OF_DAY))
}

/** 本周一 00:00（设备本地时区）的时间戳。 */
fun startOfWeekMillis(now: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = now
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val daysFromMonday = (calendar.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
    calendar.add(Calendar.DAY_OF_MONTH, -daysFromMonday)
    return calendar.timeInMillis
}

fun Dish.matchesFineFilters(filters: FineFilterState, scene: MealScene): Boolean {
    if (filters.excludeSpicy && taste.isSpicy) return false
    if (filters.budget != null && budget != filters.budget) return false
    if (filters.followMealTime && scene !in scenes) return false
    return true
}

fun isWithinRepeatLookback(timestamp: Long, now: Long): Boolean =
    timestamp in (now - REPEAT_LOOKBACK_MILLIS)..now

/** 收藏菜权重为 2，普通菜为 1。候选为空时返回 null。 */
fun pickWeighted(candidates: List<Dish>, random: Random = Random.Default): Dish? {
    if (candidates.isEmpty()) return null
    val totalWeight = candidates.sumOf { if (it.isFavorite) 2 else 1 }
    var target = random.nextInt(totalWeight)
    for (dish in candidates) {
        target -= if (dish.isFavorite) 2 else 1
        if (target < 0) return dish
    }
    return candidates.last()
}

fun MealHistoryEntry.resolvedCategory(dishes: List<Dish>): MealCategory? {
    category?.let { return it }
    dishId?.let { id -> dishes.firstOrNull { it.id == id }?.let { return it.category } }
    return dishes.firstOrNull { it.name == dishName }?.category
}

fun calculateMealStatistics(
    history: List<MealHistoryEntry>,
    dishes: List<Dish>,
    now: Long = System.currentTimeMillis()
): MealStatistics {
    val weekStart = startOfWeekMillis(now)
    val weeklyCount = history.count { it.timestamp in weekStart..now }

    val topDishGroup = history
        .groupBy { it.dishId ?: "name:${it.dishName}" }
        .entries
        .sortedWith(
            compareByDescending<Map.Entry<String, List<MealHistoryEntry>>> { it.value.size }
                .thenByDescending { entry -> entry.value.maxOf { it.timestamp } }
        )
        .firstOrNull()
    val topDishName = topDishGroup?.value?.maxByOrNull { it.timestamp }?.dishName

    val topCategory = history
        .mapNotNull { entry -> entry.resolvedCategory(dishes)?.let { category -> category to entry.timestamp } }
        .groupBy({ it.first }) { it.second }
        .entries
        .sortedWith(
            compareByDescending<Map.Entry<MealCategory, List<Long>>> { it.value.size }
                .thenByDescending { it.value.max() }
        )
        .firstOrNull()
        ?.key

    return MealStatistics(
        weeklyMealCount = weeklyCount,
        topDishName = topDishName,
        topCategoryLabel = topCategory?.label
    )
}
