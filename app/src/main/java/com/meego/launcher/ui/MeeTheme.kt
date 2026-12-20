package com.meego.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
 * 纯黑底、无彩色框架、应用图标保持原样、无文字标签。
 */
object MeeColors {
    val bg = Color(0xFF000000)             // N9 主界面就是纯黑
    val card = Color(0xFF14181D)           // 多任务卡片
    val text = Color(0xFFF2F5F7)
    val sub = Color(0xFF9AA5B1)
    val dim = Color(0xFF5B6673)
    val accent = Color(0xFF2FC3F0)         // N9 青
    val warn = Color(0xFFFF7A59)
}

/** 顶栏：左侧时间，右侧事件数（对应 N9 顶部状态区）。 */
@Composable
fun MeeStatusBar(eventCount: Int, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .padding(horizontal = 22.dp)
            .height(46.dp)
    ) {
        Text(
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
            color = MeeColors.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Light,
        )
        Spacer(Modifier.weight(1f))
        if (eventCount > 0) {
            Text(
                if (eventCount > 99) "99+" else eventCount.toString(),
                color = MeeColors.sub,
                fontSize = 11.sp,
            )
        }
    }
}

/** 应用页指示点（N9 的点在状态行下方，居中）。 */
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
                    .background(if (active) MeeColors.text else Color(0x4DFFFFFF))
            )
        }
    }
}

/**
 * N9 图标呈现：
 *   1) 有内置 N9 图标（常用应用）→ 纯色圆角底 + 白色图形
 *   2) 否则用应用自带图标，只做圆角裁剪，不加底座、边框、阴影
 */
@Composable
fun MeeTile(bitmap: ImageBitmap?, size: Dp = 62.dp, glyph: N9Glyph? = null) {
    val corner = RoundedCornerShape(size * 0.22f)
    when {
        glyph != null -> Canvas(Modifier.size(size).clip(corner)) {
            drawRect(glyph.bg)
            glyph.draw(this, this.size.minDimension)
        }
        bitmap != null -> Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = Modifier
                .size(size)
                .clip(corner)
        )
        else -> Box(
            Modifier
                .size(size)
                .clip(corner)
                .background(Color(0x14FFFFFF))
        )
    }
}
