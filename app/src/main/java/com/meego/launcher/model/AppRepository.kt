package com.meego.launcher.model

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Process
import com.meego.launcher.model.AppEntry

/**
 * 已安装应用仓库：双通道合并，避免单一 API 在某些 ROM 上返回不全。
 *
 *   通道 1：LauncherApps.getActivityList —— 启动器专用接口，返回所有可启动入口
 *   通道 2：PackageManager.queryIntentActivities(LAUNCHER) —— 包可见性已由
 *           QUERY_ALL_PACKAGES 放开，可补齐通道 1 漏掉的条目
 *
 * 另外：label 取不到时回退包名，而不是丢弃该应用（以前就是这么丢的）。
 */
class AppRepository(private val context: Context) {

    fun query(): List<AppEntry> {
        val pm = context.packageManager
        val out = LinkedHashMap<String, AppEntry>()

        runCatching {
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            val user = Process.myUserHandle()
            launcherApps?.getActivityList(null, user)?.forEach { info ->
                val cn = info.componentName
                val key = "${cn.packageName}/${cn.className}"
                if (out.containsKey(key)) return@forEach
                val label = runCatching { info.label?.toString() }.getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: cn.packageName.substringAfterLast('.')
                out[key] = AppEntry(
                    key = key,
                    label = label,
                    packageName = cn.packageName,
                    activityName = cn.className,
                    firstLetter = firstLetter(label),
                )
            }
        }

        runCatching {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(intent, 0)?.forEach { ri ->
                val ai = ri.activityInfo ?: return@forEach
                val key = "${ai.packageName}/${ai.name}"
                if (out.containsKey(key)) return@forEach
                val label = runCatching { ai.loadLabel(pm)?.toString() }.getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: ai.packageName.substringAfterLast('.')
                out[key] = AppEntry(
                    key = key,
                    label = label,
                    packageName = ai.packageName,
                    activityName = ai.name,
                    firstLetter = firstLetter(label),
                )
            }
        }

        val self = context.packageName
        return out.values
            .filter { it.packageName != self }
            .sortedWith(compareBy({ it.firstLetter == '#' }, { it.firstLetter }, { it.label }))
    }

    fun launchIntent(entry: AppEntry): Intent? =
        context.packageManager.getLaunchIntentForPackage(entry.packageName)

    private fun firstLetter(label: String): Char {
        val c = label.firstOrNull()?.uppercaseChar() ?: '#'
        return if (c in 'A'..'Z') c else '#'
    }
}
