@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.meego.launcher.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.meego.launcher.feed.FeedStore
import com.meego.launcher.model.AppEntry
import com.meego.launcher.recent.RecentRepository
import com.meego.launcher.recent.RecentTask
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp

/**
 * 启动器根视图：三页 Pager —— 事件流 / 应用网格（默认） / 后台卡片。
 *
 * Key2 物理键盘：
 *   字母键=网格内按字母直跳；空格=网格翻页；sym(搜索键)=聚焦事件流首页
 *   触摸板上下滑在网格内滚动（列表级），左右滑切页（页面级）。
 */
@Composable
fun LauncherRoot(activityContext: ComponentActivity) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })

    var apps by remember { mutableStateOf(emptyList<AppEntry>()) }
    var tasks by remember { mutableStateOf(emptyList<RecentTask>()) }
    var feed by remember { mutableStateOf(FeedStore.snapshot()) }
    var letterJump by remember { mutableStateOf<Char?>(null) }
    var pageStep by remember { mutableIntStateOf(0) }

    // 数据加载
    LaunchedEffect(Unit) {
        apps = com.meego.launcher.model.AppRepository(context).query()
        tasks = RecentRepository(context).query()
        FeedStore.listener = { feed = FeedStore.snapshot() }
    }
    // 回到桌面时刷新最近任务（onResume 简化：进入视图即刷新）
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage == 2) tasks = RecentRepository(context).query()
    }

    val openApp: (AppEntry) -> Unit = { app ->
        context.startActivity(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }
    val openTask: (RecentTask) -> Unit = { task ->
        context.packageManager.getLaunchIntentForPackage(task.packageName)?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(it)
        }
    }
    val dismissTask: (RecentTask) -> Unit = { task ->
        // Android 5+ 第三方应用无法真正结束别的应用任务（removeTask 是隐藏 API），
        // 这里只把卡片从列表移除，进程交给系统回收。
        tasks = tasks.filterNot { it.packageName == task.packageName }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(MeeColors.bg)
            .pointerInput(Unit) {
                // 顶部下拉=展开通知（Meego 顶部手势）
                // 简化：不拦全局手势，交给系统
            }
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            when (page) {
                0 -> FeedScreen(
                    items = feed,
                    onOpen = { item ->
                        context.packageManager.getLaunchIntentForPackage(item.packageName)?.let {
                            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(it)
                        }
                    },
                )
                1 -> AppGridScreen(
                    apps = apps,
                    onOpenApp = openApp,
                    letterJump = letterJump,
                    pageStep = pageStep,
                )
                else -> RecentCardsScreen(
                    tasks = tasks,
                    onOpen = openTask,
                    onDismiss = dismissTask,
                )
            }
        }
        // 页指示器（N9 底部小圆点）
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
        ) {
            repeat(3) { i ->
                Box(
                    Modifier
                        .size(if (pagerState.currentPage == i) 8.dp else 6.dp)
                        .background(
                            if (pagerState.currentPage == i) MeeColors.accent else MeeColors.dim,
                            CircleShape,
                        )
                )
            }
        }
    }

    // ===== 物理键盘路由 =====
    val keyHandler = remember(activityContext) {
        KeyRouteHandler(
            context = activityContext,
            onLetter = { c -> letterJump = c },
            onPageStep = { pageStep++ },
            onGoFeed = {
                scope.launch { pagerState.animateScrollToPage(0) }
            },
            onGoGrid = {
                scope.launch { pagerState.animateScrollToPage(1) }
            },
            onGoRecent = {
                scope.launch { pagerState.animateScrollToPage(2) }
            },
        )
    }
    DisposableEffect(activityContext) {
        activityContext.setKeyHandler(keyHandler)
        onDispose { activityContext.clearKeyHandler() }
    }
}

/**
 * Key2 物理键盘路由。
 *  字母 a-z：网格字母直跳；空格：翻页；sym：回网格首页/事件页
 *  返回 true=已消费，不透传。
 */
class KeyRouteHandler(
    private val context: Context,
    private val onLetter: (Char) -> Unit,
    private val onPageStep: () -> Unit,
    private val onGoFeed: () -> Unit,
    private val onGoGrid: () -> Unit,
    private val onGoRecent: () -> Unit,
) {
    fun handle(keyCode: Int, event: KeyEvent): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_SPACE -> {
                onPageStep()
                return true
            }
            KeyEvent.KEYCODE_SYM -> {
                // sym = Meego 快速搜索：MVP 直接跳事件流首页
                onGoFeed()
                return true
            }
        }
        val c = event.unicodeChar.toChar()
        if (c in 'a'..'z' || c in 'A'..'Z') {
            onLetter(c.uppercaseChar())
            return false   // 字母不吞：留给输入法/搜索（MVP 阶段网格无输入框）
        }
        return false
    }
}

// 简化挂接：MainActivity 转发 dispatchKeyEvent
private var ComponentActivity.keyHandlerRef: KeyRouteHandler?
    get() = window.attributes.let { null }
    set(_) {}

fun ComponentActivity.setKeyHandler(h: KeyRouteHandler) { KeyHandlerHost.map[this] = h }

fun ComponentActivity.clearKeyHandler() { KeyHandlerHost.map.remove(this) }

object KeyHandlerHost {
    val map = mutableMapOf<ComponentActivity, KeyRouteHandler>()
    fun dispatch(activity: ComponentActivity, keyCode: Int, event: KeyEvent): Boolean =
        map[activity]?.handle(keyCode, event) ?: false
}
