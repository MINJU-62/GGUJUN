package com.kauproject.ggujun.ui.study

import android.os.Bundle
import android.view.View
import com.google.android.material.tabs.TabLayoutMediator
import com.kauproject.ggujun.databinding.FragmentStudyBinding
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity

class StudyFragment : BaseFragment<FragmentStudyBinding>(FragmentStudyBinding::inflate) {

    private val tabTitles = listOf("단어", "문장", "대화")
    private var initialTabIndex: Int = 0

    companion object {
        private const val ARG_TAB_INDEX = "arg_tab_index"

        fun newInstance(tabIndex: Int): StudyFragment {
            val fragment = StudyFragment()
            val args = Bundle().apply {
                putInt(ARG_TAB_INDEX, tabIndex)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initialTabIndex = arguments?.getInt(ARG_TAB_INDEX, 0) ?: 0

        (activity as? MainActivity)?.apply {
            hideTitle()
            showBottomBar()
        }

        val pagerAdapter = StudyPagerAdapter(this)
        binding.vpStudy.adapter = pagerAdapter

        TabLayoutMediator(binding.tlStudyTitle, binding.vpStudy) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()

        // 초기 탭으로 이동
        binding.vpStudy.setCurrentItem(initialTabIndex, false)
    }
}

