package com.kauproject.ggujun.ui.my

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kauproject.ggujun.databinding.FragmentMypageDiagnosisHistoryBinding
import com.kauproject.ggujun.domain.model.DiagnosisHistory
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MypageDiagnosisHistoryFragment : BaseFragment<FragmentMypageDiagnosisHistoryBinding>(
    FragmentMypageDiagnosisHistoryBinding::inflate) {

    private val viewModel: MypageViewModel by viewModels()
    private lateinit var adapter: MypageDiagnosisHistoryAdapter
    private val diagnosisList = mutableListOf<DiagnosisHistory>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        (activity as? MainActivity)?.apply {
            showTitle("자가진단 내역", true)
            hideBottomBar()
        }

        adapter = MypageDiagnosisHistoryAdapter(diagnosisList)
        binding.rvDiagnosisList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDiagnosisList.adapter = adapter

        viewModel.latestDiagnosis.observe(viewLifecycleOwner) { latestDiagnosis ->
            latestDiagnosis?.let {
                diagnosisList.clear()
                diagnosisList.add(
                    DiagnosisHistory(
                        date = it.diagnosisDate.substring(5, 10).replace("-", "-"),
                        age = when(it.ageGroup) {
                            "OVER_14" -> "14세 이상"
                            "UNDER_14" -> "14세 미만"
                            else -> it.ageGroup
                        },
                        score = "${it.score}점",
                        result = it.resultType
                    )
                )
                adapter.notifyDataSetChanged()
            }
        }
        viewModel.fetchLatestDiagnosis()
    }
}
