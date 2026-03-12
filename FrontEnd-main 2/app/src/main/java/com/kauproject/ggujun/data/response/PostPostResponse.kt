package com.kauproject.ggujun.data.response

data class PostPostResponse(
    val ageCategory: String,
    val comments: List<PostPostComment>,
    val content: String,
    val createdAt: String,
    val jobCategory: String,
    val nickname: String,
    val postId: Int,
    val profileImage: String,
    val title: String,
    val updatedAt: String
)

data class PostPostComment(
    val nickname: String,
    val profileImage : String,
    val commentId: Int,
    val content: String,
    val createdAt: String,
    val postId: Int,
    val updatedAt: String
)