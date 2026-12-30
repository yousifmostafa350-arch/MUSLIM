package com.muslim.app.data

import kotlinx.coroutines.flow.Flow

class InboxRepository(private val dao: InboxDao) {
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val communications: Flow<List<CommunicationEntity>> = dao.observeCommunications()

    suspend fun markNotificationRead(id: Long) = dao.markNotificationRead(id)
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()
    suspend fun clearReadNotifications() = dao.clearReadNotifications()
    suspend fun deleteNotification(id: Long) = dao.deleteNotification(id)

    suspend fun captureCommunication(sender: String, source: String, body: String, arabic: Boolean): Long {
        val text = body.trim()
        if (text.isEmpty()) return -1
        val analysis = CommunicationAnalyzer.analyze(text, arabic)
        return dao.insertCommunication(CommunicationEntity(
            sender = sender.trim().ifEmpty { if (arabic) "مرسل غير معروف" else "Unknown sender" }.take(80),
            source = source.trim().ifEmpty { "manual" }.take(40),
            body = text.take(4000),
            summary = analysis.summary,
            priority = analysis.priority,
            draftReply = analysis.draftReply
        ))
    }

    suspend fun communication(id: Long): CommunicationEntity? = dao.getCommunication(id)

    suspend fun markCommunicationRead(id: Long) {
        dao.getCommunication(id)?.let { dao.updateCommunication(it.copy(isRead = true)) }
    }

    suspend fun linkCommunicationToTask(id: Long, taskId: Long) {
        dao.getCommunication(id)?.let { dao.updateCommunication(it.copy(isRead = true, linkedTaskId = taskId)) }
    }

    suspend fun deleteCommunication(id: Long) = dao.deleteCommunication(id)
}
