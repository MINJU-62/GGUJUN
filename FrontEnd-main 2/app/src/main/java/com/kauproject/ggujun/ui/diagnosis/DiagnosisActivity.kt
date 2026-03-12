package com.kauproject.ggujun.ui.diagnosis

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.ActivityDiagnosisBinding
import com.kauproject.ggujun.utils.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DiagnosisActivity : BaseActivity<ActivityDiagnosisBinding>(R.layout.activity_diagnosis) {

    var selectedAgeGroup: String? = null
    val viewModel: DiagnosisViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            setFragment(DiagnosisAgeFragment())
        }
    }

    private fun setFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fv_diagnosis, fragment)
            .commit()
    }

    override fun setLayout() {}

    // navigateTo 메서드 수정
    fun navigateTo(fragment: Fragment, addToBackStack: Boolean = true) {
        val transaction = supportFragmentManager.beginTransaction()
            .replace(R.id.fv_diagnosis, fragment)
        if (addToBackStack) transaction.addToBackStack(null)
        transaction.commit()
    }

    // DiagnosisResultFragment로 데이터 전달
    fun navigateToDiagnosisResult(resultType: String, score: Int) {
        val resultFragment = DiagnosisResultFragment.newInstance(resultType, score)
        navigateTo(resultFragment)
    }
}
