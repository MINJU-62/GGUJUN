package com.kauproject.ggujun.ui.diagnosis

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.data.response.GetDiagnosisQuestionsResponse
import com.kauproject.ggujun.data.service.DiagnosisApiService
import com.kauproject.ggujun.databinding.FragmentDiagnosisAgeBinding
import com.kauproject.ggujun.utils.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.Serializable
import javax.inject.Inject

@AndroidEntryPoint
class DiagnosisAgeFragment : BaseFragment<FragmentDiagnosisAgeBinding>(FragmentDiagnosisAgeBinding::inflate) {

    @Inject
    lateinit var diagnosisApiService: DiagnosisApiService

    private val viewModel: DiagnosisViewModel by activityViewModels()

    // ageGroup을 변수로 저장
    private var selectedAgeGroup: String? = null
    private val answers = mutableListOf<Int>() // answers 리스트

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cvChild.setOnClickListener {
            selectedAgeGroup = "UNDER_14"
            (activity as? DiagnosisActivity)?.selectedAgeGroup = selectedAgeGroup // DiagnosisActivity에 나이 그룹 설정
            fetchDiagnosisQuestions("UNDER_14")
        }
        binding.cvAdult.setOnClickListener {
            selectedAgeGroup = "OVER_14"
            (activity as? DiagnosisActivity)?.selectedAgeGroup = selectedAgeGroup // DiagnosisActivity에 나이 그룹 설정
            fetchDiagnosisQuestions("OVER_14")
        }
    }

    private fun fetchDiagnosisQuestions(ageGroup: String) {
        lifecycleScope.launch {
            try {
                val response = diagnosisApiService.questions(ageGroup)
                if (response.isSuccessful) {
                    val questions = response.body()
                    if (!questions.isNullOrEmpty()) {
                        Log.d("DiagnosisAgeFragment", "✅ Successfully fetched ${questions.size} questions.")

                        // Bundle로 전달
                        val bundle = Bundle().apply {
                            putSerializable("questions", questions as Serializable)
                        }

                        val fragment = DiagnosisContentFragment().apply {
                            arguments = bundle
                        }

                        (activity as? DiagnosisActivity)?.navigateTo(fragment)
                    } else {
                        Log.e("DiagnosisAgeFragment", "No questions found in response.")
                    }
                } else {
                    Log.e("DiagnosisAgeFragment", "❌ API request failed: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("DiagnosisAgeFragment", "❌ Exception occurred", e)
            }
        }
    }
}
