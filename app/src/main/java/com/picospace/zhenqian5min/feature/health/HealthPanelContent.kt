package com.picospace.zhenqian5min.feature.health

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picospace.zhenqian5min.model.GrowthRecord
import com.picospace.zhenqian5min.model.MedicationItem
import com.picospace.zhenqian5min.model.VaccineRecord
import com.picospace.zhenqian5min.ui.theme.AppColors

/**
 * 「生长与用药」面板内容：身高曲线简图 + 近 7 天用药 + 下次疫苗日期。
 * 三个信息区块固定位置，全部标注「示例数据」，不提供编辑。
 */
@Composable
fun HealthPanelContent(
    growth: GrowthRecord,
    medications: List<MedicationItem>,
    vaccine: VaccineRecord,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PanelTitle("生长与用药")
        SampleBadge()
        GrowthSection(growth)
        MedicationSection(medications)
        VaccineSection(vaccine)
    }
}

@Composable
private fun PanelTitle(text: String) {
    com.pico.spatial.ui.design.Text(
        text = text,
        color = AppColors.TextPrimary,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun SampleBadge() {
    com.pico.spatial.ui.design.Text(
        text = "示例数据",
        color = AppColors.Muted,
        fontSize = 11.sp,
    )
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.Panel, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        com.pico.spatial.ui.design.Text(
            text = title,
            color = AppColors.Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun GrowthSection(growth: GrowthRecord) {
    SectionCard("身高曲线") {
        com.pico.spatial.ui.design.Text(
            text = "${growth.ageLabel} · ${growth.heightCm} ${growth.unit}",
            color = AppColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(8.dp))
        // 极简柱状示意，避免引入图表库
        val maxH = growth.points.maxOf { it.height }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            growth.points.forEach { p ->
                val barHeight = (p.height / maxH * 48).dp
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    com.pico.spatial.ui.design.Text(
                        text = "${p.height.toInt()}",
                        color = AppColors.Accent,
                        fontSize = 11.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(barHeight)
                            .background(AppColors.Accent, RoundedCornerShape(4.dp)),
                    )
                    Spacer(Modifier.height(4.dp))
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
private fun MedicationSection(medications: List<MedicationItem>) {
    SectionCard("近 7 天用药") {
        medications.forEach { m ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                com.pico.spatial.ui.design.Text(
                    text = m.name,
                    color = AppColors.TextPrimary,
                    fontSize = 14.sp,
                )
                com.pico.spatial.ui.design.Text(
                    text = m.schedule,
                    color = AppColors.Muted,
                    fontSize = 13.sp,
                )
            }
            Spacer(Modifier.height(4.dp))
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
        ) {
            com.pico.spatial.ui.design.Text(
                text = vaccine.vaccineName,
                color = AppColors.TextPrimary,
                fontSize = 14.sp,
            )
            com.pico.spatial.ui.design.Text(
                text = vaccine.nextDate,
                color = AppColors.Accent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
