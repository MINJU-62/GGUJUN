package com.kauproject.ggujun.ui.diagnosis

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.FragmentDiagnosisResultBinding
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity

class DiagnosisResultFragment : BaseFragment<FragmentDiagnosisResultBinding>(FragmentDiagnosisResultBinding::inflate) {

    private var resultType: String? = null
    private var score: Int = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // DiagnosisContentFragment에서 전달한 resultType과 score 데이터 받아오기
        resultType = arguments?.getString("resultType")
        score = arguments?.getInt("score", 0) ?: 0

        // UI에 반영
        val formattedType = getString(R.string.diagnosis_time, resultType)
        binding.tvDiagnosisType.text = formattedType

        val formattedResult = getString(R.string.diagnosis_result, score)
        binding.tvDiagnosisResult.text = formattedResult

        binding.ibtnGotoMain.setOnClickListener {
            val intent = Intent(requireContext(), MainActivity::class.java)
            startActivity(intent)
        }

        binding.llDiagnosisUrl.setOnClickListener{
            val url = "http://www.happy-mind.co.kr/reservation/sub01.php"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }
    }

    companion object {
        fun newInstance(resultType: String, score: Int): DiagnosisResultFragment {
            val fragment = DiagnosisResultFragment()
            val bundle = Bundle().apply {
                putString("resultType", resultType)
                putInt("score", score)
            }
            fragment.arguments = bundle
            return fragment
        }
    }
}

