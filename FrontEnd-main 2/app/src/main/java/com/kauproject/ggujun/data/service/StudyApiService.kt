package com.kauproject.ggujun.data.service

import com.kauproject.ggujun.data.request.PostSummariesRequest
import com.kauproject.ggujun.data.request.PostWordQuizRequest
import com.kauproject.ggujun.data.request.PostWrongWordQuizRequest
import com.kauproject.ggujun.data.request.PutAiFeedbackRequest
import com.kauproject.ggujun.data.response.GetArticleListResponseItem
import com.kauproject.ggujun.data.response.GetArticleResponse
import com.kauproject.ggujun.data.response.GetProgressResponse
import com.kauproject.ggujun.data.response.GetSummaryResponse
import com.kauproject.ggujun.data.response.GetWordQuizResponse
import com.kauproject.ggujun.data.response.GetWrongWordQuizResponse
import com.kauproject.ggujun.data.response.PostSummariesResponse
import com.kauproject.ggujun.data.response.PostWordQuizResponse
import com.kauproject.ggujun.data.response.PostWrongWordQuizResponse
import com.kauproject.ggujun.data.response.PutAiFeedbackResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface StudyApiService {
    @GET("articles/list")
    suspend fun  getArticleList(
        @Query("level") leve : String
    ): Response<List<GetArticleListResponseItem>>

    @GET("articles/{articleId}")
    suspend fun getArticle(
        @Path("articleId") articleId : Int
    ): Response<GetArticleResponse>

   @GET("api/word-quiz/{date}")
   suspend fun getQuiz(
       @Path("date") date : String
   ): Response<GetWordQuizResponse>

   @GET("api/word-quiz/wrong-notes")
   suspend fun getWrongQuiz(
   ): Response<GetWrongWordQuizResponse>

   @POST("api/word-quiz/{date}/submit")
   suspend fun postQuiz(
       @Path("date") date : String,
       @Body postWordQuizRequest: PostWordQuizRequest
   ): Response<PostWordQuizResponse>

    @POST("api/word-quiz/wrong-notes/submit")
    suspend fun postWrongQuiz(
        @Body postWrongWordQuizRequest: PostWrongWordQuizRequest
    ): Response<PostWrongWordQuizResponse>

    @GET("api/progress")
    suspend fun getCalendar(
        @Query ("date") date: String
    ): Response<GetProgressResponse>

    @POST("summaries")
    suspend fun postSummaries(
        @Header("provider-Id") providerId: String,
        @Body postSummariesRequest: PostSummariesRequest
    ): Response<PostSummariesResponse>

    @PUT("summaries/{summaryId}/ai-feedback")
    suspend fun putSummariesFeedback(
        @Path("summaryId") summaryId: Int,
        @Body putAiFeedbackRequest: PutAiFeedbackRequest
    ): Response<PutAiFeedbackResponse>

    @GET("summaries/summaries/all")
    suspend fun getSummaries(
        @Query("providerId") providerId: String
    ): Response<List<GetSummaryResponse>>


}