package com.kauproject.ggujun.data.service

import com.kauproject.ggujun.data.response.GetUserInfoResponse
import com.kauproject.ggujun.data.response.PostPayReadyResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface UserApiService {
    @GET("api/users/me")
    suspend fun userInfo(
    ): Response<GetUserInfoResponse>

    @POST("payment/ready")
    suspend fun payReady(
    ): Response<PostPayReadyResponse>
}