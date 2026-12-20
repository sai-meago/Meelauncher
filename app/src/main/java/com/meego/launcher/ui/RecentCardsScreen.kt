package com.meego.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meego.launcher.recent.RecentTask

/**
 * 多任务卡片（N9）：横向一排卡片，居中卡片完整、两侧露出邻卡边缘，
 * 上甩关闭。系统不向第三方桌面提供任务截图，卡片用应用图标代替预览。
 */
@Composable
fun RecentCardsScreen(
    tasks: List<RecentTask>,
    onOpen: (RecentTask) -> Unit,
    onDismiss: (RecentTask) -> Unit,
) {
    if (tasks.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("没有最近使用的应用", color = MeeColors.dim, fontSize = 14.sp)
        }
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cardW = maxWidth * 0.62f
        val cardH = maxHeight * 0.70f
        LazyRow(
            state = rememberLazyListState(),
            contentPadding = PaddingValues(horizontal = 44.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize(),
        ) {
            items(tasks, key = { it.packageName }) { task ->
                RecentCard(
                    task = task,
                    cardW = cardW,
                    cardH = cardH,
                    onOpen = { onOpen(task) },
                    onDismiss = { onDismiss(task) },
                )
            }
        }
    }
}

@Composable
private fun RecentCard(
    task: RecentTask,
    cardW: androidx.compose.ui.unit.Dp,
    cardH: androidx.compose.ui.unit.Dp,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var dy by remember(task.packageName) { mutableStateOf(0f) }
    var icon by remember(task.packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(task.packageName) { icon = IconLoader.loadPackage(context, task.packageName) }

    Box(
        modifier = Modifier
            .size(cardW, cardH)
            .graphicsLayer {
                translationY = dy
                alpha = (1f - (dy / -cardH.toPx()) * 0.85f).coerceIn(0.15f, 1f)
            }
            .clip(RoundedCornerShape(14.dp))
            .background(MeeColors.card)
            .pointerInput(task.packageName) {
                detectDragGestures(
                    onDragEnd = {
                        if (dy < -cardH.toPx() * 0.3f) onDismiss() else dy = 0f
                    },
                    onDragCancel = { dy = 0f },
                ) { change, drag ->
                    change.consume()
                    dy = (dy + drag.y).coerceAtMost(0f)
                }
            }
            .pointerInput(task.packageName) {
                detectTapGestures { onOpen() }
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            MeeTile(bitmap = icon, size = 92.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                task.label,
                color = MeeColors.sub,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
