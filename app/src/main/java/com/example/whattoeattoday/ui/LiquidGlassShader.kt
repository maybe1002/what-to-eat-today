package com.example.whattoeattoday.ui

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.RenderEffect as ComposeRenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.unit.IntSize

/**
 * CSS 毛玻璃配方 `backdrop-filter: blur(28px) saturate(170%)` 的 Compose 原生等效实现。
 *
 * 用 RenderEffect 把「先高斯模糊、再 ColorMatrix 提饱和」串成一条链：
 *   RenderEffect.createChainEffect(colorFilterEffect, blurEffect)
 * 只允许作用在“没有文字的底层背景画布”上；顶栏 / 底栏 / 卡片自身的文字与图标
 * 绝不能套这个 effect，静态阅读时它们必须保持锐利。
 *
 * Android 12+（API 31）走 GPU 渲染链；Android 11 及以下直接返回 null，
 * 由柔和的半透明白膜降级兜底，全版本不崩溃。
 */
internal object GlassBackdropEffect {

    /** CSS 里的 blur(28px)：换算成设备像素后交给 RenderEffect。 */
    const val BLUR_RADIUS_DP = 28f

    /** CSS 里的 saturate(170%)。 */
    const val SATURATION = 1.7f

    /**
     * @param radiusPx 模糊半径（像素）
     * @param saturation 饱和度倍率，1.7f 对应 170%
     * @return Compose 的 RenderEffect；API 31 以下或参数非法时返回 null
     */
    fun create(radiusPx: Float, saturation: Float = SATURATION): ComposeRenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
        if (radiusPx <= 0f) return null
        return runCatching { createOnApi31(radiusPx, saturation) }.getOrNull()
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun createOnApi31(radiusPx: Float, saturation: Float): ComposeRenderEffect {
        val blur = RenderEffect.createBlurEffect(
            radiusPx,
            radiusPx,
            android.graphics.Shader.TileMode.CLAMP
        )
        val colorFilter = RenderEffect.createColorFilterEffect(
            ColorMatrixColorFilter(
                ColorMatrix().apply { setSaturation(saturation) }
            )
        )
        // 外层 colorFilter 作用在内层 blur 的结果上：等价于 blur 之后再 saturate。
        return RenderEffect.createChainEffect(colorFilter, blur).asComposeRenderEffect()
    }
}

/**
 * 底栏滑块的光学折射：Android 13（API 33）起的 AGSL 运行时着色器。
 *
 * 作用在滑块自己的玻璃层上：凸面透镜的轻微放大 + 青-品横向微色散，
 * 静止时强度归零、不产生任何离屏渲染。
 * 文字不在这个层里，所以静态阅读时文字依旧锐利清晰。
 *
 * 低版本系统（API 24~32）直接返回 null，平滑退回纯 Compose 的
 * 多层半透明玻璃 + 彩虹色散描边 + 弹性水滴形变，全机型都不会崩。
 */
internal object LiquidGlassOptics {

    /** 当前系统是否支持运行时着色器。 */
    val isSupported: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    /**
     * 生成一帧折射效果。
     *
     * @param size 滑块自身尺寸（像素）
     * @param progress 0..1 的运动强度，静止时约等于 0
     * @return Compose 的 RenderEffect；不支持或静止时返回 null
     */
    fun createEffect(size: IntSize, progress: Float): ComposeRenderEffect? {
        if (!isSupported) return null
        if (progress <= 0.02f || size.width <= 0 || size.height <= 0) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                createEffectOnTiramisu(size, progress)
            } else {
                null
            }
        }.getOrNull()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun createEffectOnTiramisu(size: IntSize, progress: Float): ComposeRenderEffect? {
        val shader = TiramisuShader.instance
        shader.setFloatUniform("uSize", size.width.toFloat(), size.height.toFloat())
        shader.setFloatUniform("uAberration", progress * MAX_ABERRATION_PX)
        shader.setFloatUniform("uMagnify", progress * MAX_MAGNIFY)
        val effect = RenderEffect.createRuntimeShaderEffect(shader, "content")
        return effect.asComposeRenderEffect()
    }

    private const val MAX_ABERRATION_PX = 1.0f
    private const val MAX_MAGNIFY = 0.035f

    /**
     * 只有 API 33+ 才会被加载，RuntimeShader 的类型不会泄漏到低版本设备上。
     * 着色器本身只编译一次，之后每帧只更新 uniform。
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private object TiramisuShader {
        val instance: RuntimeShader by lazy { RuntimeShader(SHADER_SOURCE) }

        private val SHADER_SOURCE = """
            uniform shader content;
            uniform float2 uSize;
            uniform float uAberration;
            uniform float uMagnify;

            half4 main(float2 p) {
                float2 uv = p / uSize;
                float2 dir = uv - float2(0.5, 0.5);
                float dist = length(dir);
                // 凸面透镜：中心轻微放大，越靠边越接近原位。
                float2 warped = uv - dir * uMagnify * (1.0 - dist * 0.6);
                // 青-品横向微色散：中间最弱，边缘略强。
                float shift = uAberration * (0.3 + dist * 0.7);
                half4 r = content.eval(warped + float2(shift, 0.0));
                half4 g = content.eval(warped);
                half4 b = content.eval(warped - float2(shift, 0.0));
                return half4(r.r, g.g, b.b, g.a);
            }
        """
    }
}
