package com.kauproject.ggujun.data.response

data class GetWordQuizResponse(
    val quizDate: String,
    val quizList: List<Quiz>,
    val solved: Boolean
)

data class Quiz(
    val answer: String,
    val choices: List<String>,
    val dictionaryDefinition: String,
    val easyDefinition: String,
    val example: String,
    val explanation: String,
    val question: String,
    val quizId: Int,
    val word: String,
    val wordId: Int
)