package com.kauproject.ggujun.data.response

data class GetArticleListResponse(
    val articles: List<GetArticleListResponseItem>
)

data class GetArticleListResponseItem(
    val articleId: Int,
    val title: String
)