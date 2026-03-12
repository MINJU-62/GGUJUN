package com.kauproject.ggujun.data.response

class GetPostResponse : ArrayList<GetPostResponseItem>()

data class GetPostResponseItem(
    val ageCategory: String,
    val comments: List<Comment>,
    val content: String,
    val createdAt: String,
    val jobCategory: String,
    val nickname: String,
    val postId: Int,
    val profileImage: String,
    val title: String,
    val updatedAt: String
)

data class Comment(
    val nickname: String,
    val profileImage : String,
    val commentId: Int,
    val content: String,
    val createdAt: String,
    val postId: Int,
    val updatedAt: String
)