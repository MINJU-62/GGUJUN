package com.kauproject.ggujun.data.service

import com.kauproject.ggujun.data.request.PostDiagnosisResultRequest
import com.kauproject.ggujun.data.response.GetDiagnosisQuestionsResponse
import com.kauproject.ggujun.data.response.PostDiagnosisResultResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface DiagnosisApiService {
    @GET("api/diagnosis/questions")
    suspend fun questions(
        @Query("ageGroup") ageGroup : String
    ): Response<List<GetDiagnosisQuestionsResponse>>

    @POST("api/diagnosis/result")
    suspend fun diagnosisResult(
        @Body request: PostDiagnosisResultRequest
    ): Response<PostDiagnosisResultResponse>
}