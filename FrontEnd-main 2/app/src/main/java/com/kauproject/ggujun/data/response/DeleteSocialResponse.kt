package com.kauproject.ggujun.data.response

data class DeleteSocialResponse(
    val code: String,
    val `data`: SocialData,
    val message: String,
    val success: Boolean
)

class SocialData