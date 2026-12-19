package com.example.whattoeattoday.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** 本地自绘的小图标，不依赖 material-icons-extended。颜色由 Icon 的 tint 决定。 */
object AppIcons {
    val MenuBook: ImageVector by lazy {
        ImageVector.Builder(
            name = "MenuBook",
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
                moveTo(12f, 6.2f)
                curveTo(10.3f, 4.8f, 8f, 4.25f, 4.6f, 4.5f)
                lineTo(4.6f, 18.5f)
                curveTo(8f, 18.25f, 10.3f, 18.8f, 12f, 20.2f)
                curveTo(13.7f, 18.8f, 16f, 18.25f, 19.4f, 18.5f)
                lineTo(19.4f, 4.5f)
                curveTo(16f, 4.25f, 13.7f, 4.8f, 12f, 6.2f)
                close()
                moveTo(12f, 6.2f)
                lineTo(12f, 20.2f)
                moveTo(7.4f, 8.6f)
                lineTo(9.2f, 8.8f)
                moveTo(7.4f, 11.5f)
                lineTo(9.2f, 11.7f)
                moveTo(14.8f, 8.8f)
                lineTo(16.6f, 8.6f)
                moveTo(14.8f, 11.7f)
                lineTo(16.6f, 11.5f)
            }
        }.build()
    }

    val History: ImageVector by lazy {
        ImageVector.Builder(
            name = "History",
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
                moveTo(12f, 3.5f)
                curveTo(7.3f, 3.5f, 3.5f, 7.3f, 3.5f, 12f)
                curveTo(3.5f, 16.7f, 7.3f, 20.5f, 12f, 20.5f)
                curveTo(16.7f, 20.5f, 20.5f, 16.7f, 20.5f, 12f)
                curveTo(20.5f, 7.3f, 16.7f, 3.5f, 12f, 3.5f)
                close()
                moveTo(12f, 7.2f)
                lineTo(12f, 12f)
                lineTo(15.8f, 14.3f)
            }
        }.build()
    }

    val HeartFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "HeartFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                heartShape()
            }
        }.build()
    }

    val HeartOutline: ImageVector by lazy {
        ImageVector.Builder(
            name = "HeartOutline",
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
                heartShape()
            }
        }.build()
    }

    /** 一杯带吸管的饮品，Dock 的「今天喝什么」入口。 */
    val DrinkCup: ImageVector by lazy {
        ImageVector.Builder(
            name = "DrinkCup",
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
                moveTo(6.3f, 7.4f)
                lineTo(17.7f, 7.4f)
                moveTo(7.8f, 7.4f)
                lineTo(9.1f, 20.3f)
                lineTo(14.9f, 20.3f)
                lineTo(16.2f, 7.4f)
                moveTo(12.8f, 7.4f)
                lineTo(14.2f, 3.1f)
                lineTo(17.3f, 3.1f)
                moveTo(8.5f, 12.6f)
                lineTo(15.5f, 12.6f)
            }
        }.build()
    }

    /** 饭碗加一双筷子，饮品模式下 Dock 的「今天吃什么」入口。 */
    val FoodBowl: ImageVector by lazy {
        ImageVector.Builder(
            name = "FoodBowl",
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
                moveTo(3.7f, 12.1f)
                lineTo(20.3f, 12.1f)
                curveTo(20.3f, 16.5f, 16.7f, 20f, 12f, 20f)
                curveTo(7.3f, 20f, 3.7f, 16.5f, 3.7f, 12.1f)
                close()
                moveTo(8.1f, 20.4f)
                lineTo(15.9f, 20.4f)
                moveTo(15.3f, 3.4f)
                lineTo(17.1f, 9.3f)
                moveTo(18.2f, 3.4f)
                lineTo(20f, 9.3f)
            }
        }.build()
    }

    /** 带斜杠的圆形图标，表示近期屏蔽。 */
    val Block: ImageVector by lazy {
        ImageVector.Builder(
            name = "Block",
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
                moveTo(12f, 3.5f)
                curveTo(7.3f, 3.5f, 3.5f, 7.3f, 3.5f, 12f)
                curveTo(3.5f, 16.7f, 7.3f, 20.5f, 12f, 20.5f)
                curveTo(16.7f, 20.5f, 20.5f, 16.7f, 20.5f, 12f)
                curveTo(20.5f, 7.3f, 16.7f, 3.5f, 12f, 3.5f)
                close()
                moveTo(5.9f, 5.9f)
                lineTo(18.1f, 18.1f)
            }
        }.build()
    }

    /** 盲盒三连抽的小骰子图标。 */
    val Dice: ImageVector by lazy {
        ImageVector.Builder(
            name = "Dice",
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
                moveTo(5.8f, 3.8f)
                lineTo(18.2f, 3.8f)
                curveTo(19.4f, 3.8f, 20.2f, 4.6f, 20.2f, 5.8f)
                lineTo(20.2f, 18.2f)
                curveTo(20.2f, 19.4f, 19.4f, 20.2f, 18.2f, 20.2f)
                lineTo(5.8f, 20.2f)
                curveTo(4.6f, 20.2f, 3.8f, 19.4f, 3.8f, 18.2f)
                lineTo(3.8f, 5.8f)
                curveTo(3.8f, 4.6f, 4.6f, 3.8f, 5.8f, 3.8f)
                close()
                moveTo(8.2f, 8.2f)
                lineTo(8.3f, 8.2f)
                moveTo(15.8f, 8.2f)
                lineTo(15.9f, 8.2f)
                moveTo(12f, 12f)
                lineTo(12.1f, 12f)
                moveTo(8.2f, 15.8f)
                lineTo(8.3f, 15.8f)
                moveTo(15.8f, 15.8f)
                lineTo(15.9f, 15.8f)
            }
        }.build()
    }

    /** 首页：一间屋顶圆润的小屋。 */
    val Home: ImageVector by lazy {
        ImageVector.Builder(
            name = "Home",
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
                moveTo(3.4f, 10.7f)
                lineTo(12f, 3.7f)
                lineTo(20.6f, 10.7f)
                moveTo(5.7f, 9.2f)
                lineTo(5.7f, 20.1f)
                lineTo(18.3f, 20.1f)
                lineTo(18.3f, 9.2f)
                moveTo(9.6f, 20.2f)
                lineTo(9.6f, 14.0f)
                lineTo(14.4f, 14.0f)
                lineTo(14.4f, 20.2f)
            }
        }.build()
    }

    /** 二选一 PK：两条相向的箭头。 */
    val Duel: ImageVector by lazy {
        ImageVector.Builder(
            name = "Duel",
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

    /** 摇一摇：一台手机 + 两侧的摇动弧线。 */
    val ShakePhone: ImageVector by lazy {
        ImageVector.Builder(
            name = "ShakePhone",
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
                // 手机机身
                moveTo(8.6f, 5.4f)
                lineTo(15.4f, 5.4f)
                curveTo(16.2f, 5.4f, 16.8f, 6.0f, 16.8f, 6.8f)
                lineTo(16.8f, 17.2f)
                curveTo(16.8f, 18.0f, 16.2f, 18.6f, 15.4f, 18.6f)
                lineTo(8.6f, 18.6f)
                curveTo(7.8f, 18.6f, 7.2f, 18.0f, 7.2f, 17.2f)
                lineTo(7.2f, 6.8f)
                curveTo(7.2f, 6.0f, 7.8f, 5.4f, 8.6f, 5.4f)
                close()
                // 底部小横条
                moveTo(11f, 16.0f)
                lineTo(13f, 16.0f)
                // 左侧摇动弧线
                moveTo(4.9f, 9.4f)
                curveTo(4.3f, 10.6f, 4.3f, 13.4f, 4.9f, 14.6f)
                moveTo(2.8f, 7.8f)
                curveTo(1.7f, 10.0f, 1.7f, 14.0f, 2.8f, 16.2f)
                // 右侧摇动弧线
                moveTo(19.1f, 9.4f)
                curveTo(19.7f, 10.6f, 19.7f, 13.4f, 19.1f, 14.6f)
                moveTo(21.2f, 7.8f)
                curveTo(22.3f, 10.0f, 22.3f, 14.0f, 21.2f, 16.2f)
            }
        }.build()
    }

    /** 设置：三条滑杆，代表可以随时调整的偏好。 */
    val Settings: ImageVector by lazy {
        ImageVector.Builder(
            name = "Settings",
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
                moveTo(4f, 7f)
                lineTo(20f, 7f)
                moveTo(4f, 12f)
                lineTo(20f, 12f)
                moveTo(4f, 17f)
                lineTo(20f, 17f)
            }
            path(fill = SolidColor(Color.Black)) {
                circle(center = Offset(9f, 7f), radius = 2.7f)
                circle(center = Offset(15.5f, 12f), radius = 2.7f)
                circle(center = Offset(10.5f, 17f), radius = 2.7f)
            }
        }.build()
    }
}

