package com.example.whattoeattoday.ui

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.Spring
import android.os.Build
import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whattoeattoday.data.ThemeMode
import com.example.whattoeattoday.ui.theme.LocalGlassTheme
import com.example.whattoeattoday.ui.theme.contentColorFor
import com.example.whattoeattoday.ui.theme.WhatToEatTodayTheme
import com.example.whattoeattoday.ui.theme.withAppearance
import kotlin.math.PI
import kotlin.math.sin

/**
 * 玻璃组件共用的暖色 token。浅色和深色只在这里切换，调用方不需要散落硬编码颜色。
 */
@Immutable
data class WarmGlassColors(
    val isDark: Boolean,
    val background: Color,
    val ink: Color,
    val inkSecondary: Color,
    val spotPeach: Color,
    val spotApricot: Color,
    val spotCoral: Color,
    val spotBerry: Color,
    val spotStrength: Float,
    val glassFillStart: Color,
    val glassFillMid: Color,
    val glassFillEnd: Color,
    val glassBorderStart: Color,
    val glassBorderMid: Color,
    val glassBorderEnd: Color,
    val glassGloss: Color,
    val glassShadow: Color,
    val chipFillStart: Color,
    val chipFillEnd: Color,
    val chipBorderStart: Color,
    val chipBorderEnd: Color,
    val chipText: Color,
    val selectedChip: Color,
    val selectedChipText: Color,
    /** 选中态图标与文字的颜色（底栏选中标签）；随强调色一起变化。 */
    val selectedText: Color,
    val primaryStart: Color,
    val primaryEnd: Color,
    val primaryContent: Color,
    val primaryShadow: Color,
    val secondaryFillStart: Color,
    val secondaryFillEnd: Color,
    val secondaryBorderStart: Color,
    val secondaryBorderEnd: Color,
    val secondaryContent: Color,
    val danger: Color,
    val disabledGlassStart: Color,
    val disabledGlassEnd: Color,
    val disabledText: Color,
    val dockFillStart: Color,
    val dockFillEnd: Color,
    val dockBorderStart: Color,
    val dockBorderEnd: Color,
    val dockContent: Color
)

internal val LightWarmGlassColors = WarmGlassColors(
    isDark = false,
    background = Color(0xFFF7F7F9),
    ink = Color(0xFF1C1C1E),
    inkSecondary = Color(0xFF6B6B70),
    spotPeach = Color(0xFFFFD9B8).copy(alpha = 0.55f),
    spotApricot = Color(0xFFFFE6BF).copy(alpha = 0.50f),
    spotCoral = Color(0xFFFFC3AC).copy(alpha = 0.60f),
    spotBerry = Color(0xFFF5C9C4).copy(alpha = 0.45f),
    spotStrength = 1f,
    glassFillStart = Color.White.copy(alpha = 0.24f),
    glassFillMid = Color.White.copy(alpha = 0.19f),
    glassFillEnd = Color.White.copy(alpha = 0.14f),
    glassBorderStart = Color.White.copy(alpha = 0.65f),
    glassBorderMid = Color.White.copy(alpha = 0.40f),
    glassBorderEnd = Color.White.copy(alpha = 0.18f),
    glassGloss = Color.White.copy(alpha = 0.10f),
    glassShadow = Color(0xFF000000).copy(alpha = 0.05f),
    chipFillStart = Color.White.copy(alpha = 0.28f),
    chipFillEnd = Color.White.copy(alpha = 0.16f),
    chipBorderStart = Color.White.copy(alpha = 0.65f),
    chipBorderEnd = Color.White.copy(alpha = 0.18f),
    chipText = Color(0xFF1C1C1E),
    selectedChip = Color(0xFFC84B28).copy(alpha = 0.90f),
    selectedChipText = Color.White,
    selectedText = Color(0xFFC84B28),
    primaryStart = Color(0xFFC54E25),
    primaryEnd = Color(0xFFB8421E),
    primaryContent = Color.White,
    primaryShadow = Color(0x66D45A2D),
    secondaryFillStart = Color.White.copy(alpha = 0.28f),
    secondaryFillEnd = Color.White.copy(alpha = 0.16f),
    secondaryBorderStart = Color.White.copy(alpha = 0.65f),
    secondaryBorderEnd = Color.White.copy(alpha = 0.18f),
    secondaryContent = Color(0xFF1C1C1E),
    danger = Color(0xFFB3261E),
    disabledGlassStart = Color(0xFF000000).copy(alpha = 0.04f),
    disabledGlassEnd = Color(0xFF000000).copy(alpha = 0.02f),
    disabledText = Color(0xFF9A9AA0),
    dockFillStart = Color.White.copy(alpha = 0.36f),
    dockFillEnd = Color.White.copy(alpha = 0.28f),
    dockBorderStart = Color.White.copy(alpha = 0.30f),
    dockBorderEnd = Color.White.copy(alpha = 0.06f),
    dockContent = Color(0xFF1C1C1E)
)

