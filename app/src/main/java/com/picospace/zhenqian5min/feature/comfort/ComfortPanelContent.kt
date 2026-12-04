package com.picospace.zhenqian5min.feature.comfort

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picospace.zhenqian5min.model.AudioState
import com.picospace.zhenqian5min.ui.theme.AppColors

/**
 * 「儿童安抚」面板内容：柔和光球（soft-orb）+ 空间音频可视化声源。
 * P0 先用程序化光球，避免引入复杂 3D 模型；音频不可用时视觉仍正常。
 */
@Composable
fun ComfortPanelContent(
    audioState: AudioState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        com.pico.spatial.ui.design.Text(
            text = "儿童安抚",
            color = AppColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(16.dp))
        SoftOrb(active = audioState != AudioState.STOPPED)
        Spacer(Modifier.height(12.dp))
        com.pico.spatial.ui.design.Text(
            text = when (audioState) {
                AudioState.STOPPED -> "看向这里，安抚音频将淡入"
                AudioState.FADING_IN -> "正在淡入…"
                AudioState.PLAYING -> "轻柔安抚音频播放中"
                AudioState.FADING_OUT -> "正在淡出…"
            },
            color = AppColors.Muted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SoftOrb(active: Boolean) {
    val gradient = if (active) {
        Brush.radialGradient(
            colors = listOf(Color(0xFFF3B183), AppColors.Accent),
        )
    } else {
        Brush.radialGradient(
            colors = listOf(Color(0xFFDCE9EC), AppColors.FocusBorder),
        )
    }
    Box(
        modifier = Modifier
            .size(120.dp)
            .background(gradient, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        com.pico.spatial.ui.design.Text(
            text = "◌",
            color = Color.White,
            fontSize = 40.sp,
        )
    }
}
