package com.meego.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** 判断本应用是否为系统当前默认桌面。 */
object LauncherStatus {
    @Suppress("DEPRECATION")
    fun isDefaultHome(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName == context.packageName
    }

    @Suppress("DEPRECATION")
    fun defaultHomePackage(context: Context): String {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName ?: "(无)"
    }
}

/** 轻量诊断计数，用于在界面上看清 Home 到底发生了什么。 */
object Diag {
    var defaultHomePkg: String = "(未读取)"
    var homeKeyCount: Int = 0
    var newIntentCount: Int = 0
    var lastEvent: String = "init"
    var selfPackage: String = ""
}
