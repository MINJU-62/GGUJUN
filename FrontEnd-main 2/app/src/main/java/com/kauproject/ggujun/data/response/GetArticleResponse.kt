package com.kauproject.ggujun.data.response

data class GetArticleResponse(
    val articleId: Int,
    val content: String,
    val title: String
)