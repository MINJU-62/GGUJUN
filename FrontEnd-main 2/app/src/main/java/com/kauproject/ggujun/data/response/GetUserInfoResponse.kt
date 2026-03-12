package com.kauproject.ggujun.data.response

data class GetUserInfoResponse(
    val code: String,
    val `data`: Data,
    val message: String,
    val success: Boolean
)

data class Data(
    val nickname: String,
    val profileImage: String,
    val providerId : String
)