package com.kauproject.ggujun.data.response

data class PostLoginResponse(
    val code: String,
    val data: LoginData?,
    val message: String,
    val success: Boolean
)

data class LoginData(
    val accessToken: String,
    val refreshToken: String
)