package com.meego.launcher.recent

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager

/**
 * 后台卡片数据：最近任务。
 *
 * Android 5+ 不再向第三方提供任务缩略图，卡片用「图标 + 名称 + 底色」呈现
 * （与 N9 卡片轮播同交互：左右滑切换、上甩关闭，只是视觉从快照换成图标卡）。
 */
data class RecentTask(
    val taskId: Int,
    val packageName: String,
    val label: String,
)

class RecentRepository(private val context: Context) {

    fun query(): List<RecentTask> {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return emptyList()
        val pm = context.packageManager
        return am.getRecentTasks(30, ActivityManager.RECENT_WITH_EXCLUDED or 0)
            .filter { it.id > 0 }
            .mapNotNull { t ->
                val base = t.baseIntent?.component?.packageName ?: t.baseIntent?.`package`
                    ?: return@mapNotNull null
                runCatching {
                    val info = pm.getApplicationInfo(base, 0)
                    RecentTask(
                        taskId = t.id,
                        packageName = base,
                        label = pm.getApplicationLabel(info)?.toString() ?: base,
                    )
                }.getOrNull()
            }
    }
}
