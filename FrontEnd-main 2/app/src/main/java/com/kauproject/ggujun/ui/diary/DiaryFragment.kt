package com.kauproject.ggujun.ui.diary

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.request.PostDiaryRequest
import com.kauproject.ggujun.data.service.DiaryApiService
import com.kauproject.ggujun.databinding.FragmentDiaryBinding
import com.kauproject.ggujun.ui.login.LoginActivity
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import com.kauproject.ggujun.utils.dialog.ConfirmDialog
import com.kauproject.ggujun.utils.dialog.ConfirmDialogInterface
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class DiaryFragment : BaseFragment<FragmentDiaryBinding>(FragmentDiaryBinding::inflate), ConfirmDialogInterface {

    @Inject
    lateinit var diaryApiService: DiaryApiService

    private var selectedDate: String? = null

    interface DiaryFeedbackApiService {
        @POST("diary_feedback")
        suspend fun fetchFeedback(
            @Body request: DiaryFeedbackRequest
        ): Response<DiaryFeedbackResponse>
    }

    data class DiaryFeedbackRequest(
        val diaryText: String
    )

    data class DiaryFeedbackResponse(
        val aiFeedback: String,
        val createdAt: String
    )

    private fun createFeedbackService(): DiaryFeedbackApiService {
        val client = OkHttpClient.Builder()
            // GZIP 비활성화
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept-Encoding", "identity")
                    .build()
                chain.proceed(request)
            }
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build()
        val baseUrl = "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/diary/"

        return Retrofit.Builder()
            .baseUrl(baseUrl)  // Flask AI 서버 주소
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DiaryFeedbackApiService::class.java)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as? MainActivity)?.hideTitle()

        // 달력 프래그먼트
        childFragmentManager.beginTransaction()
            .replace(R.id.fl_diary_calendar, DiaryCalendarFragment())
            .commit()

        // 날짜 선택 리스너
        childFragmentManager.setFragmentResultListener("date_selected", viewLifecycleOwner) { _, bundle ->
            binding.tvDiaryDate.text = bundle.getString("selected_date")
            selectedDate = bundle.getString("request_date")
            Log.d("DiaryFragment", "선택된 날짜: $selectedDate")
            selectedDate?.let { loadDiary(it) }
        }

        // 일기 업로드 버튼
        binding.btnDiaryUpload.setOnClickListener {
            upload()
        }
    }

    private fun loadDiary(date: String) {
        lifecycleScope.launch {
            try {
                val response = diaryApiService.getDiary(date)
                if (response.isSuccessful) {
                    val diary = response.body()
                    if (diary != null) {
                        Log.d("DiaryFragment", "일기 조회 성공: $diary")

                        binding.tvDiaryContent.text = diary.content
                        binding.tvDiaryContent.visibility = View.VISIBLE
                        binding.etDiaryContent.visibility = View.GONE

                        binding.tvAiFeedback.text = diary.aiFeedback?.toString() ?: ""
                    } else {
                        showNoDiaryUI()
                    }
                } else {
                    Log.w("DiaryFragment", "일기 없음 응답: ${response.errorBody()?.string()}")
                    showNoDiaryUI()
                }
            } catch (e: Exception) {
                Log.e("DiaryFragment", "일기 조회 실패", e)
                showNoDiaryUI()
            }
        }
    }

    private fun upload() {
        val title = "등록을 누르면\n 더이상 수정이 불가합니다."
        val dialog = ConfirmDialog(this, title, null, null, "확인", 3)
        dialog.isCancelable = false
        activity?.let { dialog.show(it.supportFragmentManager, "ConfirmDialog") }
    }

    override fun onClickConfirmButton(id: Int, inputText: String?) {
        when (id) {
            3 -> uploadDiary()
        }
    }

    private fun uploadDiary() {
        val diaryText = binding.etDiaryContent.text.toString().trim()
        if (diaryText.isEmpty()) {
            Toast.makeText(requireContext(), "내용을 입력해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        val date = selectedDate ?: run {
            Toast.makeText(requireContext(), "날짜를 선택해주세요.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                // 1) AI 서버에 텍스트 보내서 피드백 받기
                val aiService = createFeedbackService()
                val fbReq = DiaryFeedbackRequest(diaryText = diaryText)
                val fbResp = aiService.fetchFeedback(fbReq)
                val aiText = if (fbResp.isSuccessful) {
                    fbResp.body()?.aiFeedback.orEmpty().also {
                        Log.d("DiaryFragment", "AI 피드백 수신: $it")
                    }
                } else {
                    Log.e("DiaryFragment", "AI 피드백 실패: ${fbResp.errorBody()?.string()}")
                    ""
                }

                // 2) 백엔드에 일기 + AI 피드백 저장
                val request = PostDiaryRequest(content = diaryText)
                val response = diaryApiService.writeDiary(date, request)

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "일기 저장 성공", Toast.LENGTH_SHORT).show()
                    val fbResponse = diaryApiService.updateFeedback(date, aiText)
                    binding.tvDiaryContent.text = diaryText
                    binding.tvDiaryContent.visibility = View.VISIBLE
                    binding.etDiaryContent.text.clear()
                    binding.etDiaryContent.visibility = View.GONE

                    if (fbResponse.isSuccessful) {
                        Toast.makeText(requireContext(), "피드백 저장 성공", Toast.LENGTH_SHORT).show()
                        binding.tvAiFeedback.text = aiText
                    } else {
                        Log.e("DiaryFragment", "저장 실패 응답: ${fbResponse.errorBody()?.string()}")
                        Toast.makeText(requireContext(), "피드백 저장 실패", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.e("DiaryFragment", "저장 실패 응답: ${response.errorBody()?.string()}")
                    Toast.makeText(requireContext(), "일기 저장 실패", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("DiaryFragment", "저장 예외 발생", e)
                Toast.makeText(requireContext(), "저장 중 오류 발생", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showNoDiaryUI() {
        binding.tvDiaryContent.visibility = View.GONE
        binding.etDiaryContent.visibility = View.VISIBLE
        binding.tvAiFeedback.text = "일기를 작성하고 저장버튼을 누르면 AI가 감상평을 남겨줍니다."
    }
}