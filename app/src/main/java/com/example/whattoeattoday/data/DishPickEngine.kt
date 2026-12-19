package com.example.whattoeattoday.data

import kotlin.random.Random

/**
 * 菜品抽签的四因子乘法引擎（参数参考 jasper0507/what-to-eat 的 ADR-0022 思路，Kotlin 重写）：
 *
 *   Score = 喜爱 × 新鲜感 × 场合 × 本顿否决
 *
 * - 喜爱：收藏 = 2.0，普通 = 1.0。
 * - 新鲜感：按「距上次被接受之后新增的吃饭记录条数」计（不是日历天）：
 *   0~1 顿 → 0（硬冷却）；2 → 0.35；3 → 0.6；4 → 0.8；5 → 0.9；6~11 → 1.0；≥12 → 1.2（久别重逢）；
 *   从未吃过 → 1.0。关闭「防重复」开关时恒为 1.0。
 * - 场合：当前餐段在菜的 scenes 里 → 1.0；不在 → 0.15（重罚但不为零）。
 * - 本顿否决：本顿已经亮过相的菜 → 0。
 *
 * 全零时按 新鲜感 → 场合 → 本顿否决 逐层放宽；每次命中都带一句人话理由。
 */
data class DishPickOutcome(
    val dish: Dish,
    val reason: String,
    val relaxation: PickRelaxation
)

enum class PickRelaxation { NONE, FRESHNESS, OCCASION, SHOWN }

/** 每顿最多「再抽一次」3 次；用完只保留三个出口。 */
const val MAX_REROLL_PER_MEAL: Int = 3

private const val FAVORITE_MULTIPLIER = 2.0f
private const val OFF_MEAL_PENALTY = 0.15f
private const val REUNION_DISTANCE = 12
private const val REUNION_BONUS = 1.2f

/**
 * 距这道菜最近一次被「就吃这个」之后，新增了多少条吃饭记录；
 * 从未吃过返回 null。历史记录是最新在前，所以最近一次命中的下标就是距离。
 */
fun acceptedDistanceOf(history: List<MealHistoryEntry>, dish: Dish): Int? {
    val index = history.indexOfFirst { entry ->
        if (entry.dishId != null) entry.dishId == dish.id else entry.dishName == dish.name
    }
    return if (index >= 0) index else null
}

/** 新鲜感曲线；enabled=false（防重复开关关闭）时恒为 1.0。 */
fun freshnessFactor(distance: Int?, enabled: Boolean): Float {
    if (!enabled || distance == null) return 1f
    return when {
        distance <= 1 -> 0f
        distance == 2 -> 0.35f
        distance == 3 -> 0.6f
        distance == 4 -> 0.8f
        distance == 5 -> 0.9f
        distance >= REUNION_DISTANCE -> REUNION_BONUS
        else -> 1f
    }
}

/** 场合因子：当前餐段对味 1.0，不对味重罚但不清零。 */
fun occasionFactor(dish: Dish, scene: MealScene): Float =
    if (scene in dish.scenes) 1f else OFF_MEAL_PENALTY

private fun scoreOf(
    dish: Dish,
    scene: MealScene,
    antiRepeatEnabled: Boolean,
    distance: Int?,
    shownThisMeal: Boolean,
    relaxation: PickRelaxation
): Float {
    var weight = if (dish.isFavorite) FAVORITE_MULTIPLIER else 1f
    when (relaxation) {
        PickRelaxation.NONE -> {
            weight *= freshnessFactor(distance, antiRepeatEnabled)
            weight *= occasionFactor(dish, scene)
            if (shownThisMeal) return 0f
        }
        PickRelaxation.FRESHNESS -> {
            weight *= occasionFactor(dish, scene)
            if (shownThisMeal) return 0f
        }
        PickRelaxation.OCCASION -> {
            if (shownThisMeal) return 0f
        }
        PickRelaxation.SHOWN -> Unit
    }
    return weight
}

/**
 * 从候选池按四因子加权抽一道菜；全零时逐层放宽。
 * [excludeDishId]（通常是刚被换掉的那道）只要还有别的选择就不会原样端回来。
 */
fun pickDishForMeal(
    pool: List<Dish>,
    scene: MealScene,
    antiRepeatEnabled: Boolean,
    shownThisMeal: Set<String>,
    history: List<MealHistoryEntry>,
    excludeDishId: String? = null,
    random: Random = Random.Default
): DishPickOutcome? {
    if (pool.isEmpty()) return null
    val distances = pool.associate { it.id to acceptedDistanceOf(history, it) }
    for (relaxation in PickRelaxation.entries) {
        var weighted = pool.mapNotNull { dish ->
            val weight = scoreOf(
                dish = dish,
                scene = scene,
                antiRepeatEnabled = antiRepeatEnabled,
                distance = distances[dish.id],
                shownThisMeal = dish.id in shownThisMeal,
                relaxation = relaxation
            )
            if (weight > 0f) dish to weight else null
        }
        if (weighted.isEmpty()) continue
        if (excludeDishId != null && weighted.size > 1) {
            val remaining = weighted.filterNot { it.first.id == excludeDishId }
            if (remaining.isNotEmpty()) weighted = remaining
        }
        val total = weighted.sumOf { it.second.toDouble() }
        var target = random.nextDouble() * total
        var picked = weighted.last().first
        for ((dish, weight) in weighted) {
            target -= weight
            if (target < 0.0) {
                picked = dish
                break
            }
        }
        return DishPickOutcome(
            dish = picked,
            reason = composePickReason(
                dish = picked,
                scene = scene,
                distance = distances[picked.id],
                antiRepeatEnabled = antiRepeatEnabled,
                relaxation = relaxation
            ),
            relaxation = relaxation
        )
    }
    return null
}

/** 每次揭示都带一句人话理由：放宽说明 > 久别重逢 > 早餐加成 > 收藏兜底。 */
private fun composePickReason(
    dish: Dish,
    scene: MealScene,
    distance: Int?,
    antiRepeatEnabled: Boolean,
    relaxation: PickRelaxation
): String = when (relaxation) {
    PickRelaxation.FRESHNESS -> "都在冷却，破例放行。"
    PickRelaxation.OCCASION -> "这个点没有正对味的，放宽了时段。"
    PickRelaxation.SHOWN -> "这顿都轮过一遍了，再给你一次。"
    PickRelaxation.NONE -> when {
        antiRepeatEnabled && distance != null && distance >= REUNION_DISTANCE -> "有阵子没吃它了。"
        scene == MealScene.BREAKFAST && scene in dish.scenes -> "早上就该来这口。"
        dish.isFavorite -> "你的收藏心头好。"
        else -> "今天的缘分到了。"
    }
}
