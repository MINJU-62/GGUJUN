// StudyWordActivity.kt
package com.kauproject.ggujun.ui.study.word

import android.app.AlertDialog
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.ActivityStudyWordBinding
import com.kauproject.ggujun.domain.model.WordQuizItem
import com.kauproject.ggujun.utils.BaseActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class StudyWordActivity : BaseActivity<ActivityStudyWordBinding>(R.layout.activity_study_word) {

    private var currentWordId: Int? = null

    private val viewModel: StudyWordViewModel by viewModels()
    internal var wordList: List<WordQuizItem> = emptyList()
    public var currentIndex = 0
    private var currentFragment: Fragment? = null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun setLayout() {
        binding.ibtnBack.setOnClickListener { finish() }

        val studyMode = intent.getStringExtra(EXTRA_STUDY_MODE)

        lifecycleScope.launchWhenStarted {
            viewModel.wordList.collectLatest { list ->
                println("wordList size: ${list.size}")
                if (list.isNotEmpty()) {
                    wordList = list
                    showStudyWordFragment()
                }
            }
        }

        binding.ibtnList.setOnClickListener {
            showQuizPopup()
        }

        if (studyMode == MODE_WRONG_NOTES) {
            viewModel.fetchWrongQuiz()
        } else {
            viewModel.fetchTodayQuiz()
        }
    }

    private fun showStudyWordFragment() {
        Log.d("StudyWordActivity", "Showing StudyWordFragment, currentIndex: $currentIndex, total: ${wordList.size}")

        val fragment = StudyWordFragment()
        fragment.arguments = Bundle().apply {
            putInt("index", currentIndex) // ✅ index 전달
            putInt("total", wordList.size) // ✅ total 전달
            putSerializable("wordItem", wordList.getOrNull(currentIndex)) // ✅ wordItem 전달
        }

        currentFragment = fragment
        supportFragmentManager.beginTransaction()
            .replace(binding.fvStudyWord.id, fragment)
            .commitAllowingStateLoss() // ✅ 데이터 손실 없이 변경
    }


    private fun showQuizFragment() {
        val currentWord = wordList.find { it.wordId == currentWordId }
        if (currentWord == null) {
            Log.e("StudyWordActivity", "Error: No word data found!")
            return
        }

        val fragment = StudyWordQuizFragment().apply {
            arguments = Bundle().apply {
                putSerializable("wordItem", currentWord)
            }
        }

        currentFragment = fragment
        supportFragmentManager.beginTransaction()
            .replace(binding.fvStudyWord.id, fragment)
            .commit()
    }

    fun navigateToNextFragment() {
        val currentItem = wordList.getOrNull(currentIndex)

        if (currentItem == null) {
            finish()
            return
        }

        currentWordId = currentItem.wordId // ✅ 현재 학습 중인 단어의 ID 저장

        if (currentFragment is StudyWordFragment) {
            showQuizFragment()
        } else {
            currentIndex++
            if (currentIndex >= wordList.size) {
                finish()
            } else {
                showStudyWordFragment()
            }
        }
    }

    private fun showQuizPopup() {
        val quizList = viewModel.wordList.value.take(10)
        val quizTitles = quizList.map { it.word }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("오늘의 퀴즈 목록")
            .setItems(quizTitles) { _, which ->
                val selectedQuiz = quizList[which]

                val selectedIndex = wordList.indexOfFirst { it.wordId == selectedQuiz.wordId }
                if (selectedIndex != -1) {
                    currentIndex = selectedIndex
                }

                val fragment = StudyWordFragment().apply {
                    arguments = Bundle().apply {
                        putInt("index", currentIndex + 1) // ✅ 올바른 인덱스 전달
                        putInt("total", wordList.size)
                        putSerializable("wordItem", selectedQuiz)
                    }
                }

                currentFragment = fragment
                supportFragmentManager.beginTransaction()
                    .replace(binding.fvStudyWord.id, fragment)
                    .commit()

                updateTitle(currentIndex + 1, wordList.size)
            }
            .setPositiveButton("닫기", null)
            .show()
    }

    fun updateTitle(index: Int, total: Int) {
        val titleText = "$index / $total"
        Log.d("StudyWordActivity", "Updating title: $titleText") // ✅ 정확한 인덱스 값 반영
        binding.tvTitle.text = titleText
    }

    companion object {
        const val EXTRA_STUDY_MODE = "EXTRA_STUDY_MODE"
        const val MODE_WRONG_NOTES = "MODE_WRONG_NOTES"
    }
}
