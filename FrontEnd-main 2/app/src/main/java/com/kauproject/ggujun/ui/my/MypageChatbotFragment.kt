package com.kauproject.ggujun.ui.my

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.response.GetChatbotResponse
import com.kauproject.ggujun.data.response.PostChatbotResponse
import com.kauproject.ggujun.data.service.ChatbotApiService
import com.kauproject.ggujun.data.service.DiaryApiService
import com.kauproject.ggujun.databinding.FragmentMypageChatbotBinding
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import dagger.hilt.android.AndroidEntryPoint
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
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class MypageChatbotFragment : BaseFragment<FragmentMypageChatbotBinding>(
    FragmentMypageChatbotBinding::inflate
)  {

    private val messageList = mutableListOf<ChatMessage>()
    private lateinit var chatAdapter: ChatAdapter
    private val sessionId = UUID.randomUUID().toString()
    private val apiService by lazy { createApiService() }
    @Inject
    lateinit var  chatbotApiService: ChatbotApiService
    private var imeHeight = 0

    private interface ChatApiService {
        @POST("start_chatbot")
        suspend fun startSession(@Body request: SessionRequest): SessionResponse

        @POST("send_message")
        suspend fun sendMessage(@Body request: MessageRequest): MessageResponse

        @GET("dialogue/{session_id}")
        suspend fun getDialogue(@Path("session_id") sessionId: String): DialogueResponse

        @POST("summarize_sessions")
        suspend fun summarizeSessions(@Body request: SummarizeSessionsRequest): SummarizeSessionsResponse
    }

    // 2) 요청/응답 데이터 클래스
    data class SessionRequest(
        val session_id: String,
        val history_summary: String? = null
    )

    data class SessionResponse(
        val session_id: String,
        val message: String
    )

    data class MessageRequest(
        val session_id: String,
        val message: String
    )

    data class MessageResponse(
        @SerializedName("message")
        val ai_message: String
    )

    data class DialogueResponse(
        val session_id: String,
        val dialogue: List<DialogueEntry>
    )

    data class DialogueEntry(
        val role: String,     // "user" or "assistant"
        val content: String
    )

    data class SummarizeSessionsRequest(
        val recent: List<GetChatbotResponse>
    )

    data class SummarizeSessionsResponse(
        val summary: String
    )

    // 3) ApiService 생성 함수
    private fun createApiService(): ChatApiService {
        // HTTP 로깅
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        val baseUrl = "http://aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/chatbot/"

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(ChatApiService::class.java)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            showTitle("GS에게 물어봐", isBackBtn = true)
            hideBottomBar()
        }

        val navBarHeight = (activity as? MainActivity)?.systemNavigationBarHeight ?: 0

        ViewCompat.setOnApplyWindowInsetsListener(binding.inputContainer) { view, insets ->
            imeHeight = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            if (imeHeight > 0) {
                view.setPadding(
                    view.paddingLeft,
                    view.paddingTop,
                    view.paddingRight,
                    imeHeight - navBarHeight
                )
            } else {
                view.setPadding(
                    view.paddingLeft,
                    view.paddingTop,
                    view.paddingRight,
                    0
                )
            }
            insets
        }

        initializeChatWithHistorySummary()
        setupRecyclerView()
        setupSendButton()

        fetchRecentChatSessions()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Fragment가 사라질 때 한 번만 백엔드에 대화 세션 저장
        saveChatSessionToBackend()
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(messageList)
        binding.recyclerViewChat.apply {
            adapter = chatAdapter
            layoutManager = LinearLayoutManager(context).apply {
                stackFromEnd = true // 최신 메시지가 하단에 표시됨
            }
        }
    }

    private fun setupSendButton() {
        binding.ivSend.setOnClickListener {
            val messageText = binding.editTextMessage.text.toString().trim()
            if (messageText.isNotEmpty()) {
                sendMessage(messageText)
                binding.editTextMessage.text.clear()
            }
        }
    }

    private fun initializeChatWithHistorySummary() {
        // I/O 스레드에서 순차적으로 실행
        CoroutineScope(Dispatchers.IO).launch {
            // 1) 백엔드에서 recentList 가져오기
            val recentList: List<GetChatbotResponse> = try {
                chatbotApiService.getRecentChatSessions()
            } catch (e: Exception) {
                emptyList()
            }

            // 2) AI 서버에 요약 요청
            val historySummary: String = if (recentList.isNotEmpty()) {
                try {
                    val summarizeRequest = SummarizeSessionsRequest(recent = recentList)
                    val summaryResp = apiService.summarizeSessions(summarizeRequest)
                    summaryResp.summary
                } catch (e: Exception) {
                    // 실패 시 빈 문자열 혹은 간단 메세지로 처리
                    ""
                }
            } else {
                ""  // 저장된 세션이 하나도 없다면 요약문 없이 진행
            }

            // 3) 요약문을 포함해서 챗봇 세션 시작
            try {
                // historySummary가 빈 문자열이면, AI 서버 쪽에서 알아서 무시해 줍니다.
                val startRequest = SessionRequest(
                    session_id = sessionId,
                    history_summary = historySummary
                )
                val startResp: SessionResponse = apiService.startSession(startRequest)

                withContext(Dispatchers.Main) {
                    // AI 첫 인사 메시지 표시
                    addMessage(ChatMessage(text = startResp.message, isSent = false))
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        requireContext(),
                        "AI 세션 시작 오류: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun sendMessage(message: String) {
        // 사용자 메시지 추가 (오른쪽 말풍선)
        addMessage(ChatMessage(message, true))

        // API 호출
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.sendMessage(MessageRequest(sessionId, message))

                withContext(Dispatchers.Main) {
                    // AI 응답 메시지 표시 (왼쪽 말풍선)
                    val aiText = response.ai_message ?: "AI 응답을 받아오지 못했어요."
                    Log.d("AI 답변", "$aiText")
                    addMessage(ChatMessage(aiText, false))
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    // 오류 발생 시 메시지 표시
                    Log.d("AI 응답", "서버 오류: ${e.message}")
                }
            }
        }
    }

    private fun addMessage(message: ChatMessage) {
        messageList.add(message)
        chatAdapter.notifyItemInserted(messageList.size - 1)
        binding.recyclerViewChat.scrollToPosition(messageList.size - 1)
    }

    data class ChatMessage(
        val text: String,
        val isSent: Boolean
    )

    // 채팅 어댑터
    inner class ChatAdapter(private val messages: List<ChatMessage>) :
        RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        private val VIEW_TYPE_SENT = 1
        private val VIEW_TYPE_RECEIVED = 2

        override fun getItemViewType(position: Int): Int {
            return if (messages[position].isSent) VIEW_TYPE_SENT else VIEW_TYPE_RECEIVED
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return when (viewType) {
                VIEW_TYPE_SENT -> {
                    val view = LayoutInflater.from(parent.context)
                        .inflate(R.layout.item_message_sent, parent, false)
                    SentMessageViewHolder(view)
                }
                else -> {
                    val view = LayoutInflater.from(parent.context)
                        .inflate(R.layout.item_message_chatbot, parent, false)
                    ReceivedMessageViewHolder(view)
                }
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val message = messages[position]
            when (holder) {
                is SentMessageViewHolder -> holder.bind(message)
                is ReceivedMessageViewHolder -> holder.bind(message)
            }
        }

        override fun getItemCount() = messages.size

        inner class SentMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val messageText: TextView = itemView.findViewById(R.id.tvSentMessage)

            fun bind(message: ChatMessage) {
                messageText.text = message.text
            }
        }

        inner class ReceivedMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val messageText: TextView = itemView.findViewById(R.id.tvReceivedMessage)

            fun bind(message: ChatMessage) {
                messageText.text = message.text
            }
        }
    }
    private fun saveChatSessionToBackend() {
        CoroutineScope(Dispatchers.IO).launch {
            // 1) AI 서버로부터 대화 로그 가져오기
            val dialogueEntries: List<DialogueEntry> = try {
                val aiDialogue: DialogueResponse =
                    apiService.getDialogue(sessionId)
                aiDialogue.dialogue
            } catch (e: Exception) {
                emptyList()
            }

            if (dialogueEntries.isEmpty()) {
                // 대화가 없으면 저장할 필요가 없음
                return@launch
            }

            // 2) List<DialogueEntry> → JSON 문자열
            val gson = Gson()
            val sessionJsonString: String = gson.toJson(dialogueEntries)
            Log.d("SaveSession", "dialogue JSON = $sessionJsonString")

            // 3) 백엔드에 전송
            try {
                val responseMessage: String =
                    chatbotApiService.postChatSession(sessionJsonString)

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        requireContext(),
                        "대화 저장 성공!",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.d("Chatbot", "ID=${responseMessage}")

                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        requireContext(),
                        "대화 저장 실패: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    Log.d("Chatbot", "${e.message}")
                }
            }
        }
    }

    private fun fetchRecentChatSessions() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val recentList: List<GetChatbotResponse> =
                    chatbotApiService.getRecentChatSessions()

                withContext(Dispatchers.Main) {
                    // 예시: 로그에 찍어보기
                    recentList.forEach { session ->
                        Log.d(
                            "RecentChatSession",
                            "id=${session.id}, userId=${session.userId}, createdAt=${session.createdAt}"
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        requireContext(),
                        "최근 세션 조회 실패: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

}