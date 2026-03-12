package com.kauproject.ggujun.utils

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.ActivityMainBinding
import com.kauproject.ggujun.ui.community.CommunityFragment
import com.kauproject.ggujun.ui.diary.DiaryFragment
import com.kauproject.ggujun.ui.home.HomeFragment
import com.kauproject.ggujun.ui.my.MypageFragment
import com.kauproject.ggujun.ui.study.StudyFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>(R.layout.activity_main) {
    var systemNavigationBarHeight = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 시스템 바 높이 측정
        ViewCompat.setOnApplyWindowInsetsListener(binding.mainContainer) { view, insets ->
            systemNavigationBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            insets
        }

        if (savedInstanceState == null) {
            // Set the default fragment
            setFragment(HomeFragment())
        }
    }

    override fun setLayout() {
        setBottomNavigationView()
    }

    private fun setBottomNavigationView() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.fragment_home -> {
                    setFragment(HomeFragment())
                    true
                }
                R.id.fragment_study -> {
                    setFragment(StudyFragment())
                    true
                }
                R.id.fragment_diary -> {
                    setFragment(DiaryFragment())
                    true
                }
                R.id.fragment_community -> {
                    setFragment(CommunityFragment())
                    true
                }
                R.id.fragment_mypage -> {
                    setFragment(MypageFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun setFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.main_container, fragment)
            .commit()
    }

    private fun handleBackPressed() {
        // 이전 화면으로 이동
        onBackPressedDispatcher.onBackPressed()
    }

    // Title 설정
    fun showTitle(title: String, isBackBtn: Boolean) {
        binding.flTitle.visibility = View.VISIBLE
        binding.tvTitle.text = title
        if (isBackBtn) {
            binding.ibtnBack.visibility = View.VISIBLE
            binding.ibtnBack.setOnClickListener {
                handleBackPressed()
            }
        } else {
            binding.ibtnBack.visibility = View.GONE
        }
    }

    fun hideTitle() {
        binding.flTitle.visibility = View.GONE
    }

    fun hideBottomBar() {
        binding.bottomNavigation.visibility = View.GONE
        Log.d("systemNavigationBarHeight", "$systemNavigationBarHeight")
        binding.mainContainer.setPadding(
            binding.mainContainer.paddingLeft,
            binding.mainContainer.paddingTop,
            binding.mainContainer.paddingRight,
            systemNavigationBarHeight // 시스템 바 높이만큼 패딩
        )
        Log.d("apply_padding", "$systemNavigationBarHeight")
    }

    fun showBottomBar() {
        binding.bottomNavigation.visibility = View.VISIBLE
        binding.mainContainer.setPadding(
            binding.mainContainer.paddingLeft,
            binding.mainContainer.paddingTop,
            binding.mainContainer.paddingRight,
            0 // 패딩 제거
        )
    }

    fun navigateTo(fragment: Fragment, addToBackStack: Boolean = true) {
        val transaction = supportFragmentManager.beginTransaction()
            .replace(R.id.main_container, fragment)
        if (addToBackStack) transaction.addToBackStack(null)
        transaction.commit()
    }

    fun navigateToStudyTab(index: Int) {
        binding.bottomNavigation.selectedItemId = R.id.fragment_study
        val fragment = StudyFragment.newInstance(index)
        setFragment(fragment)
    }



}
