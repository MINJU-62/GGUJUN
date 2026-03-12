package com.kauproject.ggujun.data.response

data class GetSummaryResponse(
    val summaryId: Int,
    val articleTitle: String,
    val userSummary: String,
    val aiFeedback: String,
    val createdAt: String
)

