package com.kauproject.ggujun.data.response

data class PostChatbotResponse(
    val id: Long,
    val userId: Long,
    val sessionJson: String,
    val createdAt: String
)
