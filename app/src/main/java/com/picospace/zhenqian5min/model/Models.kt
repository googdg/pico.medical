package com.picospace.zhenqian5min.model

/** 问题卡状态 */
enum class QuestionState { PENDING, ASKED }

/** 「今日三问」问题卡 */
data class QuestionCard(
    val id: String,
    val title: String,
    val shortTitle: String,
    val tag: String,
    val state: QuestionState = QuestionState.PENDING,
)

/** 生长曲线数据点 */
data class GrowthPoint(val age: String, val height: Float)

/** 生长记录 */
data class GrowthRecord(
    val ageLabel: String,
    val heightCm: Float,
    val unit: String = "cm",
    val points: List<GrowthPoint>,
)

/** 用药条目 */
data class MedicationItem(
    val id: String,
    val name: String,
    val schedule: String,
    val dose: String = "",
    val note: String,
)

/** 疫苗记录 */
data class VaccineRecord(
    val nextDate: String,
    val vaccineName: String,
)

/** 当前被头部朝向激活的面板 */
enum class PanelFocus { FRONT, LEFT, RIGHT, NONE }

/** 空间音频播放状态机 */
enum class AudioState { STOPPED, FADING_IN, PLAYING, FADING_OUT }