internal val DarkWarmGlassColors = WarmGlassColors(
    isDark = true,
    background = Color(0xFF121214),
    ink = Color(0xFFF2F2F4),
    inkSecondary = Color(0xFF9A9AA0),
    spotPeach = Color(0xFFE8C9A8).copy(alpha = 0.40f),
    spotApricot = Color(0xFFEAD4A8).copy(alpha = 0.36f),
    spotCoral = Color(0xFFD9A894).copy(alpha = 0.42f),
    spotBerry = Color(0xFFC9A6A2).copy(alpha = 0.32f),
    spotStrength = 1f,
    glassFillStart = Color.White.copy(alpha = 0.12f),
    glassFillMid = Color.White.copy(alpha = 0.10f),
    glassFillEnd = Color.White.copy(alpha = 0.08f),
    glassBorderStart = Color.White.copy(alpha = 0.18f),
    glassBorderMid = Color.White.copy(alpha = 0.09f),
    glassBorderEnd = Color.White.copy(alpha = 0.10f),
    glassGloss = Color.White.copy(alpha = 0.08f),
    glassShadow = Color(0xFF000000).copy(alpha = 0.55f),
    chipFillStart = Color.White.copy(alpha = 0.12f),
    chipFillEnd = Color.White.copy(alpha = 0.08f),
    chipBorderStart = Color.White.copy(alpha = 0.16f),
    chipBorderEnd = Color.White.copy(alpha = 0.06f),
    chipText = Color(0xFFF2F2F4),
    selectedChip = Color(0xFFC84B28).copy(alpha = 0.90f),
    selectedChipText = Color.White,
    selectedText = Color(0xFFFF9D78),
    primaryStart = Color(0xFFC54E25),
    primaryEnd = Color(0xFFB8421E),
    primaryContent = Color.White,
    primaryShadow = Color(0x66D45A2D),
    secondaryFillStart = Color.White.copy(alpha = 0.12f),
    secondaryFillEnd = Color.White.copy(alpha = 0.08f),
    secondaryBorderStart = Color.White.copy(alpha = 0.16f),
    secondaryBorderEnd = Color.White.copy(alpha = 0.06f),
    secondaryContent = Color(0xFFF2F2F4),
    danger = Color(0xFFFFB4A8),
    disabledGlassStart = Color.White.copy(alpha = 0.06f),
    disabledGlassEnd = Color.White.copy(alpha = 0.03f),
    disabledText = Color(0xFF6E6E75),
    // 深色底栏胶囊略微提实，防止列表文字透上来与底栏文字打架。
    dockFillStart = Color.White.copy(alpha = 0.24f),
    dockFillEnd = Color.White.copy(alpha = 0.16f),
    dockBorderStart = Color.White.copy(alpha = 0.30f),
    dockBorderEnd = Color.White.copy(alpha = 0.06f),
    dockContent = Color(0xFFF2F2F4)
)

