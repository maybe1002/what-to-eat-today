package com.example.whattoeattoday

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import com.example.whattoeattoday.data.ThemeMode
import com.example.whattoeattoday.ui.WhatToEatApp
import com.example.whattoeattoday.ui.theme.WhatToEatTodayTheme

class MainActivity : ComponentActivity() {
    // Activity 作用域：屏幕旋转、深浅色切换或 Activity 重建后，菜单、历史和进行中的抽签状态都能保留。
    private val viewModel: WhatToEatViewModel by viewModels()

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        // 点桌面小组件主体进来时，总是回到首页（已在首页时保留当前模式与结果）。
        viewModel.navigateHome()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // 深浅模式由设置页决定：跟随系统 / 强制浅色 / 强制深色，
            // 与玻璃组件读到的 themeMode 保持一致。
            val themeMode = viewModel.uiState.settings.themeMode
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            WhatToEatTodayTheme(darkTheme = darkTheme) {
                // 状态栏 / 导航栏图标外观跟随应用深浅模式：深色时图标变白，浅色时变深。
                // 放在 SideEffect 里，设置页切换深浅模式后立即生效。
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.isAppearanceLightStatusBars = !darkTheme
                    controller.isAppearanceLightNavigationBars = !darkTheme
                }
                WhatToEatApp(viewModel = viewModel)
            }
        }
    }
}
