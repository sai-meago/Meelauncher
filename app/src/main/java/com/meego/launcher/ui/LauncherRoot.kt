@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.meego.launcher.ui

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.meego.launcher.feed.FeedStore
import com.meego.launcher.model.AppEntry
import com.meego.launcher.model.AppRepository
import com.meego.launcher.recent.RecentRepository
import com.meego.launcher.recent.RecentTask
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 根视图：一个横向序列串起 N9 的全部页面
 *
 *   事件流 ← 应用第1页 ← 应用第2页 ← … ← 多任务卡片
 */
@Composable
fun LauncherRoot(activityContext: ComponentActivity) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { RecentRepository(context) }

    var apps by remember { mutableStateOf<List<AppEntry>?>(null) }
    var feed by remember { mutableStateOf(FeedStore.snapshot()) }
    var tasks by remember { mutableStateOf(emptyList<RecentTask>()) }
    var usageAccess by remember { mutableStateOf(repo.hasAccess()) }
    var isDefaultHome by remember { mutableStateOf(isDefaultLauncher(context)) }

    fun refreshRecent() {
        usageAccess = repo.hasAccess()
        tasks = if (usageAccess) repo.query() else emptyList()
    }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { AppRepository(context).query() }
        FeedStore.listener = { feed = FeedStore.snapshot() }
        refreshRecent()
    }

    // 每次回到桌面（按 Home 回来）刷新：默认桌面状态 + 后台卡片
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isDefaultHome = isDefaultLauncher(context)
                refreshRecent()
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

    val pages = remember(list) {
        if (list.isEmpty()) listOf(emptyList<AppEntry>()) else list.chunked(16)
    }
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { pages.size + 2 })
    val tasksPage = pages.size + 1

    val openApp: (AppEntry) -> Unit = { app ->
        val exact = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(exact)
        } catch (e: ActivityNotFoundException) {
            context.packageManager.getLaunchIntentForPackage(app.packageName)?.let {
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(it) }
            }
        } catch (e: SecurityException) {
            // 个别应用禁止外部启动，忽略即可
        }
    }
    val openTask: (RecentTask) -> Unit = { task ->
        context.packageManager.getLaunchIntentForPackage(task.packageName)?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(it) }
        }
    }
    val dismissTask: (RecentTask) -> Unit = { task ->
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
                        runCatching { context.startActivity(it) }
                    }
                })
                page == tasksPage -> RecentCardsScreen(
                    tasks = tasks,
                    hasAccess = usageAccess,
                    onOpen = openTask,
                    onDismiss = dismissTask,
                    onRequestAccess = { openUsageAccess(context) },
                )
                else -> AppPage(
                    entries = pages.getOrElse(page - 1) { emptyList() },
                    onOpen = openApp,
                )
            }
        }

        Column(
            Modifier.align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MeeStatusBar(eventCount = feed.size)
            if (pagerState.currentPage in 1..pages.size) {
                MeeDots(count = pages.size, current = pagerState.currentPage - 1)
            }
        }

        // 未设为默认桌面：N9 不会出现这个提示，但不提示用户就会以为"按 Home 就退出"
        if (!isDefaultHome) {
            Text(
                "未设为默认桌面 · 按 Home 会回到原桌面 · 点此设置",
                color = MeeColors.warn,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .clickable { openHomeSettings(context) },
            )
        }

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

/** 当前默认桌面是不是自己。 */
@Suppress("DEPRECATION")
private fun isDefaultLauncher(context: Context): Boolean {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val resolved = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
    return resolved?.activityInfo?.packageName == context.packageName
}

private fun openHomeSettings(context: Context) {
    val intents = listOf(
        Intent(Settings.ACTION_HOME_SETTINGS),
        Intent(Settings.ACTION_SETTINGS),
    )
    for (i in intents) {
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(i)
            return
        } catch (e: ActivityNotFoundException) {
            // 继续尝试下一个
        }
    }
}

private fun openUsageAccess(context: Context) {
    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

/**
 * Key2 物理键盘路由（启动器界面没有输入框，按键不经输入法）。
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