@Composable
fun rememberWarmGlassColors(): WarmGlassColors {
    val config = LocalGlassTheme.current
    val dark = when (config.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val base = if (dark) DarkWarmGlassColors else LightWarmGlassColors
    return remember(config, base) { base.withAppearance(config) }
}

/**
 * 全屏暖色底：奶油白 + 三个缓慢漂移的大径向光斑。
 * 光斑只画在最底层；所有玻璃卡片都叠在它上面，靠半透明色让光斑透出来。
 *
 * @param glowPulseKey 抽签定格时传一个非空的新 key（例如结果菜 id），光斑会轻微变亮、变暖约 300ms；
 * 抽签滚动时传 null 即可。
 */
/** 复用同一套液态玻璃表面：裁切 → 半透明填充 → 高光描边。无阴影、无默认底色。 */
fun Modifier.liquidGlassSurface(
    shape: Shape,
    fillBrush: Brush,
    borderBrush: Brush,
    borderWidth: Dp = 1.dp
): Modifier = this
    .clip(shape)
    .background(brush = fillBrush, shape = shape)
    .border(width = borderWidth, brush = borderBrush, shape = shape)

/**
 * 等效 CSS `box-shadow: inset 1px 1px #fff8`：
 * 沿容器内侧画一条 1.dp 的白色高光边，左上最亮（alpha 0.50），
 * 向右下渐隐到 0.08 → 透明。只在描边内侧显示，不会变成生硬的四周粗白框。
 */
fun Modifier.innerGlassHighlight(
    shape: Shape,
    width: Dp = 1.dp,
    startAlpha: Float = 0.24f,
    endAlpha: Float = 0.04f
): Modifier = drawWithContent {
    drawContent()
    val outline = shape.createOutline(size, layoutDirection, this)
    // 画 2 倍宽的描边再按容器形状裁切，只保留内侧一半，得到 1.dp 的内高光。
    val strokePx = width.toPx() * 2f
    clipPath(Path().apply { addOutline(outline) }) {
        drawOutline(
            outline = outline,
            brush = Brush.linearGradient(
                0f to Color.White.copy(alpha = startAlpha),
                0.45f to Color.White.copy(alpha = endAlpha),
                1f to Color.White.copy(alpha = 0f),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            ),
            style = Stroke(width = strokePx)
        )
    }
}

/** 液态玻璃控件的无波纹点击：indication = null 后按压反馈只靠 scale 动画。 */
@Composable
fun Modifier.liquidClickable(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    role: Role? = null,
    onClick: () -> Unit
): Modifier = this.clickable(
    interactionSource = interactionSource,
    indication = null,
    enabled = enabled,
    role = role,
    onClick = onClick
)

@Composable
fun AnimatedWarmGlassBackground(
    modifier: Modifier = Modifier,
    glowPulseKey: Any? = null,
    drinkTint: Float = 0f
) {
    val colors = rememberWarmGlassColors()
    val warmTea = drinkTint.coerceIn(0f, 1f)
    val coralGlow = lerp(colors.spotCoral, if (colors.isDark) Color(0xFFE8A15B).copy(alpha = 0.32f) else Color(0xFFFF9D5C).copy(alpha = 0.42f), warmTea)
    val peachGlow = lerp(colors.spotPeach, if (colors.isDark) Color(0xFFD99A4F).copy(alpha = 0.28f) else Color(0xFFFFC176).copy(alpha = 0.42f), warmTea)
    val apricotGlow = lerp(colors.spotApricot, if (colors.isDark) Color(0xFFB77C36).copy(alpha = 0.24f) else Color(0xFFFFCF7E).copy(alpha = 0.32f), warmTea)
    val berryGlow = lerp(colors.spotBerry, if (colors.isDark) Color(0xFFD98A67).copy(alpha = 0.20f) else Color(0xFFFFA183).copy(alpha = 0.24f), warmTea)
    val drift = rememberInfiniteTransition(label = "warmGlassDrift")
    val driftA by drift.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glassSpotDriftA"
    )
    val driftB by drift.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 29_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glassSpotDriftB"
    )
    val driftC by drift.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 35_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glassSpotDriftC"
    )
    val glowPulse = remember { Animatable(0f) }
    LaunchedEffect(glowPulseKey) {
        if (glowPulseKey != null) {
            glowPulse.snapTo(0f)
            glowPulse.animateTo(1f, tween(durationMillis = 110, easing = FastOutSlowInEasing))
            glowPulse.animateTo(0f, tween(durationMillis = 190, easing = FastOutSlowInEasing))
        }
    }

    // CSS 毛玻璃配方 `backdrop-filter: blur(28px) saturate(170%)` 的 Compose 原生等效：
    // RenderEffect 把“先高斯模糊、再 ColorMatrix 提饱和”串成一条链，只挂在
    // “没有文字的底层背景画布”上；顶栏 / 底栏 / 卡片自己的文字与图标不参与模糊，保持锐利。
    // Android 12+（API 31）走 GPU 渲染链；Android 11 及以下自动退回柔和半透明白膜，不崩。
    val blurRadiusPx = with(LocalDensity.current) { GlassBackdropEffect.BLUR_RADIUS_DP.dp.toPx() }
    val backdropEffect = remember(blurRadiusPx) { GlassBackdropEffect.create(blurRadiusPx) }
    val backdropBlurLayer = remember(backdropEffect) {
        if (backdropEffect != null) {
            Modifier.graphicsLayer { renderEffect = backdropEffect }
        } else {
            Modifier
        }
    }

    Canvas(modifier = modifier.fillMaxSize().then(backdropBlurLayer)) {
        drawRect(color = colors.background)

        val waveA = sin(driftA * 2f * PI.toFloat()).toFloat()
        val waveB = sin(driftB * 2f * PI.toFloat()).toFloat()
        val waveC = sin(driftC * 2f * PI.toFloat()).toFloat()
        val pulse = glowPulse.value
        val pulseAlpha = 1f + pulse * 0.18f

        // 暖珊瑚：屏幕中上部，从标题、筛选标签和卡片上缘背后透出颜色。
        drawWarmGlassGlow(
            center = Offset(
                x = size.width * (0.88f + 0.030f * waveA),
                y = size.height * (0.22f + 0.020f * waveB)
            ),
            radius = size.width * (0.72f + 0.025f * waveC),
            color = coralGlow,
            alpha = coralGlow.alpha * colors.spotStrength * pulseAlpha
        )
        // 蜜桃杏：大抽签卡片的左上到中部后方。
        drawWarmGlassGlow(
            center = Offset(
                x = size.width * (0.10f + 0.030f * waveB),
                y = size.height * (0.42f + 0.026f * waveC)
            ),
            radius = size.width * (0.80f + 0.025f * waveA),
            color = peachGlow,
            alpha = peachGlow.alpha * colors.spotStrength * pulseAlpha
        )
        // 柔和琥珀金：大卡片下缘与两张快捷小卡的后方。
        drawWarmGlassGlow(
            center = Offset(
                x = size.width * (0.82f + 0.028f * waveC),
                y = size.height * (0.60f + 0.020f * waveA)
            ),
            radius = size.width * (0.72f + 0.025f * waveB),
            color = apricotGlow,
            alpha = apricotGlow.alpha * colors.spotStrength * pulseAlpha
        )
        // 浅莓粉：底部悬浮 Dock 背后，让 Dock 的磨砂玻璃也能透出暖色。
        drawWarmGlassGlow(
            center = Offset(
                x = size.width * (0.22f + 0.040f * waveC),
                y = size.height * (0.92f + 0.020f * waveB)
            ),
            radius = size.width * (0.78f + 0.025f * waveA),
            color = berryGlow,
            alpha = berryGlow.alpha * colors.spotStrength * pulseAlpha
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWarmGlassGlow(
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = alpha.coerceIn(0f, 1f)),
                color.copy(alpha = (alpha * 0.88f).coerceIn(0f, 1f)),
                color.copy(alpha = (alpha * 0.62f).coerceIn(0f, 1f)),
                color.copy(alpha = (alpha * 0.26f).coerceIn(0f, 1f)),
                color.copy(alpha = 0f)
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

/**
 * 液态玻璃卡片：斜向半透明白色玻璃底 + 左上到右下的三重高光倒角描边，
 * 再加一条 20dp 的极薄顶部镜面反光带。整张卡不使用 blur，文字始终清晰锐利。
 *
 * @param settlePulseKey 抽签定格时传入结果菜 id（滚动中传 null），会做 1.00 -> 1.03 -> 1.00 的约 300ms 轻弹。
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    settlePulseKey: Any? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = rememberWarmGlassColors()
    val settlePulse = remember { Animatable(1f) }
    LaunchedEffect(settlePulseKey) {
        if (settlePulseKey != null) {
            settlePulse.snapTo(1f)
            settlePulse.animateTo(
                targetValue = 1.03f,
                animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
            )
            settlePulse.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = settlePulse.value
                scaleY = settlePulse.value
            }
            // 注意：这里不再使用 Modifier.shadow。深色模式下带半透明自定义阴影色的
            // elevation 阴影会在卡片内部画出一块直角亮色矩形伪影；卡片只保留
            // 最外层一层圆角填充 + 0.8dp 高光细边，轮廓靠对比度和描边区分。
            .liquidGlassSurface(
                shape = shape,
                fillBrush = Brush.linearGradient(
                    colors = listOf(colors.glassFillStart, colors.glassFillMid, colors.glassFillEnd)
                ),
                borderBrush = Brush.linearGradient(
                    colors = listOf(colors.glassBorderStart, colors.glassBorderMid, colors.glassBorderEnd)
                ),
                borderWidth = 0.8.dp
            )
            .padding(contentPadding)
    ) {
        // 整张卡片只有这一层圆角薄白膜 + 细高光边，内部文字与按钮全部位于透明容器中。
        content()
    }
}

/**
 * 玻璃胶囊筛选标签。选中填充 #C84B28 / alpha 0.85 会做 200ms 过渡；未选中保留玻璃渐变与细高光边。
 * 通过 Modifier.selectable 提供选中语义，禁用时整体降低不透明度，但保留形状与清晰文字。
 */
@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color? = null
) {
    val colors = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val selection by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassChipSelection"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "glassChipPressScale"
    )

    // 选中态：极淡同色 tint（selectedChip 本身已带 12% / 20% 透明度）+ 高对比同色系文字，
    // 不再涂满整块实心色，也不加粗白描边。
    val fillStart = lerp(colors.chipFillStart, colors.selectedChip, selection)
    val fillEnd = lerp(colors.chipFillEnd, colors.selectedChip, selection)
    val borderStart = lerp(colors.chipBorderStart, colors.selectedChip.copy(alpha = 0f), selection)
    val borderEnd = lerp(colors.chipBorderEnd, colors.selectedChip.copy(alpha = 0f), selection)
    val textColor = lerp(contentColor ?: colors.chipText, colors.selectedChipText, selection)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.50f
            }
            .shadow(
                elevation = 3.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = colors.glassShadow,
                spotColor = colors.glassShadow
            )
            .liquidGlassSurface(
                shape = CircleShape,
                fillBrush = Brush.verticalGradient(colors = listOf(fillStart, fillEnd)),
                borderBrush = Brush.verticalGradient(colors = listOf(borderStart, borderEnd)),
                borderWidth = 0.8.dp
            )
            .liquidClickable(
                interactionSource = interaction,
                enabled = enabled,
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { this.selected = selected }
            .heightIn(min = 36.dp)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

/**
 * 液态玻璃开关：轨道是圆润的玻璃胶囊，圆钮在 Spring 驱动下平滑滑动并轻微回弹。
 * 用 checked / onCheckedChange 即可替换 Material3 Switch，启用/禁用行为不变。
 */
@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null
) {
    val colors = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val onFraction by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "liquidSwitchOnFraction"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "liquidSwitchThumb"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "liquidSwitchPress"
    )
    // 关态轨道：浅色页面上用一层清晰可见的中性灰（黑 14% → 9%），深色页面用白 20% → 14%，
    // 保证白色圆钮压在轨道上边界分明；开态再过渡到强调色渐变。
    val offStart = if (colors.isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.14f)
    val offEnd = if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.09f)
    val trackStart = lerp(offStart, colors.primaryStart, onFraction)
    val trackEnd = lerp(offEnd, colors.primaryEnd, onFraction)
    val topEdge = lerp(
        if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.06f),
        Color.White.copy(alpha = 0.48f),
        onFraction
    )
    val bottomEdge = lerp(
        if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.03f),
        Color.White.copy(alpha = 0.12f),
        onFraction
    )
    // 圆钮投影比卡片阴影略深，白色圆钮即使停在灰色轨道上也有立体层次。
    val thumbShadow = if (colors.isDark) Color.Black.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.20f)

    Box(
        modifier = modifier
            .width(52.dp)
            .height(32.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.52f
            }
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = colors.glassShadow,
                spotColor = colors.glassShadow
            )
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(trackStart, trackEnd)), CircleShape)
            .border(
                1.dp,
                Brush.verticalGradient(listOf(topEdge, bottomEdge)),
                CircleShape
            )
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
                interactionSource = interaction,
                indication = null
            )
            .semantics {
                if (contentDescription != null) this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .size(26.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = thumbShadow,
                    spotColor = thumbShadow
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(Color.White, Color(0xFFF2F2F5))),
                    CircleShape
                )
                .border(0.5.dp, Color.White.copy(alpha = 0.90f), CircleShape)
        )
    }
}

