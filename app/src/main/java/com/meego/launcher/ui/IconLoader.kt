package com.meego.launcher.ui

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.meego.launcher.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 应用图标加载：真实图标（N9 网格里就是应用本来的图标），带内存缓存。
 * 一律在 IO 线程取，避免首屏卡顿。
 */
object IconLoader {
    private const val SIZE = 132
    private val cache = LruCache<String, ImageBitmap>(512)

    suspend fun load(context: Context, entry: AppEntry): ImageBitmap? =
        loadKey(context, entry.key, entry.packageName)

    suspend fun loadPackage(context: Context, pkg: String): ImageBitmap? =
        loadKey(context, pkg, pkg)

    private suspend fun loadKey(context: Context, key: String, pkg: String): ImageBitmap? {
        cache.get(key)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val d = context.packageManager.getApplicationIcon(pkg)
                val bmp: Bitmap = d.toBitmap(SIZE, SIZE)
                bmp.asImageBitmap().also { cache.put(key, it) }
            }.getOrNull()
        }
    }
}
