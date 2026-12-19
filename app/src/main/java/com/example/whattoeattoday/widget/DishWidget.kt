package com.example.whattoeattoday.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.currentState
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.whattoeattoday.MainActivity
import com.example.whattoeattoday.data.Dish

/** Glance state revision: keeps a live 45-second session recomposing after 换一个. */
private val REVISION_KEY = longPreferencesKey("dish_widget_revision_millis")

class DishWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val revision = currentState(REVISION_KEY) ?: 0L
            // 每次刷新都重新读取 App 的外观设置与推荐快照，保证小组件与 App 绑定同步。
            val snapshot = remember(revision) { WidgetRecommendationStore.readSnapshot(context) }
            val palette = remember(revision) { WidgetRecommendationStore.readPalette(context) }
            DishWidgetContent(snapshot, palette)
        }
    }
}

class DishWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DishWidget()
}

/** 仅由小组件的「换一个」按钮触发；读 SharedPreferences、写入新推荐并刷新本实例。 */
class ShuffleDishAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        WidgetRecommendationStore.shuffle(context)
        // A Glance session stays alive for ~45 s. updateAppWidgetState invalidates its state
        // (read by currentState in provideGlance), so the next update recomposes with the new dish.
        updateAppWidgetState(context, glanceId) { preferences ->
            preferences[REVISION_KEY] = System.currentTimeMillis()
        }
        DishWidget().update(context, glanceId)
    }
}

/**
 * 小组件卡片：与 App 一致的极简玻璃风格——圆角大卡片 + 1dp 细边 + 强调色小标签，
 * 颜色全部来自 App 当前外观设置（默认「纯白」预设时是纯白卡 + 炭黑按钮，
 * 暖橘/自定义色/深色模式也会自动跟随）。
 */
@Composable
private fun DishWidgetContent(snapshot: WidgetSnapshot, palette: WidgetPalette) {
    val context = LocalContext.current
    val dish = snapshot.dish
    val openApp = actionStartActivity(Intent(context, MainActivity::class.java))

    // 外层 1dp 细边 + 内层卡片底：模拟 App 卡片的 0.8dp 高光/细边效果。
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(palette.cardBorder))
            .cornerRadius(26.dp)
            .appWidgetBackground()
            .clickable(openApp)
            .padding(1.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(palette.cardBackground))
                .cornerRadius(25.dp)
                .padding(16.dp)
        ) {
            if (dish == null) {
                Text(
                    text = "今天吃什么",
                    style = TextStyle(
                        color = ColorProvider(palette.accentLabel),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = "今天真的没得挑",
                    style = TextStyle(
                        color = ColorProvider(palette.ink),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = snapshot.emptyMessage ?: "去 App 调整一下忌口或菜单吧。",
                    style = TextStyle(color = ColorProvider(palette.muted), fontSize = 12.sp),
                    maxLines = 2
                )
                Spacer(modifier = GlanceModifier.height(10.dp))
                ShuffleButton(palette)
            } else {
                Text(
                    text = "今天吃什么 · 今日推荐",
                    style = TextStyle(
                        color = ColorProvider(palette.accentLabel),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = dish.name,
                    style = TextStyle(
                        color = ColorProvider(palette.ink),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(4.dp))
                Text(
                    text = if (dish.isFavorite) dish.category.label + " · 已收藏" else dish.category.label,
                    style = TextStyle(
                        color = ColorProvider(palette.muted),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
                Spacer(modifier = GlanceModifier.height(6.dp))
                Text(
                    text = dish.reason,
                    style = TextStyle(color = ColorProvider(palette.ink), fontSize = 13.sp),
                    maxLines = 2
                )
                Spacer(modifier = GlanceModifier.height(8.dp))
                ShuffleButton(palette)
            }
        }
    }
}

@Composable
private fun ShuffleButton(palette: WidgetPalette) {
    Box(
        modifier = GlanceModifier
            .background(ColorProvider(palette.accentButton))
            .cornerRadius(20.dp)
            .clickable(actionRunCallback<ShuffleDishAction>())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "换一个",
            style = TextStyle(
                color = ColorProvider(palette.accentButtonText),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
