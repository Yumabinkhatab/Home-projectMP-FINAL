package com.example.appyuma.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.appyuma.data.entity.ChatMessageEntity

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY id ASC")
    suspend fun getAll(): List<ChatMessageEntity>

    @Insert
    suspend fun insert(message: ChatMessageEntity)

    @Insert
    suspend fun insertAll(messages: List<ChatMessageEntity>)

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun count(): Int
}