/**
 * 画一个实心圆。当前 Compose 版本的 PathBuilder 没有可直接调用的 circle，
 * 这里用两段 180° 的相对圆弧拼出完整圆形。
 */
private fun PathBuilder.circle(center: Offset, radius: Float) {
    moveTo(center.x + radius, center.y)
    arcToRelative(
        a = radius,
        b = radius,
        theta = 0f,
        isMoreThanHalf = true,
        isPositiveArc = true,
        dx1 = -radius * 2f,
        dy1 = 0f
    )
    arcToRelative(
        a = radius,
        b = radius,
        theta = 0f,
        isMoreThanHalf = true,
        isPositiveArc = true,
        dx1 = radius * 2f,
        dy1 = 0f
    )
    close()
}



private fun androidx.compose.ui.graphics.vector.PathBuilder.heartShape() {
    moveTo(12f, 20.8f)
    lineTo(10.7f, 19.6f)
    curveTo(5.4f, 14.9f, 2f, 11.8f, 2f, 8.5f)
    curveTo(2f, 5.8f, 4.2f, 3.5f, 7f, 3.5f)
    curveTo(8.9f, 3.5f, 10.6f, 4.6f, 12f, 6.2f)
    curveTo(13.4f, 4.6f, 15.1f, 3.5f, 17f, 3.5f)
    curveTo(19.8f, 3.5f, 22f, 5.8f, 22f, 8.5f)
    curveTo(22f, 11.8f, 18.6f, 14.9f, 13.3f, 19.6f)
    close()
}
