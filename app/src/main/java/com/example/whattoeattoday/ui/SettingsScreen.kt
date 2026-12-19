package com.example.whattoeattoday.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.whattoeattoday.WhatToEatUiState
import com.example.whattoeattoday.data.AccentTone
import com.example.whattoeattoday.data.DEFAULT_CUSTOM_ACCENT_COLOR
import com.example.whattoeattoday.data.GlassOpacity
import com.example.whattoeattoday.data.RollSpeed
import com.example.whattoeattoday.data.SpotStrength
import com.example.whattoeattoday.data.ThemeMode
import com.example.whattoeattoday.ui.theme.AccentVariant
import com.example.whattoeattoday.ui.theme.argbToHsv
import com.example.whattoeattoday.ui.theme.customAccentVariant
import com.example.whattoeattoday.ui.theme.hsvToArgb
import com.example.whattoeattoday.ui.theme.swatchColor
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * 六个低饱和的高级感快捷色：帮助用户一步到位选到不土、不荧光的基础色。
 */
private val QuickAccentColors = listOf(
    0xFF9CB4C8.toInt(), // 雾蓝
    0xFF7FA9A0.toInt(), // 青瓷
    0xFFC2A38B.toInt(), // 陶土
    0xFFB79AC6.toInt(), // 藕紫
    0xFFD2B48C.toInt(), // 沙金
    0xFFA8A29A.toInt()  // 岩灰
)

/**
 * 设置页：外观与抽签偏好。
 *
 * 外观只开放「色相 + 光斑 + 通透度 + 深浅模式」，玻璃质感、高光描边和奶油白底保持不变；
 * 所有可点元素统一走 indication = null + clip + 按压缩放，不出现矩形涟漪。
 */
