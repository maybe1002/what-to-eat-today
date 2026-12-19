package com.example.whattoeattoday.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.whattoeattoday.data.Dish
import com.example.whattoeattoday.data.DishRecipe

/**
 * 家常菜谱面板：从底部滑出的磨砂玻璃底面板。
 *
 * - 视觉沿用当前纯白 / 深色极简玻璃风格：实色磨砂面板（不透出背后文字，保证可读）、
 *   0.5dp 细边、强调色浅 tint 标签，不使用 Modifier.shadow（避免深色下的矩形伪影）。
 * - 所有可点区域统一 indication = null，无矩形 ripple。
 */
@Composable
internal fun RecipeSheet(
    dish: Dish,
    recipe: DishRecipe,
    onDismiss: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val context = LocalContext.current
    val stateKey = recipe.dishId ?: recipe.dishName ?: dish.id
    var checkedIngredients by remember(stateKey) { mutableStateOf<Set<Int>>(emptySet()) }
    var doneSteps by remember(stateKey) { mutableStateOf<Set<Int>>(emptySet()) }
    var activeStep by remember(stateKey) { mutableStateOf<Int?>(null) }

    val panelShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val dimAlpha = if (glass.isDark) 0.55f else 0.24f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 轻遮罩：点击空白处收起。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
                    .pointerInput(Unit) { detectTapGestures { onDismiss() } }
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.90f)
                    .clip(panelShape)
                    .background(
                        brush = if (glass.isDark) {
                            Brush.verticalGradient(listOf(Color(0xFF202024), Color(0xFF191A1D)))
                        } else {
                            Brush.verticalGradient(listOf(Color.White, Color(0xFFFBFBFD)))
                        },
                        shape = panelShape
                    )
                    .border(
                        0.5.dp,
                        if (glass.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.06f),
                        panelShape
                    )
                    // 吃掉面板内部的点击，避免落到下面的遮罩上。
                    .pointerInput(Unit) { detectTapGestures { } }
                    .navigationBarsPadding()
            ) {
                RecipeHeader(
                    title = dish.name,
                    recipe = recipe,
                    onDismiss = onDismiss
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(Modifier.height(14.dp))
                    // ---------- 食材清单（可勾选） ----------
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "食材清单",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = glass.ink,
                            modifier = Modifier.weight(1f)
                        )
                        GlassChip(
                            text = "复制清单",
                            selected = false,
                            onClick = { copyIngredients(context, dish.name, recipe.ingredients) }
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    recipe.ingredients.forEachIndexed { index, item ->
                        val checked = index in checkedIngredients
                        IngredientRow(
                            text = item,
                            checked = checked,
                            onToggle = {
                                checkedIngredients = if (checked) checkedIngredients - index else checkedIngredients + index
                            }
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    // ---------- 分步做法 ----------
                    Text(
                        text = "分步做法",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "点步骤卡片高亮当前步，点左侧圆标标记已完成",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.inkSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    recipe.steps.forEachIndexed { index, step ->
                        StepCard(
                            index = index,
                            text = step,
                            active = activeStep == index,
                            done = index in doneSteps,
                            onActivate = { activeStep = if (activeStep == index) null else index },
                            onToggleDone = {
                                doneSteps = if (index in doneSteps) doneSteps - index else doneSteps + index
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    Spacer(Modifier.height(6.dp))
                    // ---------- 防翻车小贴士 ----------
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(glass.primaryStart.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
                            .border(0.5.dp, glass.primaryStart.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "防翻车小贴士",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = glass.selectedText
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = recipe.tips,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            color = glass.ink
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun RecipeHeader(
    title: String,
    recipe: DishRecipe,
    onDismiss: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 650f),
        label = "recipeClosePress"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = glass.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .clip(CircleShape)
                    .background(glass.ink.copy(alpha = 0.07f), CircleShape)
                    .liquidClickable(
                        interactionSource = interaction,
                        role = Role.Button,
                        onClick = onDismiss
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "×",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = glass.inkSecondary
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        // 3 个紧凑小胶囊：耗时 / 难度 / 份量
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RecipeTag(text = "⏱ " + recipe.duration)
            RecipeTag(text = "难度 · " + recipe.difficulty)
            RecipeTag(text = "🍽 " + recipe.servings)
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun RecipeTag(text: String) {
    val glass = rememberWarmGlassColors()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(glass.primaryStart.copy(alpha = 0.10f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = glass.selectedText,
            maxLines = 1
        )
    }
}

@Composable
private fun IngredientRow(
    text: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (checked) glass.primaryStart.copy(alpha = 0.08f) else Color.Transparent,
                shape
            )
            .liquidClickable(
                interactionSource = interaction,
                role = Role.Checkbox,
                onClick = onToggle
            )
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (checked) glass.primaryStart else Color.Transparent, CircleShape)
                .border(
                    1.4.dp,
                    if (checked) glass.primaryStart else glass.inkSecondary.copy(alpha = 0.55f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Text(
                    text = "✓",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = glass.primaryContent
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            color = if (checked) glass.inkSecondary else glass.ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            textDecoration = if (checked) TextDecoration.LineThrough else null
        )
    }
}

@Composable
private fun StepCard(
    index: Int,
    text: String,
    active: Boolean,
    done: Boolean,
    onActivate: () -> Unit,
    onToggleDone: () -> Unit
) {
    val glass = rememberWarmGlassColors()
    val shape = RoundedCornerShape(18.dp)
    val interaction = remember { MutableInteractionSource() }
    val circleInteraction = remember { MutableInteractionSource() }
    val bg = if (active) glass.primaryStart.copy(alpha = 0.12f) else glass.ink.copy(alpha = 0.045f)
    val borderColor = if (active) glass.primaryStart.copy(alpha = 0.35f) else glass.ink.copy(alpha = 0.06f)
    val circleBg = when {
        done -> glass.ink.copy(alpha = 0.10f)
        active -> glass.primaryStart
        else -> glass.ink.copy(alpha = 0.08f)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bg, shape)
            .border(0.8.dp, borderColor, shape)
            .liquidClickable(
                interactionSource = interaction,
                role = Role.Button,
                onClick = onActivate
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // 序号圆标：单独可点，用来标记「已完成」。
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(circleBg, CircleShape)
                .liquidClickable(
                    interactionSource = circleInteraction,
                    role = Role.Checkbox,
                    onClick = onToggleDone
                ),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Text(
                    text = "✓",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = glass.inkSecondary
                )
            } else {
                Text(
                    text = (index + 1).toString(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (active) glass.primaryContent else glass.inkSecondary
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp),
            color = if (done) glass.inkSecondary.copy(alpha = 0.8f) else glass.ink,
            fontSize = 15.sp,
            lineHeight = 23.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

/** 把菜名 + 食材清单复制到剪贴板。 */
private fun copyIngredients(context: Context, dishName: String, ingredients: List<String>) {
    val text = buildString {
        append(dishName)
        append(" · 食材清单\n")
        for (item in ingredients) {
            append("· ")
            append(item)
            append("\n")
        }
    }.trim()
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    if (manager == null) {
        Toast.makeText(context, "复制失败，请手动记录食材", Toast.LENGTH_SHORT).show()
        return
    }
    manager.setPrimaryClip(ClipData.newPlainText("食材清单", text))
    Toast.makeText(context, "已复制食材清单", Toast.LENGTH_SHORT).show()
}
