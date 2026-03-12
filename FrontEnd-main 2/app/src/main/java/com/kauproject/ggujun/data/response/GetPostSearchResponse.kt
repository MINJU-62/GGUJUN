package com.kauproject.ggujun.data.response

class GetPostSearchResponse : ArrayList<GetPostSearchResponseItem>()

data class GetPostSearchResponseItem(
    val ageCategory: String,
    val comments: List<GetPostSearchComment>,
    val content: String,
    val createdAt: String,
    val jobCategory: String,
    val nickname: String,
    val postId: Int,
    val profileImage: String,
    val title: String,
    val updatedAt: String
)

data class GetPostSearchComment(
    val nickname: String,
    val profileImage : String,
    val commentId: Int,
    val content: String,
    val createdAt: String,
    val postId: Int,
    val updatedAt: String
)