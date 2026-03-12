package com.kauproject.ggujun.ui.community

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.repository.UserRepository
import com.kauproject.ggujun.databinding.FragmentCommunityWriteBinding
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import com.kauproject.ggujun.data.request.PostPostRequest
import com.kauproject.ggujun.data.response.PostPostResponse
import com.kauproject.ggujun.data.service.CommunityApiService
import com.kauproject.ggujun.domain.model.Post
import com.kauproject.ggujun.ui.study.sentence.StudySentenceResultFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CommunityWriteFragment : BaseFragment<FragmentCommunityWriteBinding>(FragmentCommunityWriteBinding::inflate) {

    @Inject
    lateinit var communityApiService: CommunityApiService

    @Inject
    lateinit var userRepository: UserRepository

    private var providerId: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            showTitle("글쓰기", isBackBtn = true)
            hideBottomBar()
        }

        lifecycleScope.launch {
            providerId = userRepository.getLastLoggedInUser()?.providerId
        }

        val jobList = listOf("직업별", "학생", "직장인", "무직", "퇴직자", "그 외")
        val jobAdapter = ArrayAdapter(requireContext(), R.layout.spinner_txt, jobList)
        binding.spinnerJob.adapter = jobAdapter

        binding.spinnerJob.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                if (pos != 0) {
                    // 항목 선택됨 → 배경 변경
                    binding.spinnerJob.setBackgroundResource(R.drawable.bg_category_select)
                } else {
                    // 기본값 선택 → 기본 배경 유지
                    binding.spinnerJob.setBackgroundResource(R.drawable.btn_spinner)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val ageList = listOf("연령별", "10대", "20대", "30대", "40대", "50대", "60대 이상")
        val ageAdapter = ArrayAdapter(requireContext(), R.layout.spinner_txt, ageList)
        binding.spinnerAge.adapter = ageAdapter

        binding.spinnerAge.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                if (pos != 0) {
                    binding.spinnerAge.setBackgroundResource(R.drawable.bg_category_select)
                } else {
                    binding.spinnerAge.setBackgroundResource(R.drawable.btn_spinner)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.btnRegister.setOnClickListener {
            val jobCategory = getJobCategory(binding.spinnerJob.selectedItemPosition)
            val ageCategory = getAgeCategory(binding.spinnerAge.selectedItemPosition)

            val title = binding.etWriteTitle.text.toString()
            val content = binding.etWriteContent.text.toString()

            val request = PostPostRequest(
                title = title,
                content = content,
                jobCategory = jobCategory,
                ageCategory = ageCategory
            )

            providerId?.let { id ->
                submitPost(id, request)
            } ?: run {
                Toast.makeText(requireContext(), "유저 정보가 없습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCancel.setOnClickListener {
            navigateToCommunity()
        }
    }

    private fun getJobCategory(selectedPosition: Int): String {
        return when (selectedPosition) {
            1 -> "STUDENT"
            2 -> "WORKER"
            3 -> "HOMEMAKER"
            4 -> "RETIREE"
            5 -> "ETC"
            else -> ""
        }
    }

    private fun getAgeCategory(selectedPosition: Int): String {
        return when (selectedPosition) {
            1 -> "TEENS"
            2 -> "TWENTIES"
            3 -> "THIRTIES"
            4 -> "FORTIES_FIFTIES"
            5 -> "SIXTIES_PLUS"
            else -> ""
        }
    }

    private fun submitPost(providerId: String, request: PostPostRequest) {
        lifecycleScope.launch {
            try {
                val response = communityApiService.write(providerId, request)

                if (response.isSuccessful && response.body() != null) {
                    Toast.makeText(requireContext(), "등록 성공", Toast.LENGTH_SHORT).show()
                    navigateToCommunity()
                } else {
                    Toast.makeText(requireContext(), "등록 실패", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "서버 문제", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun navigateToCommunity() {
        val fragment = CommunityFragment()
        (activity as? MainActivity)?.navigateTo(fragment)
    }
}
