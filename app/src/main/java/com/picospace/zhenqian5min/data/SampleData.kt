package com.picospace.zhenqian5min.data

import com.picospace.zhenqian5min.model.GrowthPoint
import com.picospace.zhenqian5min.model.GrowthRecord
import com.picospace.zhenqian5min.model.MedicationItem
import com.picospace.zhenqian5min.model.QuestionCard
import com.picospace.zhenqian5min.model.QuestionState
import com.picospace.zhenqian5min.model.VaccineRecord

/**
 * 全部示例数据，均为虚构，不提供医疗诊断或用药建议。
 * 与 assets/sample-data.json 保持一致；比赛版本只读内存，不持久化。
 */
object SampleData {

    const val DISCLAIMER = "本应用为参赛概念作品，所有数据均为虚构示例，不提供医疗诊断或用药建议。"
    const val DATA_NOTICE = "所有数据均为虚构示例"

    val questions: List<QuestionCard> = listOf(
        QuestionCard(
            id = "q1",
            title = "孩子身高偏矮，需要查骨龄吗？",
            shortTitle = "身高偏矮，要查骨龄吗？",
            tag = "生长发育",
            state = QuestionState.PENDING,
        ),
        QuestionCard(
            id = "q2",
            title = "雾化治疗还需要做几天？",
            shortTitle = "雾化还要做几天？",
            tag = "用药",
            state = QuestionState.PENDING,
        ),
        QuestionCard(
            id = "q3",
            title = "接种疫苗能和感冒药同一天吗？",
            shortTitle = "疫苗能和感冒药同一天吗？",
            tag = "疫苗",
            state = QuestionState.PENDING,
        ),
    )

    val growth: GrowthRecord = GrowthRecord(
        ageLabel = "4 岁",
        heightCm = 102f,
        unit = "cm",
        points = listOf(
            GrowthPoint(age = "3 岁", height = 96f),
            GrowthPoint(age = "3.5 岁", height = 99f),
            GrowthPoint(age = "4 岁", height = 102f),
        ),
    )

    val medications: List<MedicationItem> = listOf(
        MedicationItem(
            id = "m1",
            name = "退热糖浆",
            schedule = "发热时 · 按需",
            dose = "5 ml / 次",
            note = "虚构示例，不构成用药建议",
        ),
        MedicationItem(
            id = "m2",
            name = "雾化吸入液",
            schedule = "每日 2 次",
            dose = "2.5 ml / 次",
            note = "虚构示例，不构成用药建议",
        ),
    )

    val vaccine: VaccineRecord = VaccineRecord(
        nextDate = "2026-12-20",
        vaccineName = "流感疫苗",
    )
}
