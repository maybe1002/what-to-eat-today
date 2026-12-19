@file:OptIn(ExperimentalLayoutApi::class)

package com.example.whattoeattoday.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.whattoeattoday.data.Dish

/**
 * 「自己点一道」弹窗：仅在本顿 3 次换菜额度用尽后出现。
 * 从当前可抽池里手动挑一道，选好后回到结果卡，再点「就吃这个」才记入历史。
 */
@Composable
internal fun HandPickDishDialog(
    dishes: List<Dish>,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .background(glass.background.copy(alpha = 0.94f), RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp),
            contentPadding = PaddingValues(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "自己点一道",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                    color = glass.ink
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "本顿换菜次数用完了。从下面挑一道想吃的，选好后再点「就吃这个」记下来。",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                    color = glass.inkSecondary
                )
                Spacer(Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    if (dishes.isEmpty()) {
                        Text(
                            text = "当前筛选下没有可选菜品，试试放宽条件。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.inkSecondary
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                        ) {
                            dishes.forEach { dish ->
                                GlassChip(
                                    text = dish.name,
                                    selected = false,
                                    onClick = { onPick(dish.id) }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                GlassSecondaryButton(
                    text = "先不选",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
