package com.kauproject.ggujun.data.response

data class GetChatbotResponse(
    val id: Long,
    val userId: Long,
    val sessionJson: String,
    val createdAt: String
)
