package com.example.whattoeattoday.data

import java.util.Locale

/** 跨天保留的常驻忌口标签。与当天会失效的今日忌口、7 天屏蔽分开保存。 */
enum class PermanentTabooPreset(val label: String) {
    NO_SPICY("不吃辣"),
    NO_CILANTRO("不吃香菜"),
    NO_SCALLION_GARLIC("不吃葱蒜"),
    NO_ORGAN_MEAT("不吃内脏"),
    NO_SEAFOOD("不吃海鲜"),
    NO_FISH_MINT("不吃折耳根"),
    NO_MUTTON("不吃羊肉")
}

data class PermanentTabooProfile(
    val presets: Set<PermanentTabooPreset> = emptySet(),
    val customKeywords: List<String> = emptyList()
) {
    val activeCount: Int
        get() = presets.size + customKeywords.size
}

const val MAX_TABOO_KEYWORD_LENGTH = 20

fun normalizeTabooKeyword(raw: String): String = raw.trim().replace(Regex("\\s+"), " ")

fun tabooKeywordError(raw: String, profile: PermanentTabooProfile): String? {
    val normalized = normalizeTabooKeyword(raw)
    return when {
        normalized.isEmpty() -> "请输入忌口关键词"
        normalized.length > MAX_TABOO_KEYWORD_LENGTH -> "关键词最多 $MAX_TABOO_KEYWORD_LENGTH 个字符"
        profile.customKeywords.any { it.equals(normalized, ignoreCase = true) } -> "这个忌口关键词已经添加过了"
        else -> null
    }
}

private fun Dish.tabooHaystack(): String = buildString {
    append(name); append(' ')
    append(reason); append(' ')
    if (ingredients.isNotEmpty()) { append(ingredients.joinToString(" ")); append(' ') }
    append(category.label); append(' ')
    append(taste.label); append(' ')
    append(budget.label); append(' ')
    append(scenes.joinToString(" ") { it.label })
}

private fun Dish.matchesPreset(preset: PermanentTabooPreset): Boolean {
    val text = tabooHaystack()
    return when (preset) {
        PermanentTabooPreset.NO_SPICY -> taste.isSpicy
        PermanentTabooPreset.NO_CILANTRO -> text.contains("香菜")
        PermanentTabooPreset.NO_SCALLION_GARLIC -> text.contains('葱') || text.contains('蒜')
        PermanentTabooPreset.NO_ORGAN_MEAT -> listOf(
            "内脏", "肝", "肠", "肚", "肺", "肾", "腰子", "腰花", "胗", "黄喉", "脑", "杂碎", "下水"
        ).any { text.contains(it) }
        PermanentTabooPreset.NO_SEAFOOD -> {
            // 鱼香肉丝／鱼香茄子只是调味名，不能因为有一个“鱼”字就误伤。
            val cleaned = text.replace("鱼香", "")
            listOf("鱼", "海鲜", "虾", "蟹", "贝", "蚝", "蛤", "鱿", "章鱼", "海参", "海胆").any { cleaned.contains(it) }
        }
        PermanentTabooPreset.NO_FISH_MINT -> text.contains("折耳根") || text.contains("鱼腥草")
        PermanentTabooPreset.NO_MUTTON -> text.contains('羊')
    }
}

/** 名称、类别、口味、预算、场景标签、推荐理由和食材文本都参与常驻忌口匹配。 */
fun Dish.matchesPermanentTaboo(profile: PermanentTabooProfile): Boolean {
    if (profile.presets.any { matchesPreset(it) }) return true
    if (profile.customKeywords.isEmpty()) return false
    val text = tabooHaystack()
    return profile.customKeywords.any { rawKeyword ->
        val keyword = normalizeTabooKeyword(rawKeyword)
        keyword.isNotEmpty() && when (keyword) {
            "辣" -> taste.isSpicy
            "不吃辣" -> taste.isSpicy
            "不辣" -> taste == TasteTag.NOT_SPICY
            else -> text.contains(keyword, ignoreCase = true)
        }
    }
}

/** 大小写归一后的关键词，用来合并导入的常驻忌口。 */
fun normalizeTabooKey(keyword: String): String = normalizeTabooKeyword(keyword).lowercase(Locale.ROOT)
