package com.picospace.zhenqian5min.feature.health

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picospace.zhenqian5min.model.GrowthPoint
import com.picospace.zhenqian5min.model.GrowthRecord
import com.picospace.zhenqian5min.model.MedicationItem
import com.picospace.zhenqian5min.model.VaccineRecord
import com.picospace.zhenqian5min.ui.components.PanelSurface
import com.picospace.zhenqian5min.ui.theme.AppColors

/**
 * 「生长与用药」面板：身高曲线 + 近 7 天用药 + 下次疫苗。
 * 三个信息区块用 weight 分配高度，保证内容完整、不溢出；全部标注「示例数据」。
 */
@Composable
fun HealthPanelContent(
    growth: GrowthRecord,
    medications: List<MedicationItem>,
    vaccine: VaccineRecord,
    focused: Boolean,
    modifier: Modifier = Modifier,
) {
    PanelSurface(focused = focused, accent = AppColors.Growth, modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.pico.spatial.ui.design.Text(
                    text = "生长与用药",
                    color = AppColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                SampleBadge()
            }
            GrowthSection(growth, modifier = Modifier.weight(2.4f).fillMaxWidth())
            MedicationSection(medications, modifier = Modifier.weight(1.2f).fillMaxWidth())
            VaccineSection(vaccine, modifier = Modifier.weight(0.9f).fillMaxWidth())
        }
    }
}

@Composable
private fun SampleBadge() {
    Box(
        modifier = Modifier
            .background(AppColors.SectionSurface, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        com.pico.spatial.ui.design.Text(
            text = "示例数据",
            color = AppColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun GrowthSection(growth: GrowthRecord, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(AppColors.SectionSurface, RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                com.pico.spatial.ui.design.Text(
                    text = "身高曲线",
                    color = AppColors.Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
                com.pico.spatial.ui.design.Text(
                    text = "${growth.ageLabel} · ${growth.heightCm.toInt()} ${growth.unit}",
                    color = AppColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            val prevHeight = growth.points.dropLast(1).lastOrNull()?.height
            if (prevHeight != null) {
                val delta = (growth.heightCm - prevHeight).toInt()
                Box(
                    modifier = Modifier
                        .background(AppColors.SuccessSoft, RoundedCornerShape(12.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    com.pico.spatial.ui.design.Text(
                        text = "↑ +$delta cm",
                        color = AppColors.Success,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        GrowthChart(
            points = growth.points,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
        Spacer(Modifier.height(2.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            growth.points.forEach { p ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    com.pico.spatial.ui.design.Text(
                        text = "${p.height.toInt()}",
                        color = AppColors.Growth,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    com.pico.spatial.ui.design.Text(
                        text = p.age,
                        color = AppColors.Muted,
                        fontSize = 10.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun GrowthChart(points: List<GrowthPoint>, modifier: Modifier = Modifier) {
    if (points.size < 2) return

    // 最新数据点脉冲动画
    val transition = rememberInfiniteTransition()
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "latestPulse",
    )

    val lineColor = AppColors.Growth
    Canvas(modifier = modifier) {
        val minH = points.minOf { it.height }
        val maxH = points.maxOf { it.height }
        val range = (maxH - minH).coerceAtLeast(1f)

        val topPad = size.height * 0.14f
        val bottomPad = size.height * 0.14f
        val sidePad = size.width * 0.08f
        val plotW = size.width - sidePad * 2
        val plotH = size.height - topPad - bottomPad

        val xs = List(points.size) { i -> sidePad + plotW * i / (points.size - 1) }
        val ys =
            points.map { p ->
                val t = (p.height - minH) / range
                bottomPad + plotH * (1f - t)
            }

        // 横向网格虚线（3 条）
        val gridY = listOf(0f, 0.5f, 1f).map { t -> bottomPad + plotH * (1f - t) }
        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        gridY.forEach { y ->
            drawLine(
                color = Color(0xFFE3DDD0),
                start = Offset(sidePad, y),
                end = Offset(size.width - sidePad, y),
                strokeWidth = 1f,
                pathEffect = dash,
            )
        }

        // 平滑曲线路径
        val line =
            Path().apply {
                moveTo(xs.first(), ys.first())
                for (i in 0 until xs.size - 1) {
                    val xc = (xs[i] + xs[i + 1]) / 2f
                    val yc = (ys[i] + ys[i + 1]) / 2f
                    quadraticBezierTo(xs[i], ys[i], xc, yc)
                }
                lineTo(xs.last(), ys.last())
            }

        // 面积渐变填充
        val area =
            Path().apply {
                addPath(line)
                lineTo(xs.last(), bottomPad + plotH)
                lineTo(xs.first(), bottomPad + plotH)
                close()
            }
        drawPath(
            path = area,
            brush =
                Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f)),
                    startY = topPad,
                    endY = bottomPad + plotH,
                ),
        )

        // 折线
        drawPath(path = line, color = lineColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))

        // 数据点：白描边 + 内芯；最新点加脉冲光环
        xs.indices.forEach { i ->
            val isLatest = i == xs.size - 1
            if (isLatest) {
                drawCircle(
                    color = lineColor.copy(alpha = (1f - pulse) * 0.45f),
                    radius = 5f + pulse * 9f,
                    center = Offset(xs[i], ys[i]),
                )
            }
            drawCircle(color = Color.White, radius = 5f, center = Offset(xs[i], ys[i]))
            drawCircle(color = lineColor, radius = 3f, center = Offset(xs[i], ys[i]))
        }
    }
}

@Composable
private fun MedicationSection(medications: List<MedicationItem>, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        com.pico.spatial.ui.design.Text(
            text = "近 7 天用药",
            color = AppColors.Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            medications.forEach { m ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(AppColors.MedSoft, RoundedCornerShape(14.dp))
                        .padding(11.dp),
                ) {
                    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                        com.pico.spatial.ui.design.Text(
                            text = m.name,
                            color = AppColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Column {
                            com.pico.spatial.ui.design.Text(
                                text = m.schedule,
                                color = AppColors.Med,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            com.pico.spatial.ui.design.Text(
                                text = m.dose,
                                color = AppColors.Muted,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaccineSection(vaccine: VaccineRecord, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(AppColors.VaccineSoft, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(AppColors.Vaccine, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            com.pico.spatial.ui.design.Text(
                text = "疫",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            com.pico.spatial.ui.design.Text(
                text = "下次疫苗",
                color = AppColors.Muted,
                fontSize = 11.sp,
            )
            com.pico.spatial.ui.design.Text(
                text = vaccine.vaccineName,
                color = AppColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        com.pico.spatial.ui.design.Text(
            text = formatDate(vaccine.nextDate),
            color = AppColors.Vaccine,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun formatDate(iso: String): String {
    val parts = iso.split("-")
    return if (parts.size == 3) "${parts[1].toIntOrNull() ?: parts[1]} 月 ${parts[2].toIntOrNull() ?: parts[2]} 日" else iso
}
