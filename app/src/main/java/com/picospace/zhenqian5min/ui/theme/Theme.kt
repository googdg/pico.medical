package com.picospace.zhenqian5min.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 《诊前 5 分钟》视觉规范 v0.1（开发基线）
 * 状态不能只靠颜色区分，必须同时配合图标 / 位置变化。
 */
object AppColors {
    /** 主背景 · 暖米白 */
    val Background = Color(0xFFF7F4EE)

    /** 面板底色 · 高对比内容底 */
    val Panel = Color(0xFFFFFFFF)

    /** 主文字 / 深色 · 深青蓝 */
    val TextPrimary = Color(0xFF123C46)

    /** 强调 / 主操作 · 暖橙 */
    val Accent = Color(0xFFEE8A4D)

    /** 辅助 / 焦点描边 · 柔和青灰 */
    val FocusBorder = Color(0xFF6FA9AD)

    /** 已问 / 弱化 · 需搭配完成图标 */
    val Muted = Color(0xFF8A999B)

    /** 警示 · 仅用于异常，不用于常规操作 */
    val Warning = Color(0xFFB84A3A)
}
