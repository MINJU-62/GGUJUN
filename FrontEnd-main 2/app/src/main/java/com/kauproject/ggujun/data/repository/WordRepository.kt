package com.kauproject.ggujun.data.repository

import com.kauproject.ggujun.data.request.PostWordQuizRequest
import com.kauproject.ggujun.data.request.PostWordQuizRequestItem
import com.kauproject.ggujun.data.request.PostWrongWordQuizRequest
import com.kauproject.ggujun.data.response.GetWordQuizResponse
import com.kauproject.ggujun.data.response.GetWrongWordQuizResponse
import com.kauproject.ggujun.data.response.GetWrongWordQuizResponseItem
import com.kauproject.ggujun.data.response.PostWordQuizResponse
import com.kauproject.ggujun.data.response.PostWrongWordQuizResponse
import com.kauproject.ggujun.data.service.StudyApiService
import com.kauproject.ggujun.domain.model.WordQuizItem
import retrofit2.Response
import javax.inject.Inject

class WordRepository @Inject constructor(private val api: StudyApiService) {
    suspend fun fetchWordsByDate(date: String): GetWordQuizResponse =
        api.getQuiz(date).body() ?: throw Exception("퀴즈를 불러올 수 없습니다.")

    suspend fun fetchWrongQuizzes(): List<GetWrongWordQuizResponseItem> =
        api.getWrongQuiz().body() ?: emptyList()

    suspend fun postQuizAnswer(date: String, quizId: Int, selectedAnswer: String): Response<PostWordQuizResponse> {
        val requestItem = PostWordQuizRequestItem(quizId, selectedAnswer)
        val request = PostWordQuizRequest().apply { add(requestItem) }
        return api.postQuiz(date, request)
    }

    suspend fun postWrongQuizAnswers(quizId: Int, selectedAnswer: String): Response<PostWrongWordQuizResponse> {
        val request = PostWrongWordQuizRequest(quizId, selectedAnswer)
        return api.postWrongQuiz(request)
    }
}