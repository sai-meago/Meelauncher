package com.meego.launcher.ui

import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meego.launcher.recent.RecentTask
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 后台卡片视图（N9 第一视图）：最近任务轮播。
 * 卡片横滑切换、上甩关闭任务（removeTask）。
 */
@Composable
fun RecentCardsScreen(
    tasks: List<RecentTask>,
    onOpen: (RecentTask) -> Unit,
    onDismiss: (RecentTask) -> Unit,
) {
    val listState = rememberLazyListState()
    Box(
        Modifier
            .fillMaxSize()
            .background(MeeColors.bg)
    ) {
        if (tasks.isEmpty()) {
            Text(
                "没有运行中的应用",
                color = MeeColors.dim,
                fontSize = 16.sp,
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            LazyRow(
                state = listState,
                verticalAlignment = Alignment.CenterVertically,
                contentPadding = PaddingValues(horizontal = 36.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
            ) {
                items(tasks, key = { it.packageName }) { task ->
                    RecentCard(
                        task = task,
                        onOpen = { onOpen(task) },
                        onDismiss = { onDismiss(task) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentCard(task: RecentTask, onOpen: () -> Unit, onDismiss: () -> Unit) {
    var dy by remember { mutableStateOf(0f) }
    var dismissed by remember { mutableStateOf(false) }
    val pm = LocalContext.current.packageManager
    val iconLetter = runCatching {
        pm.getApplicationLabel(pm.getApplicationInfo(task.packageName, 0)).firstOrNull()
    }.getOrNull() ?: '·'

    if (dismissed) return
    Box(
        Modifier
            .offset(y = dy.dp)
            .size(240.dp, 360.dp)
            .background(MeeColors.card, RoundedCornerShape(20.dp))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        if (dy < -120f) { dismissed = true; onDismiss() }
                        dy = 0f
                    },
                ) { _, drag ->
                    dy = (dy + drag.y).coerceIn(-360f, 60f)
                }
            },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .background(MeeColors.accent.copy(alpha = 0.18f), RoundedCornerShape(20.dp))
            ) {
                Text(iconLetter.toString(), color = MeeColors.accent, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                task.label,
                color = MeeColors.text,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text("点击继续 · 上甩关闭", color = MeeColors.dim, fontSize = 11.sp)
        }
        // 点击打开
        Box(
            Modifier
                .matchParentSize()
                .pointerInput(Unit) {
                    detectTapGestures { onOpen() }
                }
        )
    }
}

private fun formatTime(ms: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ms))
