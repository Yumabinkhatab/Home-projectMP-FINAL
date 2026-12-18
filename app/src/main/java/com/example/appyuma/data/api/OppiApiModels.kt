package com.example.appyuma.data.api

import com.google.gson.annotations.SerializedName

data class RemoteChatMessage(
    val id: Long = 0,
    @SerializedName("sender_name")
    val senderName: String,
    @SerializedName("message_text")
    val messageText: String,
    @SerializedName("time_label")
    val timeLabel: String = "00:00",
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class RemoteLeaderboardEntry(
    val id: Long = 0,
    val username: String,
    val xp: Int,
    val streak: Int,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)
