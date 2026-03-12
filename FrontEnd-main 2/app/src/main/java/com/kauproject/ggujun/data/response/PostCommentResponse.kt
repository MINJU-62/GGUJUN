package com.kauproject.ggujun.data.response

data class PostCommentResponse(
    val nickname: String,
    val profileImage : String,
    val commentId: Int,
    val content: String,
    val createdAt: String,
    val postId: Int,
    val updatedAt: String
)