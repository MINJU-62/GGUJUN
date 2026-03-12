package com.kauproject.ggujun.ui.study.chat

import android.os.Bundle
import android.view.View
import com.kauproject.ggujun.databinding.FragmentStudyChatBinding
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity

class StudyChatFragment : BaseFragment<FragmentStudyChatBinding>(FragmentStudyChatBinding::inflate){

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            hideTitle()
        }


        binding.ibtnScenario1.setOnClickListener {
            navigateToChat(StudyChatScenarioFragment.SCENARIO_TYPE_1)
        }

        binding.ibtnScenario2.setOnClickListener {
            navigateToChat(StudyChatScenarioFragment.SCENARIO_TYPE_2)
        }
    }

    private fun navigateToChat(scenarioType: Int) {
        (activity as? MainActivity)?.navigateTo(
            StudyChatMissionFragment.newInstance(scenarioType)
        )
    }
}