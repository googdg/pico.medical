package com.picospace.zhenqian5min.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.picospace.zhenqian5min.ui.theme.AppColors

/**
 * 三块空间面板的统一「面板外壳」：
 * - 实底暖白卡片 + 圆角，保证在真实环境（VST）中高对比可读；
 * - 激活面板描边高亮（青灰 FocusBorder），非激活用细暖灰边框；
 * - 启动时 0.45s 淡入（PRD FR-01）。
 */
@Composable
fun PanelSurface(
    focused: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(durationMillis = 450, easing = FastOutSlowInEasing))
    }

    val borderWidth = if (focused) 3.dp else 1.dp
    val borderColor = if (focused) AppColors.FocusBorder else AppColors.PanelBorder

    Box(
        modifier = modifier
            .alpha(alpha.value)
            .background(AppColors.Panel, RoundedCornerShape(24.dp))
            .border(borderWidth, borderColor, RoundedCornerShape(24.dp)),
        content = content,
    )
}
