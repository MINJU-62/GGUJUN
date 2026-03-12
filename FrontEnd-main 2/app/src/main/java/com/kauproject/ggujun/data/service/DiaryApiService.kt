package com.kauproject.ggujun.data.service

import com.kauproject.ggujun.data.request.PostDiaryRequest
import com.kauproject.ggujun.data.response.GetDiagnosisQuestionsResponse
import com.kauproject.ggujun.data.response.GetDiaryResponse
import com.kauproject.ggujun.data.response.PostDiaryResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query


interface DiaryApiService {
    @POST("api/diary")
    suspend fun writeDiary(
        @Query ("date") date : String,
        @Body request: PostDiaryRequest
    ):Response<PostDiaryResponse>

    @GET("api/diary")
    suspend fun getDiary(
        @Query ("date") date : String
    ):Response<GetDiaryResponse>

    @PATCH("api/diary/feedback")
    suspend fun updateFeedback(
        @Query("date") date: String,
        @Body feedback: String
    ): Response<GetDiaryResponse>
}