@Composable
internal fun SettingsScreen(
    state: WhatToEatUiState,
    onBack: () -> Unit = {},
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onAccentToneChange: (AccentTone) -> Unit = {},
    onSpotStrengthChange: (SpotStrength) -> Unit = {},
    onGlassOpacityChange: (GlassOpacity) -> Unit = {},
    onRollSpeedChange: (RollSpeed) -> Unit = {},
    onHapticChange: (Boolean) -> Unit = {},
    onDrawSoundChange: (Boolean) -> Unit = {},
    onShakeChange: (Boolean) -> Unit = {},
    onAntiRepeatChange: (Boolean) -> Unit = {},
    onCustomAccentChange: (Int) -> Unit = {}
) {
    val glass = rememberWarmGlassColors()
    val settings = state.settings
    val rolling = state.isRolling
    var showCustomColorDialog by rememberSaveable { mutableStateOf(false) }

    WarmGlassScaffold(glowPulseKey = null, drinkTint = 0f) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    // 打开取色面板时，对背后的整个页面做一层真实高斯模糊（Android 12+）。
                    // 低版本系统自动退化为遮罩，不会崩溃。
                    .then(if (showCustomColorDialog) Modifier.blur(18.dp) else Modifier)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 纯白圆形悬浮返回钮：8dp 柔和淡阴影、无描边，细线圆角箭头用 Canvas 严格居中。
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                clip = false,
                                ambientColor = Color.Black.copy(alpha = 0.08f),
                                spotColor = Color.Black.copy(alpha = 0.08f)
                            )
                            .clip(CircleShape)
                            .background(Color.White)
                            .glassIconClickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(20.dp)) {
                            val arrowColor = Color(0xFF1C1C1E)
                            val stroke = 1.8.dp.toPx()
                            val cy = size.height / 2f
                            val tipX = size.width * 0.10f
                            val tailX = size.width * 0.90f
                            // 箭杆
                            drawLine(
                                color = arrowColor,
                                start = Offset(tipX, cy),
                                end = Offset(tailX, cy),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                            // 箭头两翼：与箭杆在左端汇合，圆角端点
                            val wingX = tipX + (tailX - tipX) * 0.36f
                            val wingHalf = size.height * 0.22f
                            drawLine(
                                color = arrowColor,
                                start = Offset(wingX, cy - wingHalf),
                                end = Offset(tipX, cy),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = arrowColor,
                                start = Offset(wingX, cy + wingHalf),
                                end = Offset(tipX, cy),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "设置",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = glass.ink
                    )
                }
                Spacer(Modifier.height(18.dp))

                SettingsSection("外观") {
                    SettingsLabel("强调色", "只换色相，奶油白底与玻璃质感保持不变")
                    Spacer(Modifier.height(10.dp))
                    AccentSwatchRow(
                        tones = AccentTone.entries.filter { it != AccentTone.CUSTOM },
                        selected = settings.accentTone,
                        customColor = settings.customAccentColor,
                        enabled = !rolling,
                        onSelect = onAccentToneChange,
                        onCustomClick = { showCustomColorDialog = true }
                    )
                    Spacer(Modifier.height(16.dp))
                    SettingsLabel("深浅模式")
                    Spacer(Modifier.height(8.dp))
                    SettingsChoiceRow(
                        options = ThemeMode.entries.map { it.label },
                        selectedIndex = ThemeMode.entries.indexOf(settings.themeMode),
                        enabled = !rolling,
                        onSelect = { onThemeModeChange(ThemeMode.entries[it]) }
                    )
                    Spacer(Modifier.height(16.dp))
                    SettingsLabel("背景光斑")
                    Spacer(Modifier.height(8.dp))
                    SettingsChoiceRow(
                        options = SpotStrength.entries.map { it.label },
                        selectedIndex = SpotStrength.entries.indexOf(settings.spotStrength),
                        enabled = !rolling,
                        onSelect = { onSpotStrengthChange(SpotStrength.entries[it]) }
                    )
                    Spacer(Modifier.height(16.dp))
                    SettingsLabel("玻璃通透度")
                    Spacer(Modifier.height(8.dp))
                    SettingsChoiceRow(
                        options = GlassOpacity.entries.map { it.label },
                        selectedIndex = GlassOpacity.entries.indexOf(settings.glassOpacity),
                        enabled = !rolling,
                        onSelect = { onGlassOpacityChange(GlassOpacity.entries[it]) }
                    )
                }

                Spacer(Modifier.height(14.dp))

                SettingsSection("抽签与反馈") {
                    SettingsSwitchRow(
                        title = "抽签音效",
                        description = "滚动时的轻量步进音",
                        checked = settings.drawSoundEnabled,
                        enabled = !rolling,
                        onCheckedChange = onDrawSoundChange
                    )
                    SettingsSwitchRow(
                        title = "震动反馈",
                        description = "抽签步进、定格确认与底栏切换的触感",
                        checked = settings.hapticEnabled,
                        enabled = !rolling,
                        onCheckedChange = onHapticChange
                    )
                    SettingsSwitchRow(
                        title = "摇一摇抽签",
                        description = "摇动手机直接开始抽签",
                        checked = settings.shakeEnabled,
                        enabled = !rolling,
                        onCheckedChange = onShakeChange
                    )
                    SettingsSwitchRow(
                        title = "刚吃过的少抽到",
                        description = "刚吃过的菜冷却降权，按顿数慢慢恢复",
                        checked = settings.antiRepeatEnabled,
                        enabled = !rolling,
                        onCheckedChange = onAntiRepeatChange
                    )
                    Spacer(Modifier.height(12.dp))
                    SettingsLabel("抽签节奏")
                    Spacer(Modifier.height(8.dp))
                    SettingsChoiceRow(
                        options = RollSpeed.entries.map { it.label },
                        selectedIndex = RollSpeed.entries.indexOf(settings.rollSpeed),
                        enabled = !rolling,
                        onSelect = { onRollSpeedChange(RollSpeed.entries[it]) }
                    )
                }

                Spacer(Modifier.height(18.dp))
                Text(
                    text = "所有偏好都保存在这台设备上。",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.inkSecondary.copy(alpha = 0.75f)
                )
                Spacer(Modifier.height(40.dp))
            }

            if (showCustomColorDialog) {
                CustomColorOverlay(
                    initialColor = settings.customAccentColor,
                    onDismiss = { showCustomColorDialog = false },
                    onConfirm = { color ->
                        onCustomAccentChange(color)
                        showCustomColorDialog = false
                    },
                    onLiveChange = onCustomAccentChange
                )
            }
        }
    }
}

/** 一张玻璃分组卡片。 */
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val glass = rememberWarmGlassColors()
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = glass.ink
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

