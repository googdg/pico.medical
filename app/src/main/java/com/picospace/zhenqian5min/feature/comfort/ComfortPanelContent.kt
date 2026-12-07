package com.picospace.zhenqian5min.feature.comfort

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picospace.zhenqian5min.model.AudioState
import com.picospace.zhenqian5min.ui.components.PanelSurface
import com.picospace.zhenqian5min.ui.theme.AppColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * 「儿童安抚」面板：右侧空间音频的状态指示与引导。
 * 主要安抚视觉由面板外的 Tripo 3D 熊猫承担；面板内提供呼吸环 + 呼吸波形 + 方向引导。
 */
@Composable
fun ComfortPanelContent(
    audioState: AudioState,
    focused: Boolean,
    modifier: Modifier = Modifier,
    responding: Boolean = false,
) {
    val active = audioState == AudioState.PLAYING || audioState == AudioState.FADING_IN

    PanelSurface(focused = focused, accent = AppColors.Comfort, modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            com.pico.spatial.ui.design.Text(
                text = "儿童安抚",
                color = AppColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(16.dp))
            BreathingOrb(active = active, responding = responding)
            Spacer(Modifier.height(18.dp))
            StatusPill(audioState)
            Spacer(Modifier.height(14.dp))
            BreathingWave(active = active)
            Spacer(Modifier.height(18.dp))
            com.pico.spatial.ui.design.Text(
                text = "看向右侧的熊猫，听它慢慢呼吸",
                color = AppColors.TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            DirectionHint(active = active)
        }
    }
}

/** 多层同心呼吸环：外光晕 + 中环 + 核心，随呼吸节奏缩放 */
@Composable
private fun BreathingOrb(active: Boolean, responding: Boolean) {
    val transition = rememberInfiniteTransition()
    val breath by transition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.06f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "breath",
    )
    val baseScale = if (responding) 1.2f else 1f
    val scale = if (active || responding) breath * baseScale else 0.94f

    Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
        if (responding) {
            RespondingRipple()
        }
        // 外光晕
        Box(
            modifier = Modifier
                .size(140.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .background(AppColors.Comfort.copy(alpha = 0.10f), CircleShape),
        )
        // 中环
        val midGradient = Brush.radialGradient(listOf(Color(0xFFF7C3CD), Color(0xFFF3A3B4)))
        Box(
            modifier = Modifier
                .size(92.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .background(midGradient, CircleShape),
        )
        // 核心
        val coreGradient =
            when {
                responding -> Brush.radialGradient(listOf(Color(0xFFF9C2CE), Color(0xFFF28A9B)))
                active -> Brush.radialGradient(listOf(Color(0xFFF6B6C2), AppColors.Comfort))
                else -> Brush.radialGradient(listOf(Color(0xFFECE3E6), Color(0xFFD8C9CD)))
            }
        Box(
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer {
                    scaleX = 1f + (1f - scale)
                    scaleY = 1f + (1f - scale)
                }
                .background(coreGradient, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            com.pico.spatial.ui.design.Text(
                text = "◌",
                color = Color.White,
                fontSize = 30.sp,
            )
        }
    }
}

/** 回应态扩散声波环：从光球中心向外扩散并渐隐，模拟「被触碰后回应」 */
@Composable
private fun RespondingRipple() {
    val transition = rememberInfiniteTransition()
    val ripple by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.5f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "ripple",
    )
    val rippleAlpha = (1f - (ripple - 0.6f) / 0.9f).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .size(150.dp)
            .graphicsLayer {
                scaleX = ripple
                scaleY = ripple
                alpha = rippleAlpha
            }
            .border(2.dp, AppColors.Comfort, CircleShape),
    )
}

/** 呼吸节奏波形：7 根竖条按正弦起伏 */
@Composable
private fun BreathingWave(active: Boolean) {
    val transition = rememberInfiniteTransition()
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "wavePhase",
    )

    Row(
        modifier = Modifier.height(26.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(7) { i ->
            val t = abs(sin(phase + i * 0.75f))
            val h = (6 + 18 * t).dp
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(h)
                    .background(
                        if (active) AppColors.Comfort.copy(alpha = 0.35f + 0.5f * t) else AppColors.Muted.copy(alpha = 0.30f),
                        RoundedCornerShape(3.dp),
                    ),
            )
        }
    }
}

/** 指向右侧熊猫的箭头引导（水平轻摆） */
@Composable
private fun DirectionHint(active: Boolean) {
    val transition = rememberInfiniteTransition()
    val drift by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "arrowDrift",
    )
    val px = with(LocalDensity.current) { drift.dp.toPx() }
    Row(verticalAlignment = Alignment.CenterVertically) {
        com.pico.spatial.ui.design.Text(
            text = "空间音频 · 声源在右侧",
            color = AppColors.Muted,
            fontSize = 11.sp,
        )
        Spacer(Modifier.width(6.dp))
        com.pico.spatial.ui.design.Text(
            text = "→",
            color = if (active) AppColors.Comfort else AppColors.Muted,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.graphicsLayer { translationX = px },
        )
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
                if (active) AppColors.Comfort.copy(alpha = 0.16f) else AppColors.SectionSurface,
                RoundedCornerShape(20.dp),
            )
            .padding(horizontal = 15.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        com.pico.spatial.ui.design.Text(
            text = text,
            color = if (active) AppColors.Comfort else AppColors.Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
