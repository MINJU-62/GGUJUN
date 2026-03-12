package com.kauproject.ggujun.data.response

data class PostWrongWordQuizResponse(
    val quizId: Int,
    val word: String,
    val selectedAnswer: String,
    val correctAnswer: String,
    val explanation: String,
    val correct: Boolean
)