/** 分组内的小标题与说明。 */
@Composable
private fun SettingsLabel(title: String, description: String? = null) {
    val glass = rememberWarmGlassColors()
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = glass.ink
        )
        if (description != null) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                color = glass.inkSecondary
            )
        }
    }
}

/** 一行开关：左边标题说明，右边液态玻璃开关。 */
@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val glass = rememberWarmGlassColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (enabled) glass.ink else glass.inkSecondary.copy(alpha = 0.6f)
            )
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
                    color = glass.inkSecondary.copy(alpha = 0.85f)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        LiquidGlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            contentDescription = title
        )
    }
}

/** 一组单选标签：横向滚动的玻璃 chip，选中项填充强调色。 */
@Composable
private fun SettingsChoiceRow(
    options: List<String>,
    selectedIndex: Int,
    enabled: Boolean = true,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { index, label ->
            GlassChip(
                text = label,
                selected = index == selectedIndex,
                enabled = enabled,
                onClick = { onSelect(index) }
            )
        }
    }
}

/** 强调色色板：每个色板是一个可按的圆形色块，最后一个是自定义色入口。 */
@Composable
private fun AccentSwatchRow(
    tones: List<AccentTone>,
    selected: AccentTone,
    customColor: Int,
    enabled: Boolean = true,
    onSelect: (AccentTone) -> Unit,
    onCustomClick: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        tones.forEach { tone ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(58.dp)
            ) {
                AccentSwatch(
                    tone = tone,
                    customColor = customColor,
                    selected = tone == selected,
                    enabled = enabled,
                    onClick = { onSelect(tone) }
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = tone.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (tone == selected) glass.ink else glass.inkSecondary
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(58.dp)
        ) {
            CustomAccentSwatch(
                color = customColor,
                selected = selected == AccentTone.CUSTOM,
                enabled = enabled,
                onClick = onCustomClick
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = AccentTone.CUSTOM.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected == AccentTone.CUSTOM) glass.ink else glass.inkSecondary
            )
        }
    }
}

/** 单个色板圆点：无涟漪，按下时轻微缩放。 */
@Composable
private fun AccentSwatch(
    tone: AccentTone,
    customColor: Int,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "accentSwatchPress"
    )
    // 纯白预设：纯白填充 + 0.8dp 浅灰外描边，避免在浅背景上隐形。
    val isPureWhite = tone == AccentTone.PURE_WHITE
    Box(
        modifier = Modifier
            .size(42.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.5f
            }
            .clip(CircleShape)
            .background(if (isPureWhite) Color.White else tone.swatchColor(customColor), CircleShape)
            .border(
                width = when {
                    selected -> 2.5.dp
                    isPureWhite -> 0.8.dp
                    else -> 1.dp
                },
                color = when {
                    isPureWhite && selected -> Color(0xFF1C1C1E)
                    isPureWhite -> Color(0xFFC9C9D0)
                    selected -> Color.White.copy(alpha = 0.95f)
                    else -> Color.White.copy(alpha = 0.38f)
                },
                shape = CircleShape
            )
            .liquidClickable(
                interactionSource = interaction,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            )
            .semantics { this.selected = selected }
    )
}

/** 自定义色入口：渐变圆点 + 加号，点开是取色面板。 */
@Composable
private fun CustomAccentSwatch(
    color: Int,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "customSwatchPress"
    )
    val hsv = remember(color) { argbToHsv(color) }
    val gradientEnd = remember(color) { hsvToArgb(hsv.hue + 42f, hsv.saturation, hsv.value) }
    Box(
        modifier = Modifier
            .size(42.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.5f
            }
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(listOf(Color(color), Color(gradientEnd))),
                shape = CircleShape
            )
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.38f),
                shape = CircleShape
            )
            .liquidClickable(
                interactionSource = interaction,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "+",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            modifier = Modifier.shadow(
                elevation = 4.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = Color.Black.copy(alpha = 0.55f)
            )
        )
    }
}

/** 圆形图标按钮的点击：indication = null + 按压缩放，不出现矩形涟漪。 */
@Composable
private fun Modifier.glassIconClickable(onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "glassIconPress"
    )
    return this
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
        .liquidClickable(
            interactionSource = interaction,
            role = Role.Button,
            onClick = onClick
        )
}

