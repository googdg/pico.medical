package com.picospace.zhenqian5min.feature.comfort

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picospace.zhenqian5min.model.AudioState
import com.picospace.zhenqian5min.ui.components.PanelSurface
import com.picospace.zhenqian5min.ui.theme.AppColors

/**
 * 「儿童安抚」面板：作为右侧空间音频的状态指示。
 * 主要安抚视觉由面板外的 Tripo 3D 熊猫承担；面板本身只做引导与状态提示。
 */
@Composable
fun ComfortPanelContent(
    audioState: AudioState,
    focused: Boolean,
    modifier: Modifier = Modifier,
) {
    PanelSurface(focused = focused, modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            com.pico.spatial.ui.design.Text(
                text = "儿童安抚",
                color = AppColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(14.dp))
            BreathingIndicator(active = audioState != AudioState.STOPPED)
            Spacer(Modifier.height(14.dp))
            StatusPill(audioState)
            Spacer(Modifier.height(8.dp))
            com.pico.spatial.ui.design.Text(
                text = "看向右侧的熊猫，听它慢慢呼吸",
                color = AppColors.Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            com.pico.spatial.ui.design.Text(
                text = "空间音频 · 声源在右侧",
                color = AppColors.FocusBorder,
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
private fun BreathingIndicator(active: Boolean) {
    val transition = rememberInfiniteTransition()
    val breath by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "breath",
    )
    val scale = if (active) breath else 0.92f

    Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        // 外层柔光环（静态）
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(AppColors.FocusBorder.copy(alpha = 0.14f), CircleShape),
        )
        // 内层呼吸核心
        val coreGradient =
            if (active) {
                Brush.radialGradient(listOf(Color(0xFFF3B183), AppColors.Accent))
            } else {
                Brush.radialGradient(listOf(Color(0xFFDCE9EC), AppColors.FocusBorder))
            }
        Box(
            modifier = Modifier
                .size(58.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .background(coreGradient, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            com.pico.spatial.ui.design.Text(
                text = "◌",
                color = Color.White,
                fontSize = 28.sp,
            )
        }
    }
}

@Composable
private fun StatusPill(audioState: AudioState) {
    val (text, active) =
        when (audioState) {
            AudioState.STOPPED -> "看向熊猫，安抚音频将淡入" to false
            AudioState.FADING_IN -> "正在淡入…" to true
            AudioState.PLAYING -> "轻柔呼吸声播放中" to true
            AudioState.FADING_OUT -> "正在淡出…" to false
        }
    Box(
        modifier = Modifier
            .background(
                if (active) AppColors.Accent.copy(alpha = 0.16f) else AppColors.SectionSurface,
                RoundedCornerShape(20.dp),
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        com.pico.spatial.ui.design.Text(
            text = text,
            color = if (active) AppColors.Accent else AppColors.Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
