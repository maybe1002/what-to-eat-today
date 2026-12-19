package com.example.whattoeattoday.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.whattoeattoday.data.AccentTone
import com.example.whattoeattoday.data.DEFAULT_CUSTOM_ACCENT_COLOR
import com.example.whattoeattoday.data.GlassOpacity
import com.example.whattoeattoday.data.MealSettings
import com.example.whattoeattoday.data.SpotStrength
import com.example.whattoeattoday.data.ThemeMode
import com.example.whattoeattoday.ui.WarmGlassColors
import androidx.compose.ui.graphics.lerp
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 一套强调色在浅色 / 深色两种模式下的取值。
 *
 * 只有「色相」被开放定制：奶油白底、暖色光斑背景、玻璃质感与高光描边保持不变，
 * 所以无论选哪套强调色，界面依然是同一套液态玻璃语言。
 */
@Immutable
data class AccentVariant(
    val primaryStart: Color,
    val primaryEnd: Color,
    val primaryShadow: Color,
    /** 主按钮上的文字色：按底色亮度自动在白与深棕黑之间切换。 */
    val primaryContent: Color,
    /** 选中标签 / 选中 chip 的填充色。 */
    val selectedChip: Color,
    /** 选中态图标与文字的颜色（底栏选中标签）。 */
    val selectedText: Color,
    /** 背景光斑的主色。 */
    val spot: Color
)

@Immutable
data class AccentPalette(
    val light: AccentVariant,
    val dark: AccentVariant
)

/**
 * 暖橘强调色。取值与改造前的写死色完全一致，因此默认状态下界面像素不变；
 * 自定义色尚未生效时也用它兜底。
 */
private val WarmAccentPalette = AccentPalette(
    light = AccentVariant(
        primaryStart = Color(0xFFC54E25),
        primaryEnd = Color(0xFFB8421E),
        primaryShadow = Color(0x66D45A2D),
        primaryContent = Color.White,
        selectedChip = Color(0xFFC84B28).copy(alpha = 0.85f),
        selectedText = Color(0xFFC84B28),
        spot = Color(0xFFFF8C69)
    ),
    dark = AccentVariant(
        primaryStart = Color(0xFFC54E25),
        primaryEnd = Color(0xFFB8421E),
        primaryShadow = Color(0x66D45A2D),
        primaryContent = Color.White,
        selectedChip = Color(0xFFC84B28).copy(alpha = 0.85f),
        selectedText = Color(0xFFFF9D78),
        spot = Color(0xFFE07A50)
    )
)

/**
 * 各强调色预设。
 *
 * WARM_ORANGE 的取值与改造前的写死色完全一致，因此默认状态下界面像素不变。
 */
