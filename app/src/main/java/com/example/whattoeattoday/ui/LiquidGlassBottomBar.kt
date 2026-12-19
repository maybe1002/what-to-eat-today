package com.example.whattoeattoday.ui

import android.content.res.Configuration
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whattoeattoday.AppPage
import com.example.whattoeattoday.ui.theme.WhatToEatTodayTheme
import kotlin.math.abs

/** 浅色模式下的未选中墨色：不是纯黑，带一点经过阳光的暖褐。 */
private val LiquidRestingInk = Color(0xFF2E2420)

/**
 * iOS Liquid Glass 风格的悬浮五槽底栏。
 *
 * 外层是一枚固定 68dp 高的胶囊，内部左右各留 8dp；四个普通槽位全部 weight(1f)
 * 等宽，中间 50dp 的暖橘红圆钮与胶囊共用同一条水平中轴，不再向上凸出。
 * 所有可按下的区域都使用 MutableInteractionSource + indication = null，
 * 不会出现 Material 的矩形 ripple。按住时用 collectIsPressedAsState 驱动
 * 图标和玻璃滑块的 0.92 弹性微缩。
 *
 * 滑块仍由 animateDpAsState + spring(dampingRatio = 0.72f,
 * stiffness = Spring.StiffnessMediumLow) 驱动；移动过程中横向稍拉长、纵向稍压扁，
 * 父容器先按胶囊形状裁切，所以任何一帧都不会露出生硬的矩形边界。
 */
