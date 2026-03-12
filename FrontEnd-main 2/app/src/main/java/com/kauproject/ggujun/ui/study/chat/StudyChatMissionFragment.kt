package com.kauproject.ggujun.ui.study.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.FragmentStudyChatMissionBinding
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
import retrofit2.http.POST

class StudyChatMissionFragment : Fragment(R.layout.fragment_study_chat_mission) {

    companion object {
        private const val ARG_SCENARIO_TYPE = "scenario_type"
        const val SCENARIO_TYPE_1 = 1
        const val SCENARIO_TYPE_2 = 2

        fun newInstance(scenarioType: Int): StudyChatMissionFragment {
            return StudyChatMissionFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_SCENARIO_TYPE, scenarioType)
                }
            }
        }
    }

    private var _binding: FragmentStudyChatMissionBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionId: String
    private val scenarioType: Int
        get() = arguments?.getInt(ARG_SCENARIO_TYPE, SCENARIO_TYPE_1) ?: SCENARIO_TYPE_1

    // Retrofit API 정의
    interface ScenarioApiService {
        @POST("start_session")
        suspend fun getScenario(@Body request: ScenarioRequest): ScenarioResponse
    }

    data class ScenarioRequest(val session_id: String)
    data class ScenarioResponse(
        val scenario: String,
        val missions: List<String>
    )

    private fun createApiService(): ScenarioApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
        val baseUrl = when (scenarioType) {
            SCENARIO_TYPE_1 -> "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/scenario1/"
            SCENARIO_TYPE_2 -> "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/scenario2/"
            else -> "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/scenario1/"
        }
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ScenarioApiService::class.java)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudyChatMissionBinding.bind(view)

        val title = when (scenarioType) {
            SCENARIO_TYPE_1 -> getString(R.string.study_chat_scenario_1)
            SCENARIO_TYPE_2 -> getString(R.string.study_chat_scenario_2)
            else -> getString(R.string.study_chat_scenario_1)
        }

        (activity as? MainActivity)?.showTitle(title, isBackBtn = true)
        (activity as? MainActivity)?.hideBottomBar()

        // 서버에서 시나리오별 미션/설명 받아오기
        fetchScenarioData()

        binding.ibtnChatStudy.setOnClickListener {
            navigateToChat(scenarioType)
        }
    }

    private fun navigateToChat(scenarioType: Int) {
        (activity as? MainActivity)?.navigateTo(
            StudyChatScenarioFragment.newInstance(scenarioType, sessionId)
        )
    }

    private fun fetchScenarioData() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                sessionId = System.currentTimeMillis().toString()
                val response = createApiService().getScenario(ScenarioRequest(sessionId))
                withContext(Dispatchers.Main) {
                    binding.tvScenarioContent.text = response.scenario
                    binding.tvGoal.text = when (scenarioType) {
                        SCENARIO_TYPE_1 -> "손님이 원하는 메뉴로 주문을 정확히 받으세요."
                        SCENARIO_TYPE_2 -> "행인이 목적지에 잘 도착하도록 정확히 설명해주세요."
                        else -> ""
                    }
                    showMissionList(response.missions)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.tvScenarioContent.text = "시나리오 정보를 불러오지 못했습니다."
                    binding.tvGoal.text = ""
                    showMissionList(emptyList())
                }
            }
        }
    }

    private fun showMissionList(missionList: List<String>) {
        binding.missionContainer.removeAllViews()
        for (mission in missionList) {
            val itemView = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_mission, binding.missionContainer, false)
            val icon = itemView.findViewById<ImageView>(R.id.icon)
            val textView = itemView.findViewById<TextView>(R.id.text)
            icon.setImageResource(R.drawable.ic_mission_unchecked)
            textView.text = mission
            binding.missionContainer.addView(itemView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