/**
 * 首页主按钮：暖橘红渐变胶囊 + 极细外轮廓高光 + 同色柔影，按下 0.97 回弹。内部保持干净，没有横向白线。
 * enabled=false 时切换成低对比玻璃填充，仍保留高光边与描边，不会变成一块生硬纯灰。
 */
@Composable
fun GlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 620f),
        label = "glassPrimaryPressScale"
    )
    val shape = RoundedCornerShape(50)
    val fill = if (enabled) {
        // 实心强调色：干净纯色，不做上浅下深的金属感渐变。
        SolidColor(colors.primaryStart)
    } else {
        Brush.verticalGradient(listOf(colors.disabledGlassStart, colors.disabledGlassEnd))
    }
    val outline = if (enabled) {
        // 去掉四周生硬白描边：与填充同色，等于没有描边。
        SolidColor(colors.primaryStart)
    } else {
        Brush.verticalGradient(listOf(colors.glassBorderStart, colors.glassBorderEnd))
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = if (enabled) 8.dp else 4.dp,
                shape = shape,
                clip = false,
                // primaryShadow 在 withAppearance 里已统一收敛到 0.22 的同色系柔和阴影。
                ambientColor = if (enabled) colors.primaryShadow else colors.glassShadow,
                spotColor = if (enabled) colors.primaryShadow else colors.glassShadow
            )
            .liquidGlassSurface(shape = shape, fillBrush = fill, borderBrush = outline)
            .liquidClickable(
                interactionSource = interaction,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .heightIn(min = 58.dp)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (enabled) colors.primaryContent else disabledButtonText(colors),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )

    }
}

