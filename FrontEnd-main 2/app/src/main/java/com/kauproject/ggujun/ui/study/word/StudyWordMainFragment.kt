package com.kauproject.ggujun.ui.study.word

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.annotation.RequiresApi
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.FragmentStudyWordMainBinding
import com.kauproject.ggujun.utils.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import com.kauproject.ggujun.data.dao.UserDao

@AndroidEntryPoint
class StudyWordMainFragment : BaseFragment<FragmentStudyWordMainBinding>(FragmentStudyWordMainBinding::inflate) {

    private val TAG = "StudyWordMainFragment"

    private val INDEX_KEY = "currentIndex"
    private val DATE_KEY = "lastDate"
    private val WRONG_QUIZ_SET_KEY = "wrongQuizSet"
    private val GOAL_COUNT = 10

    @Inject
    lateinit var userDao: UserDao

    private var prefsName: String? = null
    private var prefs: android.content.SharedPreferences? = null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        CoroutineScope(Dispatchers.IO).launch {
            val currentUser = userDao.getLastUser()
            val providerId = currentUser?.providerId ?: "default_user"
            prefsName = "StudyPrefs_$providerId"

            withContext(Dispatchers.Main) {
                prefs = prefsName?.let { requireContext().getSharedPreferences(it, Context.MODE_PRIVATE) }
                resetIfDateChanged()
                updateUI()
            }
        }

        binding.ibtnWordStudy.setOnClickListener {
            startActivity(android.content.Intent(requireContext(), StudyWordActivity::class.java))
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun resetIfDateChanged() {
        val prefs = prefs ?: return

        val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
        val lastDate = prefs.getString(DATE_KEY, "")

        Log.d(TAG, "오늘 날짜: $today, 저장된 마지막 날짜: $lastDate")

        if (today != lastDate) {
            Log.d(TAG, "날짜 변경 감지 - 인덱스와 틀린 문제 기록 초기화")
            prefs.edit()
                .putInt(INDEX_KEY, 0)
                .putString(DATE_KEY, today)
                .putStringSet(WRONG_QUIZ_SET_KEY, emptySet())
                .apply()
        } else {
            Log.d(TAG, "날짜 변경 없음 - 초기화하지 않음")
        }
    }

    private fun updateUI() {
        val prefs = prefs ?: return

        val currentIndex = prefs.getInt(INDEX_KEY, 0)

        val left = GOAL_COUNT - currentIndex

        Log.d("StudyWordFragment", "updateUI called - currentIndex: $currentIndex, left: $left")


        if (left > 0) {
            binding.tvLeft.text = getString(R.string.study_word_today_goal_left, left)
            binding.tvLeft.visibility = View.VISIBLE
            binding.llStudyYet.visibility = View.VISIBLE
            binding.llStudyComplete.visibility = View.GONE
        } else {
            binding.tvLeft.visibility = View.GONE
            binding.llStudyYet.visibility = View.GONE
            binding.llStudyComplete.visibility = View.VISIBLE
        }

        binding.tvTarget.text = getString(R.string.study_word_today_goal, currentIndex)
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }
}
