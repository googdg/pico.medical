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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
 * 「今日三问」面板：3 张纵向问题卡 + 右侧常驻「已问」归档槽。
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
    val pendingCount = questions.count { it.state == QuestionState.PENDING }
    var draggingOverArchive by remember { mutableStateOf(false) }

    PanelSurface(focused = focused, accent = AppColors.FocusBorder, modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize().padding(22.dp)) {
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PanelHeader(pendingCount)
                questions.forEach { card ->
                    QuestionCardItem(
                        card = card,
                        onArchive = onArchive,
                        onDraggingOver = { over -> draggingOverArchive = over },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                }
                PanelFooter()
            }
            Spacer(Modifier.width(14.dp))
            ArchiveZone(
                askedCount = askedCount,
                active = draggingOverArchive,
                modifier = Modifier.width(132.dp).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun PanelHeader(pendingCount: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            com.pico.spatial.ui.design.Text(
                text = "今日三问",
                color = AppColors.TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(3.dp))
            com.pico.spatial.ui.design.Text(
                text = "就诊前，把要问的 3 件事记下来",
                color = AppColors.TextSecondary,
                fontSize = 13.sp,
            )
        }
        Box(
            modifier = Modifier
                .background(AppColors.SectionSurface, RoundedCornerShape(18.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            com.pico.spatial.ui.design.Text(
                text = "待问 $pendingCount",
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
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

    val (accent, accentSoft) = tagPalette(card.tag)

    val cardBackground =
        when {
            asked -> Color(0xFFF0F3F2)
            readyToDrop -> AppColors.SuccessSoft
            dragging -> accentSoft
            else -> Color.White
        }
    val cardBorder =
        when {
            asked -> Color(0xFFE0E6E5)
            readyToDrop -> AppColors.Success
            dragging -> accent
            else -> AppColors.PanelBorder
        }
    val titleColor = if (asked) AppColors.Muted else AppColors.TextPrimary

    Box(
        modifier = modifier
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer {
                translationX = animatedX
                if (dragging) {
                    scaleX = 1.03f
                    scaleY = 1.03f
                }
            }
            .background(cardBackground, RoundedCornerShape(18.dp))
            .border(1.5.dp, cardBorder, RoundedCornerShape(18.dp))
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
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 分类图标
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(if (asked) Color(0xFFE0E6E5) else accentSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                com.pico.spatial.ui.design.Text(
                    text = card.tag.take(1),
                    color = if (asked) AppColors.Muted else accent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                TagChip(card.tag, accent, accentSoft, asked)
                Spacer(Modifier.height(6.dp))
                com.pico.spatial.ui.design.Text(
                    text = card.title,
                    color = titleColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            if (asked) {
                Spacer(Modifier.width(10.dp))
                com.pico.spatial.ui.design.Text(
                    text = "✓",
                    color = AppColors.Success,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            } else {
                Spacer(Modifier.width(10.dp))
                DragHint(readyToDrop, dragging, accent)
            }
        }
    }
}

@Composable
private fun DragHint(readyToDrop: Boolean, dragging: Boolean, accent: Color) {
    val text =
        when {
            readyToDrop -> "松手归档"
            dragging -> "继续右拖"
            else -> "右拖归档"
        }
    val fg = if (readyToDrop) AppColors.Success else if (dragging) accent else AppColors.Muted
    Box(
        modifier = Modifier
            .background(fg.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        com.pico.spatial.ui.design.Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun TagChip(tag: String, accent: Color, accentSoft: Color, asked: Boolean) {
    Box(
        modifier = Modifier
            .background(if (asked) Color(0xFFE0E6E5) else accentSoft, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        com.pico.spatial.ui.design.Text(
            text = tag,
            color = if (asked) AppColors.Muted else accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ArchiveZone(askedCount: Int, active: Boolean, modifier: Modifier = Modifier) {
    val bg = if (active) AppColors.SuccessSoft else AppColors.SectionSurface
    val border = if (active) AppColors.Success else AppColors.PanelBorder
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(18.dp))
            .border(if (active) 2.dp else 1.dp, border, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        if (active) AppColors.Success.copy(alpha = 0.16f) else AppColors.FocusBorder.copy(alpha = 0.16f),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                com.pico.spatial.ui.design.Text(
                    text = if (active) "✓" else "⇥",
                    color = if (active) AppColors.Success else AppColors.FocusBorder,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(10.dp))
            com.pico.spatial.ui.design.Text(
                text = "已问",
                color = AppColors.Muted,
                fontSize = 12.sp,
            )
            com.pico.spatial.ui.design.Text(
                text = "$askedCount / 3",
                color = AppColors.TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            // 三个归档槽位指示
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .width(46.dp)
                            .height(6.dp)
                            .background(
                                if (i < askedCount) AppColors.Success else AppColors.PanelBorder,
                                RoundedCornerShape(3.dp),
                            ),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            com.pico.spatial.ui.design.Text(
                text = if (active) "松手归档" else "拖到此处",
                color = if (active) AppColors.Success else AppColors.Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

private fun tagPalette(tag: String): Pair<Color, Color> =
    when (tag) {
        "生长发育" -> AppColors.Growth to AppColors.GrowthSoft
        "用药" -> AppColors.Med to AppColors.MedSoft
        "疫苗" -> AppColors.Vaccine to AppColors.VaccineSoft
        else -> AppColors.Accent to AppColors.MedSoft
    }
