package com.example.whattoeattoday.ui

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.whattoeattoday.AppMode
import com.example.whattoeattoday.AppPage
import com.example.whattoeattoday.WhatToEatViewModel
import com.example.whattoeattoday.ui.theme.GlassThemeConfig
import com.example.whattoeattoday.ui.theme.LocalGlassTheme

/**
 * 应用根入口：负责全屏页面切换、抽签完成的震动，以及把设备传感器接到 ViewModel。
 * 页面状态全部来自 Activity 作用域的 WhatToEatViewModel，旋转屏幕/深浅色切换不会丢状态。
 */
@Composable
fun WhatToEatApp(viewModel: WhatToEatViewModel) {
    val state = viewModel.uiState
    // 外观配置统一在这里下发：玻璃组件和底栏都从 LocalGlassTheme 取色，
    // 所以换强调色、深浅模式、光斑或通透度都不需要逐页改造。
    CompositionLocalProvider(LocalGlassTheme provides GlassThemeConfig.from(state.settings)) {
        WhatToEatAppContent(viewModel = viewModel)
    }
}

@Composable
private fun WhatToEatAppContent(viewModel: WhatToEatViewModel) {
    val state = viewModel.uiState
    val haptic = LocalHapticFeedback.current
    val hasAccelerometer = rememberHasAccelerometer()
    var wasRolling by remember { mutableStateOf(false) }
    var showTabooDialog by rememberSaveable { mutableStateOf(false) }
    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 24) }.getOrNull()
    }
    DisposableEffect(toneGenerator) {
        onDispose { runCatching { toneGenerator?.release() } }
    }

    // 光斑随「吃什么 / 喝什么」模式缓慢过渡成暖茶色；文字本身始终不参与模糊。
    val drinkTint by animateFloatAsState(
        targetValue = if (state.mode == AppMode.DRINK) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "drinkGlassTint"
    )

    // 滚动过程中每换一道预览就轻咔嗒一下并给 TextHandleMove；节奏跟随后半段变长的延时自然放缓。
    val tickId: String? = if (state.isRolling) {
        if (state.mode == AppMode.DRINK) state.displayedDrinkId else state.displayedDishId
    } else null
    LaunchedEffect(tickId) {
        if (tickId != null && state.isRolling) {
            if (state.settings.drawSoundEnabled) {
                runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 18) }
            }
            if (state.settings.hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    // 停在最终结果的那一刻：比过程更扎实的一次 LongPress 震动和轻确认音。
    LaunchedEffect(state.isRolling) {
        if (state.isRolling) {
            wasRolling = true
        } else if (wasRolling) {
            if (state.displayedDish != null || state.displayedDrink != null) {
                if (state.settings.hapticEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                if (state.settings.drawSoundEnabled) {
                    runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 60) }
                }
            }
            wasRolling = false
        }
    }

    val shakeActive = state.page == AppPage.HOME &&
        state.settings.shakeEnabled &&
        hasAccelerometer &&
        !state.isRolling
    ShakeToDrawEffect(
        enabled = shakeActive,
        onShake = viewModel::onShake,
        hapticEnabled = state.settings.hapticEnabled
    )

    BackHandler(enabled = state.page != AppPage.HOME) {
        viewModel.navigateHome()
    }

    // iOS Liquid Glass 五槽底栏：左＝首页/菜单，中间嵌入的一键抽签，右＝PK/历史。
    val appBottomBar: @Composable () -> Unit = {
        LiquidGlassBottomBar(
            selectedPage = state.page,
            enabled = !state.isRolling,
            hapticEnabled = state.settings.hapticEnabled,
            onSelectPage = { page ->
                when (page) {
                    AppPage.HOME -> if (state.page != AppPage.HOME) viewModel.navigateHome()
                    AppPage.MENU -> if (state.page != AppPage.MENU) viewModel.navigateTo(AppPage.MENU)
                    AppPage.HISTORY -> if (state.page != AppPage.HISTORY) viewModel.navigateTo(AppPage.HISTORY)
                    AppPage.PK -> if (state.page != AppPage.PK) {
                        if (state.mode == AppMode.DRINK) {
                            if (state.page != AppPage.HOME) viewModel.navigateTo(AppPage.HOME)
                            viewModel.toggleHomeMode()
                        }
                        viewModel.navigateTo(AppPage.PK)
                    }
                    // 设置页不挂底栏，这里只为 when 穷尽匹配；真被点到就回到设置页。
                    AppPage.SETTINGS -> if (state.page != AppPage.SETTINGS) {
                        viewModel.navigateTo(AppPage.SETTINGS)
                    }
                }
            },
            onQuickDraw = {
                if (!state.isRolling) {
                    if (state.page != AppPage.HOME) viewModel.navigateHome()
                    viewModel.draw()
                }
            }
        )
    }

    when (state.page) {
        AppPage.HOME -> {
            if (state.mode == AppMode.DRINK) {
                DrinkHomeScreen(
                    state = state,
                    drinkTint = drinkTint,
                    bottomBar = appBottomBar,
                    hasAccelerometer = hasAccelerometer,
                    onDraw = viewModel::draw,
                    onDrawAgain = viewModel::drawAgain,
                    onAcceptDrink = viewModel::acceptCurrentDrink,
                    onSelectDrinkCategory = viewModel::selectDrinkCategory,
                    onShakeChange = viewModel::setShakeEnabled,
                    onToggleDrinkMode = viewModel::toggleHomeMode,
                    onOpenMenu = { viewModel.navigateTo(AppPage.MENU) },
                    onOpenHistory = { viewModel.navigateTo(AppPage.HISTORY) },
                    onOpenSettings = { viewModel.navigateTo(AppPage.SETTINGS) }
                )
            } else {
                HomeScreen(
                    state = state,
                    drinkTint = drinkTint,
                    hasAccelerometer = hasAccelerometer,
                    onDraw = viewModel::draw,
                    onDrawAgain = viewModel::drawAgain,
                    onAccept = viewModel::acceptCurrentDish,
                    onBan = viewModel::banCurrentDish,
                    onSelectCategory = viewModel::selectCategory,
                    onExcludeSpicy = viewModel::setExcludeSpicy,
                    onBudgetFilter = viewModel::setBudgetFilter,
                    onFollowMealTime = viewModel::setFollowMealTime,
                    onClearFineFilters = viewModel::clearFineFilters,
                    onAntiRepeatChange = viewModel::setAntiRepeatEnabled,
                    onShakeChange = viewModel::setShakeEnabled,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onClearExcluded = viewModel::clearTodayExcluded,
                    onOpenMenu = { viewModel.navigateTo(AppPage.MENU) },
                    onOpenHistory = { viewModel.navigateTo(AppPage.HISTORY) },
                    onOpenSettings = { viewModel.navigateTo(AppPage.SETTINGS) },
                    onStartPk = viewModel::startPk,
                    onBlock = viewModel::blockCurrentDish,
                    onBlockForever = viewModel::blockCurrentDishForever,
                    onUnblockPermanent = viewModel::unblockPermanentDish,
                    onPickDish = viewModel::pickDishManually,
                    onAbandon = viewModel::abandonCurrentMeal,
                    onOpenBlindBox = viewModel::openBlindBox,
                    onToggleDrinkMode = viewModel::toggleHomeMode,
                    onUnblockDish = viewModel::unblockDish,
                    onOpenTaboo = { showTabooDialog = true },
                    bottomBar = appBottomBar
                )
            }
        }

        AppPage.MENU -> MenuManagementScreen(
            state = state,
            onBack = viewModel::navigateHome,
            onSaveDish = viewModel::saveDish,
            onDeleteDish = viewModel::deleteDish,
            onRestoreDefaults = viewModel::restoreDefaultDishes,
            onToggleFavorite = viewModel::toggleFavorite,
            onSyncBuiltInDishes = viewModel::syncBuiltInDishes,
            onOpenTaboo = { showTabooDialog = true },
            onDrawSoundChange = viewModel::setDrawSoundEnabled,
            onImportMenu = viewModel::importMenu,
            bottomBar = appBottomBar
        )

        AppPage.HISTORY -> HistoryScreen(
            state = state,
            onBack = viewModel::navigateHome,
            onClearHistory = viewModel::clearHistory,
            bottomBar = appBottomBar
        )

        AppPage.SETTINGS -> SettingsScreen(
            state = state,
            onBack = viewModel::navigateHome,
            onThemeModeChange = viewModel::setThemeMode,
            onAccentToneChange = viewModel::setAccentTone,
            onCustomAccentChange = viewModel::setCustomAccentColor,
            onSpotStrengthChange = viewModel::setSpotStrength,
            onGlassOpacityChange = viewModel::setGlassOpacity,
            onRollSpeedChange = viewModel::setRollSpeed,
            onHapticChange = viewModel::setHapticEnabled,
            onDrawSoundChange = viewModel::setDrawSoundEnabled,
            onShakeChange = viewModel::setShakeEnabled,
            onAntiRepeatChange = viewModel::setAntiRepeatEnabled
        )

        AppPage.PK -> PkScreen(
            state = state,
            onBack = viewModel::navigateHome,
            onPickWinner = viewModel::pickPkWinner,
            onAcceptChampion = viewModel::acceptPkChampion,
            onRestartPk = viewModel::startPk,
            bottomBar = appBottomBar
        )
    }

    if (state.page == AppPage.HOME && state.mode == AppMode.FOOD && state.blindBoxDishIds != null) {
        BlindBoxDialog(
            state = state,
            onDismiss = viewModel::closeBlindBox,
            onReshuffle = viewModel::reshuffleBlindBox,
            onChoose = viewModel::chooseBlindBoxDish
        )
    }

    if (showTabooDialog) {
        PermanentTabooDialog(
            state = state,
            onDismiss = { showTabooDialog = false },
            onTogglePreset = viewModel::togglePermanentTabooPreset,
            onAddKeyword = viewModel::addPermanentTabooKeyword,
            onRemoveKeyword = viewModel::removePermanentTabooKeyword,
            onClearAll = viewModel::clearPermanentTaboos
        )
    }
}
@Composable
internal fun WarmGlassScaffold(
    glowPulseKey: Any? = null,
    drinkTint: Float = 0f,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val glass = rememberWarmGlassColors()
    Box(Modifier.fillMaxSize()) {
        AnimatedWarmGlassBackground(
            modifier = Modifier.fillMaxSize(),
            glowPulseKey = glowPulseKey,
            drinkTint = drinkTint
        )
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = bottomBar,
            content = { _ ->
                // 状态栏上边距：读系统栏 inset（像素），再用当前 Density 换算成 Dp。
                // 不依赖不同 Compose 版本的 PaddingValues 扩展，padding 与 height 都吃 Dp。
                val density = LocalDensity.current
                val topInset = with(density) { WindowInsets.systemBars.getTop(density).toDp() }
                Box(Modifier.fillMaxSize()) {
                    // 内容只吃系统栏的上边距：下边距留空，滚动内容可以从悬浮底栏下面穿过去。
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(top = topInset)
                    ) {
                        content(PaddingValues(top = 0.dp, bottom = 0.dp))
                    }
                    // 顶部羽化：内容向上滚时像浸进牛奶磨砂玻璃，不会出现生硬的横线切割。
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(topInset.coerceAtLeast(24.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        glass.background.copy(alpha = 0.86f),
                                        glass.background.copy(alpha = 0.62f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    // 底部渐隐遮罩：从透明过渡到页面底色 0.88，覆盖在底栏正后方，
                    // 滚动到这里的列表文字柔和淡出，不再与底栏文字直接重叠。
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.30f to glass.background.copy(alpha = 0.45f),
                                    0.62f to glass.background.copy(alpha = 0.86f),
                                    1f to glass.background.copy(alpha = 0.88f)
                                )
                            )
                    )
                }
            }
        )
    }
}
