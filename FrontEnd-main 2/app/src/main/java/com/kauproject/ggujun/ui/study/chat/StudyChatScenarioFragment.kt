package com.kauproject.ggujun.ui.study.chat

import android.app.AlertDialog
import android.app.Dialog
import android.view.WindowManager
import com.bumptech.glide.Glide
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment.Companion.findNavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.annotations.SerializedName
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.FragmentStudyChatScenarioBinding
import com.kauproject.ggujun.ui.home.HomeFragment
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.Dictionary
import java.util.UUID

class StudyChatScenarioFragment : BaseFragment<FragmentStudyChatScenarioBinding>(FragmentStudyChatScenarioBinding::inflate) {

    companion object {
        private const val ARG_SCENARIO_TYPE = "scenario_type"
        private const val ARG_SESSION_ID = "session_id"
        const val SCENARIO_TYPE_1 = 1
        const val SCENARIO_TYPE_2 = 2

        fun newInstance(scenarioType: Int, sessionId: String): StudyChatScenarioFragment {
            val fragment = StudyChatScenarioFragment()
            val args = Bundle().apply {
                putInt(ARG_SCENARIO_TYPE, scenarioType)
                putString(ARG_SESSION_ID, sessionId)
            }
            fragment.arguments = args
            return fragment
        }
    }
    private var imeHeight = 0
    private val scenarioType: Int
        get() = arguments?.getInt(ARG_SCENARIO_TYPE, SCENARIO_TYPE_1) ?: SCENARIO_TYPE_1
    private val sessionId: String
        get() = arguments?.getString(ARG_SESSION_ID) ?: ""

    private val messageList = mutableListOf<ChatMessage>()
    private lateinit var chatAdapter: ChatAdapter
    private val apiService by lazy { createApiService() }

    // API 인터페이스 정의
    private interface ChatApiService {
        @POST("start_session")
        suspend fun startSession(@Body request: SessionRequest): SessionResponse

        @POST("send_message")
        suspend fun sendMessage(@Body request: MessageRequest): MessageResponse
    }

    // 요청/응답 데이터 클래스
    data class SessionRequest(val session_id: String)
    data class SessionResponse(
        val message: String,
        val scenario: String,
        val missions: List<String>
    )

    data class MessageRequest(
        val session_id: String,
        val message: String,
    )

    data class MessageResponse(
        val ai_message: String,
        val feedback: String,
        val mission_result: String?,
        val all_missions_complete: Boolean,
        val is_conversation_end: Boolean
    )

