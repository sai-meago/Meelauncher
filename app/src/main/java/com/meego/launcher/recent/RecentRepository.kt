package com.meego.launcher.recent

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process

/**
 * 最近使用过（前台出现过）的应用 —— 多任务卡片的数据源。
 *
 * 为什么不用 ActivityManager：
 *   Android 5+ 起 getRecentTasks 对第三方只返回调用者自己的任务，
 *   removeTask 又是隐藏 API，所以改走 UsageStatsManager。
 *
 * 取数用 queryEvents（前台事件），而不是 queryUsageStats（聚合统计）：
 * 前者能立刻反映"刚刚打开/切回的应用"，后者要等系统聚合，常有延迟。
 * 需要用户在系统中授予「使用情况访问权限」（PACKAGE_USAGE_STATS）。
 */
data class RecentTask(
    val taskId: Int,
    val packageName: String,
    val label: String,
    val lastUsed: Long = 0L,
)

class RecentRepository(private val context: Context) {

    fun hasAccess(): Boolean {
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

    fun query(limit: Int = 12): List<RecentTask> {
        if (!hasAccess()) return emptyList()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyList()

        val end = System.currentTimeMillis()
        val begin = end - 7L * 24 * 3600 * 1000
        val fgEvent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            UsageEvents.Event.ACTIVITY_RESUMED
        } else {
            @Suppress("DEPRECATION")
            UsageEvents.Event.MOVE_TO_FOREGROUND
        }

        val latest = HashMap<String, Long>()
        runCatching {
            val events = usm.queryEvents(begin, end)
            val ev = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(ev)
                if (ev.eventType == fgEvent) latest[ev.packageName] = ev.timeStamp
            }
        }
        if (latest.isEmpty()) {
            // 兜底：部分 ROM 的 queryEvents 返回空，退回聚合统计
            runCatching {
                val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, begin, end) ?: return@runCatching
                for (s in stats) {
                    val prev = latest[s.packageName]
                    if (prev == null || s.lastTimeUsed > prev) latest[s.packageName] = s.lastTimeUsed
                }
            }
        }

        val pm = context.packageManager
        val self = context.packageName
        return latest.entries.asSequence()
            .filter { it.key != self }
            .filter { pm.getLaunchIntentForPackage(it.key) != null }
            .sortedByDescending { it.value }
            .take(limit)
            .map { e ->
                val label = runCatching {
                    pm.getApplicationLabel(pm.getApplicationInfo(e.key, 0)).toString()
                }.getOrDefault(e.key)
                RecentTask(
                    taskId = e.key.hashCode(),
                    packageName = e.key,
                    label = label,
                    lastUsed = e.value,
                )
            }
            .toList()
    }
}
