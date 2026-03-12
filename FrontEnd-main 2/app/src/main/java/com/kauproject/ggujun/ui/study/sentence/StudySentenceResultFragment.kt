package com.kauproject.ggujun.ui.study.sentence

import android.os.Bundle
import android.util.Log
import android.view.View
import com.kauproject.ggujun.databinding.FragmentStudySenResultBinding
import com.kauproject.ggujun.ui.study.StudyFragment
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity

class StudySentenceResultFragment: BaseFragment<FragmentStudySenResultBinding>(FragmentStudySenResultBinding::inflate){

    private var userSummary: String? = null
    private var aiFeedback: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            userSummary = it.getString("userSummary")
            aiFeedback = it.getString("aiFeedback")
            Log.d("StudySentenceResultFragment", "Received userSummary: $userSummary")
            Log.d("StudySentenceResultFragment", "Received aiFeedback: $aiFeedback")


        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // userSummary와 aiFeedback을 UI에 반영
        binding.tvUserSummary.text = userSummary ?: "사용자 요약 없음"
        binding.tvAiFeedback.text = aiFeedback ?: "AI 피드백 없음"

        binding.ibtnBack.setOnClickListener {
            handleBackPressed()
        }

        binding.ibtnSenBack.setOnClickListener {
            navigateToStudyMain()
        }
    }

    private fun handleBackPressed() {
        requireActivity().onBackPressedDispatcher.onBackPressed()
    }

    private fun navigateToStudyMain() {
        (activity as? MainActivity)?.showBottomBar()
        (activity as? MainActivity)?.navigateTo(StudyFragment())
    }

    companion object {
        fun newInstance(userSummary: String, aiFeedback: String): StudySentenceResultFragment {
            val fragment = StudySentenceResultFragment()
            val bundle = Bundle().apply {
                putString("userSummary", userSummary)
                putString("aiFeedback", aiFeedback)
            }
            fragment.arguments = bundle
            return fragment
        }
    }
}
