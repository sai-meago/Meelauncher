package com.meego.launcher.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meego.launcher.model.AppEntry
import com.meego.launcher.model.AppRepository

/** Meego N9 主色体系：深底、亮青蓝强调。 */
object MeeColors {
    val bg = Color(0xFF0B0E11)
    val card = Color(0xFF161B21)
    val text = Color(0xFFE6E9EC)
    val dim = Color(0xFF7C8894)
    val accent = Color(0xFF00A9E0)
}

/**
 * 应用网格视图（N9 第三视图）：无抽屉、按名排序、每屏 4 列。
 * 键盘：字母=滚到该字母区、空格=下一屏、sym=搜索（MVP 先留回调）。
 */
@Composable
fun AppGridScreen(
    apps: List<AppEntry>,
    onOpenApp: (AppEntry) -> Unit,
    letterJump: Char?,          // 变化即滚动到该字母区
    pageStep: Int,              // 累加翻页计数（空格）
    onAppRepositoryReady: (AppRepository) -> Unit = {},
) {
    val context = LocalContext.current
    val gridState = rememberLazyGridState()
    val columns = 4
    var rowsPerScreen by remember { mutableStateOf(5) }

    // 字母直跳
    LaunchedEffect(letterJump) {
        if (letterJump == null) return@LaunchedEffect
        val idx = apps.indexOfFirst { it.firstLetter == letterJump }
        if (idx >= 0) gridState.animateScrollToItem(idx, scrollOffset = -24)
    }
    // 空格翻页：一屏 = rowsPerScreen 行
    LaunchedEffect(pageStep) {
        if (pageStep == 0) return@LaunchedEffect
        val first = gridState.firstVisibleItemIndex
        val pageItems = columns * rowsPerScreen
        val target = (first + pageItems).coerceAtMost((apps.size - 1).coerceAtLeast(0))
        gridState.animateScrollToItem(target)
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(MeeColors.bg)
            .pointerInput(Unit) {
                detectTapGestures {
                    rowsPerScreen = (this.size.height / 110.dp.toPx()).toInt().coerceAtLeast(3)
                }
            }
    ) {
        rowsPerScreen = (maxHeight / 110.dp).toInt().coerceAtLeast(3)
        val repo = remember { AppRepository(context) }
        LaunchedEffect(repo) { onAppRepositoryReady(repo) }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            state = gridState,
            contentPadding = PaddingValues(vertical = 56.dp, horizontal = 12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(apps, key = { it.key }) { app ->
                AppCell(app = app, onClick = { onOpenApp(app) })
            }
        }
    }
}

@Composable
private fun AppCell(app: AppEntry, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(6.dp)
            .fillMaxWidth()
            .pointerInput(Unit) { detectTapGestures(onTap = { onClick() }) },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .background(MeeColors.card, RoundedCornerShape(16.dp))
        ) {
            Text(
                text = app.label.take(1),
                color = MeeColors.accent,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = app.label,
            color = MeeColors.text,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
