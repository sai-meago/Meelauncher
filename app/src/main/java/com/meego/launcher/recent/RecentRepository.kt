package com.meego.launcher.recent

import android.app.AppOpsManager
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process

/**
 * 后台卡片数据：最近用过的应用。
 *
 * Android 5+ 起 `ActivityManager.getRecentTasks` 对第三方只返回自己，
 * `removeTask` 也属隐藏 API，所以这里改用 UsageStatsManager：
 * 需要用户在系统设置里授予「使用情况访问权限」（PACKAGE_USAGE_STATS）。
 * 未授权时列表为空，界面会给出提示。
 */
data class RecentTask(
    val taskId: Int,          // 只作列表 key：packageName.hashCode()
    val packageName: String,
    val label: String,
    val lastUsed: Long = 0L,
)

class RecentRepository(private val context: Context) {

    private fun hasUsageAccess(): Boolean {
        val ops = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ops.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            ops.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun hasAccess(): Boolean = hasUsageAccess()

    fun query(limit: Int = 12): List<RecentTask> {
        if (!hasUsageAccess()) return emptyList()
        val pm = context.packageManager
        val self = context.packageName
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyList()
        val end = System.currentTimeMillis()
        val begin = end - 7L * 24 * 3600 * 1000
        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_WEEKLY, begin, end)
            ?: return emptyList()

        val latest = LinkedHashMap<String, UsageStats>()
        for (s in stats) {
            if (s.packageName == self) continue
            val prev = latest[s.packageName]
            if (prev == null || s.lastTimeUsed > prev.lastTimeUsed) latest[s.packageName] = s
        }
        return latest.values
            .sortedByDescending { it.lastTimeUsed }
            .asSequence()
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .map { s ->
                val label = runCatching {
                    pm.getApplicationLabel(pm.getApplicationInfo(s.packageName, 0)).toString()
                }.getOrDefault(s.packageName)
                RecentTask(
                    taskId = s.packageName.hashCode(),
                    packageName = s.packageName,
                    label = label,
                    lastUsed = s.lastTimeUsed,
                )
            }
            .take(limit)
            .toList()
    }
}
