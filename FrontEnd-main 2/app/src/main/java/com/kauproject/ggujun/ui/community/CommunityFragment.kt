package com.kauproject.ggujun.ui.community

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.service.CommunityApiService
import com.kauproject.ggujun.databinding.FragmentCommunityBinding
import com.kauproject.ggujun.domain.model.PostContents
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CommunityFragment : BaseFragment<FragmentCommunityBinding>(FragmentCommunityBinding::inflate) {

    @Inject
    lateinit var communityApiService: CommunityApiService  // 주입받음

    private val viewModel: CommunityViewModel by viewModels()
    private lateinit var adapter: CommunityAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val jobList = listOf("직업별", "학생", "직장인", "무직", "퇴직자", "그 외")
        val ageList = listOf("연령별", "10대", "20대", "30대", "40대", "50대", "60대 이상")

        (activity as? MainActivity)?.apply {
            showTitle("커뮤니티", isBackBtn = false)
            showBottomBar()
        }

        binding.rvPost.layoutManager = LinearLayoutManager(requireContext())

        adapter = CommunityAdapter(
            mutableListOf(),
            communityApiService,
            onClickPost = { selectedPost -> navigateToPost(selectedPost) }
        )

        binding.rvPost.adapter = adapter

        binding.ibtnWrite.setOnClickListener {
            navigateToWrite()
        }

        // 스피너 어댑터 설정
        binding.spinnerJob.adapter = ArrayAdapter(requireContext(), R.layout.spinner_txt, jobList)
        binding.spinnerAge.adapter = ArrayAdapter(requireContext(), R.layout.spinner_txt, ageList)

        // 초기 선택 값
        var selectedJob: String? = null
        var selectedAge: String? = null

        fun triggerFilterIfNeeded() {
            if (selectedJob != null && selectedAge != null) {
                Log.d("Filter", "Filtering with Job: $selectedJob, Age: $selectedAge")
                viewModel.filterPosts(selectedJob!!, selectedAge!!)
            } else if (selectedJob == null && selectedAge == null) {
                // 둘 다 선택 안 됐으면 전체 다시 불러오기
                viewModel.fetchPosts()
            }
        }

        binding.spinnerJob.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                if (pos != 0) {
                    selectedJob = when (jobList[pos]) {
                        "학생" -> "STUDENT"
                        "직장인" -> "WORKER"
                        "무직" -> "HOMEMAKER"
                        "퇴직자" -> "RETIREE"
                        else -> "ETC"
                    }
                    binding.spinnerJob.setBackgroundResource(R.drawable.bg_category_select)
                } else {
                    selectedJob = null
                    binding.spinnerJob.setBackgroundResource(R.drawable.btn_spinner)
                }
                triggerFilterIfNeeded()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.spinnerAge.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                if (pos != 0) {
                    selectedAge = when (ageList[pos]) {
                        "10대" -> "TEENS"
                        "20대" -> "TWENTIES"
                        "30대" -> "THIRTIES"
                        "40대", "50대" -> "FORTIES_FIFTIES"
                        else -> "SIXTIES_PLUS"
                    }
                    binding.spinnerAge.setBackgroundResource(R.drawable.bg_category_select)
                } else {
                    selectedAge = null
                    binding.spinnerAge.setBackgroundResource(R.drawable.btn_spinner)
                }
                triggerFilterIfNeeded()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        viewModel.fetchPosts()

        lifecycleScope.launchWhenStarted {
            viewModel.posts.collect { postList ->
                adapter.updatePosts(postList)
            }
        }

        binding.etSearch.setOnEditorActionListener { textView, actionId, event ->
            val keyword = textView.text.toString().trim()
            if (keyword.isNotEmpty()) {
                viewModel.searchPosts(keyword)
            } else {
                viewModel.fetchPosts() // 빈 검색이면 전체 게시글 다시 불러오기
            }
            true
        }
    }

    private fun navigateToWrite() {
        (activity as? MainActivity)?.navigateTo(CommunityWriteFragment())
    }

    private fun navigateToPost(post: PostContents) {
        val fragment = CommunityPostFragment.newInstance(post)
        (activity as? MainActivity)?.navigateTo(fragment)
    }
}
