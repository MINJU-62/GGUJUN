package com.kauproject.ggujun.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.kauproject.ggujun.databinding.FragmentHomeCategoryBinding
import com.kauproject.ggujun.ui.diagnosis.DiagnosisActivity
import com.kauproject.ggujun.ui.study.StudyFragment
import com.kauproject.ggujun.ui.study.word.StudyWordActivity
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity

class HomeCategoryFragment : BaseFragment<FragmentHomeCategoryBinding>(FragmentHomeCategoryBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cvDiagnosis.setOnClickListener {
            val intent = Intent(requireContext(), DiagnosisActivity::class.java)
            startActivity(intent)
        }

        binding.cvReview.setOnClickListener {
            val intent = Intent(requireContext(), StudyWordActivity::class.java)
            intent.putExtra(StudyWordActivity.EXTRA_STUDY_MODE, StudyWordActivity.MODE_WRONG_NOTES)
            startActivity(intent)
        }

        binding.cvSentence.setOnClickListener {
            navigateToStudySentence()
        }

        binding.cvAiChat.setOnClickListener {
            navigateToStudyChat()
        }

        binding.cvStudyWord.setOnClickListener {
            navigateToStudyWord()
        }
    }

    private fun navigateToStudyWord() {
        (activity as? MainActivity)?.navigateToStudyTab(0)
    }

    private fun navigateToStudySentence() {
        (activity as? MainActivity)?.navigateToStudyTab(1)
    }

    private fun navigateToStudyChat() {
        (activity as? MainActivity)?.navigateToStudyTab(2)
    }

}
