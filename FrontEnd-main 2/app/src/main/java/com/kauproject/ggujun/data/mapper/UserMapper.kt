package com.kauproject.ggujun.data.mapper

import com.kauproject.ggujun.data.response.GetMypageResponse
import com.kauproject.ggujun.domain.model.User

fun GetMypageResponse.toUser(): User {
    return User(
        nickname = this.data.nickname,
        profileImage = this.data.profileImage,
        providerId = this.data.providerId
    )
}
