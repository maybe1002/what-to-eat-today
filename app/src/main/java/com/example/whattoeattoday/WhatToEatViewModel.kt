package com.example.whattoeattoday

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.whattoeattoday.data.AccentTone
import com.example.whattoeattoday.data.BudgetTag
import com.example.whattoeattoday.data.DEFAULT_DRINKS
import com.example.whattoeattoday.data.DEFAULT_DISHES
import com.example.whattoeattoday.data.Dish
import com.example.whattoeattoday.data.DishBlock
import com.example.whattoeattoday.data.Drink
import com.example.whattoeattoday.data.DrinkCategory
import com.example.whattoeattoday.data.DrinkSuggestion
import com.example.whattoeattoday.data.FineFilterState
import com.example.whattoeattoday.data.GlassOpacity
import com.example.whattoeattoday.data.MAX_HISTORY_RECORDS
import com.example.whattoeattoday.data.MealCategory
import com.example.whattoeattoday.data.MealHistoryEntry
import com.example.whattoeattoday.data.MealScene
import com.example.whattoeattoday.data.MealSettings
import com.example.whattoeattoday.data.MealStatistics
import com.example.whattoeattoday.data.MAX_REROLL_PER_MEAL
import com.example.whattoeattoday.data.MealStorage
import com.example.whattoeattoday.data.acceptedDistanceOf
import com.example.whattoeattoday.data.freshnessFactor
import com.example.whattoeattoday.data.pickDishForMeal
import com.example.whattoeattoday.data.MenuImportResult
import com.example.whattoeattoday.data.PermanentTabooPreset
import com.example.whattoeattoday.data.PermanentTabooProfile
import com.example.whattoeattoday.data.PkState
import com.example.whattoeattoday.data.REPEAT_LOOKBACK_MILLIS
import com.example.whattoeattoday.data.RollSpeed
import com.example.whattoeattoday.data.RECENT_BLOCK_MILLIS
import com.example.whattoeattoday.data.SpotStrength
import com.example.whattoeattoday.data.TasteTag
import com.example.whattoeattoday.data.ThemeMode
import com.example.whattoeattoday.data.VISIBLE_HISTORY_ITEMS
import com.example.whattoeattoday.data.calculateMealStatistics
import com.example.whattoeattoday.data.dateKey
import com.example.whattoeattoday.data.dishNameError
import com.example.whattoeattoday.data.isWithinRepeatLookback
import com.example.whattoeattoday.data.matchesFineFilters
import com.example.whattoeattoday.data.matchesPermanentTaboo
import com.example.whattoeattoday.data.mealSceneForTime
import com.example.whattoeattoday.data.normalizeDishName
import com.example.whattoeattoday.data.normalizeTabooKeyword
import com.example.whattoeattoday.data.normalizeTabooKey
import com.example.whattoeattoday.data.normalizeReason
import com.example.whattoeattoday.data.pickWeighted
import com.example.whattoeattoday.data.randomDrinkSuggestion
import com.example.whattoeattoday.data.parseMenuShareJson
import com.example.whattoeattoday.data.reasonError
import com.example.whattoeattoday.widget.DishWidget
import com.example.whattoeattoday.data.tabooKeywordError
import java.util.Locale
import java.util.UUID
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppPage { HOME, MENU, HISTORY, PK, SETTINGS }

/** 首页的两个模式：吃饭或喝点什么。饮品的抽取状态与菜品历史互不污染。 */
enum class AppMode { FOOD, DRINK }

