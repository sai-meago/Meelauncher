package com.meego.launcher.feed

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * 事件流数据源：Meego N9 事件视图 —— 通知按时间倒序汇成时间线。
 *
 * MVP：缓存最近 100 条（sbn 留引用，点击跳来源应用），后续二期加 RemoteInput 直接回复。
 */
object FeedStore {
    private val lock = Any()
    private val items = ArrayDeque<FeedItem>(100)
    var listener: (() -> Unit)? = null

    fun push(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        val title = extras.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(android.app.Notification.EXTRA_TEXT)?.toString() ?: ""
        if (title.isBlank() && text.isBlank()) return
        synchronized(lock) {
            // 去重：同 key 同 title+text 的连续旧条目移除（更新而非堆叠）
            items.removeAll { it.key == sbn.key && it.title == title && it.text == text }
            items.removeAll { it.key == sbn.key && it.title == title }
            items.addFirst(
                FeedItem(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    title = title,
                    text = text,
                    whenAt = sbn.postTime,
                )
            )
            while (items.size > 100) items.removeLast()
        }
        listener?.invoke()
    }

    fun remove(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val k = sbn.key
        synchronized(lock) { items.removeAll { it.key == k } }
        listener?.invoke()
    }

    fun snapshot(): List<FeedItem> = synchronized(lock) { items.toList() }
}

data class FeedItem(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val whenAt: Long,
)

class NotificationFeed : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) = FeedStore.push(sbn)
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = FeedStore.remove(sbn)
}
