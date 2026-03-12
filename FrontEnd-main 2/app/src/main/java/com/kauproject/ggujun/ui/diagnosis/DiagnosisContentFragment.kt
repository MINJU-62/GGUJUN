package com.kauproject.ggujun.ui.diagnosis

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.request.PostDiagnosisResultRequest
import com.kauproject.ggujun.data.response.GetDiagnosisQuestionsResponse
import com.kauproject.ggujun.data.service.DiagnosisApiService
import com.kauproject.ggujun.databinding.FragmentDiagnosisContentBinding
import com.kauproject.ggujun.utils.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DiagnosisContentFragment : BaseFragment<FragmentDiagnosisContentBinding>(FragmentDiagnosisContentBinding::inflate) {

    @Inject
    lateinit var diagnosisApiService: DiagnosisApiService

    private var questions: List<GetDiagnosisQuestionsResponse> = emptyList()
    private var currentQuestionIndex = 0
    private val answers = mutableListOf<Int>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        questions = arguments?.getSerializable("questions") as? List<GetDiagnosisQuestionsResponse> ?: emptyList()

        val yesButton = binding.btnDiagnosisYes
        val noButton = binding.btnDiagnosisNo
        val nextButton = binding.btnDiagnosisNext
        val diagnosisButtons = listOf(yesButton, noButton)

        diagnosisButtons.forEach { button ->
            button.setOnClickListener {
                val score = if (button == yesButton) 1 else 0

                if (answers.size > currentQuestionIndex) {
                    answers[currentQuestionIndex] = score
                } else {
                    answers.add(score)
                }

                diagnosisButtons.forEach { btn ->
                    val isSelected = btn == button
                    btn.setBackgroundColor(
                        if (isSelected) ContextCompat.getColor(requireContext(), R.color.Primary_Green_1)
                        else ContextCompat.getColor(requireContext(), R.color.Gray4)
                    )
                    btn.setTextColor(
                        if (isSelected) ContextCompat.getColor(requireContext(), R.color.white)
                        else ContextCompat.getColor(requireContext(), R.color.Gray2)
                    )
                }

                nextButton.isEnabled = true
                nextButton.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.Primary_Green_1))
                nextButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            }
        }

        nextButton.setOnClickListener {
            if (currentQuestionIndex < questions.lastIndex) {
                currentQuestionIndex++
                showQuestion(currentQuestionIndex)
            } else {
                sendDiagnosisResult()
            }
        }

        showQuestion(currentQuestionIndex)
    }

    private fun showQuestion(index: Int) {
        val question = questions[index]
        binding.tvDiagnosisQuestion.text = question.content

        listOf(binding.btnDiagnosisYes, binding.btnDiagnosisNo).forEach { btn ->
            btn.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.Gray4))
            btn.setTextColor(ContextCompat.getColor(requireContext(), R.color.Gray2))
        }

        binding.btnDiagnosisNext.isEnabled = false
        binding.btnDiagnosisNext.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.Gray4))
        binding.btnDiagnosisNext.setTextColor(ContextCompat.getColor(requireContext(), R.color.Gray2))

        updateProgressBar()
    }

    private fun updateProgressBar() {
        if (questions.isNotEmpty()) {
            val progressPercent = ((currentQuestionIndex + 1).toFloat() / questions.size * 100).toInt()
            binding.pbDiagnosis.progress = progressPercent
        } else {
            binding.pbDiagnosis.progress = 0
        }
    }

    private fun sendDiagnosisResult() {
        val ageGroup = (activity as? DiagnosisActivity)?.selectedAgeGroup ?: "UNDER_14"
        val diagnosisRequest = PostDiagnosisResultRequest(ageGroup, answers)

        lifecycleScope.launch {
            try {
                val response = diagnosisApiService.diagnosisResult(diagnosisRequest)
                if (response.isSuccessful) {
                    Log.d("DiagnosisContentFragment", "✅ Diagnosis result sent successfully")

                    // DiagnosisActivity로 이동하여 결과 전달
                    val resultType = response.body()?.resultType ?: "결과 없음"
                    val score = response.body()?.score ?: 0
                    (activity as? DiagnosisActivity)?.navigateToDiagnosisResult(resultType, score)
                } else {
                    Log.e("DiagnosisContentFragment", "❌ Failed to submit diagnosis: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("DiagnosisContentFragment", "❌ Failed to send diagnosis result", e)
            }
        }
    }
}