/** 禁用按钮文字：深色用白 65%，浅色用深炭黑 45%，柔和不刺眼又保持清晰可读。 */
private fun disabledButtonText(colors: WarmGlassColors): Color =
    if (colors.isDark) Color.White.copy(alpha = 0.65f) else Color(0xFF1C1C1E).copy(alpha = 0.45f)

/**
 * 半透明玻璃次按钮。「今天不吃它」通过 contentColor 传入 colors.danger 保留红色。
 * 与主按钮同样有很轻的按下回弹，但玻璃底不会抢走主按钮的视觉重量。
 */
@Composable
fun GlassSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color? = null
) {
    val colors = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "glassSecondaryPressScale"
    )
    val shape = RoundedCornerShape(50)
    val resolvedTextColor = if (enabled) {
        contentColor ?: colors.secondaryContent
    } else {
        disabledButtonText(colors)
    }
    val fill = Brush.verticalGradient(listOf(colors.secondaryFillStart, colors.secondaryFillEnd))
    val outline = Brush.linearGradient(
        listOf(colors.secondaryBorderStart, colors.secondaryBorderEnd)
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = 5.dp,
                shape = shape,
                clip = false,
                ambientColor = colors.glassShadow,
                spotColor = colors.glassShadow
            )
            .liquidGlassSurface(shape = shape, fillBrush = fill, borderBrush = outline, borderWidth = 0.8.dp)
            .liquidClickable(
                interactionSource = interaction,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .heightIn(min = 54.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = resolvedTextColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * 底部悬浮玻璃胶囊：水平外边距 24dp，带 navigationBarsPadding。
 * 三个入口固定为「菜单管理」「今天喝什么 / 今天吃什么」「历史记录」，每个都有图标和足够对比度的文字。
 */
@Composable
fun GlassFloatingDock(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onOpenMenu: () -> Unit = {},
    drinkMode: Boolean = false,
    onToggleDrinkMode: () -> Unit = {},
    onOpenHistory: () -> Unit = {}
) {
    val colors = rememberWarmGlassColors()
    val pill = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 6.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = pill,
                    clip = false,
                    ambientColor = colors.glassShadow,
                    spotColor = colors.glassShadow
                )
                .alpha(if (enabled) 1f else 0.56f)
                .clip(pill)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(colors.dockFillStart, colors.dockFillEnd)
                    ),
                    shape = pill
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(colors.dockBorderStart, colors.dockBorderEnd)
                    ),
                    shape = pill
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassDockItem(
                label = "菜单管理",
                icon = AppIcons.MenuBook,
                enabled = enabled,
                onClick = onOpenMenu,
                modifier = Modifier.weight(1f)
            )
            GlassDockItem(
                label = if (drinkMode) "今天吃什么" else "今天喝什么",
                icon = if (drinkMode) AppIcons.FoodBowl else AppIcons.DrinkCup,
                enabled = enabled,
                onClick = onToggleDrinkMode,
                modifier = Modifier.weight(1f)
            )
            GlassDockItem(
                label = "历史记录",
                icon = AppIcons.History,
                enabled = enabled,
                onClick = onOpenHistory,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RowScope.GlassDockItem(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = 600f),
        label = "glassDockPressScale"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .heightIn(min = 58.dp)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.dockContent,
            modifier = Modifier.size(23.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = colors.dockContent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

/** 二选一 PK 的本地自绘图标：两个相向的箭头，对应「左右对比」。 */
private val GlassDockDuelIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "GlassDockDuel",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(4.8f, 8.3f)
            lineTo(19.2f, 8.3f)
            moveTo(15.7f, 4.8f)
            lineTo(19.2f, 8.3f)
            lineTo(15.7f, 11.8f)
            moveTo(19.2f, 15.7f)
            lineTo(4.8f, 15.7f)
            moveTo(8.3f, 12.2f)
            lineTo(4.8f, 15.7f)
            lineTo(8.3f, 19.2f)
        }
    }.build()
}

