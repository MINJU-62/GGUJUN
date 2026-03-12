package com.kauproject.ggujun.ui.study.sentence

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.data.repository.UserRepository
import com.kauproject.ggujun.data.request.PostDiaryRequest
import com.kauproject.ggujun.data.request.PostSummariesRequest
import com.kauproject.ggujun.data.request.PutAiFeedbackRequest
import com.kauproject.ggujun.data.service.StudyApiService
import com.kauproject.ggujun.databinding.FragmentStudySenBinding
import com.kauproject.ggujun.ui.diary.DiaryFragment.DiaryFeedbackRequest
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import com.kauproject.ggujun.utils.dialog.ConfirmDialog
import com.kauproject.ggujun.utils.dialog.ConfirmDialogInterface
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class StudySentenceFragment : BaseFragment<FragmentStudySenBinding>(FragmentStudySenBinding::inflate), ConfirmDialogInterface {

    @Inject
    lateinit var studyApiService: StudyApiService

    @Inject
    lateinit var userRepository: UserRepository

    private var articleTitle: String? = null
    private var articleContent: String? = null
    private var articleId: Int = -1
    private var aiFeedback: String? = null

    // Retrofit API 정의
    interface SentenceApiService {
        @POST("start_feedback")
        suspend fun postSummary(
            @Header("Provider-Id") providerId: String,
            @Body request: SentenceRequest
        ): Response<SentenceResponse>
    }

    data class SentenceRequest(
        val articleId: Int,
        val originalText: String,
        val userSummary: String
    )

    data class SentenceResponse(
        val aiFeedback: String,
        val articleId: Int,
        val createdAt: String,
        val summaryId: Int,
        val userSummary: String
    )

    private fun createApiService(): SentenceApiService {
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("Accept-Encoding", "identity")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .build()

        return Retrofit.Builder()
            .baseUrl("http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/summary/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SentenceApiService::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            articleId = it.getInt("articleId")
            Log.d("StudySentenceFragment", "Received articleId: $articleId")
            articleTitle = it.getString("title")
            articleContent = it.getString("content")
        }
        fetchArticleDetails(articleId)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.hideBottomBar()
        (activity as? MainActivity)?.hideTitle()

        binding.ibtnBack.setOnClickListener {
            handleBackPressed()
        }

        binding.ibtnSenSave.setOnClickListener {
            val summaryText = binding.etSummary.text.toString().trim()
            if (summaryText.isBlank()) {
                Toast.makeText(requireContext(), "요약 내용을 입력해주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            showSaveConfirmDialog()
        }
    }

    private fun fetchArticleDetails(articleId: Int) {
        lifecycleScope.launch {
            val response = studyApiService.getArticle(articleId)
            if (response.isSuccessful) {
                response.body()?.let { article ->
                    articleTitle = article.title
                    articleContent = article.content
                    updateUI()
                    articleTitle?.let { loadFeedback(it) }
                }
            } else {
                Log.e("fetchArticleDetails", "Failed to fetch article: ${response.code()}")
            }
        }
    }

    private fun updateUI() {
        binding.tvTitle.text = articleTitle
        Log.d("DEBUG", "Raw content from server: [$articleContent]")
        binding.tvStudySenContents.setSingleLine(false)
        binding.tvStudySenContents.text = articleContent?.replace("\\n", "\n")
    }

    private fun showSaveConfirmDialog() {
        val title = "요약문을 제출하시겠습니까?"
        val dialog = ConfirmDialog(this, title, null, null, "제출", 1)
        dialog.isCancelable = false
        activity?.let { dialog.show(it.supportFragmentManager, "SummaryConfirmDialog") }
    }

    override fun onClickConfirmButton(id: Int, inputText: String?) {
        when (id) {
            1 -> {
                val summaryText = binding.etSummary.text.toString().trim()
                postSummary(summaryText)
                Toast.makeText(requireContext(), "문장 학습 피드백을 생성 중입니다. \n잠시만 기다려 주세요!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun postSummary(userSummary: String) {
        lifecycleScope.launch {
            val user = userRepository.getLastLoggedInUser()
            val providerId = user?.providerId ?: ""

            val aiRequest = SentenceRequest(
                articleId = articleId,
                originalText = articleContent ?: "",
                userSummary = userSummary
            )

            try {
                // 1) AI 서버에 텍스트 보내서 피드백 받기
                val aiResponse = createApiService().postSummary(providerId, aiRequest) // 🚀 providerId 적용!
                Log.d("postSummaries", "Sending request with providerId: $providerId")

                if (aiResponse.isSuccessful) {
                    aiResponse.body()?.let { result ->
                        Toast.makeText(requireContext(), "요약문이 성공적으로 제출되었습니다.", Toast.LENGTH_SHORT).show()
                        aiFeedback = result.aiFeedback
                    } ?: run {
                        Log.e("postSummary", "응답 본문이 비어있음")
                        Toast.makeText(requireContext(), "서버 응답 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.e("postSummary", "실패: ${aiResponse.code()}")
                    Toast.makeText(requireContext(), "요약문 제출에 실패했습니다.", Toast.LENGTH_SHORT).show()
                }

                // 2) 백엔드에 일기 + AI 피드백 저장
                val request = PostSummariesRequest(articleId = articleId, userSummary = userSummary)
                val response = studyApiService.postSummaries(providerId = providerId, request)

                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "사용자 요약 저장 성공", Toast.LENGTH_SHORT).show()
                    response.body()?.let { result ->
                        val fbRequest = PutAiFeedbackRequest(aiFeedback = aiFeedback!!)
                        val fbResponse = studyApiService.putSummariesFeedback(summaryId = result.summaryId, fbRequest)
                        Log.d("summaryId", "${result.summaryId}")
                        Log.d("aiFeedback", "$aiFeedback")
                        if (fbResponse.isSuccessful) {
                            Toast.makeText(requireContext(), "피드백 저장 성공", Toast.LENGTH_SHORT).show()
                        } else {
                            Log.e("SentenceFragment", "피드백 저장 실패 응답: ${fbResponse.errorBody()?.string()}")
                            Toast.makeText(requireContext(), "피드백 저장 실패", Toast.LENGTH_SHORT).show()
                        }
                    }
                    binding.tvSummary.text = userSummary
                    binding.tvSummary.visibility = View.VISIBLE
                    binding.etSummary.text.clear()
                    binding.etSummary.visibility = View.GONE
                } else {
                    Log.e("SentenceFragment", "사용자 요약 저장 실패 응답: ${response.errorBody()?.string()}")
                    Toast.makeText(requireContext(), "사용자 요약 저장 실패", Toast.LENGTH_SHORT).show()
                }

                navigateToStudySentenceResult(userSummary, aiFeedback!!)
            } catch (e: Exception) {
                Log.e("postSummary", "예외 발생: ${e.message}")
                Toast.makeText(requireContext(), "네트워크 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadFeedback(articleTitle: String) {
        lifecycleScope.launch {
            val user = userRepository.getLastLoggedInUser()
            val providerId = user?.providerId ?: ""

            try {
                val response = studyApiService.getSummaries(providerId = providerId)
                if (response.isSuccessful) {
                    val summaryList = response.body()
                    if (!summaryList.isNullOrEmpty()) {
                        val getSummary = summaryList[0]
                        if (getSummary.articleTitle == articleTitle) {
                            Log.d("SentenceFragment", "문장 학습 조회 성공: $getSummary")

                            binding.tvSummary.text = getSummary.userSummary
                            binding.tvSummary.visibility = View.VISIBLE
                            binding.tvGoFeedback.visibility = View.VISIBLE
                            binding.etSummary.visibility = View.GONE
                            binding.tvSave.visibility = View.GONE

                            aiFeedback = getSummary.aiFeedback?.toString() ?: ""

                            binding.ibtnSenSave.setOnClickListener {
                                navigateToStudySentenceResult(getSummary.userSummary, aiFeedback!!)
                            }
                        } else {
                            showNoSummaryUI()
                        }
                    } else {
                        showNoSummaryUI()
                    }
                } else {
                    Log.w("SentenceFragment", "문장 학습 내역 없음 응답: ${response.errorBody()?.string()}")
                    showNoSummaryUI()
                }
            } catch (e: Exception) {
                Log.e("SentenceFragment", "문장 학습 내역 조회 실패", e)
                showNoSummaryUI()
            }
        }

    }

    private fun showNoSummaryUI() {
        binding.tvSummary.visibility = View.GONE
        binding.etSummary.visibility = View.VISIBLE
    }


    private fun navigateToStudySentenceResult(userSummary: String, aiFeedback: String) {
        val fragment = StudySentenceResultFragment().apply {
            arguments = Bundle().apply {
                putString("userSummary", userSummary)
                putString("aiFeedback", aiFeedback)
            }
        }
        (activity as? MainActivity)?.navigateTo(fragment)
    }

    private fun handleBackPressed() {
        (activity as? MainActivity)?.showBottomBar()
        requireActivity().onBackPressedDispatcher.onBackPressed()
    }
}
