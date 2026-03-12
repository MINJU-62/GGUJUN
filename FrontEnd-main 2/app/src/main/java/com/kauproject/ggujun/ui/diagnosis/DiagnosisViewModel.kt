package com.kauproject.ggujun.ui.diagnosis

import androidx.lifecycle.ViewModel
import com.kauproject.ggujun.data.response.GetDiagnosisQuestionsResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DiagnosisViewModel @Inject constructor() : ViewModel() {

    // API에서 가져온 질문 목록 저장
    var questions: List<GetDiagnosisQuestionsResponse> = emptyList()

    // 현재 질문 index 추적
    var currentQuestionIndex: Int = 0

    // 선택된 답변 저장 예시 (원하면 추가)
    val selectedAnswers: MutableList<String> = mutableListOf()

    fun reset() {
        questions = emptyList()
        currentQuestionIndex = 0
        selectedAnswers.clear()
    }
}
