package com.kauproject.ggujun.domain.model

data class Post(
    val postId: Int,
    val title: String,
    val content: String,
    val jobCategory: String,
    val ageCategory: String,
    val createdAt: String,
    val updatedAt: String
)