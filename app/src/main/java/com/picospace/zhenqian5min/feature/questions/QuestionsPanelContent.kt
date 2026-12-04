package com.picospace.zhenqian5min.feature.questions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.foundation.gesture.detectDragGestures
import com.picospace.zhenqian5min.model.QuestionCard
import com.picospace.zhenqian5min.model.QuestionState
import com.picospace.zhenqian5min.ui.theme.AppColors

/**
 * 「今日三问」面板内容：3 张纵向问题卡 + 右侧常驻「已问」归档区。
 * 纯 Compose 2D 内容，由外层 Spatial 容器承载。
 */
@Composable
fun QuestionsPanelContent(
    questions: List<QuestionCard>,
    onArchive: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val allAsked = questions.all { it.state == QuestionState.ASKED }

    Row(modifier = modifier.fillMaxSize()) {
        // 左侧：问题卡区
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PanelTitle("今日三问")
            questions.forEach { card ->
                QuestionCardItem(card = card, onArchive = onArchive)
            }
            if (allAsked) {
                DoneHint()
            }
        }

        // 右侧：已问归档区（常驻）
        ArchiveZone(
            askedCount = questions.count { it.state == QuestionState.ASKED },
            modifier = Modifier
                .width(96.dp)
                .fillMaxHeight()
                .padding(vertical = 16.dp, horizontal = 8.dp),
        )
    }
}

@Composable
private fun PanelTitle(text: String) {
    com.pico.spatial.ui.design.Text(
        text = text,
        color = AppColors.TextPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun QuestionCardItem(
    card: QuestionCard,
    onArchive: (String) -> Unit,
) {
    val asked = card.state == QuestionState.ASKED
    val context = LocalContext.current.applicationContext
    val archiveThresholdPx = with(LocalDensity.current) { 140.dp.toPx() }

    var dragX by remember(card.id) { mutableStateOf(0f) }
    var startX by remember(card.id) { mutableStateOf(0f) }
    var dragging by remember(card.id) { mutableStateOf(false) }

    val background = when {
        asked -> Color(0xFFEDF1F2)
        dragging && dragX > 0f -> AppColors.FocusBorder.copy(alpha = 0.30f)
        else -> AppColors.Panel
    }
    val titleColor = if (asked) AppColors.Muted else AppColors.TextPrimary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .background(background, RoundedCornerShape(16.dp))
            .pointerInput(card.id) {
                if (!asked) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            startX = offset.x
                            dragX = 0f
                            dragging = true
                        },
                        onDrag = { change, _ ->
                            dragX = change.position.x - startX
                            change.consume()
                        },
                        onDragEnd = {
                            if (dragX > archiveThresholdPx) {
                                onArchive(card.id)
                            }
                            dragging = false
                            dragX = 0f
                        },
                        onDragCancel = {
                            dragging = false
                            dragX = 0f
                        },
                        context = context,
                        targetedToEntity = null,
                    )
                }
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TagChip(card.tag, asked = asked)
                if (asked) {
                    Spacer(Modifier.width(8.dp))
                    com.pico.spatial.ui.design.Text(
                        text = "✓ 已问",
                        color = AppColors.Muted,
                        fontSize = 12.sp,
                    )
                }
            }
            com.pico.spatial.ui.design.Text(
                text = card.title,
                color = titleColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        if (!asked) {
            // 待问卡右下角归档动作提示（向右拖拽归档）
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
            ) {
                com.pico.spatial.ui.design.Text(
                    text = if (dragging && dragX > 0f) "松手归档 →" else "→ 拖拽归档",
                    color = if (dragging && dragX > 0f) AppColors.Accent else AppColors.Muted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun TagChip(tag: String, asked: Boolean) {
    val bg = if (asked) Color(0xFFE7ECEE) else AppColors.Accent.copy(alpha = 0.16f)
    val fg = if (asked) AppColors.Muted else AppColors.Accent
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        com.pico.spatial.ui.design.Text(text = tag, color = fg, fontSize = 12.sp)
    }
}

@Composable
private fun DoneHint() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.FocusBorder.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        com.pico.spatial.ui.design.Text(
            text = "今日问题已整理",
            color = AppColors.TextPrimary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ArchiveZone(askedCount: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(AppColors.FocusBorder.copy(alpha = 0.10f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            com.pico.spatial.ui.design.Text(
                text = "已问",
                color = AppColors.Muted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            com.pico.spatial.ui.design.Text(
                text = "$askedCount / 3",
                color = AppColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
