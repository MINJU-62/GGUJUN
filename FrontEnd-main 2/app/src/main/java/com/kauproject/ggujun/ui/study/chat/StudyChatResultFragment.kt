package com.kauproject.ggujun.ui.study.chat

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.FragmentStudyChatResultBinding
import com.kauproject.ggujun.ui.home.HomeFragment
import com.kauproject.ggujun.ui.study.chat.StudyChatMissionFragment.Companion
import com.kauproject.ggujun.ui.study.chat.StudyChatMissionFragment.ScenarioApiService
import com.kauproject.ggujun.ui.study.chat.StudyChatMissionFragment.ScenarioRequest
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

class StudyChatResultFragment : BaseFragment<FragmentStudyChatResultBinding>(FragmentStudyChatResultBinding::inflate)  {

    companion object {
        private const val ARG_SCENARIO_TYPE = "scenarioType"
        private const val ARG_SESSION_ID   = "session_id"
        const val SCENARIO_TYPE_1 = 1
        const val SCENARIO_TYPE_2 = 2

        fun newInstance(scenarioType: Int, sessionId: String): StudyChatResultFragment {
            return StudyChatResultFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_SCENARIO_TYPE, scenarioType)
                    putString(ARG_SESSION_ID, sessionId)
                }
            }
        }
    }

    private val scenarioType: Int
        get() = arguments?.getInt(ARG_SCENARIO_TYPE, SCENARIO_TYPE_1) ?: SCENARIO_TYPE_1

    private val apiService by lazy { createApiService() }
    private val sessionId: String by lazy {
        // StudyChatScenarioFragment에서 넘겨 준 sessionId를 Bundle로 받았다고 가정
        arguments?.getString("session_id") ?: ""
    }

    private val missionDescriptions : Map<String, String>
        get() = when(scenarioType) {
            SCENARIO_TYPE_1 -> mapOf(
                "미션 1" to "1. 단골 손님을 알아보고 반갑게 인사하며 스몰토크 하기",
                "미션 2" to "2. 신메뉴를 추천하기",
                "미션 3" to "3. 손님의 최종 주문을 정확하게 받기"
            )
            SCENARIO_TYPE_2 -> mapOf(
                "미션 1" to "1. 행인의 목적지 구체화하기",
                "미션 2" to "2. 현재 위치에서 목적지까지 길을 설명할 때 구체적인 장소명 또는 랜드마크를 포함하기",
                "미션 3" to "3. 목적지까지의 길이 맞게 정확하게 알려주기"
            )
            else -> emptyMap()
        }

    interface ScenarioResultApiService {
        @GET("get_result/{session_id}")
        suspend fun getResult(
            @Path("session_id") sessionId: String
        ): ResultStatusResponse
    }

    data class ResultStatusResponse(
        val missions: Map<String, Boolean>,
        val summary: String
    )

    private fun createApiService(): ScenarioResultApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
        val baseUrl = when(scenarioType) {
            StudyChatScenarioFragment.SCENARIO_TYPE_1 -> "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/scenario1/"
            StudyChatScenarioFragment.SCENARIO_TYPE_2 -> "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/scenario2/"
            else -> "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/scenario1/"
        }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ScenarioResultApiService::class.java)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            showTitle("대화코칭", isBackBtn = true)
        }
        (activity as? MainActivity)?.hideBottomBar()

        fetchMissionStatuses()

        binding.ibtnMainBack.setOnClickListener {
            navigateToMain()
        }
    }

    private fun fetchMissionStatuses() {
        if (sessionId.isEmpty()) {
            binding.tvAiFeedback.text = "세션 ID가 없습니다."
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.getResult(sessionId)
                val missionsStatus = response.missions
                val missionFeedback = response.summary

                withContext(Dispatchers.Main) {
                    binding.tvAiFeedback.text = missionFeedback
                    showMissionList(missionsStatus)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.tvAiFeedback.text = "결과를 불러오는 중 오류가 발생했습니다."
                    showMissionList(emptyMap())
                }
            }
        }
    }

    private fun showMissionList(missionsStatus: Map<String, Boolean>) {
        binding.missionContainer.removeAllViews()
        var successCount = 0

        for ((mission, isSuccess) in missionsStatus) {
            Log.d("mission", "$mission")
            Log.d("isSuccess", "$isSuccess")

            val itemView = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_mission, binding.missionContainer, false)

            val icon = itemView.findViewById<ImageView>(R.id.icon)
            val textView = itemView.findViewById<TextView>(R.id.text)
            textView.text = missionDescriptions[mission] ?: mission

            icon.setImageResource(
                if (isSuccess) R.drawable.ic_mission_checked
                else R.drawable.ic_mission_unchecked
            )

            if (isSuccess) successCount++

            binding.missionContainer.addView(itemView)
        }

        val resultText = when (successCount) {
            3 -> "잘하셨습니다!"
            2 -> "잘하고 계십니다!"
            1 -> "조금 더 연습해볼까요?"
            else -> "꾸준히 반복해봅시다!"
        }

        binding.txtResultSen.text = resultText

    }

    private fun navigateToMain() {
        (activity as? MainActivity)?.navigateTo(HomeFragment())
    }
}