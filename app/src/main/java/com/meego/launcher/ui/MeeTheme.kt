package com.meego.launcher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Meego N9 (Harmattan) 视觉体系。
 * 深黑底、发光强调色、玻璃质感圆角方块图标、无文字标签的纯图标网格。
 */
object MeeColors {
    val bg = Color(0xFF07090B)             // 主背景（近黑）
    val bgTop = Color(0xFF10151A)          // 顶部渐变
    val card = Color(0xFF151A20)           // 卡片
    val text = Color(0xFFF2F5F7)           // 主文字
    val sub = Color(0xFF9AA5B1)            // 次文字
    val dim = Color(0xFF5B6673)            // 弱化
    val accent = Color(0xFF2FC3F0)         // N9 青
    val divider = Color(0xFF1E242B)
}

/** 顶栏：左侧时间，右侧事件数（对应 N9 顶部状态区）。 */
@Composable
fun MeeStatusBar(eventCount: Int, modifier: Modifier = Modifier) {
    val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .padding(horizontal = 22.dp)
            .height(46.dp)
    ) {
        Text(
            fmt.format(Date()),
            color = MeeColors.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Light,
        )
        Spacer(Modifier.weight(1f))
        if (eventCount > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MeeColors.accent.copy(alpha = 0.16f))
            ) {
                Text(
                    if (eventCount > 99) "99+" else eventCount.toString(),
                    color = MeeColors.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

/** 底部页指示点（N9 三个点）。 */
@Composable
fun MeeDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(vertical = 6.dp)
    ) {
        repeat(count) { i ->
            val active = current == i
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .size(if (active) 7.dp else 5.dp)
                    .clip(CircleShape)
                    .background(if (active) MeeColors.accent else Color(0x33FFFFFF))
            )
        }
    }
}

/**
 * N9 风格应用图标：玻璃感圆角方块（半透明渐变 + 细白边）+ 真实图标居中。
 * 未加载完成时显示占位圆。
 */
@Composable
fun MeeTile(bitmap: ImageBitmap?, size: Dp = 58.dp) {
    val corner = RoundedCornerShape(size * 0.28f)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(corner)
            .background(
                Brush.linearGradient(
                    listOf(Color(0x3DFFFFFF), Color(0x0FFFFFFF))
                )
            )
            .border(0.7.dp, Color(0x24FFFFFF), corner)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = Modifier.size(size * 0.68f)
            )
        } else {
            Box(
                Modifier
                    .size(size * 0.46f)
                    .clip(CircleShape)
                    .background(Color(0x22FFFFFF))
            )
        }
    }
}
