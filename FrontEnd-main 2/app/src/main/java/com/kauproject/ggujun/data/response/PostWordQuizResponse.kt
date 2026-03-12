package com.kauproject.ggujun.data.response

class PostWordQuizResponse : ArrayList<PostWordQuizResponseItem>()

data class PostWordQuizResponseItem(
    val correct: Boolean,
    val correctAnswer: String,
    val explanation: String,
    val quizId: Int,
    val selectedAnswer: String,
    val word: String
)