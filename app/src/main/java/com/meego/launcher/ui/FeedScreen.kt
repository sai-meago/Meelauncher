package com.meego.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meego.launcher.feed.FeedItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 事件流（N9 第一视图）：通知按时间倒序，左侧应用图标，右侧标题/摘要/时间。
 */
@Composable
fun FeedScreen(items: List<FeedItem>, onOpen: (FeedItem) -> Unit) {
    if (items.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("暂无事件", color = MeeColors.sub, fontSize = 17.sp, fontWeight = FontWeight.Light)
                Spacer(Modifier.height(10.dp))
                Text(
                    "设置 → 应用 → 特殊权限 → 通知使用权",
                    color = MeeColors.dim,
                    fontSize = 12.sp
                )
            }
        }
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(top = 4.dp, bottom = 64.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items, key = { it.key }) { item ->
            FeedRow(item = item, onClick = { onOpen(item) })
        }
    }
}

@Composable
private fun FeedRow(item: FeedItem, onClick: () -> Unit) {
    val context = LocalContext.current
    val glyph = remember(item.packageName) { N9Icons.glyphFor(item.packageName) }
    var icon by remember(item.packageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(item.packageName) { if (glyph == null) icon = IconLoader.loadPackage(context, item.packageName) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        MeeTile(bitmap = icon, size = 40.dp, glyph = glyph)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title.ifBlank { item.packageName.substringAfterLast('.') },
                    color = MeeColors.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.whenAt)),
                    color = MeeColors.dim,
                    fontSize = 11.sp
                )
            }
            if (item.text.isNotBlank()) {
                Text(
                    item.text,
                    color = MeeColors.sub,
                    fontSize = 12.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

/** 事件流底部留白占位，避免圆点挡住最后一条。 */
@Composable
fun FeedFooter() {
    Spacer(Modifier.size(1.dp).background(MeeColors.bg))
}