/**
 * 自定义颜色面板：轻遮罩 + 高通透玻璃弹层。
 *
 * 遮罩只有 0.16f 的暗度，所以背后 App 页面的颜色能实时透出来；
 * 面板内部用色相 / 饱和度 / 亮度三条渐变滑杆，并提供实时组件预览。
 */
@Composable
private fun CustomColorOverlay(
    initialColor: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
    onLiveChange: (Int) -> Unit
) {
    val glass = rememberWarmGlassColors()
    val startHsv = remember(initialColor) { argbToHsv(initialColor) }
    var hue by remember { mutableStateOf(startHsv.hue) }
    var saturation by remember { mutableStateOf(startHsv.saturation) }
    var value by remember { mutableStateOf(startHsv.value) }
    var hexText by remember { mutableStateOf(formatHexColor(initialColor)) }

    val previewArgb = hsvToArgb(hue, saturation, value)
    val hexValid = parseHexColor(hexText) != null
    val previewVariant = remember(previewArgb, glass.isDark) {
        customAccentVariant(previewArgb, glass.isDark)
    }

    // 调色时实时同步到 App：背后的页面颜色跟着一起变。40ms 防抖，避免拖动时频繁写盘。
    LaunchedEffect(previewArgb) {
        delay(40)
        onLiveChange(previewArgb)
    }

    fun updateFromHsv(h: Float, s: Float, v: Float) {
        hue = h
        saturation = s
        value = v
        hexText = formatHexColor(hsvToArgb(h, s, v))
    }

    fun updateFromHex(text: String) {
        hexText = text
        val parsed = parseHexColor(text) ?: return
        val parsedHsv = argbToHsv(parsed)
        hue = parsedHsv.hue
        saturation = parsedHsv.saturation
        value = parsedHsv.value
    }

    BackHandler { onDismiss() }

    Box(modifier = Modifier.fillMaxSize()) {
        // 轻遮罩：点击空白处收起。
        Box(
            modifier = Modifier
                .fillMaxSize()
                // 新系统上页面已经被真实模糊，遮罩只留一点点；低版本用柔和遮罩兜底。
                .background(
                    Color.Black.copy(
                        alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.10f else 0.22f
                    )
                )
                .pointerInput(Unit) {
                    detectTapGestures { onDismiss() }
                }
        )
        val panelShape = RoundedCornerShape(28.dp)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = panelShape,
                    clip = false,
                    ambientColor = glass.glassShadow,
                    spotColor = glass.glassShadow
                )
                .clip(panelShape)
                .background(
                    // 磨砂白底：清晰可读，背后的强调色、光斑和文字不会再透出来打架。
                    Brush.verticalGradient(
                        if (glass.isDark) {
                            listOf(
                                Color(0xFF202024).copy(alpha = 0.94f),
                                Color(0xFF191A1D).copy(alpha = 0.90f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.90f),
                                Color.White.copy(alpha = 0.86f)
                            )
                        }
                    ),
                    panelShape
                )
                .border(
                    0.5.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF000000).copy(alpha = if (glass.isDark) 0.30f else 0.05f),
                            Color(0xFF000000).copy(alpha = if (glass.isDark) 0.16f else 0.02f)
                        )
                    ),
                    panelShape
                )
                // 吃掉面板内部的点击，避免落到下面的遮罩上。
                .pointerInput(Unit) {
                    detectTapGestures { }
                }
                .padding(24.dp)
        ) {
            Text(
                text = "自定义颜色",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = glass.ink
            )
            Spacer(Modifier.height(18.dp))

            AccentLivePreview(variant = previewVariant, hex = formatHexColor(previewArgb))

            Spacer(Modifier.height(22.dp))
            Text(
                text = "快捷色",
                style = MaterialTheme.typography.labelMedium,
                color = glass.inkSecondary
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAccentColors.forEach { color ->
                    QuickAccentDot(
                        color = color,
                        selected = colorsClose(color, previewArgb),
                        onClick = {
                            val quick = argbToHsv(color)
                            updateFromHsv(quick.hue, quick.saturation, quick.value)
                        }
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            HsbSlider(
                label = "色相",
                valueLabel = "${hue.roundToInt()}°",
                value = hue / 360f,
                trackBrush = Brush.horizontalGradient(
                    listOf(0f, 60f, 120f, 180f, 240f, 300f, 360f).map {
                        Color(hsvToArgb(it, 0.82f, 0.94f))
                    }
                ),
                onValueChange = { updateFromHsv(it * 360f, saturation, value) }
            )
            Spacer(Modifier.height(12.dp))
            HsbSlider(
                label = "饱和度",
                valueLabel = "${(saturation * 100).roundToInt()}%",
                value = saturation,
                trackBrush = Brush.horizontalGradient(
                    listOf(
                        Color(hsvToArgb(hue, 0f, value)),
                        Color(hsvToArgb(hue, 1f, value))
                    )
                ),
                onValueChange = { updateFromHsv(hue, it, value) }
            )
            Spacer(Modifier.height(12.dp))
            HsbSlider(
                label = "亮度",
                valueLabel = "${(value * 100).roundToInt()}%",
                value = value,
                trackBrush = Brush.horizontalGradient(
                    listOf(
                        Color.Black,
                        Color(hsvToArgb(hue, saturation, 1f))
                    )
                ),
                onValueChange = { updateFromHsv(hue, saturation, it) }
            )

            Spacer(Modifier.height(22.dp))
            HexField(
                hexText = hexText,
                previewColor = previewArgb,
                valid = hexValid,
                onHexChange = { updateFromHex(it) }
            )

            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCapsuleButton(
                    text = "恢复默认",
                    onClick = {
                        val fallback = argbToHsv(DEFAULT_CUSTOM_ACCENT_COLOR)
                        updateFromHsv(fallback.hue, fallback.saturation, fallback.value)
                    },
                    modifier = Modifier.weight(1f)
                )
                GlassCapsuleButton(
                    text = "确认使用",
                    onClick = { onConfirm(previewArgb) },
                    modifier = Modifier.weight(1f),
                    enabled = hexValid,
                    fillBrush = Brush.horizontalGradient(
                        listOf(previewVariant.primaryStart, previewVariant.primaryEnd)
                    ),
                    contentColor = previewVariant.primaryContent
                )
            }
        }
    }
}

