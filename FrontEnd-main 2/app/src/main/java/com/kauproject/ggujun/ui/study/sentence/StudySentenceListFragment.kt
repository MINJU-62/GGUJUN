package com.kauproject.ggujun.ui.study.sentence

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kauproject.ggujun.databinding.FragmentStudySenListBinding
import com.kauproject.ggujun.ui.study.sentence.viewmodel.StudySentenceViewModel
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity

class StudySentenceListFragment : BaseFragment<FragmentStudySenListBinding>(FragmentStudySenListBinding::inflate) {

    private val viewModel: StudySentenceViewModel by activityViewModels()
    private lateinit var adapter: StudySentenceListAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            showTitle("글 목록", isBackBtn = true)
            hideBottomBar()
        }

        setupRecyclerView()

        viewModel.articleList.observe(viewLifecycleOwner) { articles ->
            adapter.updateData(articles)
        }

        val level = arguments?.getString("tvLevel") ?: "상"
        binding.tvLevel.text = level
    }

    private fun setupRecyclerView() {
        adapter = StudySentenceListAdapter(emptyList()) { articleId ->
            navigateToStudySentence(articleId)
        }
        binding.rvArticleLists.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.rvArticleLists.adapter = adapter
    }

    private fun navigateToStudySentence(articleId: Int) {
        val fragment = StudySentenceFragment().apply {
            arguments = Bundle().apply {
                putInt("articleId", articleId)
            }
        }
        (activity as? MainActivity)?.navigateTo(fragment)
    }

}
