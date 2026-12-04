package com.picospace.zhenqian5min.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.picospace.zhenqian5min.ui.theme.AppColors

/**
 * 三块空间面板的统一「面板外壳」（产品级）：
 * - 暖白渐变实底 + 大圆角，保证在真实环境（VST）中高对比可读；
 * - 激活面板带柔和外发光描边（accent 语义色），非激活用细暖灰边框；
 * - 启动时 0.45s 淡入（PRD FR-01）。
 */
@Composable
fun PanelSurface(
    focused: Boolean,
    modifier: Modifier = Modifier,
    accent: Color = AppColors.FocusBorder,
    content: @Composable BoxScope.() -> Unit,
) {
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(durationMillis = 450, easing = FastOutSlowInEasing))
    }

    val glow by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "panelGlow",
    )

    Box(modifier = modifier.alpha(alpha.value)) {
        // 外发光层（略放大，在主面板后方形成柔和光晕）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.014f
                    scaleY = 1.014f
                }
                .background(accent.copy(alpha = 0.30f * glow), androidx.compose.foundation.shape.RoundedCornerShape(28.dp)),
        )
        // 主面板
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(AppColors.PanelTop, AppColors.PanelBottom)),
                    androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                )
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = if (focused) accent else AppColors.PanelBorder,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                ),
            content = content,
        )
    }
}
