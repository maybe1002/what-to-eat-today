package com.example.whattoeattoday.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** SharedPreferences + org.json 的轻量本地存储，不需要 Room、kapt 或 ksp。 */
class MealStorage(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun loadDishes(): List<Dish> {
        val raw = preferences.getString(KEY_DISHES, null) ?: return DEFAULT_DISHES
        return decodeDishes(raw) ?: DEFAULT_DISHES
    }

    fun saveDishes(dishes: List<Dish>) {
        val array = JSONArray()
        for (dish in dishes) {
            array.put(JSONObject().apply {
                put("id", dish.id)
                put("name", dish.name)
                put("category", dish.category.name)
                put("taste", dish.taste.name)
                put("budget", dish.budget.name)
                put("scenes", JSONArray().apply {
                    for (scene in dish.scenes) put(scene.name)
                })
                put("isFavorite", dish.isFavorite)
                put("reason", dish.reason)
                put("ingredients", JSONArray().apply { for (item in dish.ingredients) put(item) })
            })
        }
        preferences.edit().putString(KEY_DISHES, array.toString()).apply()
    }

    fun loadHistory(): List<MealHistoryEntry> {
        val raw = preferences.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val result = ArrayList<MealHistoryEntry>()
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val timestamp = item.optLong("timestamp", -1L)
                val dishName = item.optString("dishName")
                if (timestamp <= 0L || dishName.isBlank()) continue
                val dishId = item.optString("dishId", "").takeIf { it.isNotBlank() }
                val category = enumValueOrNull<MealCategory>(item.optString("category", ""))
                result.add(MealHistoryEntry(timestamp, dishName, dishId, category))
                if (result.size >= MAX_HISTORY_RECORDS) break
            }
            result
        } catch (_: JSONException) {
            emptyList()
        }
    }

    fun saveHistory(history: List<MealHistoryEntry>) {
        val array = JSONArray()
        for (entry in history.take(MAX_HISTORY_RECORDS)) {
            array.put(JSONObject().apply {
                put("timestamp", entry.timestamp)
                put("dishName", entry.dishName)
                entry.dishId?.let { put("dishId", it) }
                entry.category?.let { put("category", it.name) }
            })
        }
        preferences.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    fun loadExcludedIds(day: String): Set<String> {
        val raw = preferences.getString(KEY_TODAY_EXCLUDED, null) ?: return emptySet()
        return try {
            val json = JSONObject(raw)
            if (json.optString("date") != day) return emptySet()
            val ids = json.optJSONArray("ids") ?: return emptySet()
            val result = LinkedHashSet<String>()
            for (index in 0 until ids.length()) {
                val id = ids.optString(index, "")
                if (id.isNotBlank()) result.add(id)
            }
            result
        } catch (_: JSONException) {
            emptySet()
        }
    }

    fun saveExcludedIds(day: String, ids: Set<String>) {
        val json = JSONObject().apply {
            put("date", day)
            put("ids", JSONArray().apply { for (id in ids) put(id) })
        }
        preferences.edit().putString(KEY_TODAY_EXCLUDED, json.toString()).apply()
    }

    /** 近期屏蔽：只保留仍在有效期内、id 不重复的记录。损坏时返回空列表，不影响旧数据。 */
    fun loadBlocks(now: Long = System.currentTimeMillis()): List<DishBlock> {
        val raw = preferences.getString(KEY_DISH_BLOCKS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            val byId = LinkedHashMap<String, DishBlock>()
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val dishId = item.optString("dishId")
                val untilMillis = item.optLong("untilMillis", 0L)
                if (dishId.isBlank() || untilMillis <= now) continue
                val existing = byId[dishId]
                if (existing == null || untilMillis > existing.untilMillis) {
                    byId[dishId] = DishBlock(dishId, untilMillis)
                }
            }
            byId.values.toList()
        } catch (_: JSONException) {
            emptyList()
        }
    }

    fun saveBlocks(blocks: List<DishBlock>) {
        val array = JSONArray()
        for (block in blocks) {
            array.put(JSONObject().apply {
                put("dishId", block.dishId)
                put("untilMillis", block.untilMillis)
            })
        }
        preferences.edit().putString(KEY_DISH_BLOCKS, array.toString()).apply()
    }

    /** 旧版本只存了三个布尔开关；新增的外观字段一律按缺省值回退，升级不会丢设置。 */
    fun loadSettings(): MealSettings {
        val raw = preferences.getString(KEY_SETTINGS, null) ?: return MealSettings()
        return try {
            val json = JSONObject(raw)
            MealSettings(
                antiRepeatEnabled = json.optBoolean("antiRepeatEnabled", false),
                shakeEnabled = json.optBoolean("shakeEnabled", true),
                drawSoundEnabled = json.optBoolean("drawSoundEnabled", true),
                hapticEnabled = json.optBoolean("hapticEnabled", true),
                themeMode = enumValueOrNull<ThemeMode>(json.optString("themeMode", "")) ?: ThemeMode.SYSTEM,
                // 缺省（新安装或从未保存过强调色）走「纯白」默认预设；已保存过其他预设的老用户按原值读取。
                accentTone = enumValueOrNull<AccentTone>(json.optString("accentTone", "")) ?: AccentTone.PURE_WHITE,
                customAccentColor = json.optInt("customAccentColor", DEFAULT_CUSTOM_ACCENT_COLOR),
                spotStrength = enumValueOrNull<SpotStrength>(json.optString("spotStrength", "")) ?: SpotStrength.STANDARD,
                glassOpacity = enumValueOrNull<GlassOpacity>(json.optString("glassOpacity", "")) ?: GlassOpacity.STANDARD,
                rollSpeed = enumValueOrNull<RollSpeed>(json.optString("rollSpeed", "")) ?: RollSpeed.STANDARD
            )
        } catch (_: JSONException) {
            MealSettings()
        }
    }

    fun saveSettings(settings: MealSettings) {
        val json = JSONObject().apply {
            put("antiRepeatEnabled", settings.antiRepeatEnabled)
            put("shakeEnabled", settings.shakeEnabled)
            put("drawSoundEnabled", settings.drawSoundEnabled)
            put("hapticEnabled", settings.hapticEnabled)
            put("themeMode", settings.themeMode.name)
            put("accentTone", settings.accentTone.name)
            put("customAccentColor", settings.customAccentColor)
            put("spotStrength", settings.spotStrength.name)
            put("glassOpacity", settings.glassOpacity.name)
            put("rollSpeed", settings.rollSpeed.name)
        }
        preferences.edit().putString(KEY_SETTINGS, json.toString()).apply()
    }


    /** 永久不吃的菜品 id 集合；缺省或损坏时安全回退为空集合。 */
    fun loadPermanentBlockedIds(): Set<String> {
        val raw = preferences.getString(KEY_PERMANENT_BLOCKED_IDS, null) ?: return emptySet()
        return try {
            val array = JSONArray(raw)
            val result = LinkedHashSet<String>()
            for (index in 0 until array.length()) {
                val id = array.optString(index, "")
                if (id.isNotBlank()) result.add(id)
            }
            result
        } catch (_: JSONException) {
            emptySet()
        }
    }

    fun savePermanentBlockedIds(ids: Set<String>) {
        val array = JSONArray()
        for (id in ids) array.put(id)
        preferences.edit().putString(KEY_PERMANENT_BLOCKED_IDS, array.toString()).apply()
    }

    /** 常驻忌口：与日期无关，跨天不会自动清除；缺省或损坏时安全回退为空档案。 */
    fun loadPermanentTaboos(): PermanentTabooProfile {
        val raw = preferences.getString(KEY_PERMANENT_TABOOS, null) ?: return PermanentTabooProfile()
        return try {
            val json = JSONObject(raw)
            val presets = LinkedHashSet<PermanentTabooPreset>()
            val presetArray = json.optJSONArray("presets")
            if (presetArray != null) {
                for (index in 0 until presetArray.length()) {
                    enumValueOrNull<PermanentTabooPreset>(presetArray.optString(index))?.let { presets.add(it) }
                }
            }
            val keywords = ArrayList<String>()
            val keywordArray = json.optJSONArray("customKeywords")
            if (keywordArray != null) {
                for (index in 0 until keywordArray.length()) {
                    val value = normalizeTabooKeyword(keywordArray.optString(index))
                    if (value.isNotEmpty() && value.length <= MAX_TABOO_KEYWORD_LENGTH &&
                        keywords.none { it.equals(value, ignoreCase = true) }
                    ) {
                        keywords.add(value)
                    }
                }
            }
            PermanentTabooProfile(presets = presets, customKeywords = keywords)
        } catch (_: JSONException) {
            PermanentTabooProfile()
        }
    }

    fun savePermanentTaboos(profile: PermanentTabooProfile) {
        val json = JSONObject().apply {
            put("presets", JSONArray().apply { for (preset in profile.presets) put(preset.name) })
            put("customKeywords", JSONArray().apply { for (keyword in profile.customKeywords) put(keyword) })
        }
        preferences.edit().putString(KEY_PERMANENT_TABOOS, json.toString()).apply()
    }

    /** 不可解析时返回 null，由调用方回退到默认菜单。合法空数组仍返回空菜单。 */
    private fun decodeDishes(raw: String): List<Dish>? {
        return try {
            val array = JSONArray(raw)
            val result = ArrayList<Dish>(array.length())
            val seenIds = HashSet<String>()
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: return null
                val id = item.optString("id")
                val name = item.optString("name")
                val category = enumValueOrNull<MealCategory>(item.optString("category"))
                if (id.isBlank() || name.isBlank() || category == null || !seenIds.add(id)) {
                    return null
                }

                // 旧版本的 20 道内置菜没有新字段：按相同 id 取新默认资料，但保留已存的名字与分类。
                val defaults = Dish(id = id, name = name, category = category)
                val builtInDefaults = DEFAULT_DISH_BY_ID[id]
                val taste = enumValueOrNull<TasteTag>(item.optString("taste"))
                    ?: builtInDefaults?.taste ?: defaults.taste
                val budget = enumValueOrNull<BudgetTag>(item.optString("budget"))
                    ?: builtInDefaults?.budget ?: defaults.budget
                val scenes = decodeScenes(item.optJSONArray("scenes"))
                    ?: builtInDefaults?.scenes ?: defaults.scenes
                val isFavorite = if (item.has("isFavorite")) {
                    item.optBoolean("isFavorite", false)
                } else {
                    builtInDefaults?.isFavorite ?: defaults.isFavorite
                }
                val reason = normalizeReason(item.optString("reason")).ifEmpty {
                    builtInDefaults?.reason ?: DEFAULT_CUSTOM_REASON
                }
                val ingredients = decodeStringList(item.optJSONArray("ingredients"))
                    ?: builtInDefaults?.ingredients ?: defaults.ingredients
                result.add(
                    Dish(
                        id = id,
                        name = name,
                        category = category,
                        taste = taste,
                        budget = budget,
                        scenes = scenes,
                        isFavorite = isFavorite,
                        reason = reason,
                        ingredients = ingredients
                    )
                )
            }
            result
        } catch (_: JSONException) {
            null
        }
    }

    private fun decodeStringList(array: JSONArray?): List<String>? {
        if (array == null) return null
        val result = ArrayList<String>()
        for (index in 0 until array.length()) {
            val value = array.optString(index).trim()
            if (value.isNotEmpty()) result.add(value)
        }
        return result
    }

    private fun decodeScenes(array: JSONArray?): Set<MealScene>? {
        if (array == null) return null
        val result = LinkedHashSet<MealScene>()
        for (index in 0 until array.length()) {
            val scene = enumValueOrNull<MealScene>(array.optString(index))
            if (scene != null) result.add(scene)
        }
        return result.takeIf { it.isNotEmpty() }
    }

    private inline fun <reified T : Enum<T>> enumValueOrNull(name: String): T? =
        enumValues<T>().firstOrNull { it.name == name }

    private companion object {
        const val PREF_NAME = "what_to_eat_today_preferences"
        const val KEY_DISHES = "dishes_json"
        const val KEY_HISTORY = "history_json"
        const val KEY_TODAY_EXCLUDED = "today_excluded_json"
        const val KEY_SETTINGS = "settings_json"
        const val KEY_DISH_BLOCKS = "dish_blocks_json"
        const val KEY_PERMANENT_TABOOS = "permanent_taboos_json"
        const val KEY_PERMANENT_BLOCKED_IDS = "permanent_blocked_ids_json"
    }
}