internal val AccentTone.palette: AccentPalette
    get() = when (this) {
        AccentTone.WARM_ORANGE, AccentTone.CUSTOM -> WarmAccentPalette
        // 纯白极简：浅色模式下主按钮 / 底栏圆钮用炭黑保证高对比，选中态是极淡中性灰 tint + 深炭黑文字；
        // 深色模式下主按钮转为纯白玻璃 + 深炭黑图标，背景光斑用极淡中性灰。
        AccentTone.PURE_WHITE -> AccentPalette(
            light = AccentVariant(
                primaryStart = Color(0xFF1C1C1E),
                primaryEnd = Color(0xFF1C1C1E),
                primaryShadow = Color(0xFF1C1C1E),
                primaryContent = Color.White,
                selectedChip = Color(0xFF1C1C1E).copy(alpha = 0.12f),
                selectedText = Color(0xFF1C1C1E),
                spot = Color(0xFFC9C9D1)
            ),
            dark = AccentVariant(
                primaryStart = Color(0xFFF5F5F7),
                primaryEnd = Color(0xFFF5F5F7),
                primaryShadow = Color(0xFF000000),
                primaryContent = Color(0xFF1C1C1E),
                selectedChip = Color(0xFFF5F5F7).copy(alpha = 0.18f),
                selectedText = Color(0xFFF5F5F7),
                spot = Color(0xFF8E8E93)
            )
        )
        AccentTone.MATCHA_GREEN -> AccentPalette(
            light = AccentVariant(
                primaryStart = Color(0xFF7FA653),
                primaryEnd = Color(0xFF64873D),
                primaryShadow = Color(0x664C8C3A),
        primaryContent = Color.White,
                selectedChip = Color(0xFF6E9143).copy(alpha = 0.85f),
                selectedText = Color(0xFF5F7F36),
                spot = Color(0xFF9FC46A)
            ),
            dark = AccentVariant(
                primaryStart = Color(0xFF7FA653),
                primaryEnd = Color(0xFF64873D),
                primaryShadow = Color(0x664C8C3A),
        primaryContent = Color.White,
                selectedChip = Color(0xFF9BC46A).copy(alpha = 0.85f),
                selectedText = Color(0xFFA8CE7C),
                spot = Color(0xFF93B85F)
            )
        )
        AccentTone.SALT_BLUE -> AccentPalette(
            light = AccentVariant(
                primaryStart = Color(0xFF4E88AC),
                primaryEnd = Color(0xFF3A6D90),
                primaryShadow = Color(0x664E88AC),
        primaryContent = Color.White,
                selectedChip = Color(0xFF4A7C9B).copy(alpha = 0.85f),
                selectedText = Color(0xFF37648A),
                spot = Color(0xFF85B8D9)
            ),
            dark = AccentVariant(
                primaryStart = Color(0xFF4E88AC),
                primaryEnd = Color(0xFF3A6D90),
                primaryShadow = Color(0x664E88AC),
        primaryContent = Color.White,
                selectedChip = Color(0xFF8FC0DC).copy(alpha = 0.85f),
                selectedText = Color(0xFFA6D0E6),
                spot = Color(0xFF7FA8C6)
            )
        )
        AccentTone.SAKURA_PINK -> AccentPalette(
            light = AccentVariant(
                primaryStart = Color(0xFFCE6A83),
                primaryEnd = Color(0xFFB04F6B),
                primaryShadow = Color(0x66CE6A83),
        primaryContent = Color.White,
                selectedChip = Color(0xFFC65A76).copy(alpha = 0.85f),
                selectedText = Color(0xFFA84763),
                spot = Color(0xFFF2A3B8)
            ),
            dark = AccentVariant(
                primaryStart = Color(0xFFCE6A83),
                primaryEnd = Color(0xFFB04F6B),
                primaryShadow = Color(0x66CE6A83),
        primaryContent = Color.White,
                selectedChip = Color(0xFFF0A0B6).copy(alpha = 0.85f),
                selectedText = Color(0xFFF5B6C6),
                spot = Color(0xFFD9889C)
            )
        )
        AccentTone.VIOLET -> AccentPalette(
            light = AccentVariant(
                primaryStart = Color(0xFF8262B0),
                primaryEnd = Color(0xFF684891),
                primaryShadow = Color(0x668262B0),
        primaryContent = Color.White,
                selectedChip = Color(0xFF7A5AA8).copy(alpha = 0.85f),
                selectedText = Color(0xFF5F4389),
                spot = Color(0xFFB79BE0)
            ),
            dark = AccentVariant(
                primaryStart = Color(0xFF8262B0),
                primaryEnd = Color(0xFF684891),
                primaryShadow = Color(0x668262B0),
        primaryContent = Color.White,
                selectedChip = Color(0xFFB79BE0).copy(alpha = 0.85f),
                selectedText = Color(0xFFC6B0EA),
                spot = Color(0xFF9E85C6)
            )
        )
        AccentTone.GRAPHITE -> AccentPalette(
            light = AccentVariant(
                primaryStart = Color(0xFF6B6862),
                primaryEnd = Color(0xFF514E48),
                primaryShadow = Color(0x666B6862),
        primaryContent = Color.White,
                selectedChip = Color(0xFF57544D).copy(alpha = 0.85f),
                selectedText = Color(0xFF45423C),
                spot = Color(0xFFB5B0A6)
            ),
            dark = AccentVariant(
                primaryStart = Color(0xFF6B6862),
                primaryEnd = Color(0xFF514E48),
                primaryShadow = Color(0x666B6862),
        primaryContent = Color.White,
                selectedChip = Color(0xFFA8A49C).copy(alpha = 0.85f),
                selectedText = Color(0xFFBDB9B1),
                spot = Color(0xFF9A948B)
            )
        )
    }