/**
 * 双段模式开关：吃什么 / 喝什么。
 * 选中项是一枚干净纯白悬浮胶囊 + 柔和轻阴影，用主题色加粗文字区分选中，
 * 不再涂整块实心橘红；两段均无系统 ripple。
 */
@Composable
fun GlassModeSegmentedControl(
    drinkSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = rememberWarmGlassColors()
    val pill = CircleShape
    val selection by animateFloatAsState(
        targetValue = if (drinkSelected) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "glassModeSelection"
    )
    val foodInteraction = remember { MutableInteractionSource() }
    val drinkInteraction = remember { MutableInteractionSource() }
    val foodPressed by foodInteraction.collectIsPressedAsState()
    val drinkPressed by drinkInteraction.collectIsPressedAsState()
    val foodPress by animateFloatAsState(
        targetValue = if (foodPressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "glassModeFoodPress"
    )
    val drinkPress by animateFloatAsState(
        targetValue = if (drinkPressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "glassModeDrinkPress"
    )
    // 选中态：白色悬浮胶囊 + 主题色加粗文字（selectedText 已做对比度保护）。
    val accent = colors.selectedText
    val resting = colors.inkSecondary
    val foodColor = lerp(accent, resting, selection)
    val drinkColor = lerp(resting, accent, selection)
    val indicatorFill = if (colors.isDark) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.11f)))
    } else {
        Brush.verticalGradient(listOf(Color.White, Color.White.copy(alpha = 0.96f)))
    }
    val indicatorBorder = SolidColor(
        if (colors.isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.70f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .alpha(if (enabled) 1f else 0.55f)
            .shadow(elevation = 4.dp, shape = pill, clip = false, ambientColor = colors.glassShadow, spotColor = colors.glassShadow)
            .liquidGlassSurface(
                shape = pill,
                fillBrush = Brush.verticalGradient(listOf(colors.chipFillStart, colors.chipFillEnd)),
                borderBrush = Brush.verticalGradient(listOf(colors.chipBorderStart, colors.chipBorderEnd)),
                borderWidth = 0.8.dp
            )
            .padding(3.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val segmentWidth = (maxWidth - 4.dp) / 2
            val indicatorOffset by animateDpAsState(
                targetValue = if (drinkSelected) segmentWidth else 0.dp,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                label = "glassModeIndicatorOffset"
            )
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .shadow(elevation = 3.dp, shape = pill, clip = false, ambientColor = colors.glassShadow, spotColor = colors.glassShadow)
                    .liquidGlassSurface(
                        shape = pill,
                        fillBrush = indicatorFill,
                        borderBrush = indicatorBorder
                    )
                    .semantics { contentDescription = if (drinkSelected) "当前：喝什么" else "当前：吃什么" }
            )
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer { scaleX = foodPress; scaleY = foodPress }
                        .liquidClickable(foodInteraction, enabled, Role.Tab) { if (drinkSelected) onToggle() }
                        .semantics { selected = !drinkSelected },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "吃什么",
                        color = foodColor,
                        fontSize = 14.sp,
                        fontWeight = if (!drinkSelected) FontWeight.Bold else FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer { scaleX = drinkPress; scaleY = drinkPress }
                        .liquidClickable(drinkInteraction, enabled, Role.Tab) { if (!drinkSelected) onToggle() }
                        .semantics { selected = drinkSelected },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "喝什么",
                        color = drinkColor,
                        fontSize = 14.sp,
                        fontWeight = if (drinkSelected) FontWeight.Bold else FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Preview(name = "GlassComponents · Light", showBackground = true, widthDp = 390, heightDp = 860)
@Preview(
    name = "GlassComponents · Dark",
    showBackground = true,
    widthDp = 390,
    heightDp = 860,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun WarmGlassComponentsPreview() {
    WhatToEatTodayTheme {
        val colors = rememberWarmGlassColors()
        Box(Modifier.fillMaxSize()) {
            AnimatedWarmGlassBackground(Modifier.matchParentSize())
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 130.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "今天吃什么",
                    color = colors.ink,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "把选择交给一点点运气，今天也要好好吃饭。",
                    color = colors.inkSecondary,
                    fontSize = 15.sp
                )
                Text(
                    text = "想吃什么类型？",
                    color = colors.ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassChip(text = "全部", selected = true, onClick = {})
                    GlassChip(text = "米饭", selected = false, onClick = {})
                    GlassChip(text = "粉面", selected = false, onClick = {})
                    GlassChip(text = "快餐", selected = false, onClick = {})
                    GlassChip(text = "自己做", selected = false, onClick = {})
                }
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    settlePulseKey = "preview-result",
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.42f))
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                        ) {
                            Text("粉面", color = colors.inkSecondary, fontSize = 12.sp)
                        }
                        Text(
                            text = "上海葱油拌面",
                            color = colors.ink,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "就它了？你说了算。",
                            color = colors.inkSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
                GlassPrimaryButton(
                    text = "开始抽签",
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassSecondaryButton(
                        text = "再抽一次",
                        onClick = {},
                        modifier = Modifier.weight(1f)
                    )
                    GlassSecondaryButton(
                        text = "今天不吃它",
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        contentColor = colors.danger
                    )
                }
                GlassPrimaryButton(
                    text = "就吃这个",
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            GlassFloatingDock(
                modifier = Modifier.align(Alignment.BottomCenter),
                onOpenMenu = {},
                onToggleDrinkMode = {},
                onOpenHistory = {}
            )
        }
    }
}
