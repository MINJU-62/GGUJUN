package com.kauproject.ggujun.data.response

data class SummaryResponse(
    val aiSummary: String,
    val rdass: Map<String, Float>,
    val feedback: String
)
