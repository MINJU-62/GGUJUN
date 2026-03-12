package com.kauproject.ggujun.ui.signup

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import com.kauproject.ggujun.utils.BaseActivity
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.ActivitySignupBinding
import com.kauproject.ggujun.ui.login.LoginActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SignupActivity : BaseActivity<ActivitySignupBinding>(R.layout.activity_signup) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // savedInstanceState가 null일 때만 첫 번째 Fragment로 전환
        if (savedInstanceState == null) {
            replaceFragment(SignupFirstFragment())  // SignupFirstFragment를 첫 번째로 설정
        }

        // 뒤로 가기 버튼 클릭 시 처리
        binding.ibtnBack.setOnClickListener {
            onBackPressed()
        }
    }

    // Fragment 전환 함수
    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction().apply {
            replace(R.id.signup_container, fragment)  // signup_container에 프래그먼트 교체
            commitNow()  // 즉시 트랜잭션 적용
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val currentFragment = supportFragmentManager.findFragmentById(R.id.signup_container)

        if (currentFragment is SignupSecondFragment) {
            replaceFragment(SignupFirstFragment())
        } else if (currentFragment is SignupFirstFragment) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun setLayout() {
    }
}
