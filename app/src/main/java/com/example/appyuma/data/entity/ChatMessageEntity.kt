package com.example.appyuma.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val senderName: String,
    val messageText: String,
    val time: String,
    val isMine: Boolean = false
)
