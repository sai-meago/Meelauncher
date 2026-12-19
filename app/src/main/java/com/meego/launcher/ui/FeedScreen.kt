package com.meego.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meego.launcher.feed.FeedItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 事件流视图（N9 第一视图的另一半）：通知按时间排成时间线。
 * 底部留事件统计徽标（同 N9 “Events” 页头部）。
 */
@Composable
fun FeedScreen(items: List<FeedItem>, onOpen: (FeedItem) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MeeColors.bg)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text("事件流", color = MeeColors.text, fontSize = 22.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.weight(1f))
            Text("${items.size}", color = MeeColors.accent, fontSize = 14.sp)
        }
        if (items.isEmpty()) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("暂无通知\n在系统设置里授予「通知使用权」后，这里会汇聚所有事件", color = MeeColors.dim, fontSize = 13.sp, lineHeight = 20.sp)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 40.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(items, key = { it.key }) { item ->
                    FeedRow(item = item, onClick = { onOpen(item) })
                }
            }
        }
    }
}

@Composable
private fun FeedRow(item: FeedItem, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title.ifBlank { item.packageName.substringAfterLast('.') },
                    color = MeeColors.text,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.whenAt)),
                    color = MeeColors.dim,
                    fontSize = 11.sp,
                )
            }
            if (item.text.isNotBlank()) {
                Text(
                    item.text,
                    color = MeeColors.dim,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
