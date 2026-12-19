package com.example.whattoeattoday.data

import java.util.Locale
import java.util.UUID
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

data class MenuImportResult(val success: Boolean, val message: String)

data class MenuSharePayload(
    val customDishes: List<Dish>,
    val favoriteDishNames: List<String>,
    val taboos: PermanentTabooProfile
)

private const val MENU_SHARE_FORMAT = "what-to-eat-today-menu"
private const val MENU_SHARE_VERSION = 1

/** 导出：用户新增的菜品（自定义 id）、收藏菜名、常驻忌口。历史/今日忌口/屏蔽不进入分享数据。 */
fun buildMenuShareJson(dishes: List<Dish>, taboos: PermanentTabooProfile): String {
    val builtInIds = DEFAULT_DISHES.mapTo(HashSet()) { it.id }
    val customDishes = dishes.filter { it.id !in builtInIds }
    val root = JSONObject()
    root.put("format", MENU_SHARE_FORMAT)
    root.put("version", MENU_SHARE_VERSION)
    root.put("exportedAt", System.currentTimeMillis())
    root.put("customDishes", JSONArray().apply { for (dish in customDishes) put(dishJson(dish)) })
    root.put("favoriteDishes", JSONArray().apply {
        for (dish in dishes.filter { it.isFavorite }) put(dish.name)
    })
    root.put("taboos", JSONObject().apply {
        put("presets", JSONArray().apply { for (preset in taboos.presets) put(preset.name) })
        put("customKeywords", JSONArray().apply { for (keyword in taboos.customKeywords) put(keyword) })
    })
    return root.toString(2)
}

private fun dishJson(dish: Dish): JSONObject = JSONObject().apply {
    put("name", dish.name)
    put("category", dish.category.name)
    put("taste", dish.taste.name)
    put("budget", dish.budget.name)
    put("scenes", JSONArray().apply { for (scene in dish.scenes) put(scene.name) })
    put("isFavorite", dish.isFavorite)
    put("reason", dish.reason)
    put("ingredients", JSONArray().apply { for (ingredient in dish.ingredients) put(ingredient) })
}

