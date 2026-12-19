package com.example.whattoeattoday.widget

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import com.example.whattoeattoday.data.Dish
import com.example.whattoeattoday.data.MealSettings
import com.example.whattoeattoday.data.MealStorage
import com.example.whattoeattoday.data.ThemeMode
import com.example.whattoeattoday.data.dateKey
import com.example.whattoeattoday.data.matchesPermanentTaboo
import com.example.whattoeattoday.data.mealSceneForTime
import com.example.whattoeattoday.data.pickDishForMeal
import com.example.whattoeattoday.ui.DarkWarmGlassColors
import com.example.whattoeattoday.ui.LightWarmGlassColors
import com.example.whattoeattoday.ui.theme.GlassThemeConfig
import com.example.whattoeattoday.ui.theme.withAppearance

/** 小组件展示所需的快照；dish 为 null 时显示 emptyMessage。 */
data class WidgetSnapshot(
    val dish: Dish?,
    val emptyMessage: String? = null
)

/**
 * 小组件配色：直接从 App 的外观设置派生（深浅模式 / 强调色 / 自定义颜色），
 * 保证小组件与 App 是同一套视觉语言。
 */
data class WidgetPalette(
    val isDark: Boolean,
    /** 卡片底：把 App 的半透明白膜按不透明度叠到页面底色上，得到不透明近似色。 */
    val cardBackground: Color,
    /** 卡片 1dp 细边框色（外侧描边层）。 */
    val cardBorder: Color,
    /** 主文字（对应 glass.ink）。 */
    val ink: Color,
    /** 次要文字（对应 glass.inkSecondary）。 */
    val muted: Color,
    /** 顶部小标签颜色（对应强调色系的 selectedText）。 */
    val accentLabel: Color,
    /** 「换一个」按钮底色（对应 primaryStart）。 */
    val accentButton: Color,
    /** 「换一个」按钮文字（对应 primaryContent，浅色强调色下自动深色）。 */
    val accentButtonText: Color
)

/**
 * 小组件的推荐与「换一个」都直接读写同一份 SharedPreferences 点菜库。
 * 和 App 的抽签一样，尊重常驻忌口、今日忌口、7 天屏蔽、永久不吃，
 * 并使用同一套四因子抽签引擎（收藏 × 新鲜感 × 场合，排除当前展示的那道）。
 */
object WidgetRecommendationStore {
    private const val PREFS_NAME = "what_to_eat_today_preferences"
    private const val KEY_WIDGET_DISH_ID = "widget_recommendation_dish_id"
    private const val EMPTY_MESSAGE = "按当前的菜单与忌口筛选，已经没有可以推荐的菜。去 App 调整后再来换一个吧。"

    private fun preferences(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** 与 App 抽签池一致：菜库减去今日忌口、7 天屏蔽、永久不吃、常驻忌口（防重复由抽签引擎按权重处理）。 */
    private fun availableDishes(context: Context): List<Dish> {
        val storage = MealStorage(context)
        val dishes = storage.loadDishes()
        if (dishes.isEmpty()) return emptyList()

        val now = System.currentTimeMillis()
        val validIds = dishes.mapTo(HashSet()) { it.id }
        val excluded = storage.loadExcludedIds(dateKey(now)).filterTo(HashSet()) { it in validIds }
        val blocked = storage.loadBlocks(now)
            .filter { it.untilMillis > now && it.dishId in validIds }
            .mapTo(HashSet()) { it.dishId }
        val permanentBlocked = storage.loadPermanentBlockedIds().filterTo(HashSet()) { it in validIds }
        val taboos = storage.loadPermanentTaboos()

        return dishes.filterNot { dish ->
            dish.id in excluded ||
                dish.id in blocked ||
                dish.id in permanentBlocked ||
                dish.matchesPermanentTaboo(taboos)
        }
    }

    /** 读取 App 当前外观设置并派生小组件配色。 */
    fun readPalette(context: Context): WidgetPalette {
        val settings = MealStorage(context).loadSettings()
        return buildPalette(context, settings)
    }

    private fun buildPalette(context: Context, settings: MealSettings): WidgetPalette {
        val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val dark = when (settings.themeMode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        val base = if (dark) DarkWarmGlassColors else LightWarmGlassColors
        val colors = base.withAppearance(GlassThemeConfig.from(settings))

        // 把半透明白膜叠到页面底色上，得到不透明、接近 App 卡片的底色。
        val cardFill = colors.glassFillStart
        val cardBackground = blend(colors.background, cardFill)
        val cardBorder = if (dark) {
            blend(cardBackground, Color.White.copy(alpha = 0.16f))
        } else {
            blend(cardBackground, Color.Black.copy(alpha = 0.07f))
        }
        return WidgetPalette(
            isDark = dark,
            cardBackground = cardBackground,
            cardBorder = cardBorder,
            ink = colors.ink,
            muted = colors.inkSecondary,
            accentLabel = colors.selectedText,
            accentButton = colors.primaryStart,
            accentButtonText = colors.primaryContent
        )
    }

    /** 按 overlay 的 alpha 叠到不透明底色上，返回不透明合成色。 */
    private fun blend(base: Color, overlay: Color): Color {
        val alpha = overlay.alpha.coerceIn(0f, 1f)
        return Color(
            red = base.red * (1f - alpha) + overlay.red * alpha,
            green = base.green * (1f - alpha) + overlay.green * alpha,
            blue = base.blue * (1f - alpha) + overlay.blue * alpha,
            alpha = 1f
        )
    }

    /** 首次读取或点击「换一个」后读取：已保存的推荐仍在候选池中就保留，否则抽一道并写回。 */
    fun readSnapshot(context: Context): WidgetSnapshot {
        val available = availableDishes(context)
        if (available.isEmpty()) return WidgetSnapshot(null, EMPTY_MESSAGE)
        val prefs = preferences(context)
        val savedId = prefs.getString(KEY_WIDGET_DISH_ID, null)
        val saved = available.firstOrNull { it.id == savedId }
        if (saved != null) return WidgetSnapshot(saved)
        val chosen = pickAndPersist(context, prefs, available, savedId)
        return WidgetSnapshot(chosen)
    }

    /** 点「换一个」：重新读取 SharedPreferences 菜库，换一道不同的菜并保存为当前推荐。 */
    fun shuffle(context: Context): WidgetSnapshot {
        val prefs = preferences(context)
        val available = availableDishes(context)
        if (available.isEmpty()) {
            prefs.edit().remove(KEY_WIDGET_DISH_ID).apply()
            return WidgetSnapshot(null, EMPTY_MESSAGE)
        }
        val previousId = prefs.getString(KEY_WIDGET_DISH_ID, null)
        return WidgetSnapshot(pickAndPersist(context, prefs, available, previousId))
    }

    private fun pickAndPersist(
        context: Context,
        prefs: SharedPreferences,
        available: List<Dish>,
        previousId: String?
    ): Dish {
        val storage = MealStorage(context)
        val settings = storage.loadSettings()
        val now = System.currentTimeMillis()
        // 与 App 抽签共用四因子引擎：收藏 × 新鲜感 × 场合，并排除刚展示过的那道。
        val picked = pickDishForMeal(
            pool = available,
            scene = mealSceneForTime(now),
            antiRepeatEnabled = settings.antiRepeatEnabled,
            shownThisMeal = emptySet(),
            history = storage.loadHistory(),
            excludeDishId = previousId
        )?.dish
        val chosen = picked ?: available.firstOrNull { it.id != previousId } ?: available.first()
        prefs.edit().putString(KEY_WIDGET_DISH_ID, chosen.id).apply()
        return chosen
    }
}
