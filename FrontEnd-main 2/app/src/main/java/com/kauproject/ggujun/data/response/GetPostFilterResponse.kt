package com.kauproject.ggujun.data.response

class GetPostFilterResponse : ArrayList<GetPostFilterResponseItem>()

data class GetPostFilterResponseItem(
    val ageCategory: String,
    val comments: List<GetPostFilterComment>,
    val content: String,
    val createdAt: String,
    val jobCategory: String,
    val nickname: String,
    val postId: Int,
    val profileImage: String,
    val title: String,
    val updatedAt: String
)

data class GetPostFilterComment(
    val nickname: String,
    val profileImage : String,
    val commentId: Int,
    val content: String,
    val createdAt: String,
    val postId: Int,
    val updatedAt: String
)