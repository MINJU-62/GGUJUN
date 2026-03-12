package com.kauproject.ggujun.ui.study.word

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.BuildConfig
import com.kauproject.ggujun.domain.model.WordQuizItem
import com.kauproject.ggujun.data.service.StdictAPIService
import com.kauproject.ggujun.databinding.FragmentStudyWordBinding
import com.kauproject.ggujun.utils.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class StudyWordFragment : BaseFragment<FragmentStudyWordBinding>(FragmentStudyWordBinding::inflate) {

    @Inject
    lateinit var dictApiService: StdictAPIService

    private val apiKey = BuildConfig.STDICT_API_KEY

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val wordItem = arguments?.getSerializable("wordItem") as? WordQuizItem ?: return
        val wordList = (activity as? StudyWordActivity)?.wordList ?: emptyList() // 🔹 전체 단어 리스트 가져오기
        val indexInList = wordList.indexOfFirst { it.wordId == wordItem.wordId } // 🔹 현재 단어의 리스트 내 위치 찾기

        Log.d("StudyWordFragment", "Received word: ${wordItem.word}, index in list: $indexInList, total: ${wordList.size}")

        if (indexInList != -1) {
            (activity as? StudyWordActivity)?.updateTitle(indexInList + 1, wordList.size) // ✅ 리스트 내 위치를 사용
        } else {
            Log.e("StudyWordFragment", "Error: Word not found in list!")
        }

        binding.tvWord.text = wordItem.word
        binding.tvWordDefinition.text = wordItem.easyDefinition
        binding.tvExSentence.text = wordItem.example

        fetchWordDefinition(wordItem.word)

        binding.ibtnWordNext.setOnClickListener {
            (activity as? StudyWordActivity)?.navigateToNextFragment()
        }
    }

    private fun fetchWordDefinition(word: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = dictApiService.searchDictionary(apiKey, word, "json", 1, 10, "n")
                if (response.isSuccessful && response.body() != null) {
                    val definition = response.body()?.channel?.item?.firstOrNull()?.sense?.definition
                    binding.tvDictContent.text = definition ?: "뜻을 찾을 수 없습니다."
                } else {
                    binding.tvDictContent.text = "뜻을 찾을 수 없습니다."
                }
            } catch (e: Exception) {
                binding.tvDictContent.text = "서버 연결을 확인해주세요."
            }
        }
    }

}
