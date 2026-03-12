package com.kauproject.ggujun.domain.model

import java.io.Serializable

data class Comment(
    val nickname: String?,
    val profileImage : String?,
    val commentId: Int?,
    val content: String?,
    val createdAt: String?,
    val postId: Int?,
    val updatedAt: String?
): Serializable

data class PostContents (
    val postId: Int?,
    val title: String?,
    val subTitle: String?,
    val writerProfileUrl: String,
    val writerNick: String?,
    val createdAt: String?,
    val likes: Int?,
    val reviewCount: Int?,
    val isLike: Boolean?,
    val comments: List<Comment>?
): Serializable
