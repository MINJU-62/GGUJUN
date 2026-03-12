package com.kauproject.ggujun.data.response

data class PutAiFeedbackResponse(
    val summaryId: Int,
    val articleId: Int,
    val userSummary: String,
    val aiFeedback: String,
    val createdAt: String
)
