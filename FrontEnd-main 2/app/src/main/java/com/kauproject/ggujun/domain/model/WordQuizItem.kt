package com.kauproject.ggujun.domain.model

import java.io.Serializable

data class WordQuizItem(
    val wordId: Int,
    val quizId: Int,
    val word: String,
    val easyDefinition: String,
    val example: String,
    val dictionaryDefinition: String?,
    val question: String,
    val choices: List<String>,
    val answer: String,
    val explanation: String?
): Serializable
