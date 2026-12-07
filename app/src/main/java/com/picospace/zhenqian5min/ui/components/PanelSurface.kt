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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
 * 三块空间面板的统一「磨砂玻璃」外壳（v0.3 空间感升级）：
 * - 半透明暖白磨砂玻璃 + 顶部高光描边，让环境光透入，摆脱「纯白贴纸」；
 * - 右下深色厚度边，模拟实体玻璃板的可见厚度；
 * - 激活面板外发光增强，配合 HomeStage 的「向前浮出」形成体积感。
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
        // 1. 外发光层（激活时在面板后方形成柔和光晕）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.022f
                    scaleY = 1.022f
                }
                .background(accent.copy(alpha = 0.38f * glow), RoundedCornerShape(30.dp)),
        )
        // 2. 玻璃厚度底边：向右下偏移的深色层，露出「侧面厚度」
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = 5.dp, y = 7.dp)
                .background(AppColors.PanelEdge, RoundedCornerShape(26.dp)),
        )
        // 3. 磨砂玻璃主面板（半透明暖白渐变 + 高光描边）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            AppColors.PanelTop.copy(alpha = 0.93f),
                            AppColors.PanelBottom.copy(alpha = 0.90f),
                        ),
                    ),
                    RoundedCornerShape(26.dp),
                )
                .border(
                    width = if (focused) 2.dp else 1.2.dp,
                    color = if (focused) accent else AppColors.PanelBorder,
                    shape = RoundedCornerShape(26.dp),
                ),
        ) {
            content()
            // 顶部高光描边（玻璃上缘反光，覆盖在最上层）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .padding(horizontal = 20.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.85f), Color.Transparent),
                        ),
                    ),
            )
        }
    }
}
