package com.kauproject.ggujun.data.response

data class GetDiaryResponse(
    val aiFeedback: Any,
    val content: String,
    val createdAt: String,
    val date: String,
    val id: Int
)