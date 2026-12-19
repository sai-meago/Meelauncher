package com.meego.launcher

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.meego.launcher.ui.KeyHandlerHost
import com.meego.launcher.ui.LauncherRoot

/**
 * MeeLauncher 主入口（HOME Activity）。
 *
 * Meego N9 三视图逻辑：
 *   事件流（最左）←→ 应用网格（中，默认）←→ 后台卡片（最右）
 * 物理键盘（Key2）：
 *   字母=网格直跳 / 空格=翻页 / sym=搜索 / 触摸板=列表导航 / 回车=打开
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LauncherRoot(activityContext = this)
        }
    }

    // 物理键盘走 dispatchKeyEvent 直达（启动器界面无输入框，不经输入法）
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            if (KeyHandlerHost.dispatch(this, event.keyCode, event)) return true
        }
        return super.dispatchKeyEvent(event)
    }
}
