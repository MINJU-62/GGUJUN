package com.kauproject.ggujun.ui.study.word

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kauproject.ggujun.data.repository.WordRepository
import com.kauproject.ggujun.domain.model.WordQuizItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class StudyWordViewModel @Inject constructor(
    private val repository: WordRepository
) : ViewModel() {

    private val _wordList = MutableStateFlow<List<WordQuizItem>>(emptyList())
    val wordList: StateFlow<List<WordQuizItem>> = _wordList

    private val _postResult = MutableStateFlow<Result<Unit>?>(null)
    val postResult: StateFlow<Result<Unit>?> = _postResult

    private var isWrongMode = false
    private var todayDate: String = ""

    @RequiresApi(Build.VERSION_CODES.O)
    fun fetchTodayQuiz() {
        isWrongMode = false
        todayDate = LocalDate.now().format(DateTimeFormatter.ISO_DATE)

        viewModelScope.launch {
            try {
                val response = repository.fetchWordsByDate(todayDate)
                _wordList.value = response.quizList.map {
                    WordQuizItem(
                        wordId = it.wordId,
                        quizId = it.quizId,
                        word = it.word,
                        easyDefinition = it.easyDefinition,
                        example = it.example,
                        dictionaryDefinition = it.dictionaryDefinition,
                        question = it.question,
                        choices = it.choices,
                        answer = it.answer,
                        explanation = it.explanation
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchWrongQuiz() {
        isWrongMode = true
        viewModelScope.launch {
            try {
                val response = repository.fetchWrongQuizzes()
                Log.d("StudyWordViewModel", "wrongQuiz size: ${response.size}")
                _wordList.value = response.map {
                    WordQuizItem(
                        wordId = it.wordId,
                        quizId = it.quizId,
                        word = it.word,
                        easyDefinition = it.easyDefinition,
                        example = it.example,
                        dictionaryDefinition = it.dictionaryDefinition,
                        question = it.question,
                        choices = it.choices,
                        answer = it.answer,
                        explanation = it.explanation
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("StudyWordViewModel", "fetchWrongQuiz error: ${e.message}")
            }
        }
    }


    suspend fun postQuizAnswer(quizId: Int, selectedAnswer: String): Result<Unit> {
        Log.d("StudyWordViewModel", "postQuizAnswer called - isWrongMode: $isWrongMode, quizId: $quizId, selectedAnswer: $selectedAnswer")
        return if (isWrongMode) {
            postWrongQuizAnswer(quizId, selectedAnswer)
        } else {
            postTodayQuizAnswer(quizId, selectedAnswer)
        }
    }

    private suspend fun postTodayQuizAnswer(quizId: Int, selectedAnswer: String): Result<Unit> {
        return try {
            val response = repository.postQuizAnswer(todayDate, quizId, selectedAnswer)
            if (response.isSuccessful) {
                _postResult.value = Result.success(Unit)
                Result.success(Unit)
            } else {
                val err = Exception("Response code: ${response.code()}")
                _postResult.value = Result.failure(err)
                Log.e("StudyWordViewModel", "postQuizAnswer failed with code: ${response.code()}")
                Result.failure(err)
            }
        } catch (e: Exception) {
            _postResult.value = Result.failure(e)
            Log.e("StudyWordViewModel", "postQuizAnswer exception: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun postWrongQuizAnswer(quizId: Int, selectedAnswer: String): Result<Unit> {
        Log.d("StudyWordViewModel", "postWrongQuizAnswer called with quizId=$quizId, answer=$selectedAnswer")
        return try {
            val response = repository.postWrongQuizAnswers(quizId, selectedAnswer)
            if (response.isSuccessful) {
                _postResult.value = Result.success(Unit)
                Log.d("StudyWordViewModel", "postWrongQuizAnswer success")
                Result.success(Unit)
            } else {
                val err = Exception("Response code: ${response.code()}")
                _postResult.value = Result.failure(err)
                Log.e("StudyWordViewModel", "postWrongQuizAnswer failed with code: ${response.code()}")
                Result.failure(err)
            }
        } catch (e: Exception) {
            _postResult.value = Result.failure(e)
            Log.e("StudyWordViewModel", "postWrongQuizAnswer exception: ${e.message}")
            Result.failure(e)
        }
    }


    fun resetPostResult() {
        _postResult.value = null
    }
}
