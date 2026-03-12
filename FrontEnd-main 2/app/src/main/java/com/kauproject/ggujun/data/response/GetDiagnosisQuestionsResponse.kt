package com.kauproject.ggujun.data.response

import java.io.Serializable

data class GetDiagnosisQuestionsResponse(
    val content: String,
    val number: Int
) : Serializable