/** HSV 取值：色相 0..360，饱和度与明度 0..1，与原生定义一致。 */
data class Hsv(val hue: Float, val saturation: Float, val value: Float)

/** ARGB 颜色转 HSV。 */
internal fun argbToHsv(color: Int): Hsv {
    val r = ((color shr 16) and 0xFF) / 255f
    val g = ((color shr 8) and 0xFF) / 255f
    val b = (color and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val hue = when {
        delta <= 0f -> 0f
        max == r -> ((g - b) / delta) % 6f
        max == g -> (b - r) / delta + 2f
        else -> (r - g) / delta + 4f
    } * 60f
    val saturation = if (max <= 0f) 0f else delta / max
    return Hsv((hue + 360f) % 360f, saturation, max)
}

/** HSV 转 ARGB。 */
internal fun hsvToArgb(hue: Float, saturation: Float, value: Float): Int {
    val h = ((hue % 360f) + 360f) % 360f / 60f
    val s = saturation.coerceIn(0f, 1f)
    val v = value.coerceIn(0f, 1f)
    val c = v * s
    val x = c * (1f - abs(h % 2f - 1f))
    val m = v - c
    val rgb = when (h.toInt()) {
        0 -> Triple(c, x, 0f)
        1 -> Triple(x, c, 0f)
        2 -> Triple(0f, c, x)
        3 -> Triple(0f, x, c)
        4 -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    val r = ((rgb.first + m) * 255f).roundToInt().coerceIn(0, 255)
    val g = ((rgb.second + m) * 255f).roundToInt().coerceIn(0, 255)
    val b = ((rgb.third + m) * 255f).roundToInt().coerceIn(0, 255)
    return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}

/**
 * 由自定义 ARGB 派生整套强调色。
 *
 * 浅色模式把颜色压暗一档，保证白底上的选中态与文字对比度；
 * 深色模式整体提亮，保证深底上的选中标签和光斑依然清楚。
 */
internal fun customAccentVariant(color: Int, isDark: Boolean): AccentVariant {
    val hsv = argbToHsv(color)
    val h = hsv.hue
    val s = hsv.saturation
    val v = hsv.value
    return if (isDark) {
        AccentVariant(
            primaryStart = Color(hsvToArgb(h, s, (v * 1.06f).coerceAtMost(v + 0.05f).coerceAtMost(1f))),
            primaryEnd = Color(hsvToArgb(h, s, (v * 0.90f).coerceAtLeast(v - 0.06f))),
            primaryShadow = Color(color).copy(alpha = 0.40f),
            primaryContent = contentColorFor(Color(hsvToArgb(h, s, (v * 1.06f).coerceAtMost(v + 0.05f).coerceAtMost(1f)))),
            selectedChip = Color(hsvToArgb(h, s, (v * 1.28f).coerceAtMost(0.96f))).copy(alpha = 0.90f),
            selectedText = Color(hsvToArgb(h, s * 0.85f, (v * 1.45f).coerceAtMost(0.98f))),
            spot = Color(hsvToArgb(h, s * 0.95f, (v * 0.80f).coerceAtMost(0.95f)))
        )
    } else {
        val base = Color(color)
        // 柔和通透的单色微渐变：主按钮只围绕用户选的颜色本身轻轻提亮到本色，
        // 不再大幅压暗，避免 #EAEAEA 这类浅色被拉成死板的金属灰。
        val primaryTop = lerp(base, Color.White, 0.16f)
        AccentVariant(
            primaryStart = primaryTop,
            primaryEnd = base,
            primaryShadow = base.copy(alpha = 0.32f),
            primaryContent = contentColorFor(primaryTop),
            selectedChip = lerp(base, Color.White, 0.05f).copy(alpha = 0.92f),
            // 选中文字在白纸 / 白胶囊上：浅色自定义色直接切深炭黑保证对比度。
            selectedText = if (isLightSurface(base)) Color(0xFF1C1C1E) else base,
            spot = Color(hsvToArgb(h, (s * 1.15f).coerceAtMost(1f), (v * 1.12f).coerceAtMost(0.96f)))
        )
    }
}

/**
 * 外观配置：由设置页写入 ViewModel，再由应用根部用 CompositionLocal 下发。
 * 玻璃组件与底栏都通过 `rememberWarmGlassColors()` 取色，因此换色不需要逐页改造。
 */
@Immutable
data class GlassThemeConfig(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentTone: AccentTone = AccentTone.PURE_WHITE,
    val spotStrength: SpotStrength = SpotStrength.STANDARD,
    val glassOpacity: GlassOpacity = GlassOpacity.STANDARD,
    /** 自定义强调色的 ARGB 色值，只有 accentTone 为 CUSTOM 时才参与派生。 */
    val customAccentColor: Int = DEFAULT_CUSTOM_ACCENT_COLOR
) {
    companion object {
        fun from(settings: MealSettings): GlassThemeConfig = GlassThemeConfig(
            themeMode = settings.themeMode,
            accentTone = settings.accentTone,
            spotStrength = settings.spotStrength,
            glassOpacity = settings.glassOpacity,
            customAccentColor = settings.customAccentColor
        )
    }
}

/** 设置页色板圆点用的颜色：预设取主按钮起始色，纯白取纯白，自定义取用户选的颜色本身。 */
internal fun AccentTone.swatchColor(customColor: Int): Color = when (this) {
    AccentTone.CUSTOM -> Color(customColor)
    AccentTone.PURE_WHITE -> Color.White
    else -> palette.light.primaryStart
}

/** 默认值等价于「跟随系统 + 暖橘 + 标准光斑 + 标准通透度」。 */
val LocalGlassTheme = staticCompositionLocalOf { GlassThemeConfig() }

/** 按配置改写一套玻璃色：只动强调色、光斑强度和玻璃填充的通透度。 */
internal fun WarmGlassColors.withAppearance(config: GlassThemeConfig): WarmGlassColors {
    val variant = when {
        config.accentTone == AccentTone.CUSTOM -> customAccentVariant(config.customAccentColor, isDark)
        isDark -> config.accentTone.palette.dark
        else -> config.accentTone.palette.light
    }

    // 玻璃填充按档位直接给三段不透明度：通透 / 标准 / 偏实 之间差距明显。
    val (fillStart, fillMid, fillEnd) = when (config.glassOpacity) {
        GlassOpacity.CLEAR -> if (isDark) {
            Triple(0.06f, 0.05f, 0.04f)
        } else {
            Triple(0.12f, 0.09f, 0.07f)
        }
        GlassOpacity.STANDARD -> Triple(glassFillStart.alpha, glassFillMid.alpha, glassFillEnd.alpha)
        GlassOpacity.SOLID -> if (isDark) {
            Triple(0.30f, 0.25f, 0.20f)
        } else {
            Triple(0.60f, 0.52f, 0.44f)
        }
    }
    // chip、禁用态与底栏胶囊跟着一起变通透。
    val chipFactor = when (config.glassOpacity) {
        GlassOpacity.CLEAR -> 0.62f
        GlassOpacity.STANDARD -> 1f
        GlassOpacity.SOLID -> 1.42f
    }
    // 背景暖色光斑整体压得很轻：默认档只留约 8%~10% 的若隐若现氛围。
    // 默认档只留一层若隐若现的氛围：背景回归干净的纯白 / 极浅灰白，不再铺满暖橙雾面。
    val spotFactor = when (config.spotStrength) {
        SpotStrength.OFF -> 0f
        SpotStrength.SUBTLE -> 0.05f
        SpotStrength.STANDARD -> 0.10f
        SpotStrength.VIVID -> 0.60f
    }
    // 轻浅 tint：选中态只用 12%（深色 20%）的强调色底，不再整块实心色块。
    val tintAlpha = if (isDark) 0.20f else 0.12f
    val tintBase = variant.selectedChip.copy(alpha = tintAlpha)
    // 浅 tint 底上的文字：按亮度自动压暗 / 提亮，保证任意自定义色都清晰可读。
    val tintText = if (isDark) ensureBrightText(variant.selectedText) else ensureDarkText(variant.selectedText)
    // 主按钮只保留极淡的同色系柔和阴影（约 0.22）。
    val softPrimaryShadow = variant.primaryShadow.copy(alpha = 0.22f)
    return copy(
        primaryStart = variant.primaryStart,
        primaryEnd = variant.primaryEnd,
        primaryShadow = softPrimaryShadow,
        primaryContent = variant.primaryContent,
        selectedChip = tintBase,
        selectedChipText = tintText,
        selectedText = tintText,
        // 光斑颜色随强调色走，透明度仍由 spotStrength 统一乘算，避免两处相乘。
        spotCoral = variant.spot.copy(alpha = spotCoral.alpha),
        spotStrength = spotFactor,
        glassFillStart = glassFillStart.copy(alpha = fillStart),
        glassFillMid = glassFillMid.copy(alpha = fillMid),
        glassFillEnd = glassFillEnd.copy(alpha = fillEnd),
        chipFillStart = chipFillStart.scaledAlpha(chipFactor),
        chipFillEnd = chipFillEnd.scaledAlpha(chipFactor),
        disabledGlassStart = disabledGlassStart.scaledAlpha(chipFactor),
        disabledGlassEnd = disabledGlassEnd.scaledAlpha(chipFactor),
        dockFillStart = dockFillStart.scaledAlpha(chipFactor),
        dockFillEnd = dockFillEnd.scaledAlpha(chipFactor)
    )
}

/**
 * 按底色亮度选前景色：亮色底（例如 #EAEAEA、明黄、浅粉）用深炭黑，
 * 暗色底（暖橘、深蓝、墨绿）用纯白。
 * 保证任意自定义色下按钮文字、选中标签文字都清晰可读。
 */
internal fun contentColorFor(background: Color): Color =
    if (isLightSurface(background)) Color(0xFF1C1C1E) else Color.White

/**
 * 把偏亮的强调色文字按亮度等比压暗到 luminance ≤ 0.42，
 * 保证浅 tint 底（12% 强调色）上的标签文字 / 「?」符号 / 选中图标始终清晰可读。
 * 例：#EAEAEA 这类浅色会落到深一些的中性灰，而不是白字压浅灰。
 */
private fun ensureDarkText(color: Color): Color {
    val luminance = 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue
    if (luminance <= 0.42f) return color
    val factor = 0.42f / luminance
    return Color(
        red = (color.red * factor).coerceIn(0f, 1f),
        green = (color.green * factor).coerceIn(0f, 1f),
        blue = (color.blue * factor).coerceIn(0f, 1f),
        alpha = 1f
    )
}

/**
 * 深色模式下的反向保护：把偏暗的强调色文字向白色提亮到 luminance ≥ 0.55，
 * 避免深蓝、墨绿这类自定义色在深底 tint 上看不清。
 */
private fun ensureBrightText(color: Color): Color {
    val luminance = 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue
    if (luminance >= 0.55f) return color
    val t = ((0.60f - luminance) / (1f - luminance)).coerceIn(0f, 1f)
    return Color(
        red = color.red + (1f - color.red) * t,
        green = color.green + (1f - color.green) * t,
        blue = color.blue + (1f - color.blue) * t,
        alpha = 1f
    )
}

/** 颜色是否偏亮（luminance > 0.55）：浅色自定义主题用它把前景切到深炭黑。 */
internal fun isLightSurface(color: Color): Boolean =
    0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue > 0.55f

/** 只缩放不透明度，色相保持不变；上限 1f，避免叠加后溢出。 */
private fun Color.scaledAlpha(factor: Float): Color =
    copy(alpha = (alpha * factor).coerceIn(0f, 1f))
