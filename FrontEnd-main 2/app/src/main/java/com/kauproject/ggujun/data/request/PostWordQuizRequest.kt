package com.kauproject.ggujun.data.request

class PostWordQuizRequest : ArrayList<PostWordQuizRequestItem>()

data class PostWordQuizRequestItem(
    val quizId: Int,
    val selectedAnswer: String
)