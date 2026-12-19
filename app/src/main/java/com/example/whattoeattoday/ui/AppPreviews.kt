package com.example.whattoeattoday.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.whattoeattoday.AppMode
import com.example.whattoeattoday.AppPage
import com.example.whattoeattoday.WhatToEatUiState
import com.example.whattoeattoday.data.DEFAULT_DISHES
import com.example.whattoeattoday.data.DrinkSuggestion
import com.example.whattoeattoday.data.MealCategory
import com.example.whattoeattoday.data.MealHistoryEntry
import com.example.whattoeattoday.data.PkState
import com.example.whattoeattoday.ui.theme.WhatToEatTodayTheme

// ---------- Android Studio @Preview 示例 ----------

private fun previewHistory(): List<MealHistoryEntry> {
    val now = System.currentTimeMillis()
    return listOf(
        MealHistoryEntry(now - 12 * 60 * 1000L, "番茄牛腩盖饭", "default-rice-04", MealCategory.RICE),
        MealHistoryEntry(now - 25 * 60 * 60 * 1000L, "兰州牛肉面", "default-noodle-01", MealCategory.NOODLES),
        MealHistoryEntry(now - 49 * 60 * 60 * 1000L, "汉堡薯条", "default-fast-01", MealCategory.FAST_FOOD)
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 930, name = "首页 · 初始")
@Composable
private fun HomeIdlePreview() {
    WhatToEatTodayTheme {
        HomeScreen(
            state = WhatToEatUiState(dishes = DEFAULT_DISHES),
            hasAccelerometer = true
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 660, name = "首页 · 抽签中")
@Composable
private fun HomeRollingPreview() {
    WhatToEatTodayTheme {
        HomeScreen(
            state = WhatToEatUiState(
                dishes = DEFAULT_DISHES,
                displayedDishId = "default-noodle-01",
                isRolling = true
            ),
            hasAccelerometer = true
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900, name = "首页 · 抽中结果")
@Composable
private fun HomeResultPreview() {
    WhatToEatTodayTheme {
        HomeScreen(
            state = WhatToEatUiState(
                dishes = DEFAULT_DISHES,
                selectedCategory = MealCategory.HOMEMADE,
                displayedDishId = "default-homemade-02",
                lastResultId = "default-homemade-02"
            ),
            hasAccelerometer = true
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 930, name = "首页 · 全部被排除")
@Composable
private fun HomeEmptyPoolPreview() {
    val category = MealCategory.SOUP_SNACK
    val blocked = DEFAULT_DISHES.filter { it.category == category }.map { it.id }.toSet()
    WhatToEatTodayTheme {
        HomeScreen(
            state = WhatToEatUiState(
                dishes = DEFAULT_DISHES,
                selectedCategory = category,
                excludedIds = blocked
            ),
            hasAccelerometer = true
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 900,
    name = "首页 · 深色 · 无传感器",
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HomeDarkPreview() {
    WhatToEatTodayTheme {
        HomeScreen(
            state = WhatToEatUiState(
                dishes = DEFAULT_DISHES,
                displayedDishId = "default-fast-01",
                lastResultId = "default-fast-01"
            ),
            hasAccelerometer = false
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900, name = "菜单管理")
@Composable
private fun MenuManagementPreview() {
    WhatToEatTodayTheme {
        MenuManagementScreen(
            state = WhatToEatUiState(
                dishes = DEFAULT_DISHES,
                excludedIds = setOf("default-rice-03")
            ),
            onBack = {},
            onSaveDish = { _, _, _, _, _, _, _, _ -> null },
            onDeleteDish = {},
            onRestoreDefaults = {},
            onToggleFavorite = {},
            onSyncBuiltInDishes = { 0 }
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900, name = "历史记录 · 有数据")
@Composable
private fun HistoryPreview() {
    WhatToEatTodayTheme {
        HistoryScreen(
            state = WhatToEatUiState(dishes = DEFAULT_DISHES, history = previewHistory()),
            onBack = {},
            onClearHistory = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 820, name = "历史记录 · 空")
@Composable
private fun HistoryEmptyPreview() {
    WhatToEatTodayTheme {
        HistoryScreen(
            state = WhatToEatUiState(dishes = DEFAULT_DISHES),
            onBack = {},
            onClearHistory = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900, name = "二选一 PK · 对战中")
@Composable
private fun PkMatchPreview() {
    val pk = PkState(
        leftDishId = "default-noodle-01",
        rightDishId = "default-fast-03",
        streakDishId = "default-noodle-01",
        streakCount = 1,
        round = 2,
        usedDishIds = setOf("default-noodle-01", "default-fast-03")
    )
    WhatToEatTodayTheme {
        PkScreen(
            state = WhatToEatUiState(dishes = DEFAULT_DISHES, page = AppPage.PK, pk = pk),
            onBack = {},
            onPickWinner = {},
            onAcceptChampion = {},
            onRestartPk = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900, name = "二选一 PK · 今日赢家")
@Composable
private fun PkChampionPreview() {
    val pk = PkState(
        leftDishId = "default-homemade-01",
        rightDishId = "default-noodle-01",
        streakDishId = "default-homemade-01",
        streakCount = 3,
        round = 3,
        usedDishIds = setOf("default-homemade-01", "default-noodle-01"),
        championId = "default-homemade-01"
    )
    WhatToEatTodayTheme {
        PkScreen(
            state = WhatToEatUiState(dishes = DEFAULT_DISHES, page = AppPage.PK, pk = pk),
            onBack = {},
            onPickWinner = {},
            onAcceptChampion = {},
            onRestartPk = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900, name = "今天喝什么 · 结果")
@Composable
private fun DrinkHomePreview() {
    WhatToEatTodayTheme {
        DrinkHomeScreen(
            state = WhatToEatUiState(
                mode = AppMode.DRINK,
                displayedDrinkId = "default-drink-01",
                drinkSuggestion = DrinkSuggestion(ice = "少冰", sweetness = "三分糖")
            ),
            onDraw = {},
            onDrawAgain = {},
            onAcceptDrink = {},
            onSelectDrinkCategory = {},
            onShakeChange = {},
            onToggleDrinkMode = {},
            onOpenMenu = {},
            onOpenHistory = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900, name = "今天喝什么 · 空状态")
@Composable
private fun DrinkHomeIdlePreview() {
    WhatToEatTodayTheme {
        DrinkHomeScreen(state = WhatToEatUiState(mode = AppMode.DRINK))
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "盲盒三连抽")
@Composable
private fun BlindBoxPreview() {
    WhatToEatTodayTheme {
        BlindBoxDialog(
            state = WhatToEatUiState(
                blindBoxDishIds = listOf("default-rice-01", "default-noodle-01", "default-homemade-01")
            ),
            onDismiss = {},
            onReshuffle = {},
            onChoose = {}
        )
    }
}
