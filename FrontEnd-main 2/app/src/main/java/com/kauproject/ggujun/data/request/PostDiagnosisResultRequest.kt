package com.kauproject.ggujun.data.request

data class PostDiagnosisResultRequest(
    val ageGroup: String,
    val answers: List<Int>
)