data class WhatToEatUiState(
    val dishes: List<Dish> = DEFAULT_DISHES,
    val history: List<MealHistoryEntry> = emptyList(),
    val selectedCategory: MealCategory? = null,
    val fineFilters: FineFilterState = FineFilterState(),
    val settings: MealSettings = MealSettings(),
    val permanentTaboos: PermanentTabooProfile = PermanentTabooProfile(),
    val excludedIds: Set<String> = emptySet(),
    val displayedDishId: String? = null,
    val isRolling: Boolean = false,
    val isCommitted: Boolean = false,
    val lastResultId: String? = null,
    val page: AppPage = AppPage.HOME,
    val pk: PkState? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val mode: AppMode = AppMode.FOOD,
    val selectedDrinkCategory: DrinkCategory? = null,
    val displayedDrinkId: String? = null,
    val lastDrinkId: String? = null,
    val drinkSuggestion: DrinkSuggestion? = null,
    val blockedDishes: List<DishBlock> = emptyList(),
    val blindBoxDishIds: List<String>? = null,
    /** 永久不吃的菜品 id（跨天持久保留，可在「已排除」里恢复）。 */
    val permanentBlockedIds: Set<String> = emptySet(),
    /** 本顿已经亮过相的菜品 id（本顿否决输入）。 */
    val shownDishIdsThisMeal: Set<String> = emptySet(),
    /** 本顿已经用掉的「再抽一次」次数。 */
    val rerollsUsedInMeal: Int = 0,
    /** 最近一次揭示的人话理由。 */
    val lastPickReason: String? = null
) {
    /** 本顿还剩几次换菜额度。 */
    val rerollsRemaining: Int
        get() = (MAX_REROLL_PER_MEAL - rerollsUsedInMeal).coerceAtLeast(0)

    val rerollBudgetExhausted: Boolean
        get() = rerollsRemaining == 0
    val displayedDish: Dish?
        get() = dishes.firstOrNull { it.id == displayedDishId }

    val displayedDrink: Drink?
        get() = displayedDrinkId?.let { id -> DEFAULT_DRINKS.firstOrNull { it.id == id } }

    val filteredDrinks: List<Drink>
        get() = DEFAULT_DRINKS.filter { selectedDrinkCategory == null || it.category == selectedDrinkCategory }

    val availableDrinks: List<Drink>
        get() = filteredDrinks

    /** 7 天内仍生效的屏蔽；到点自动失效，不需要手动恢复。 */
    val activeBlockedDishes: List<DishBlock>
        get() = blockedDishes.filter { it.untilMillis > nowMillis }

    val blockedDishIds: Set<String>
        get() = activeBlockedDishes.mapTo(HashSet()) { it.dishId }

    val totalExcludedCount: Int
        get() = (excludedIds + blockedDishIds + permanentBlockedIds).size

    val blindBoxDishes: List<Dish>
        get() = blindBoxDishIds.orEmpty().mapNotNull { id -> dishes.firstOrNull { it.id == id } }

    /** 只按餐段/类型筛选。 */
    val filteredDishes: List<Dish>
        get() = dishes.filter { selectedCategory == null || it.category == selectedCategory }

    val currentMealScene: MealScene
        get() = mealSceneForTime(nowMillis)

    /** 只看口味、预算、餐段这些精细筛选，不看今日忌口。 */
    val fineFilteredDishes: List<Dish>
        get() = filteredDishes.filter { it.matchesFineFilters(fineFilters, currentMealScene) }

    /** 过完精细筛选和今日忌口，但还没应用 72 小时防重复。 */
    val todayAvailableDishes: List<Dish>
        get() = fineFilteredDishes.filterNot {
            it.id in excludedIds || it.id in blockedDishIds || it.id in permanentBlockedIds ||
                it.matchesPermanentTaboo(permanentTaboos)
        }

    /** 在当前分类/精滤/今日忌口/7 天屏蔽之外，还有多少道菜被常驻忌口排除。 */
    val permanentTabooSkippedCount: Int
        get() = fineFilteredDishes.count {
            it.id !in excludedIds && it.id !in blockedDishIds && it.matchesPermanentTaboo(permanentTaboos)
        }

    /** 真正可以参与的候选池；所有筛选都只做排除，不会自动放宽。防重复改为由四因子引擎按权重降权。 */
    val availableDishes: List<Dish>
        get() = todayAvailableDishes

    /** 开启防重复时：当前正在冷却 / 降权的候选菜数量（仅用于文案展示）。 */
    val antiRepeatSkippedCount: Int
        get() = if (settings.antiRepeatEnabled) {
            todayAvailableDishes.count { dish ->
                acceptedDistanceOf(history, dish)?.let { freshnessFactor(it, true) < 1f } == true
            }
        } else {
            0
        }

    val visibleHistory: List<MealHistoryEntry>
        get() = history.take(VISIBLE_HISTORY_ITEMS)

    val weeklyStatistics: MealStatistics
        get() = calculateMealStatistics(history, dishes, nowMillis)

    /** 开启防重复时：72 小时内点过「就吃这个」的菜不再进入候选。旧历史按 dishName 匹配。 */
    fun isRecentlyAccepted(dish: Dish): Boolean = history.any { entry ->
        isWithinRepeatLookback(entry.timestamp, nowMillis) &&
            if (entry.dishId != null) entry.dishId == dish.id else entry.dishName == dish.name
    }

    fun matchesSelectedFilters(dish: Dish): Boolean =
        (selectedCategory == null || dish.category == selectedCategory) &&
            dish.matchesFineFilters(fineFilters, currentMealScene)
}

class WhatToEatViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = MealStorage(application)
    private var activeDayKey = dateKey()
    private var rollJob: Job? = null

    var uiState by mutableStateOf(loadInitialState())
        private set

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                refreshTimeState()
            }
        }
    }

    private fun loadInitialState(): WhatToEatUiState {
        val now = System.currentTimeMillis()
        val dishes = storage.loadDishes()
        val validIds = dishes.mapTo(HashSet()) { it.id }
        val excluded = storage.loadExcludedIds(dateKey(now)).filterTo(LinkedHashSet()) { it in validIds }
        val blocks = storage.loadBlocks(now).filter { it.dishId in validIds }
        return WhatToEatUiState(
            dishes = dishes,
            history = storage.loadHistory(),
            settings = storage.loadSettings(),
            permanentTaboos = storage.loadPermanentTaboos(),
            excludedIds = excluded,
            blockedDishes = blocks,
            permanentBlockedIds = storage.loadPermanentBlockedIds().filterTo(LinkedHashSet()) { it in validIds },
            nowMillis = now
        )
    }

    /** 更新时间；跨过本地零点时清掉昨天的结果与忌口，到期屏蔽自动失效，不影响旧数据。 */
    private fun refreshTimeState() {
        val now = System.currentTimeMillis()
        val today = dateKey(now)
        val current = uiState
        val validIds = current.dishes.mapTo(HashSet()) { it.id }
        val liveBlocks = current.blockedDishes.filter { it.untilMillis > now && it.dishId in validIds }
        if (liveBlocks != current.blockedDishes) storage.saveBlocks(liveBlocks)
        if (today != activeDayKey) {
            activeDayKey = today
            rollJob?.cancel()
            rollJob = null
            val excluded = storage.loadExcludedIds(today).filterTo(LinkedHashSet()) { it in validIds }
            uiState = current.copy(
                excludedIds = excluded,
                blockedDishes = liveBlocks,
                displayedDishId = null,
                displayedDrinkId = null,
                lastDrinkId = null,
                drinkSuggestion = null,
                blindBoxDishIds = null,
                isRolling = false,
                isCommitted = false,
                lastResultId = null,
                page = if (current.page == AppPage.PK) AppPage.HOME else current.page,
                pk = null,
                nowMillis = now
            )
        } else if (current.nowMillis != now || liveBlocks != current.blockedDishes) {
            uiState = current.copy(nowMillis = now, blockedDishes = liveBlocks)
        }
    }

    fun navigateTo(page: AppPage) {
        if (uiState.isRolling) return
        refreshTimeState()
        if (page == AppPage.PK) {
            startPk()
            return
        }
        uiState = uiState.copy(page = page, blindBoxDishIds = null)
    }

    fun navigateHome() {
        if (uiState.isRolling) return
        refreshTimeState()
        uiState = uiState.copy(page = AppPage.HOME, pk = null, blindBoxDishIds = null)
    }

    /** Dock 中间入口：吃饭 <-> 饮品。保留各自的分类筛选，只清空当前结果与轮次状态。 */
    fun toggleHomeMode() {
        if (uiState.isRolling || uiState.page != AppPage.HOME) return
        refreshTimeState()
        val current = uiState
        rollJob?.cancel()
        rollJob = null
        uiState = current.copy(
            mode = if (current.mode == AppMode.FOOD) AppMode.DRINK else AppMode.FOOD,
            displayedDishId = null,
            displayedDrinkId = null,
            lastResultId = null,
            lastDrinkId = null,
            drinkSuggestion = null,
            isRolling = false,
            isCommitted = false,
            pk = null,
            blindBoxDishIds = null
        )
    }

    fun selectDrinkCategory(category: DrinkCategory?) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        if (current.selectedDrinkCategory == category) return
        uiState = current.copy(
            selectedDrinkCategory = category,
            displayedDrinkId = null,
            lastDrinkId = null,
            drinkSuggestion = null,
            isCommitted = false,
            blindBoxDishIds = null
        )
    }

    fun acceptCurrentDrink() {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        if (current.displayedDrink == null || current.isCommitted) return
        // 饮品是独立的轻量副模式，不写入吃饭的历史和统计。
        uiState = current.copy(isCommitted = true)
    }

    /** 结果卡屏蔽：7 天内自动跳过，同 id 已有旧记录时延长；若在今日忌口中则取出。 */
    fun blockCurrentDish() {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val dish = current.displayedDish ?: return
        if (current.isCommitted) return
        val updatedBlocks = current.blockedDishes.filterNot { it.dishId == dish.id } +
            DishBlock(dish.id, current.nowMillis + RECENT_BLOCK_MILLIS)
        storage.saveBlocks(updatedBlocks)
        val updatedExcluded = current.excludedIds - dish.id
        if (updatedExcluded != current.excludedIds) storage.saveExcludedIds(activeDayKey, updatedExcluded)
        uiState = current.copy(
            blockedDishes = updatedBlocks,
            excludedIds = updatedExcluded,
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null
        )
        startRoll(skipLastResult = false)
    }

    /** 在「今日已排除」弹窗里提前恢复某道被 7 天屏蔽的菜。 */
    fun unblockDish(dishId: String) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val updated = current.blockedDishes.filterNot { it.dishId == dishId }
        if (updated == current.blockedDishes) return
        storage.saveBlocks(updated)
        uiState = current.copy(blockedDishes = updated)
    }

    /** 结果卡「永久不吃」：加入永久不吃集合，清掉今日忌口与 7 天屏蔽记录，并自动换下一道。 */
    fun blockCurrentDishForever() {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val dish = current.displayedDish ?: return
        if (current.isCommitted) return
        val updatedPermanent = current.permanentBlockedIds + dish.id
        storage.savePermanentBlockedIds(updatedPermanent)
        val updatedBlocks = current.blockedDishes.filterNot { it.dishId == dish.id }
        if (updatedBlocks != current.blockedDishes) storage.saveBlocks(updatedBlocks)
        val updatedExcluded = current.excludedIds - dish.id
        if (updatedExcluded != current.excludedIds) storage.saveExcludedIds(activeDayKey, updatedExcluded)
        uiState = current.copy(
            permanentBlockedIds = updatedPermanent,
            blockedDishes = updatedBlocks,
            excludedIds = updatedExcluded,
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null
        )
        startRoll(skipLastResult = false)
    }

    /** 在「已排除」弹窗里恢复某道永久不吃的菜。 */
    fun unblockPermanentDish(dishId: String) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        if (dishId !in current.permanentBlockedIds) return
        val updated = current.permanentBlockedIds - dishId
        storage.savePermanentBlockedIds(updated)
        uiState = current.copy(permanentBlockedIds = updated)
    }

    /** 额度用尽后的出口 3：放弃本顿。不写历史、不忌口，回到待抽签状态。 */
    fun abandonCurrentMeal() {
        if (uiState.isRolling || uiState.mode != AppMode.FOOD) return
        refreshTimeState()
        val current = uiState
        if (current.displayedDish == null || current.isCommitted) return
        uiState = current.copy(
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null,
            shownDishIdsThisMeal = emptySet(),
            rerollsUsedInMeal = 0,
            lastPickReason = null
        )
    }

    /** 额度用尽后的出口 2：亲自点一道（仅在本顿换菜额度耗尽时解锁）。 */
    fun pickDishManually(dishId: String) {
        if (uiState.isRolling || uiState.mode != AppMode.FOOD) return
        refreshTimeState()
        val current = uiState
        if (current.displayedDish == null || current.isCommitted) return
        if (!current.rerollBudgetExhausted) return
        val dish = current.todayAvailableDishes.firstOrNull { it.id == dishId } ?: return
        uiState = current.copy(
            displayedDishId = dish.id,
            lastResultId = dish.id,
            lastPickReason = "你自己点的。",
            isCommitted = false,
            shownDishIdsThisMeal = current.shownDishIdsThisMeal + dish.id
        )
    }

    /** 盲盒三连抽：从可抽池中挑 3 个不同分类，各类按收藏 2 倍权重取一道。 */
    fun openBlindBox() {
        if (uiState.isRolling || uiState.page != AppPage.HOME || uiState.mode != AppMode.FOOD) return
        refreshTimeState()
        val current = uiState
        val offer = buildBlindBoxOffer(current.availableDishes) ?: return
        uiState = current.copy(blindBoxDishIds = offer)
    }

    fun reshuffleBlindBox() {
        if (uiState.isRolling || uiState.page != AppPage.HOME || uiState.mode != AppMode.FOOD) return
        refreshTimeState()
        val current = uiState
        if (current.blindBoxDishIds == null) return
        val offer = buildBlindBoxOffer(current.availableDishes) ?: return
        uiState = current.copy(blindBoxDishIds = offer)
    }

    fun closeBlindBox() {
        if (uiState.isRolling) return
        if (uiState.blindBoxDishIds != null) uiState = uiState.copy(blindBoxDishIds = null)
    }

    fun chooseBlindBoxDish(dishId: String) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val offer = current.blindBoxDishIds ?: return
        if (dishId !in offer) return
        val dish = current.dishes.firstOrNull { it.id == dishId } ?: return
        if (dish !in current.availableDishes) {
            uiState = current.copy(blindBoxDishIds = null)
            return
        }
        val updatedHistory = (
            listOf(MealHistoryEntry(current.nowMillis, dish.name, dish.id, dish.category)) + current.history
        ).take(MAX_HISTORY_RECORDS)
        storage.saveHistory(updatedHistory)
        uiState = current.copy(
            history = updatedHistory,
            displayedDishId = dishId,
            isCommitted = true,
            lastResultId = dishId,
            blindBoxDishIds = null,
            pk = null
        )
    }

    private fun buildBlindBoxOffer(candidates: List<Dish>): List<String>? {
        val byCategory = candidates.groupBy { it.category }.filterValues { it.isNotEmpty() }
        if (byCategory.size < 3) return null
        val picks = byCategory.keys.shuffled().take(3).map { category ->
            pickWeighted(byCategory.getValue(category)) ?: return null
        }
        return picks.shuffled().map { it.id }
    }

    fun selectCategory(category: MealCategory?) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        if (current.selectedCategory == category) return
        uiState = current.copy(
            selectedCategory = category,
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null,
            pk = null,
            blindBoxDishIds = null
        )
    }

    private fun updateFineFilters(transform: (FineFilterState) -> FineFilterState) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val updated = transform(current.fineFilters)
        if (updated == current.fineFilters) return
        uiState = current.copy(
            fineFilters = updated,
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null,
            pk = null,
            blindBoxDishIds = null
        )
    }

    fun setExcludeSpicy(enabled: Boolean) = updateFineFilters { it.copy(excludeSpicy = enabled) }

    fun setBudgetFilter(budget: BudgetTag?) = updateFineFilters { it.copy(budget = budget) }

    fun setFollowMealTime(enabled: Boolean) = updateFineFilters { it.copy(followMealTime = enabled) }

    fun clearFineFilters() = updateFineFilters { FineFilterState() }

    fun setAntiRepeatEnabled(enabled: Boolean) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        if (current.settings.antiRepeatEnabled == enabled) return
        val settings = current.settings.copy(antiRepeatEnabled = enabled)
        storage.saveSettings(settings)
        uiState = current.copy(
            settings = settings,
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null,
            pk = null,
            blindBoxDishIds = null
        )
    }

    fun setShakeEnabled(enabled: Boolean) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        if (current.settings.shakeEnabled == enabled) return
        val settings = current.settings.copy(shakeEnabled = enabled)
        storage.saveSettings(settings)
        uiState = current.copy(settings = settings)
    }

    /** 抽签音效是可持久化的偏好；切换时不打断当前结果，下一次滚动立即生效。 */
    fun setDrawSoundEnabled(enabled: Boolean) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        if (current.settings.drawSoundEnabled == enabled) return
        val settings = current.settings.copy(drawSoundEnabled = enabled)
        storage.saveSettings(settings)
        uiState = current.copy(settings = settings)
    }

    /** 外观与抽签偏好：改动即时生效并写入 SharedPreferences，抽签进行中不允许切换。 */
    fun setThemeMode(mode: ThemeMode) = updateSettings { it.copy(themeMode = mode) }

    fun setAccentTone(tone: AccentTone) = updateSettings { it.copy(accentTone = tone) }

    fun setSpotStrength(strength: SpotStrength) = updateSettings { it.copy(spotStrength = strength) }

    fun setGlassOpacity(opacity: GlassOpacity) = updateSettings { it.copy(glassOpacity = opacity) }

    fun setRollSpeed(speed: RollSpeed) = updateSettings { it.copy(rollSpeed = speed) }

    /** 震动反馈总开关：同时管住抽签的步进轻震、定格的确认震，以及底栏与摇一摇的触感。 */
    fun setHapticEnabled(enabled: Boolean) = updateSettings { it.copy(hapticEnabled = enabled) }

    /** 应用自定义强调色：切到 CUSTOM 分支并保存 ARGB 色值，整套强调色由它派生。 */
    fun setCustomAccentColor(color: Int) = updateSettings {
        it.copy(accentTone = AccentTone.CUSTOM, customAccentColor = color)
    }

    private fun updateSettings(transform: (MealSettings) -> MealSettings) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val settings = transform(current.settings)
        if (settings == current.settings) return
        storage.saveSettings(settings)
        uiState = current.copy(settings = settings)
        refreshDishWidget()
    }

    /** 任何常驻忌口变化都只重算菜品候选；当前结果、盲盒和 PK 一并清空，避免展示已不该抽到的菜。 */
    private fun applyPermanentTabooProfile(updated: PermanentTabooProfile) {
        val current = uiState
        if (updated == current.permanentTaboos) return
        storage.savePermanentTaboos(updated)
        uiState = current.copy(
            permanentTaboos = updated,
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null,
            pk = null,
            blindBoxDishIds = null
        )
    }

    fun togglePermanentTabooPreset(preset: PermanentTabooPreset) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val presets = current.permanentTaboos.presets
        val updated = current.permanentTaboos.copy(
            presets = if (preset in presets) presets - preset else presets + preset
        )
        applyPermanentTabooProfile(updated)
    }

    /** 成功返回 null 并保存；校验失败返回可直接显示在输入框下的中文错误。 */
    fun addPermanentTabooKeyword(raw: String): String? {
        if (uiState.isRolling) return "正在抽签，请稍候再试。"
        refreshTimeState()
        val current = uiState
        val error = tabooKeywordError(raw, current.permanentTaboos)
        if (error != null) return error
        val normalized = normalizeTabooKeyword(raw)
        applyPermanentTabooProfile(current.permanentTaboos.copy(customKeywords = current.permanentTaboos.customKeywords + normalized))
        return null
    }

    fun removePermanentTabooKeyword(keyword: String) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val updated = current.permanentTaboos.copy(
            customKeywords = current.permanentTaboos.customKeywords.filterNot { it.equals(keyword, ignoreCase = true) }
        )
        applyPermanentTabooProfile(updated)
    }

    fun clearPermanentTaboos() {
        if (uiState.isRolling) return
        refreshTimeState()
        applyPermanentTabooProfile(PermanentTabooProfile())
    }

    fun toggleFavorite(dishId: String) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val index = current.dishes.indexOfFirst { it.id == dishId }
        if (index < 0) return
        val updated = current.dishes.toMutableList()
        updated[index] = updated[index].copy(isFavorite = !updated[index].isFavorite)
        storage.saveDishes(updated)
        uiState = current.copy(dishes = updated)
        refreshDishWidget()
    }

    fun draw() {
        if (uiState.isRolling || uiState.page != AppPage.HOME) return
        refreshTimeState()
        if (uiState.mode == AppMode.DRINK) {
            startDrinkRoll(skipLastResult = false)
            return
        }
        val current = uiState
        if (current.displayedDish != null && !current.isCommitted) {
            // 已有未确认的结果时再抽，等同于「再抽一次」，要扣本顿额度。
            if (current.rerollBudgetExhausted) return
            uiState = current.copy(rerollsUsedInMeal = current.rerollsUsedInMeal + 1)
        } else {
            // 新的一顿：清空本顿否决记录与额度。
            uiState = current.copy(rerollsUsedInMeal = 0, shownDishIdsThisMeal = emptySet(), lastPickReason = null)
        }
        startRoll(skipLastResult = false)
    }

    fun drawAgain() {
        if (uiState.isRolling || uiState.page != AppPage.HOME) return
        refreshTimeState()
        if (uiState.mode == AppMode.DRINK) {
            if (uiState.displayedDrink != null) startDrinkRoll(skipLastResult = true)
            return
        }
        val current = uiState
        if (current.displayedDish == null) return
        if (current.isCommitted) {
            // 接受后上一顿已结束，这里相当于开新的一顿。
            uiState = current.copy(rerollsUsedInMeal = 0, shownDishIdsThisMeal = emptySet(), lastPickReason = null)
        } else {
            if (current.rerollBudgetExhausted) return
            uiState = current.copy(rerollsUsedInMeal = current.rerollsUsedInMeal + 1)
        }
        startRoll(skipLastResult = true)
    }

    /** 摇一摇：首页无结果时开始抽签；已有结果时等价于「再抽一次」。吃饭与饮品模式共用。 */
    fun onShake() {
        if (uiState.isRolling || uiState.page != AppPage.HOME) return
        val hasResult = if (uiState.mode == AppMode.DRINK) {
            uiState.displayedDrink != null
        } else {
            uiState.displayedDish != null
        }
        if (hasResult) drawAgain() else draw()
    }

    private fun startRoll(skipLastResult: Boolean) {
        val current = uiState
        val available = current.availableDishes
        if (available.isEmpty()) {
            rollJob?.cancel()
            rollJob = null
            uiState = current.copy(
                displayedDishId = null,
                isRolling = false,
                isCommitted = false,
                lastResultId = null,
                shownDishIdsThisMeal = emptySet(),
                rerollsUsedInMeal = 0,
                lastPickReason = null
            )
            return
        }

        // 四因子乘法引擎：喜爱 × 新鲜感(按顿数) × 场合 × 本顿否决；全零逐层放宽。
        val picked = pickDishForMeal(
            pool = available,
            scene = current.currentMealScene,
            antiRepeatEnabled = current.settings.antiRepeatEnabled,
            shownThisMeal = current.shownDishIdsThisMeal,
            history = current.history,
            excludeDishId = if (skipLastResult) current.lastResultId else null
        )
        if (picked == null) {
            rollJob?.cancel()
            rollJob = null
            uiState = current.copy(
                displayedDishId = null,
                isRolling = false,
                isCommitted = false,
                lastResultId = null,
                shownDishIdsThisMeal = emptySet(),
                rerollsUsedInMeal = 0,
                lastPickReason = null
            )
            return
        }
        val finalDish = picked.dish
        val previews = buildPreviewSequence(available, finalDish)
        if (previews.isEmpty()) return

        rollJob?.cancel()
        uiState = current.copy(
            isRolling = true,
            displayedDishId = previews.first().id,
            isCommitted = false,
            lastResultId = null,
            pk = null,
            blindBoxDishIds = null,
            shownDishIdsThisMeal = current.shownDishIdsThisMeal + finalDish.id,
            lastPickReason = picked.reason
        )
        val delays = rollDelays(current.settings.rollSpeed)
        rollJob = viewModelScope.launch {
            for (index in delays.indices) {
                delay(delays[index])
                val latest = uiState
                if (!latest.isRolling) return@launch
                if (index == delays.lastIndex) {
                    uiState = latest.copy(
                        displayedDishId = finalDish.id,
                        isRolling = false,
                        isCommitted = false,
                        lastResultId = finalDish.id
                    )
                    rollJob = null
                } else {
                    uiState = latest.copy(displayedDishId = previews[index + 1].id)
                }
            }
        }
    }

    /** 与菜品抽签共用同样 1.5 秒先快后慢的节奏，但候选只来自饮品分类。 */
    private fun startDrinkRoll(skipLastResult: Boolean) {
        val current = uiState
        val available = current.availableDrinks
        if (available.isEmpty()) {
            rollJob?.cancel()
            rollJob = null
            uiState = current.copy(
                displayedDrinkId = null,
                isRolling = false,
                isCommitted = false,
                lastDrinkId = null,
                drinkSuggestion = null
            )
            return
        }
        val candidates = if (skipLastResult && available.size >= 2) {
            available.filter { it.id != current.lastDrinkId }
        } else {
            available
        }
        val finalDrink = candidates.randomOrNull() ?: return
        val previews = buildDrinkPreviewSequence(available, finalDrink)
        if (previews.isEmpty()) return

        rollJob?.cancel()
        uiState = current.copy(
            isRolling = true,
            displayedDrinkId = previews.first().id,
            drinkSuggestion = null,
            isCommitted = false,
            lastDrinkId = null,
            pk = null,
            blindBoxDishIds = null
        )
        val delays = rollDelays(current.settings.rollSpeed)
        rollJob = viewModelScope.launch {
            for (index in delays.indices) {
                delay(delays[index])
                val latest = uiState
                if (!latest.isRolling) return@launch
                if (index == delays.lastIndex) {
                    uiState = latest.copy(
                        displayedDrinkId = finalDrink.id,
                        isRolling = false,
                        isCommitted = false,
                        lastDrinkId = finalDrink.id,
                        drinkSuggestion = randomDrinkSuggestion()
                    )
                    rollJob = null
                } else {
                    uiState = latest.copy(displayedDrinkId = previews[index + 1].id)
                }
            }
        }
    }

    private fun buildDrinkPreviewSequence(pool: List<Drink>, finalDrink: Drink): List<Drink> {
        val previews = ArrayList<Drink>(ROLL_DELAYS.size)
        val withoutFinal = pool.filter { it.id != finalDrink.id }
        var previousId: String? = null
        repeat(ROLL_DELAYS.size) {
            val source = withoutFinal.ifEmpty { pool }
            val choices = if (source.size > 1 && previousId != null) {
                source.filter { it.id != previousId }
            } else {
                source
            }
            val next = choices.randomOrNull() ?: finalDrink
            previews.add(next)
            previousId = next.id
        }
        return previews
    }

    private fun buildPreviewSequence(pool: List<Dish>, finalDish: Dish): List<Dish> {
        val previews = ArrayList<Dish>(ROLL_DELAYS.size)
        val withoutFinal = pool.filter { it.id != finalDish.id }
        var previousId: String? = null
        repeat(ROLL_DELAYS.size) {
            val source = withoutFinal.ifEmpty { pool }
            val choices = if (source.size > 1 && previousId != null) {
                source.filter { it.id != previousId }
            } else {
                source
            }
            val next = choices.randomOrNull() ?: finalDish
            previews.add(next)
            previousId = next.id
        }
        return previews
    }

    fun acceptCurrentDish() {
        if (uiState.isRolling || uiState.mode != AppMode.FOOD) return
        refreshTimeState()
        val current = uiState
        val dish = current.displayedDish ?: return
        if (current.isCommitted) return
        val updatedHistory = (
            listOf(MealHistoryEntry(current.nowMillis, dish.name, dish.id, dish.category)) + current.history
        ).take(MAX_HISTORY_RECORDS)
        storage.saveHistory(updatedHistory)
        // 接受即结束本顿：清空额度与本顿否决记录，下一次换菜属于新的一顿。
        uiState = current.copy(
            history = updatedHistory,
            isCommitted = true,
            rerollsUsedInMeal = 0,
            shownDishIdsThisMeal = emptySet()
        )
        refreshDishWidget()
    }

    /** 外观 / 菜单 / 收藏变化后，把新的样式与推荐同步到桌面小组件。 */
    private fun refreshDishWidget() {
        val app = getApplication<Application>()
        viewModelScope.launch {
            runCatching { DishWidget().updateAll(app) }
        }
    }

    fun banCurrentDish() {
        if (uiState.isRolling || uiState.mode != AppMode.FOOD) return
        refreshTimeState()
        val current = uiState
        val dish = current.displayedDish ?: return
        if (current.isCommitted) return
        val excluded = current.excludedIds + dish.id
        storage.saveExcludedIds(activeDayKey, excluded)
        uiState = current.copy(
            excludedIds = excluded,
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null
        )
        startRoll(skipLastResult = false)
    }

    fun clearTodayExcluded() {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        if (current.excludedIds.isEmpty()) return
        storage.saveExcludedIds(activeDayKey, emptySet())
        uiState = current.copy(excludedIds = emptySet())
    }

    fun clearHistory() {
        if (uiState.isRolling) return
        refreshTimeState()
        storage.saveHistory(emptyList())
        uiState = uiState.copy(history = emptyList())
    }

    /** 返回 null 表示保存成功；否则是显示在编辑框下面的提示。 */
    fun saveDish(
        editingDishId: String?,
        rawName: String,
        category: MealCategory,
        taste: TasteTag,
        budget: BudgetTag,
        scenes: Set<MealScene>,
        rawReason: String,
        isFavorite: Boolean
    ): String? {
        if (uiState.isRolling) return "正在抽签，请稍候再试"
        refreshTimeState()
        val current = uiState
        val nameError = dishNameError(rawName, editingDishId, current.dishes)
        if (nameError != null) return nameError
        val reasonMessage = reasonError(rawReason)
        if (reasonMessage != null) return reasonMessage
        if (scenes.isEmpty()) return "至少选择一个用餐场景"

        val normalizedName = normalizeDishName(rawName)
        val normalizedReason = normalizeReason(rawReason)
        val updated: List<Dish>
        if (editingDishId == null) {
            updated = current.dishes + Dish(
                id = "custom-${UUID.randomUUID()}",
                name = normalizedName,
                category = category,
                taste = taste,
                budget = budget,
                scenes = scenes,
                isFavorite = isFavorite,
                reason = normalizedReason
            )
        } else {
            val index = current.dishes.indexOfFirst { it.id == editingDishId }
            if (index < 0) return "找不到要编辑的菜品"
            updated = current.dishes.toMutableList().also { list ->
                list[index] = list[index].copy(
                    name = normalizedName,
                    category = category,
                    taste = taste,
                    budget = budget,
                    scenes = scenes,
                    isFavorite = isFavorite,
                    reason = normalizedReason
                )
            }
        }

        storage.saveDishes(updated)
        var next = current.copy(dishes = updated)
        val shown = next.displayedDish
        if (shown != null && (!next.matchesSelectedFilters(shown) || shown.matchesPermanentTaboo(next.permanentTaboos))) {
            next = next.copy(displayedDishId = null, isCommitted = false, lastResultId = null)
        }
        uiState = next
        refreshDishWidget()
        return null
    }

    fun deleteDish(dishId: String) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        if (current.dishes.none { it.id == dishId }) return
        val updated = current.dishes.filterNot { it.id == dishId }
        storage.saveDishes(updated)
        val updatedBlocks = current.blockedDishes.filterNot { it.dishId == dishId }
        if (updatedBlocks != current.blockedDishes) storage.saveBlocks(updatedBlocks)
        val updatedExcluded = current.excludedIds - dishId
        if (updatedExcluded != current.excludedIds) {
            storage.saveExcludedIds(activeDayKey, updatedExcluded)
        }
        var next = current.copy(
            dishes = updated,
            excludedIds = updatedExcluded,
            blockedDishes = updatedBlocks,
            blindBoxDishIds = null
        )
        if (current.displayedDishId == dishId || current.lastResultId == dishId) {
            next = next.copy(displayedDishId = null, isCommitted = false, lastResultId = null)
        }
        val pk = current.pk
        if (pk != null && (pk.leftDishId == dishId || pk.rightDishId == dishId || pk.championId == dishId)) {
            next = next.copy(pk = null, page = AppPage.HOME)
        }
        uiState = next
    }

    /** 恢复成 80 道新默认菜；历史、筛选与设置保留。 */
    fun restoreDefaultDishes() {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        storage.saveDishes(DEFAULT_DISHES)
        storage.saveExcludedIds(activeDayKey, emptySet())
        storage.saveBlocks(emptyList())
        uiState = current.copy(
            dishes = DEFAULT_DISHES,
            excludedIds = emptySet(),
            blockedDishes = emptyList(),
            blindBoxDishIds = null,
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null,
            pk = null
        )
        refreshDishWidget()
    }

    /** 只补入缺失的内置菜；已有菜、收藏、今天的状态和历史完全不动。返回补入数量。 */
    fun syncBuiltInDishes(): Int {
        if (uiState.isRolling) return 0
        refreshTimeState()
        val current = uiState
        val existingIds = current.dishes.mapTo(HashSet()) { it.id }
        val missing = DEFAULT_DISHES.filter { it.id !in existingIds }
        if (missing.isEmpty()) return 0
        val merged = current.dishes + missing
        storage.saveDishes(merged)
        uiState = current.copy(dishes = merged)
        refreshDishWidget()
        return missing.size
    }

    /** 合并导入菜单分享 JSON：按菜名去重，不覆盖已有菜；收藏和常驻忌口取并集。 */
    fun importMenu(raw: String): MenuImportResult {
        if (uiState.isRolling) return MenuImportResult(false, "正在抽签，请稍候再试。")
        refreshTimeState()
        val payload = try {
            parseMenuShareJson(raw)
        } catch (e: IllegalArgumentException) {
            return MenuImportResult(false, e.message ?: "菜单 JSON 格式有误。")
        }
        val current = uiState
        val existingNames = current.dishes.mapTo(HashSet()) { normalizeDishName(it.name).lowercase(Locale.ROOT) }
        val addedDishes = ArrayList<Dish>()
        for (dish in payload.customDishes) {
            val key = normalizeDishName(dish.name).lowercase(Locale.ROOT)
            if (existingNames.add(key)) {
                addedDishes.add(dish.copy(id = "custom-" + UUID.randomUUID(), isFavorite = false))
            }
        }
        val favoriteKeys = payload.favoriteDishNames.mapTo(HashSet()) { normalizeDishName(it).lowercase(Locale.ROOT) }
        var favoritesAdded = 0
        val mergedDishes = (current.dishes + addedDishes).map { dish ->
            if (dish.name.lowercase(Locale.ROOT) in favoriteKeys && !dish.isFavorite) {
                favoritesAdded += 1
                dish.copy(isFavorite = true)
            } else {
                dish
            }
        }
        val mergedTaboos = PermanentTabooProfile(
            presets = current.permanentTaboos.presets + payload.taboos.presets,
            customKeywords = (current.permanentTaboos.customKeywords + payload.taboos.customKeywords)
                .distinctBy { normalizeTabooKey(it) }
        )
        val taboosChanged = mergedTaboos != current.permanentTaboos
        if (addedDishes.isNotEmpty() || favoritesAdded > 0) storage.saveDishes(mergedDishes)
        if (taboosChanged) storage.savePermanentTaboos(mergedTaboos)
        var next = current.copy(dishes = mergedDishes, permanentTaboos = mergedTaboos)
        if (taboosChanged) {
            next = next.copy(
                displayedDishId = null,
                isCommitted = false,
                lastResultId = null,
                pk = null,
                blindBoxDishIds = null
            )
        }
        uiState = next
        val parts = ArrayList<String>()
        if (addedDishes.size > 0) parts.add("新增 ${addedDishes.size} 道菜")
        if (favoritesAdded > 0) parts.add("新增 ${favoritesAdded} 个收藏")
        if (taboosChanged) parts.add("已合并常驻忌口")
        val message = if (parts.isEmpty()) "导入完成：没有新增内容（同名菜品已跳过）。" else "导入完成：" + parts.joinToString("、") + "。"
        return MenuImportResult(true, message)
    }

    fun startPk() {
        if (uiState.isRolling || uiState.mode != AppMode.FOOD) return
        refreshTimeState()
        val current = uiState
        val candidates = current.availableDishes
        if (candidates.size < 2) return
        val left = pickWeighted(candidates) ?: return
        val right = pickWeighted(candidates.filter { it.id != left.id }) ?: return
        uiState = current.copy(
            page = AppPage.PK,
            pk = PkState(
                leftDishId = left.id,
                rightDishId = right.id,
                usedDishIds = setOf(left.id, right.id)
            ),
            displayedDishId = null,
            isCommitted = false,
            lastResultId = null
        )
    }

    fun pickPkWinner(winnerDishId: String) {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val pk = current.pk ?: return
        if (pk.isFinished) return
        if (winnerDishId != pk.leftDishId && winnerDishId != pk.rightDishId) return

        val loserId = if (winnerDishId == pk.leftDishId) pk.rightDishId else pk.leftDishId
        val streak = if (pk.streakDishId == winnerDishId) pk.streakCount + 1 else 1
        if (streak >= PK_WINS_FOR_CHAMPION) {
            uiState = current.copy(
                pk = pk.copy(
                    streakDishId = winnerDishId,
                    streakCount = streak,
                    championId = winnerDishId
                )
            )
            return
        }

        val freshPool = current.availableDishes.filter { it.id != winnerDishId && it.id != loserId }
        val unusedPool = freshPool.filter { it.id !in pk.usedDishIds }
        val challengerPool = unusedPool.ifEmpty { current.availableDishes.filter { it.id != winnerDishId } }
        val challenger = pickWeighted(challengerPool) ?: return
        uiState = current.copy(
            pk = pk.copy(
                leftDishId = winnerDishId,
                rightDishId = challenger.id,
                streakDishId = winnerDishId,
                streakCount = streak,
                round = pk.round + 1,
                usedDishIds = pk.usedDishIds + challenger.id
            )
        )
    }

    /** PK 冠军点「就吃这个」后记入历史，并回到首页显示这一次已锁定的结果。 */
    fun acceptPkChampion() {
        if (uiState.isRolling) return
        refreshTimeState()
        val current = uiState
        val pk = current.pk ?: return
        val championId = pk.championId ?: return
        val dish = current.dishes.firstOrNull { it.id == championId } ?: return
        if (current.isCommitted) return
        val updatedHistory = (
            listOf(MealHistoryEntry(current.nowMillis, dish.name, dish.id, dish.category)) + current.history
        ).take(MAX_HISTORY_RECORDS)
        storage.saveHistory(updatedHistory)
        uiState = current.copy(
            history = updatedHistory,
            page = AppPage.HOME,
            displayedDishId = championId,
            isCommitted = true,
            lastResultId = championId,
            pk = null
        )
    }

    /** 按设置里的节奏缩放滚动间隔：快 0.55 倍、慢 1.7 倍，步数不变。 */
    private fun rollDelays(speed: RollSpeed): LongArray {
        val factor = when (speed) {
            RollSpeed.FAST -> 0.55f
            RollSpeed.STANDARD -> 1f
            RollSpeed.SLOW -> 1.7f
        }
        return ROLL_DELAYS.map { (it * factor).toLong() }.toLongArray()
    }

    private companion object {
        const val PK_WINS_FOR_CHAMPION = 3

        /** 前快后慢，总时长约 1.5 秒。 */
        val ROLL_DELAYS = longArrayOf(
            30, 30, 30, 31, 33, 35, 39, 44, 51,
            60, 71, 85, 101, 120, 143, 168, 198, 231
        )
    }
}