@Composable
fun LiquidGlassBottomBar(
    selectedPage: AppPage,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSelectPage: (AppPage) -> Unit = {},
    onQuickDraw: () -> Unit = {},
    /** 触感总开关：关闭后切换槽位与一键抽签都不再震动。 */
    hapticEnabled: Boolean = true
) {
    val colors = rememberWarmGlassColors()
    val haptic = LocalHapticFeedback.current
    val panelShape = RoundedCornerShape(50)

    // 版面常量：所有槽位和滑块位置都从同一组尺寸推导，避免手动偏移造成误差。
    val barHeight = 68.dp
    val orbSize = 50.dp
    val horizontalInset = 8.dp
    val sliderInsetY = 6.dp
    val sliderHeight = barHeight - sliderInsetY * 2

    val homeInteraction = remember { MutableInteractionSource() }
    val menuInteraction = remember { MutableInteractionSource() }
    val pkInteraction = remember { MutableInteractionSource() }
    val historyInteraction = remember { MutableInteractionSource() }
    val quickInteraction = remember { MutableInteractionSource() }

    val homePressed by homeInteraction.collectIsPressedAsState()
    val menuPressed by menuInteraction.collectIsPressedAsState()
    val pkPressed by pkInteraction.collectIsPressedAsState()
    val historyPressed by historyInteraction.collectIsPressedAsState()
    val anyTabPressed = homePressed || menuPressed || pkPressed || historyPressed
    val sliderPressScale by animateFloatAsState(
        targetValue = if (anyTabPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "liquidSliderPress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        // 只在最外层的圆角胶囊内绘制并裁切，滑块滑动时不会溢出成方形。
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .shadow(
                    elevation = 22.dp,
                    shape = panelShape,
                    clip = false,
                    ambientColor = colors.glassShadow,
                    spotColor = colors.glassShadow
                )
                .clip(panelShape)
                .background(
                    Brush.verticalGradient(listOf(colors.dockFillStart, colors.dockFillEnd)),
                    panelShape
                )
                .border(
                    0.5.dp,
                    Brush.verticalGradient(listOf(colors.dockBorderStart, colors.dockBorderEnd)),
                    panelShape
                )
                // 内侧左上角 1.dp 白色高光（等效 CSS inset 1px 1px #fff8）。
                .innerGlassHighlight(panelShape)
        ) {
            val slotWidth: Dp = (maxWidth - horizontalInset * 2 - orbSize) / 4
            val targetCentre = when (selectedPage) {
                AppPage.HOME -> horizontalInset + slotWidth / 2
                AppPage.MENU -> horizontalInset + slotWidth * 1.5f
                AppPage.PK -> horizontalInset + slotWidth * 2 + orbSize + slotWidth / 2
                AppPage.HISTORY -> maxWidth - horizontalInset - slotWidth / 2
                // 设置页不挂底栏，这一分支只为穷尽匹配；沿用首页位置。
                AppPage.SETTINGS -> horizontalInset + slotWidth / 2
            }
            val animatedCentre by animateDpAsState(
                targetValue = targetCentre,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "liquidBottomBarSlide"
            )

            // 目标位置与当前动画位置之间的距离就是「运动强度」：
            // 切换 Tab 的瞬间最大，滑到位的瞬间归零。
            val slideDistance = abs(animatedCentre.value - targetCentre.value)
            val motionProgress by animateFloatAsState(
                targetValue = (slideDistance / (slotWidth.value.coerceAtLeast(1f) * 0.45f)).coerceIn(0f, 1f),
                animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
                label = "liquidBottomBarMotion"
            )

            // 水滴形变：横向轻微拉长、纵向微微膨胀，停下后弹性收拢。
            val liquidScaleX by animateFloatAsState(
                targetValue = 1f + motionProgress * 0.14f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
                label = "liquidSliderScaleX"
            )
            val liquidScaleY by animateFloatAsState(
                targetValue = 1f + motionProgress * 0.20f,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
                label = "liquidSliderScaleY"
            )

            var sliderSize by remember { mutableStateOf(IntSize.Zero) }

            // 液态玻璃滑块：静止时是干净通透的浅玻璃透镜，滑动时产生水滴形变与棱镜色散。
            // 形变与色散都作用在滑块自己的玻璃层上，底栏文字始终清晰锐利。
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            (animatedCentre - slotWidth / 2).roundToPx(),
                            sliderInsetY.roundToPx()
                        )
                    }
                    .width(slotWidth)
                    .height(sliderHeight)
                    .onSizeChanged { sliderSize = it }
                    .shadow(
                        // 滑动胶囊只留极轻的中性淡影，绝不用主题色 / 高不透明度黑做投影，
                        // 「首页」二字正下方保持干净清透。
                        elevation = 2.dp,
                        shape = panelShape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.04f),
                        spotColor = Color.Black.copy(alpha = 0.04f)
                    )
                    .graphicsLayer {
                        scaleX = liquidScaleX * sliderPressScale
                        scaleY = liquidScaleY * sliderPressScale
                    }
                    .graphicsLayer {
                        // API 33+ 的 AGSL：凸面透镜微折射 + 青-品微色散；低版本自动降级为 null。
                        renderEffect = LiquidGlassOptics.createEffect(sliderSize, motionProgress)
                    }
                    .clip(panelShape)
                    .background(
                        // 靠比底栏略亮一点的纯白填充凸显：浅色 0.96 → 0.88，深色 0.22 → 0.14。
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (colors.isDark) 0.22f else 0.96f),
                                Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.88f)
                            )
                        ),
                        panelShape
                    )
                    .border(
                        0.8.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (colors.isDark) 0.30f else 0.85f),
                                Color.White.copy(alpha = if (colors.isDark) 0.12f else 0.30f)
                            )
                        ),
                        panelShape
                    )
            ) {
                // 顶部亮白镜面高光弧线：凸面水滴的迎光面。
                Box(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(14.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (colors.isDark) 0.22f else 0.42f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // 四个等宽 Tab + 中间 50dp 圆钮的等宽空位；所有内容垂直居中。
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .height(barHeight)
                    .padding(horizontal = horizontalInset),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassTabItem(
                    label = "首页",
                    icon = AppIcons.Home,
                    selected = selectedPage == AppPage.HOME,
                    pressed = homePressed,
                    enabled = enabled,
                    interaction = homeInteraction,
                    modifier = Modifier.weight(1f),
                    onClick = if (selectedPage != AppPage.HOME) {
                        {
                            if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectPage(AppPage.HOME)
                        }
                    } else ({})
                )
                LiquidGlassTabItem(
                    label = "菜单",
                    icon = AppIcons.MenuBook,
                    selected = selectedPage == AppPage.MENU,
                    pressed = menuPressed,
                    enabled = enabled,
                    interaction = menuInteraction,
                    modifier = Modifier.weight(1f),
                    onClick = if (selectedPage != AppPage.MENU) {
                        {
                            if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectPage(AppPage.MENU)
                        }
                    } else ({})
                )
                Spacer(Modifier.width(orbSize))
                LiquidGlassTabItem(
                    label = "PK",
                    icon = AppIcons.Duel,
                    selected = selectedPage == AppPage.PK,
                    pressed = pkPressed,
                    enabled = enabled,
                    interaction = pkInteraction,
                    modifier = Modifier.weight(1f),
                    onClick = if (selectedPage != AppPage.PK) {
                        {
                            if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectPage(AppPage.PK)
                        }
                    } else ({})
                )
                LiquidGlassTabItem(
                    label = "历史",
                    icon = AppIcons.History,
                    selected = selectedPage == AppPage.HISTORY,
                    pressed = historyPressed,
                    enabled = enabled,
                    interaction = historyInteraction,
                    modifier = Modifier.weight(1f),
                    onClick = if (selectedPage != AppPage.HISTORY) {
                        {
                            if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectPage(AppPage.HISTORY)
                        }
                    } else ({})
                )
            }

            // 与胶囊同一条水平中轴的圆形主按钮：居中嵌入，不向上突出、不用 offset。
            LiquidQuickDrawOrb(
                modifier = Modifier.align(Alignment.Center),
                enabled = enabled,
                interaction = quickInteraction,
                hapticEnabled = hapticEnabled,
                onClick = onQuickDraw
            )
        }
    }
}

