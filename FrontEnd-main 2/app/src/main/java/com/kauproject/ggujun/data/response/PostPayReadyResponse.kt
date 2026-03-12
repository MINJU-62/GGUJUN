package com.kauproject.ggujun.data.response

data class PostPayReadyResponse(
    val android_app_scheme: String,
    val created_at: String,
    val next_redirect_app_url: String,
    val next_redirect_mobile_url: String,
    val next_redirect_pc_url: String,
    val tid: String
)