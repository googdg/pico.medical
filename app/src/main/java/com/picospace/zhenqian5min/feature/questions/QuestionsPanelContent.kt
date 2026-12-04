package com.picospace.zhenqian5min.feature.questions

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.pico.spatial.ui.foundation.gesture.detectDragGestures
import com.picospace.zhenqian5min.model.QuestionCard
import com.picospace.zhenqian5min.model.QuestionState
import com.picospace.zhenqian5min.ui.components.PanelSurface
import com.picospace.zhenqian5min.ui.theme.AppColors

/**
 * 「今日三问」面板：3 张纵向问题卡 + 右侧常驻「已问」归档区。
 * 待问卡可向右拖拽归档；拖拽时卡片跟手位移，区外释放回弹，区内释放完成归档。
 */
@Composable
fun QuestionsPanelContent(
    questions: List<QuestionCard>,
    focused: Boolean,
    onArchive: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val askedCount = questions.count { it.state == QuestionState.ASKED }
    val allAsked = questions.all { it.state == QuestionState.ASKED }
    var draggingOverArchive by remember { mutableStateOf(false) }

    PanelSurface(focused = focused, modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize().padding(18.dp)) {
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PanelHeader()
                questions.forEach { card ->
                    QuestionCardItem(
                        card = card,
                        onArchive = onArchive,
                        onDraggingOver = { over -> draggingOverArchive = over },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                }
                if (allAsked) DoneHint()
                PanelFooter()
            }
            Spacer(Modifier.width(14.dp))
            ArchiveZone(
                askedCount = askedCount,
                active = draggingOverArchive,
                modifier = Modifier.width(88.dp).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun PanelHeader() {
    Column {
        com.pico.spatial.ui.design.Text(
            text = "今日三问",
            color = AppColors.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(2.dp))
        com.pico.spatial.ui.design.Text(
            text = "就诊前，把要问的 3 件事记下来",
            color = AppColors.Muted,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun PanelFooter() {
    com.pico.spatial.ui.design.Text(
        text = "所有数据均为虚构示例 · 不提供医疗诊断或用药建议",
        color = AppColors.Muted,
        fontSize = 10.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun QuestionCardItem(
    card: QuestionCard,
    onArchive: (String) -> Unit,
    onDraggingOver: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val asked = card.state == QuestionState.ASKED
    val context = LocalContext.current.applicationContext
    val thresholdPx = with(LocalDensity.current) { 120.dp.toPx() }

    var dragging by remember(card.id) { mutableStateOf(false) }
    var dragX by remember(card.id) { mutableFloatStateOf(0f) }
    var startX by remember(card.id) { mutableFloatStateOf(0f) }

    // 拖拽中跟手（snap）；释放后回弹（spring）
    val animatedX by animateFloatAsState(
        targetValue = if (dragging) dragX else 0f,
        animationSpec =
            if (dragging) {
                snap()
            } else {
                spring(
                    stiffness = Spring.StiffnessMediumLow,
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                )
            },
        label = "cardDragX",
    )

    val readyToDrop = dragging && dragX > thresholdPx
    LaunchedEffect(readyToDrop) { onDraggingOver(readyToDrop) }

    val cardBackground =
        when {
            asked -> Color(0xFFEDF1F2)
            readyToDrop -> AppColors.Success.copy(alpha = 0.16f)
            dragging -> AppColors.FocusBorder.copy(alpha = 0.20f)
            else -> AppColors.SectionSurface
        }
    val cardBorder =
        when {
            asked -> Color.Transparent
            readyToDrop -> AppColors.Success
            dragging -> AppColors.FocusBorder
            else -> AppColors.PanelBorder
        }
    val titleColor = if (asked) AppColors.Muted else AppColors.TextPrimary

    Box(
        modifier = modifier
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer { translationX = animatedX }
            .background(cardBackground, RoundedCornerShape(16.dp))
            .border(1.5.dp, cardBorder, RoundedCornerShape(16.dp))
            .pointerInput(card.id) {
                if (!asked) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            startX = offset.x
                            dragX = 0f
                            dragging = true
                        },
                        onDrag = { change, _ ->
                            dragX = (change.position.x - startX).coerceAtLeast(0f)
                            change.consume()
                        },
                        onDragEnd = {
                            if (dragX > thresholdPx) onArchive(card.id)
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
        contentAlignment = Alignment.TopStart,
    ) {
        Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TagChip(card.tag, asked = asked)
                if (asked) {
                    Spacer(Modifier.width(8.dp))
                    com.pico.spatial.ui.design.Text(
                        text = "✓ 已问",
                        color = AppColors.Success,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            com.pico.spatial.ui.design.Text(
                text = card.title,
                color = titleColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        if (!asked) {
            Box(modifier = Modifier.align(Alignment.BottomEnd).padding(2.dp)) {
                com.pico.spatial.ui.design.Text(
                    text =
                        when {
                            readyToDrop -> "松手归档 ✓"
                            dragging -> "继续向右拖 →"
                            else -> "→ 拖拽归档"
                        },
                    color = if (readyToDrop) AppColors.Success else if (dragging) AppColors.Accent else AppColors.Muted,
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
            .background(AppColors.Success.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        com.pico.spatial.ui.design.Text(
            text = "今日问题已整理 ✓",
            color = AppColors.Success,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ArchiveZone(askedCount: Int, active: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                if (active) AppColors.Success.copy(alpha = 0.16f) else AppColors.FocusBorder.copy(alpha = 0.10f),
                RoundedCornerShape(14.dp),
            )
            .border(
                if (active) 2.dp else 1.dp,
                if (active) AppColors.Success else AppColors.FocusBorder.copy(alpha = 0.5f),
                RoundedCornerShape(14.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            com.pico.spatial.ui.design.Text(
                text = if (active) "松手" else "已问",
                color = if (active) AppColors.Success else AppColors.Muted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            com.pico.spatial.ui.design.Text(
                text = "$askedCount / 3",
                color = if (active) AppColors.Success else AppColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            com.pico.spatial.ui.design.Text(
                text = "归档区",
                color = AppColors.Muted,
                fontSize = 10.sp,
            )
        }
    }
}
