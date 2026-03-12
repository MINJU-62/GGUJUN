package com.kauproject.ggujun.data.response

data class PostSummariesResponse(
    val articleId: Int,
    val createdAt: String,
    val summaryId: Int,
    val aiFeedback: String,
    val userSummary: String
)