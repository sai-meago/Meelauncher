package com.meego.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meego.launcher.recent.RecentTask

/**
 * 多任务卡片（N9）：横向一排，居中卡片完整、两侧露出邻卡边缘，上甩关闭。
 * 系统不向第三方桌面提供任务截图，卡片用应用图标代替预览。
 */
@Composable
fun RecentCardsScreen(
    tasks: List<RecentTask>,
    hasAccess: Boolean,
    onOpen: (RecentTask) -> Unit,
    onDismiss: (RecentTask) -> Unit,
    onRequestAccess: () -> Unit,
) {
    if (tasks.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 40.dp),
            ) {
                if (hasAccess) {
                    Text("暂无最近使用记录", color = MeeColors.sub, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "授权后先用几个应用，再回到桌面即可看到",
                        color = MeeColors.dim,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    Text(
                        "需要「使用情况访问权限」",
                        color = MeeColors.text,
                        fontSize = 15.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Android 不向第三方桌面提供最近任务，只能读取应用使用记录",
                        color = MeeColors.dim,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "点此去授权",
                        color = MeeColors.accent,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { onRequestAccess() },
                    )
                }
            }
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
    cardW: Dp,
    cardH: Dp,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var dy by remember(task.packageName) { mutableStateOf(0f) }
    val glyph = remember(task.packageName) { N9Icons.glyphFor(task.packageName, task.label) }
    var icon by remember(task.packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(task.packageName) { if (glyph == null) icon = IconLoader.loadPackage(context, task.packageName) }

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
            MeeTile(bitmap = icon, size = 96.dp, glyph = glyph)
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
