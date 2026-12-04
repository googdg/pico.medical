package com.picospace.zhenqian5min.feature.health

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
 * 「生长与用药」面板：身高折线图 + 近 7 天用药 + 下次疫苗。
 * 三个信息区块固定位置，全部标注「示例数据」，不提供编辑。
 */
@Composable
fun HealthPanelContent(
    growth: GrowthRecord,
    medications: List<MedicationItem>,
    vaccine: VaccineRecord,
    focused: Boolean,
    modifier: Modifier = Modifier,
) {
    PanelSurface(focused = focused, modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.pico.spatial.ui.design.Text(
                    text = "生长与用药",
                    color = AppColors.TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                SampleBadge()
            }
            GrowthSection(growth)
            MedicationSection(medications)
            VaccineSection(vaccine)
        }
    }
}

@Composable
private fun SampleBadge() {
    Box(
        modifier = Modifier
            .background(AppColors.FocusBorder.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        com.pico.spatial.ui.design.Text(
            text = "示例数据",
            color = AppColors.Muted,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.SectionSurface, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        com.pico.spatial.ui.design.Text(
            text = title,
            color = AppColors.Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun GrowthSection(growth: GrowthRecord) {
    SectionCard("身高曲线") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            com.pico.spatial.ui.design.Text(
                text = "${growth.ageLabel} · ${growth.heightCm.toInt()} ${growth.unit}",
                color = AppColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            val prevHeight = growth.points.dropLast(1).lastOrNull()?.height
            if (prevHeight != null) {
                com.pico.spatial.ui.design.Text(
                    text = "较上一条 +${(growth.heightCm - prevHeight).toInt()} cm",
                    color = AppColors.Success,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        GrowthChart(points = growth.points, modifier = Modifier.fillMaxWidth().height(60.dp))
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            growth.points.forEach { p ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    com.pico.spatial.ui.design.Text(
                        text = "${p.height.toInt()}",
                        color = AppColors.Accent,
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
    val lineColor = AppColors.Accent
    Canvas(modifier = modifier) {
        val minH = points.minOf { it.height }
        val maxH = points.maxOf { it.height }
        val range = (maxH - minH).coerceAtLeast(1f)
        val xs = List(points.size) { i -> size.width * i / (points.size - 1) }
        val ys =
            points.map { p ->
                val t = (p.height - minH) / range
                size.height - t * size.height * 0.78f - size.height * 0.08f
            }

        // 面积填充
        val area =
            Path().apply {
                moveTo(xs.first(), size.height)
                xs.indices.forEach { i -> lineTo(xs[i], ys[i]) }
                lineTo(xs.last(), size.height)
                close()
            }
        drawPath(area, lineColor.copy(alpha = 0.14f))

        // 折线
        for (i in 0 until xs.size - 1) {
            drawLine(
                color = lineColor,
                start = Offset(xs[i], ys[i]),
                end = Offset(xs[i + 1], ys[i + 1]),
                strokeWidth = 3f,
            )
        }

        // 数据点
        xs.indices.forEach { i ->
            drawCircle(color = lineColor, radius = 4.5f, center = Offset(xs[i], ys[i]))
            drawCircle(color = Color.White, radius = 2f, center = Offset(xs[i], ys[i]))
        }
    }
}

@Composable
private fun MedicationSection(medications: List<MedicationItem>) {
    SectionCard("近 7 天用药") {
        medications.forEach { m ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                com.pico.spatial.ui.design.Text(
                    text = m.name,
                    color = AppColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
                com.pico.spatial.ui.design.Text(
                    text = m.schedule,
                    color = AppColors.Muted,
                    fontSize = 13.sp,
                )
            }
            Spacer(Modifier.height(6.dp))
        }
        com.pico.spatial.ui.design.Text(
            text = "虚构示例，不构成用药建议",
            color = AppColors.Muted,
            fontSize = 10.sp,
        )
    }
}

@Composable
private fun VaccineSection(vaccine: VaccineRecord) {
    SectionCard("下次疫苗") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            com.pico.spatial.ui.design.Text(
                text = vaccine.vaccineName,
                color = AppColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
            com.pico.spatial.ui.design.Text(
                text = vaccine.nextDate,
                color = AppColors.Accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
