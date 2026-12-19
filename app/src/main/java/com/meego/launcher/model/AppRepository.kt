package com.meego.launcher.model

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Process

/** 应用条目：网格里一格。 */
data class AppEntry(
    val key: String,            // packageName/activity 惟一键
    val label: String,          // 显示名
    val packageName: String,
    val activityName: String,
    val firstLetter: Char,      // 排序首字母（# 开头=A..Z 之外）
)

/**
 * 已安装应用仓库：读取可启动入口、按名称排序。
 * Meego N9 应用网格就是“按名字排序的无抽屉网格”，这里直接实现。
 */
class AppRepository(private val context: Context) {

    fun query(): List<AppEntry> {
        val launcherApps =
            context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
                ?: return emptyList()
        val user = Process.myUserHandle()
        val result = mutableListOf<AppEntry>()
        for (activity in launcherApps.getActivityList(null, user)) {
            val label = activity.label?.toString() ?: continue
            result.add(
                AppEntry(
                    key = "${activity.componentName.packageName}/${activity.componentName.className}",
                    label = label,
                    packageName = activity.componentName.packageName,
                    activityName = activity.componentName.className,
                    firstLetter = label.firstOrNull()?.uppercaseChar()?.let {
                        if (it in 'A'..'Z') it else '#'
                    } ?: '#',
                )
            )
        }
        return result.sortedWith(compareBy({ it.firstLetter == '#' }, { it.firstLetter }, { it.label }))
    }

    fun launchIntent(entry: AppEntry): Intent? =
        context.packageManager.getLaunchIntentForPackage(entry.packageName)
}
