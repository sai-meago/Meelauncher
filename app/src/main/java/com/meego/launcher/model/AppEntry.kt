package com.meego.launcher.model

/** 应用条目：网格里一格。 */
data class AppEntry(
    val key: String,            // packageName/activity 唯一键
    val label: String,          // 显示名
    val packageName: String,
    val activityName: String,
    val firstLetter: Char,      // 排序首字母（非 A-Z 归 #）
)
