package com.meego.launcher.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.meego.launcher.model.AppEntry

/**
 * 一页应用网格（N9）：4 列 × 4 行、纯图标无文字、四周大留白。
 */
@Composable
fun AppPage(entries: List<AppEntry>, onOpen: (AppEntry) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 96.dp, bottom = 56.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        for (r in 0 until 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (c in 0 until 4) {
                    val entry = entries.getOrNull(r * 4 + c)
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (entry != null) {
                            AppCell(entry = entry, onClick = { onOpen(entry) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppCell(entry: AppEntry, onClick: () -> Unit) {
    val context = LocalContext.current
    val glyph = remember(entry.key) { N9Icons.glyphFor(entry.packageName, entry.label) }
    var bmp by remember(entry.key) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(entry.key) { if (glyph == null) bmp = IconLoader.load(context, entry) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.pointerInput(entry.key) {
            detectTapGestures(onTap = { onClick() })
        },
    ) {
        MeeTile(bitmap = bmp, size = 62.dp, glyph = glyph)
    }
}
