package com.kauproject.ggujun.ui.study

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.kauproject.ggujun.ui.study.chat.StudyChatFragment
import com.kauproject.ggujun.ui.study.sentence.StudySentenceMainFragment
import com.kauproject.ggujun.ui.study.word.StudyWordMainFragment

class StudyPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> StudyWordMainFragment()
            1 -> StudySentenceMainFragment()
            2 -> StudyChatFragment()
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
    }
}
