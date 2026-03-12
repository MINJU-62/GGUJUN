package com.kauproject.ggujun.data.service

import com.kauproject.ggujun.data.response.GetChatbotResponse
import com.kauproject.ggujun.data.response.PostChatbotResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ChatbotApiService {
    @POST("api/chatsession/save")
    suspend fun postChatSession(@Body sessionJson: String): String

    @GET("api/chatsession/recent")
    suspend fun getRecentChatSessions(): List<GetChatbotResponse>

}