    private fun createApiService(): ChatApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        val baseUrl = when(scenarioType) {
            SCENARIO_TYPE_1 -> "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/scenario1/"
            SCENARIO_TYPE_2 -> "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/scenario2/"
            else -> "http://Aiserver-env.eba-4s8iqxqp.ap-northeast-2.elasticbeanstalk.com/scenario1/"
        }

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
            showTitle("대화코칭", isBackBtn = true)
        }
        (activity as? MainActivity)?.hideBottomBar()

        if (scenarioType == SCENARIO_TYPE_2) {
            binding.btnViewMap.visibility = View.VISIBLE
            setupMapButton()
        } else {
            binding.btnViewMap.visibility = View.GONE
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

        setupRecyclerView()
        setupSendButton()
        startChatSession()
    }

    private fun setupMapButton() {
        binding.btnViewMap.setOnClickListener {
            Log.d("log", "click")
            val dialog = Dialog(requireContext(), R.style.FullScreenTransparentDialog)

            val view = layoutInflater.inflate(R.layout.dialog_image_viewer, null)

            view.findViewById<FrameLayout>(R.id.rootOverlay).setOnClickListener {
                dialog.dismiss()
            }

            view.findViewById<ImageView>(R.id.mapImage).setOnClickListener {}

            dialog.setContentView(view) // 커스텀 레이아웃
            dialog.window?.setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )

            val imageView = dialog.findViewById<ImageView>(R.id.mapImage)
            Glide.with(imageView)
                .load(R.drawable.img_map)
                .into(imageView)

            dialog.show()
        }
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
                sendMessage(messageText, scenarioType)
                binding.editTextMessage.text.clear()
            }
        }
    }

    private fun startChatSession() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.startSession(SessionRequest(sessionId))
                Log.d("StartChatSession", "$sessionId")
                withContext(Dispatchers.Main) {
                    // 시나리오 정보 표시
                    binding.tvChatDescription.text = response.scenario

                    // AI의 첫 메시지 표시
                    addMessage(ChatMessage(response.message, false))
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "서버 연결 오류: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun sendMessage(message: String, scenarioType: Int) {
        // 사용자 메시지 추가 (오른쪽 말풍선)
        addMessage(ChatMessage(message, true))
        Log.d("sendMessage", "$sessionId")
        // API 호출
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = apiService.sendMessage(MessageRequest(sessionId, message))

                withContext(Dispatchers.Main) {
                    // AI 응답 메시지 표시 (왼쪽 말풍선)
                    addMessage(ChatMessage(response.ai_message, false))

                    // 피드백 표시
                    addMessage(ChatMessage("🔍 피드백: ${response.feedback}", false, isSystem = true))

                    // 미션 결과 표시
                    response.mission_result?.let {
                        if (it.isNotEmpty() && !it.contains("아직 성공하지 못했어요")) {
                            addMessage(ChatMessage("🏆 ${it}", false, isSystem = true))
                        }
                    }

                    // 대화 종료 체크
                    if (response.is_conversation_end || response.all_missions_complete) {
                        addMessage(ChatMessage("대화가 종료되었습니다.", false, isSystem = true))

                        viewBtn(scenarioType)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    // 오류 발생 시 메시지 표시
                    addMessage(ChatMessage("서버 오류: ${e.message}", false, isSystem = true))
                }
            }
        }
    }

    private fun addMessage(message: ChatMessage) {
        messageList.add(message)
        chatAdapter.notifyItemInserted(messageList.size - 1)
        binding.recyclerViewChat.scrollToPosition(messageList.size - 1)
    }

    private fun viewBtn(scenarioType: Int) {
        binding.inputContainer.visibility = View.GONE
        val params = binding.recyclerViewChat.layoutParams as RelativeLayout.LayoutParams

        // 기존 layout_above 규칙 제거 (필요시)
        params.removeRule(RelativeLayout.ABOVE)

        // 새로 layout_above 규칙 추가 (예: R.id.another_view)
        params.addRule(RelativeLayout.ABOVE, R.id.frame_btn)

        // 변경사항 적용
        binding.recyclerViewChat.layoutParams = params
        binding.frameBtn.visibility = View.VISIBLE

        binding.ibtnGoResult.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(StudyChatResultFragment.newInstance(scenarioType, sessionId))
        }
    }

    // 메시지 데이터 클래스 (시스템 메시지 추가)
    data class ChatMessage(
        val text: String,
        val isSent: Boolean,
        val isSystem: Boolean = false
    )

    // 채팅 어댑터
    inner class ChatAdapter(private val messages: List<ChatMessage>) :
        RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        private val VIEW_TYPE_SENT = 1
        private val VIEW_TYPE_RECEIVED = 2
        private val VIEW_TYPE_SYSTEM = 3

        override fun getItemViewType(position: Int): Int {
            val message = messages[position]
            return when {
                message.isSystem -> VIEW_TYPE_SYSTEM
                message.isSent -> VIEW_TYPE_SENT
                else -> VIEW_TYPE_RECEIVED
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return when (viewType) {
                VIEW_TYPE_SENT -> {
                    val view = LayoutInflater.from(parent.context)
                        .inflate(R.layout.item_message_sent, parent, false)
                    SentMessageViewHolder(view)
                }
                VIEW_TYPE_SYSTEM -> {
                    val view = LayoutInflater.from(parent.context)
                        .inflate(R.layout.item_message_system, parent, false)
                    SystemMessageViewHolder(view)
                }
                else -> {
                    val view = LayoutInflater.from(parent.context)
                        .inflate(R.layout.item_message_received, parent, false)
                    ReceivedMessageViewHolder(view)
                }
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val message = messages[position]
            when (holder) {
                is SentMessageViewHolder -> holder.bind(message)
                is ReceivedMessageViewHolder -> holder.bind(message)
                is SystemMessageViewHolder -> holder.bind(message)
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

        inner class SystemMessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val messageText: TextView = itemView.findViewById(R.id.tvSystemMessage)

            fun bind(message: ChatMessage) {
                messageText.text = message.text
            }
        }
    }
}
