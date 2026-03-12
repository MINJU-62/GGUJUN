package com.kauproject.ggujun.data.response

data class PostSignupResponse(
    val code: String,
    val `data`: SignupData,
    val message: String,
    val success: Boolean
)

data class SignupData(
    val nickname: String,
    val success: Boolean,
    val userId: Int,
    val username: String
)