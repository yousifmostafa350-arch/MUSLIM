package com.muslim.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InboxDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC LIMIT 200")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM notifications WHERE isRead = 1")
    suspend fun clearReadNotifications()

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotification(id: Long)

    @Query("SELECT * FROM communications ORDER BY receivedAt DESC")
    fun observeCommunications(): Flow<List<CommunicationEntity>>

    @Insert
    suspend fun insertCommunication(message: CommunicationEntity): Long

    @Query("SELECT * FROM communications WHERE id = :id LIMIT 1")
    suspend fun getCommunication(id: Long): CommunicationEntity?

    @Update
    suspend fun updateCommunication(message: CommunicationEntity)

    @Query("DELETE FROM communications WHERE id = :id")
    suspend fun deleteCommunication(id: Long)
}