/**
 * 实时组件预览：直接把当前颜色套进真实控件里展示，
 * 而不是摆一块孤零零的纯色方块。
 */
@Composable
private fun AccentLivePreview(
    variant: AccentVariant,
    hex: String
) {
    val glass = rememberWarmGlassColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.White.copy(alpha = if (glass.isDark) 0.10f else 0.52f),
                        Color.White.copy(alpha = if (glass.isDark) 0.06f else 0.24f)
                    )
                ),
                RoundedCornerShape(18.dp)
            )
            .border(1.dp, glass.glassBorderEnd, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 微缩主按钮胶囊
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(listOf(variant.primaryStart, variant.primaryEnd)),
                    RoundedCornerShape(50)
                )
                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text(
                text = "开始抽签",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = variant.primaryContent
            )
        }
        Spacer(Modifier.width(12.dp))
        // 选中态 Tab 图标
        Icon(
            imageVector = AppIcons.Home,
            contentDescription = null,
            tint = variant.selectedText,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = hex,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            color = glass.ink
        )
    }
}

/** 快捷色小圆点。 */
@Composable
private fun QuickAccentDot(
    color: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "quickAccentPress"
    )
    Box(
        modifier = Modifier
            .size(24.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(CircleShape)
            .background(Color(color), CircleShape)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color.White.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .liquidClickable(
                interactionSource = interaction,
                role = Role.RadioButton,
                onClick = onClick
            )
            .semantics { this.selected = selected }
    )
}

/**
 * 自定义滑杆：加厚的圆角胶囊轨道 + 略大于轨道的透明水滴玻璃圆钮。
 * 纯 Compose 绘制，不引入任何第三方取色库。
 */