/**
 * 单个普通槽位。圆角裁切位于 selectable 之前；indication 严格为 null，
 * 不注册任何 Material 矩形涟漪。按住时仅图标缩到 0.92 并由父层缩放滑块。
 */
@Composable
private fun RowScope.LiquidGlassTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    pressed: Boolean,
    enabled: Boolean,
    interaction: MutableInteractionSource,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = rememberWarmGlassColors()
    val selectedFraction by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "liquidTabSelection"
    )
    val iconColor = lerp(
        if (colors.isDark) colors.ink else LiquidRestingInk,
        colors.selectedText,
        selectedFraction
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "liquidTabPress"
    )

    Column(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(50))
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Tab,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .alpha(if (enabled) 1f else 0.55f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = iconColor,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * 中间 50dp 的暖橘红圆形主按钮。精确居中嵌在外胶囊内，没有向上凸起的偏移。
 * 点击使用同一套 MutableInteractionSource + indication = null；按压缩至 0.92 后弹性回弹。
 */
@Composable
private fun LiquidQuickDrawOrb(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    interaction: MutableInteractionSource,
    hapticEnabled: Boolean,
    onClick: () -> Unit
) {
    val colors = rememberWarmGlassColors()
    val haptic = LocalHapticFeedback.current
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium),
        label = "liquidQuickDrawPress"
    )

    Box(
        modifier = modifier
            .size(50.dp)
            .alpha(if (enabled) 1f else 0.52f)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = 7.dp,
                shape = CircleShape,
                clip = false,
                // primaryShadow 已在 GlassTheme 收敛为 0.22 的同色系柔和阴影。
                ambientColor = colors.primaryShadow,
                spotColor = colors.primaryShadow
            )
            .clip(CircleShape)
            .background(
                // 实心强调色：干净纯色，不做金属感渐变。
                SolidColor(colors.primaryStart),
                CircleShape
            )
            .border(
                0.5.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.18f),
                        Color.Transparent
                    )
                ),
                CircleShape
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = null
            ) {
                if (enabled) {
                    if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            }
            .semantics { contentDescription = "一键随机抽签" },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = AppIcons.Dice,
            contentDescription = null,
            tint = colors.primaryContent,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 150)
@Composable
private fun LiquidGlassBottomBarPreview() {
    WhatToEatTodayTheme {
        Box(Modifier.fillMaxSize()) {
            AnimatedWarmGlassBackground(Modifier.fillMaxSize())
            LiquidGlassBottomBar(
                selectedPage = AppPage.HOME,
                modifier = Modifier.align(Alignment.BottomCenter),
                onSelectPage = {},
                onQuickDraw = {}
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 150, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LiquidGlassBottomBarDarkPreview() {
    WhatToEatTodayTheme {
        Box(Modifier.fillMaxSize()) {
            AnimatedWarmGlassBackground(Modifier.fillMaxSize())
            LiquidGlassBottomBar(
                selectedPage = AppPage.PK,
                modifier = Modifier.align(Alignment.BottomCenter),
                onSelectPage = {},
                onQuickDraw = {}
            )
        }
    }
}
