package com.kauproject.ggujun.data.response

class GetWrongWordQuizResponse : ArrayList<GetWrongWordQuizResponseItem>()

data class GetWrongWordQuizResponseItem(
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