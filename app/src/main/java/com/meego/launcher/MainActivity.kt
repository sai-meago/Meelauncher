package com.meego.launcher

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.meego.launcher.ui.KeyHandlerHost
import com.meego.launcher.ui.LauncherRoot

/**
 * MeeLauncher 主入口（HOME Activity）。
 *
 * Home 键处理：
 *   本应用已是默认桌面时，按 Home 等于"回到自己"，直接消费掉，
 *   避免某些 ROM 把 HOME 当成"重启桌面任务"而闪退/重建界面；
 *   不是默认桌面时放行，交由系统切换到真正的桌面。
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Diag.selfPackage = packageName
        Diag.defaultHomePkg = LauncherStatus.defaultHomePackage(this)
        Diag.lastEvent = "onCreate"
        setContent {
            LauncherRoot(activityContext = this)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Diag.newIntentCount++
        Diag.lastEvent = "onNewIntent ${intent.action}"
    }

    override fun onResume() {
        super.onResume()
        Diag.defaultHomePkg = LauncherStatus.defaultHomePackage(this)
        Diag.lastEvent = "onResume"
    }

    // 桌面界面没有输入框，物理键盘直接派发
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_HOME) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                Diag.homeKeyCount++
                Diag.lastEvent = "HOME down"
            }
            if (LauncherStatus.isDefaultHome(this)) return true
        }
        if (event.action == KeyEvent.ACTION_DOWN) {
            if (KeyHandlerHost.dispatch(this, event.keyCode, event)) return true
        }
        return super.dispatchKeyEvent(event)
    }
}
