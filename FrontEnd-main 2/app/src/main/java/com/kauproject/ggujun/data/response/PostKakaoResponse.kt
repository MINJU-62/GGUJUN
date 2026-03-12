package com.kauproject.ggujun.data.response

data class PostKakaoResponse(
    val code: String,
    val `data`: KakaoData,
    val message: String,
    val success: Boolean
)

data class KakaoData(
    val accessToken: String,
    val refreshToken: String,
    val userInfo: UserInfo
)

data class UserInfo(
    val nickname: String,
    val providerId: String,
    val userId: Int
)
