@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.meego.launcher.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.meego.launcher.feed.FeedStore
import com.meego.launcher.model.AppEntry
import com.meego.launcher.model.AppRepository
import com.meego.launcher.recent.RecentRepository
import com.meego.launcher.recent.RecentTask
import kotlinx.coroutines.launch

/**
 * 根视图：一个横向序列串起 N9 的全部页面
 *
 *   事件流 ← 应用第1页 ← 应用第2页 ← … ← 多任务卡片
 *
 * 这与 MeeGo Harmattan 一致：事件、应用、多任务不是三个独立「Tab」，
 * 而是同一串可横扫的页面；应用多时中间会有多页。
 */
@Composable
fun LauncherRoot(activityContext: ComponentActivity) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var apps by remember { mutableStateOf<List<AppEntry>?>(null) }
    var feed by remember { mutableStateOf(FeedStore.snapshot()) }
    var tasks by remember { mutableStateOf(emptyList<RecentTask>()) }

    LaunchedEffect(Unit) {
        apps = AppRepository(context).query()
        FeedStore.listener = { feed = FeedStore.snapshot() }
        tasks = RecentRepository(context).query()
    }

    // 每次回到桌面（按 Home 回来）刷新后台卡片
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                tasks = RecentRepository(context).query()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val list = apps
    if (list == null) {
        Box(Modifier.fillMaxSize().background(MeeColors.bg))
        return
    }

    // 每页 16 个（4×4），与 N9 一致
    val pages = remember(list) {
        if (list.isEmpty()) listOf(emptyList<AppEntry>()) else list.chunked(16)
    }
    // 页面编号：0=事件流，1..pages.size=应用页，末尾=多任务
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { pages.size + 2 })
    val tasksPage = pages.size + 1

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
        // 第三方应用无法真正结束别人的任务（removeTask 为隐藏 API），只从列表移除
        tasks = tasks.filterNot { it.packageName == task.packageName }
    }

    val goPage: (Int) -> Unit = { target ->
        scope.launch { pagerState.animateScrollToPage(target.coerceIn(0, pages.size + 1)) }
    }

    Box(Modifier.fillMaxSize().background(MeeColors.bg)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            when {
                page == 0 -> FeedScreen(items = feed, onOpen = { item ->
                    context.packageManager.getLaunchIntentForPackage(item.packageName)?.let {
                        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(it)
                    }
                })
                page == tasksPage -> RecentCardsScreen(
                    tasks = tasks,
                    onOpen = openTask,
                    onDismiss = dismissTask,
                )
                else -> AppPage(
                    entries = pages.getOrElse(page - 1) { emptyList() },
                    onOpen = openApp,
                )
            }
        }

        // 顶部：状态行 + 应用页指示点（N9 的点在顶部）
        Column(
            Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MeeStatusBar(eventCount = feed.size)
            if (pagerState.currentPage in 1..pages.size) {
                MeeDots(count = pages.size, current = pagerState.currentPage - 1)
            }
        }

        // 物理键盘
        val keyHandler = remember(pagerState, pages) {
            KeyRouteHandler(
                onLetter = { c ->
                    val idx = list.indexOfFirst { it.firstLetter == c }
                    if (idx >= 0) goPage(idx / 16 + 1)
                },
                onNext = { goPage(pagerState.currentPage + 1) },
                onPrev = { goPage(pagerState.currentPage - 1) },
                onEvents = { goPage(0) },
                onTasks = { goPage(pages.size + 1) },
            )
        }
        DisposableEffect(activityContext, keyHandler) {
            activityContext.setKeyHandler(keyHandler)
            onDispose { activityContext.clearKeyHandler() }
        }
    }
}

/**
 * Key2 物理键盘路由（启动器界面没有输入框，按键不经输入法）。
 *   字母 a-z：跳到该字母首个应用所在页
 *   空格 / →：下一页；← / 退格：上一页
 *   sym：事件流；end：多任务
 */
class KeyRouteHandler(
    private val onLetter: (Char) -> Unit,
    private val onNext: () -> Unit,
    private val onPrev: () -> Unit,
    private val onEvents: () -> Unit,
    private val onTasks: () -> Unit,
) {
    fun handle(keyCode: Int, event: KeyEvent): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_DPAD_RIGHT -> { onNext(); return true }
            KeyEvent.KEYCODE_DPAD_LEFT -> { onPrev(); return true }
            KeyEvent.KEYCODE_SYM -> { onEvents(); return true }
            KeyEvent.KEYCODE_MOVE_END -> { onTasks(); return true }
        }
        val c = event.unicodeChar.toChar()
        if (c in 'a'..'z' || c in 'A'..'Z') {
            onLetter(c.uppercaseChar())
            return true
        }
        return false
    }
}

fun ComponentActivity.setKeyHandler(h: KeyRouteHandler) { KeyHandlerHost.map[this] = h }

fun ComponentActivity.clearKeyHandler() { KeyHandlerHost.map.remove(this) }

object KeyHandlerHost {
    val map = mutableMapOf<ComponentActivity, KeyRouteHandler>()
    fun dispatch(activity: ComponentActivity, keyCode: Int, event: KeyEvent): Boolean =
        map[activity]?.handle(keyCode, event) ?: false
}
