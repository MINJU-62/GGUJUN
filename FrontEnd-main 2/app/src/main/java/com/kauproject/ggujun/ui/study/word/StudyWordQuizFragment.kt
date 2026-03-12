package com.kauproject.ggujun.ui.study.word

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.data.dao.UserDao
import com.kauproject.ggujun.databinding.FragmentStudyWordQuizBinding
import com.kauproject.ggujun.domain.model.WordQuizItem
import com.kauproject.ggujun.utils.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class StudyWordQuizFragment :
    BaseFragment<FragmentStudyWordQuizBinding>(FragmentStudyWordQuizBinding::inflate) {

    private lateinit var wordQuizItem: WordQuizItem
    private lateinit var mode: String
    private val viewModel: StudyWordViewModel by activityViewModels()

    @Inject
    lateinit var userDao: UserDao

    private lateinit var prefsName: String
    private lateinit var prefs: android.content.SharedPreferences
    private var isAnswered = false

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        wordQuizItem = arguments?.getSerializable("wordItem") as? WordQuizItem
            ?: throw IllegalArgumentException("WordQuizItem이 전달되지 않았습니다.")
        mode = arguments?.getString("mode") ?: "DEFAULT"

        lifecycleScope.launch {
            val currentUser = userDao.getLastUser()
            val providerId = currentUser?.providerId ?: "default_user"
            prefsName = "StudyPrefs_$providerId"
            prefs = requireContext().getSharedPreferences(prefsName, Context.MODE_PRIVATE)

            showQuiz()
        }

        binding.tvChoiceA.setOnClickListener { checkAnswer(binding.tvChoiceA) }
        binding.tvChoiceB.setOnClickListener { checkAnswer(binding.tvChoiceB) }
        binding.tvChoiceC.setOnClickListener { checkAnswer(binding.tvChoiceC) }
        binding.tvChoiceD.setOnClickListener { checkAnswer(binding.tvChoiceD) }

        binding.ibtnQuizNext.setOnClickListener {
            if (isAnswered) {
                (activity as? StudyWordActivity)?.navigateToNextFragment()
            } else {
                android.widget.Toast.makeText(
                    requireContext(),
                    "문제를 풀어주세요!",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
            }
        }

        lifecycleScope.launch {
            viewModel.postResult.collect {
                viewModel.resetPostResult()
            }
        }
        mode = arguments?.getString(StudyWordActivity.EXTRA_STUDY_MODE) ?: "DEFAULT"
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun showQuiz() {
        binding.tvQuestion.text = wordQuizItem.question
        binding.tvChoiceA.text = "A. ${wordQuizItem.choices.getOrNull(0) ?: ""}"
        binding.tvChoiceB.text = "B. ${wordQuizItem.choices.getOrNull(1) ?: ""}"
        binding.tvChoiceC.text = "C. ${wordQuizItem.choices.getOrNull(2) ?: ""}"
        binding.tvChoiceD.text = "D. ${wordQuizItem.choices.getOrNull(3) ?: ""}"

        binding.llCommentary.visibility = View.GONE
        resetChoiceColors()
        enableChoices()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun checkAnswer(selectedChoice: TextView) {
        isAnswered = true
        disableChoices()

        val correctAnswer = wordQuizItem.answer
        val correctChoiceView = when (correctAnswer) {
            "A" -> binding.tvChoiceA
            "B" -> binding.tvChoiceB
            "C" -> binding.tvChoiceC
            "D" -> binding.tvChoiceD
            else -> null
        }

        val isCorrect = selectedChoice == correctChoiceView

        if (isCorrect) {
            selectedChoice.setTextColor(ContextCompat.getColor(requireContext(), com.kauproject.ggujun.R.color.Primary_Green_2))
            binding.llCommentary.visibility = View.VISIBLE
            binding.tvExplanation.text = wordQuizItem.explanation
            incrementCorrectCountIfNotAlready(wordQuizItem.quizId.toString())
        } else {
            selectedChoice.setTextColor(ContextCompat.getColor(requireContext(), com.kauproject.ggujun.R.color.Warning))
            correctChoiceView?.setTextColor(ContextCompat.getColor(requireContext(), com.kauproject.ggujun.R.color.Primary_Green_2))
        }

        val selectedAnswerLetter = when (selectedChoice) {
            binding.tvChoiceA -> "A"
            binding.tvChoiceB -> "B"
            binding.tvChoiceC -> "C"
            binding.tvChoiceD -> "D"
            else -> ""
        }

        if (selectedAnswerLetter.isNotEmpty()) {
            lifecycleScope.launch {
                if (mode == "MODE_WRONG_NOTES") {
                    viewModel.postWrongQuizAnswer(
                        quizId = wordQuizItem.quizId,
                        selectedAnswer = selectedAnswerLetter
                    )
                } else {
                    viewModel.postQuizAnswer(
                        quizId = wordQuizItem.quizId,
                        selectedAnswer = selectedAnswerLetter
                    )
                }
            }
        }
    }

    private fun incrementCorrectCountIfNotAlready(quizId: String) {
        val correctQuizSet = prefs.getStringSet("correctQuizSet", emptySet()) ?: emptySet()
        if (!correctQuizSet.contains(quizId)) {
            val newCount = prefs.getInt("currentIndex", 0) + 1
            val newSet = correctQuizSet.toMutableSet()
            newSet.add(quizId)

            prefs.edit()
                .putInt("currentIndex", newCount)
                .putStringSet("correctQuizSet", newSet)
                .apply()
        }
    }

    private fun disableChoices() {
        binding.tvChoiceA.isEnabled = false
        binding.tvChoiceB.isEnabled = false
        binding.tvChoiceC.isEnabled = false
        binding.tvChoiceD.isEnabled = false
    }

    private fun enableChoices() {
        binding.tvChoiceA.isEnabled = true
        binding.tvChoiceB.isEnabled = true
        binding.tvChoiceC.isEnabled = true
        binding.tvChoiceD.isEnabled = true
    }

    private fun resetChoiceColors() {
        val defaultColor = ContextCompat.getColor(requireContext(), com.kauproject.ggujun.R.color.black)
        binding.tvChoiceA.setTextColor(defaultColor)
        binding.tvChoiceB.setTextColor(defaultColor)
        binding.tvChoiceC.setTextColor(defaultColor)
        binding.tvChoiceD.setTextColor(defaultColor)
    }
}
