package com.kauproject.ggujun.ui.study.sentence

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.data.service.StudyApiService
import com.kauproject.ggujun.databinding.FragmentStudySenMainBinding
import com.kauproject.ggujun.domain.model.Article
import com.kauproject.ggujun.ui.study.sentence.viewmodel.StudySentenceViewModel
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class StudySentenceMainFragment : BaseFragment<FragmentStudySenMainBinding>(FragmentStudySenMainBinding::inflate) {

    @Inject
    lateinit var studyApiService: StudyApiService
    private var selectedDifficulty: String = "상"

    private val viewModel: StudySentenceViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDifficultySpinner()

        binding.ibtnSentenceStudy.setOnClickListener {
            fetchArticles(selectedDifficulty)
        }
    }

    private fun setupDifficultySpinner() {
        val difficultyOptions = arrayOf("상", "하")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, difficultyOptions).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.spinnerLevel.adapter = adapter
        binding.spinnerLevel.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedDifficulty = difficultyOptions[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun fetchArticles(level: String) {
        Log.d("StudySentenceMainFragment", "🚀 fetchArticles() 실행 - Level: $level") // ✅ 함수 실행 확인

        val englishLevel = when (level) {
            "상" -> "HARD"
            "하" -> "EASY"
            else -> "EASY"
        }

        lifecycleScope.launch {
            Log.d("StudySentenceMainFragment", "🚀 API 요청 시작 - Level: $englishLevel") // ✅ API 요청 로그
            val response = studyApiService.getArticleList(englishLevel)

            if (response.isSuccessful) {
                response.body()?.let { articleList ->
                    Log.d("StudySentenceMainFragment", "✅ API 응답 성공! - Article Count: ${articleList.size}") // ✅ 응답 성공 확인

                    viewModel.updateArticleList(articleList.map { Article(it.articleId, it.title) })

                    val bundle = Bundle().apply {
                        putString("tvLevel", selectedDifficulty)
                    }

                    Log.d("StudySentenceMainFragment", "🚀 Bundle 생성 완료 - tvLevel: ${bundle.getString("tvLevel")}") // ✅ 번들 생성 확인
                    navigateToListFragment(bundle) // 🚀 Fragment 이동 시작
                }
            } else {
                Log.e("StudySentenceMainFragment", "❌ API 응답 실패! - Status Code: ${response.code()}") // ❌ 응답 실패 로그
            }
        }
    }


    private fun navigateToListFragment(bundle: Bundle) {
        Log.d("StudySentenceMainFragment", "Navigating to StudySentenceListFragment with bundle: $bundle") // 🚀 로그 추가!

        val fragment = StudySentenceListFragment().apply {
            arguments = bundle
        }

        val activityReference = activity as? MainActivity
        if (activityReference != null) {
            activityReference.navigateTo(fragment)
        } else {
            Log.e("StudySentenceMainFragment", "Failed to get MainActivity reference ❌") // 🚀 오류 확인 로그 추가!
        }
    }

}