@Composable
private fun HsbSlider(
    label: String,
    valueLabel: String,
    value: Float,
    trackBrush: Brush,
    onValueChange: (Float) -> Unit
) {
    val glass = rememberWarmGlassColors()
    var trackWidth by remember { mutableStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    val knobPx = with(LocalDensity.current) { 28.dp.toPx() }

    val thumbScale by animateFloatAsState(
        targetValue = if (dragging) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 620f),
        label = "hsbThumbPress"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = glass.inkSecondary
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = glass.ink
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .onSizeChanged { trackWidth = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onValueChange((offset.x / trackWidth).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false }
                    ) { change, _ ->
                        onValueChange((change.position.x / trackWidth).coerceIn(0f, 1f))
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            // 轨道：加厚的圆角胶囊 + 一圈半透明白细边。
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(trackBrush)
                    .border(0.8.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(50))
            )
            // 拇指：略大于轨道的透明玻璃水滴圆钮。
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (value.coerceIn(0f, 1f) * (trackWidth - knobPx)).roundToInt(),
                            0
                        )
                    }
                    .size(28.dp)
                    .graphicsLayer {
                        scaleX = thumbScale
                        scaleY = thumbScale
                    }
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = glass.glassShadow,
                        spotColor = glass.glassShadow
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.94f),
                                Color.White.copy(alpha = 0.58f)
                            )
                        ),
                        CircleShape
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.95f), CircleShape)
            )
        }
    }
}

/** 胶囊形的半透明玻璃输入框：左边一个颜色小圆点，右边是十六进制输入。 */
@Composable
private fun HexField(
    hexText: String,
    previewColor: Int,
    valid: Boolean,
    onHexChange: (String) -> Unit
) {
    val glass = rememberWarmGlassColors()
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(
                    Color.White.copy(alpha = if (glass.isDark) 0.08f else 0.45f),
                    RoundedCornerShape(50)
                )
                .border(1.dp, glass.glassBorderEnd, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(previewColor))
                    .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = hexText,
                onValueChange = onHexChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = glass.ink,
                    fontFamily = FontFamily.Monospace
                ),
                cursorBrush = SolidColor(glass.primaryStart),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (!valid) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "色值格式应为 #RRGGBB，例如 #C84B28。",
                style = MaterialTheme.typography.labelMedium,
                color = glass.danger.copy(alpha = 0.85f)
            )
        }
    }
}

/**
 * 统一高度的玻璃胶囊按钮。
 * fillBrush 为空时是通透玻璃；传入当前强调色时是饱满的渐变胶囊。
 */
@Composable
private fun GlassCapsuleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillBrush: Brush? = null,
    contentColor: Color? = null
) {
    val glass = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 620f),
        label = "capsuleButtonPress"
    )
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                alpha = if (enabled) 1f else 0.55f
            }
            .shadow(
                elevation = if (enabled) 12.dp else 3.dp,
                shape = shape,
                clip = false,
                ambientColor = if (enabled) glass.primaryShadow else glass.glassShadow,
                spotColor = if (enabled) glass.primaryShadow else glass.glassShadow
            )
            .clip(shape)
            .background(
                brush = fillBrush ?: Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (glass.isDark) 0.12f else 0.46f),
                        Color.White.copy(alpha = if (glass.isDark) 0.06f else 0.22f)
                    )
                ),
                shape = shape
            )
            .border(
                1.dp,
                if (fillBrush != null) {
                    SolidColor(Color.White.copy(alpha = 0.45f))
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.80f),
                            Color.White.copy(alpha = 0.30f)
                        )
                    )
                },
                shape
            )
            .liquidClickable(
                interactionSource = interaction,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor ?: glass.ink
        )
    }
}

/** 两个颜色是否足够接近（逐通道允许 ±6 的误差），用于快捷色选中态判断。 */
private fun colorsClose(a: Int, b: Int): Boolean {
    for (shift in intArrayOf(16, 8, 0)) {
        val diff = ((a shr shift) and 0xFF) - ((b shr shift) and 0xFF)
        if (diff > 6 || diff < -6) return false
    }
    return true
}

/** ARGB 转 #RRGGBB 文本。 */
private fun formatHexColor(color: Int): String {
    val digits = "0123456789ABCDEF"
    val builder = StringBuilder("#")
    for (shift in intArrayOf(20, 16, 12, 8, 4, 0)) {
        builder.append(digits[(color shr shift) and 0xF])
    }
    return builder.toString()
}

/** 解析 #RRGGBB / RRGGBB；不合法返回 null。 */
private fun parseHexColor(text: String): Int? {
    val cleaned = text.trim().removePrefix("#")
    if (cleaned.length != 6) return null
    if (!cleaned.all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' }) return null
    val rgb = cleaned.toLongOrNull(16) ?: return null
    return (0xFF000000L or rgb).toInt()
}
