package com.picospace.zhenqian5min.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 《诊前 5 分钟》视觉规范 v0.2（产品级）
 * 状态不能只靠颜色区分，必须同时配合图标 / 位置变化。
 * 每个功能域拥有独立语义色，用于标签、图标、图表与槽位，形成统一的视觉记忆点。
 */
object AppColors {
    /** 面板渐变顶色 · 暖白 */
    val PanelTop = Color(0xFFFFFEFB)

    /** 面板渐变底色 · 暖米白 */
    val PanelBottom = Color(0xFFF6F1E7)

    /** 面板纯色底（回退） */
    val Panel = Color(0xFFFFFFFF)

    /** 主文字 · 深青蓝 */
    val TextPrimary = Color(0xFF163842)

    /** 次要文字 · 灰青 */
    val TextSecondary = Color(0xFF52686E)

    /** 辅助 / 弱化文字 */
    val Muted = Color(0xFF8FA0A3)

    /** 强调 / 主操作 · 暖橙 */
    val Accent = Color(0xFFF08A4B)

    /** 焦点描边 · 柔和青 */
    val FocusBorder = Color(0xFF7FB2B0)

    /** 警示 · 仅用于异常 */
    val Warning = Color(0xFFB84A3A)

    /** 完成态 · 柔和青绿 */
    val Success = Color(0xFF4E9A7A)
    val SuccessSoft = Color(0xFFE2F1EA)

    /** 面板非激活细边框 */
    val PanelBorder = Color(0xFFE6DFD2)

    /** 面板玻璃厚度侧边色（模拟实体玻璃板的可见厚度） */
    val PanelEdge = Color(0xFFD8CCB6)

    /** 轻量分区底色 */
    val SectionSurface = Color(0xFFF7F3EA)

    // —— 功能域语义色 ——

    /** 生长发育 · 青绿 */
    val Growth = Color(0xFF3E9B8E)
    val GrowthSoft = Color(0xFFE1F0EC)

    /** 用药 · 暖橙 */
    val Med = Color(0xFFF08A4B)
    val MedSoft = Color(0xFFFBE9DC)

    /** 疫苗 · 蓝 */
    val Vaccine = Color(0xFF4A82B8)
    val VaccineSoft = Color(0xFFE4EDF6)

    /** 安抚 · 柔粉 */
    val Comfort = Color(0xFFE8798F)
    val ComfortSoft = Color(0xFFFBE4EA)
}