/** 解析并校验导入 JSON；任何格式问题都抛出带中文说明的 IllegalArgumentException。 */
fun parseMenuShareJson(raw: String): MenuSharePayload {
    val text = raw.trim()
    require(text.isNotEmpty()) { "请先粘贴菜单 JSON。" }
    val root = try {
        JSONObject(text)
    } catch (_: JSONException) {
        throw IllegalArgumentException("无法解析菜单 JSON，请确认粘贴了完整内容。")
    }
    require(root.optString("format") == MENU_SHARE_FORMAT) { "格式不匹配：请粘贴由「今天吃什么」导出的菜单 JSON。" }
    require(root.optInt("version", -1) == MENU_SHARE_VERSION) { "不支持的菜单数据版本，请升级应用后再试。" }
    val dishesArray = root.optJSONArray("customDishes") ?: throw IllegalArgumentException("菜单缺少 customDishes 字段。")
    val customDishes = ArrayList<Dish>()
    val seenNames = HashSet<String>()
    for (index in 0 until dishesArray.length()) {
        val item = dishesArray.optJSONObject(index) ?: throw IllegalArgumentException("customDishes 第 ${index + 1} 项不是对象。")
        val name = normalizeDishName(item.optString("name"))
        if (name.isEmpty() || name.length > MAX_DISH_NAME_LENGTH) {
            throw IllegalArgumentException("第 ${index + 1} 个菜品的菜名应为 1–$MAX_DISH_NAME_LENGTH 个字符。")
        }
        val nameKey = name.lowercase(Locale.ROOT)
        if (!seenNames.add(nameKey)) continue
        val category = enumFromName<MealCategory>(item.optString("category"))
            ?: throw IllegalArgumentException("菜品「$name」的 category 无效。")
        val taste = optionalEnum(item, "taste", TasteTag.SAVORY)
        val budget = optionalEnum(item, "budget", BudgetTag.MODERATE)
        val sceneArray = item.optJSONArray("scenes")
        val scenes = LinkedHashSet<MealScene>()
        if (sceneArray == null) {
            scenes.addAll(listOf(MealScene.LUNCH, MealScene.DINNER))
        } else {
            for (s in 0 until sceneArray.length()) {
                val scene = enumFromName<MealScene>(sceneArray.optString(s))
                    ?: throw IllegalArgumentException("菜品「$name」的 scenes 含无效值。")
                scenes.add(scene)
            }
        }
        if (scenes.isEmpty()) throw IllegalArgumentException("菜品「$name」至少要有一个用餐场景。")
        val reason = if (item.has("reason")) normalizeReason(item.optString("reason")) else DEFAULT_CUSTOM_REASON
        if (reason.length > MAX_REASON_LENGTH) {
            throw IllegalArgumentException("菜品「$name」的推荐理由超过 $MAX_REASON_LENGTH 个字符。")
        }
        val ingredients = ArrayList<String>()
        val ingredientArray = item.optJSONArray("ingredients")
        if (ingredientArray != null) {
            for (k in 0 until ingredientArray.length()) {
                val value = ingredientArray.optString(k).trim()
                if (value.isNotEmpty()) ingredients.add(value)
            }
        }
        customDishes.add(
            Dish(
                id = "custom-${UUID.randomUUID()}",
                name = name,
                category = category,
                taste = taste,
                budget = budget,
                scenes = scenes,
                isFavorite = item.optBoolean("isFavorite", false),
                reason = reason.ifEmpty { DEFAULT_CUSTOM_REASON },
                ingredients = ingredients
            )
        )
    }

    val favoriteArray = root.optJSONArray("favoriteDishes") ?: JSONArray()
    val favoriteNames = ArrayList<String>()
    for (index in 0 until favoriteArray.length()) {
        val entry = favoriteArray.opt(index)
        if (entry !is String || entry.isBlank()) {
            throw IllegalArgumentException("favoriteDishes 应是菜名数组。")
        }
        favoriteNames.add(normalizeDishName(entry))
    }

    val tabooJson = root.optJSONObject("taboos")
    val presetArray = tabooJson?.optJSONArray("presets")
    val presets = LinkedHashSet<PermanentTabooPreset>()
    if (presetArray != null) {
        for (index in 0 until presetArray.length()) {
            val name = presetArray.optString(index)
            val preset = enumFromName<PermanentTabooPreset>(name)
                ?: throw IllegalArgumentException("taboos.presets 含未知标签：$name")
            presets.add(preset)
        }
    }
    val keywords = LinkedHashSet<String>()
    val keywordArray = tabooJson?.optJSONArray("customKeywords")
    if (keywordArray != null) {
        for (index in 0 until keywordArray.length()) {
            val entry = keywordArray.opt(index)
            if (entry !is String) throw IllegalArgumentException("taboos.customKeywords 应是字符串数组。")
            val keyword = normalizeTabooKeyword(entry)
            if (keyword.isEmpty()) continue
            if (keyword.length > MAX_TABOO_KEYWORD_LENGTH) {
                throw IllegalArgumentException("自定义忌口关键词「$keyword」超过 $MAX_TABOO_KEYWORD_LENGTH 个字符。")
            }
            keywords.add(keyword)
        }
    }
    return MenuSharePayload(
        customDishes = customDishes,
        favoriteDishNames = favoriteNames,
        taboos = PermanentTabooProfile(presets = presets, customKeywords = keywords.toList())
    )
}

private inline fun <reified T : Enum<T>> enumFromName(name: String): T? =
    enumValues<T>().firstOrNull { it.name == name }

private inline fun <reified T : Enum<T>> optionalEnum(value: JSONObject, key: String, default: T): T {
    if (!value.has(key)) return default
    val raw = value.optString(key)
    return enumFromName<T>(raw) ?: throw IllegalArgumentException("菜品「${value.optString("name")}」的 $key 无效。")
}
