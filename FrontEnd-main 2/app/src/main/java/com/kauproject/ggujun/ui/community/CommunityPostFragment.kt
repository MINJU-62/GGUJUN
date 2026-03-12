package com.kauproject.ggujun.ui.community

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.request.PostCommentRequest
import com.kauproject.ggujun.data.request.PostReportRequest
import com.kauproject.ggujun.data.service.CommunityApiService
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.databinding.FragmentCommunityPostBinding
import com.kauproject.ggujun.domain.model.Comment
import com.kauproject.ggujun.domain.model.PostContents
import com.kauproject.ggujun.utils.MainActivity
import com.kauproject.ggujun.utils.dialog.ReportCategoryDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

@AndroidEntryPoint
class CommunityPostFragment : BaseFragment<FragmentCommunityPostBinding>(FragmentCommunityPostBinding::inflate) {

    private var post: PostContents? = null
    private var imeHeight = 0
    private lateinit var adapter: CommunityCommentAdapter

    private val viewModel: CommunityViewModel by viewModels()

    @Inject
    lateinit var communityApiService: CommunityApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            post = it.getSerializable(ARG_POST) as? PostContents
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            showTitle("커뮤니티", isBackBtn = true)
            hideBottomBar()
        }

        val navBarHeight = (activity as? MainActivity)?.systemNavigationBarHeight ?: 0

        ViewCompat.setOnApplyWindowInsetsListener(binding.commentInputContainer) { view, insets ->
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

        post?.let {
            binding.tvPostTitle.text = it.title
            binding.tvWriterNickname.text = it.writerNick
            binding.tvPostSubtitle.text = it.subTitle
            binding.tvWriteTime.text = it.createdAt?.let { dayDifference(it.substring(0, 10)) } ?: ""
            val imageUrl = it.writerProfileUrl
            Glide.with(binding.ciWriterProfile.context)
                .load(imageUrl.takeIf { !it.isNullOrBlank() } ?: R.drawable.ic_profile)
                .into(binding.ciWriterProfile)
        }

        viewModel.loadUserData()

        viewModel.providerId.observe(viewLifecycleOwner) { providerId ->
            Log.d("ProviderCheck", "Loaded providerId: $providerId")
        }


        post?.let {
            val commentList = it.comments?.sortedBy { comment -> comment.createdAt } ?: emptyList() // ✅ 초기 로딩 시 정렬
            adapter = CommunityCommentAdapter(
                communityApiService,
                commentList = commentList,
                onClickComment = { position ->
                    Log.d("CommunityPostFragment", "Clicked comment position: $position")
                },
                onReportComment = { commentId, request ->
                    viewModel.reportComment(commentId, request)
                    Toast.makeText(requireContext(), "댓글 신고 완료", Toast.LENGTH_SHORT).show()
                },
                onCommentDeleted = {
                    refreshComments()
                }
            )
            binding.recyclerComments.layoutManager = LinearLayoutManager(requireContext())
            binding.recyclerComments.adapter = adapter
        }


        binding.ivSend.setOnClickListener {
            val content = binding.etComment.text.toString().trim()
            val postId = post?.postId
            val providerId = viewModel.providerId.value

            if (content.isNotEmpty() && postId != null) {
                postComment(postId, providerId.toString(), content)
            }
        }

        binding.ibtnOption.setOnClickListener {
            showReportMenu(it, post)
        }
    }

    private fun refreshComments() {
        post?.postId?.let { postId ->
            Log.d("CommunityPostFragment", "Refreshing comments for post: $postId")

            lifecycleScope.launch {
                try {
                    // API에서 최신 댓글 목록을 가져온다고 가정
                    // val updatedPost = communityApiService.getPost(postId)
                    // val sortedComments = updatedPost.comments?.sortedBy { it.createdAt } ?: emptyList()

                    // 현재는 기존 댓글 목록을 다시 정렬
                    val currentComments = adapter.currentList()
                    val sortedComments = currentComments.sortedBy { it.createdAt }

                    adapter.updateComments(sortedComments)
                    Log.d("CommunityPostFragment", "Comments refreshed and sorted, total: ${sortedComments.size}")
                } catch (e: Exception) {
                    Log.e("CommunityPostFragment", "Failed to refresh comments: ${e.message}")
                }
            }
        }
    }

    private fun dayDifference(date: String): String {
        val currentTime = Calendar.getInstance().time
        val createdAtTime = getDateFromString(date)

        val dayDiff = dayDiff(createdAtTime, currentTime)

        return when {
            dayDiff == 0L -> "오늘"
            dayDiff in 1L..13L -> "${dayDiff}일 전"
            dayDiff in 14L..29L -> "${dayDiff / 7}주 전"
            dayDiff in 30L..359L -> "${dayDiff / 30}달 전"
            else -> "${dayDiff / 365}년 전"
        }
    }

    private fun getDateFromString(date: String): Date {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            format.timeZone = TimeZone.getTimeZone("UTC")
            format.parse(date) ?: Date()
        } catch (e: Exception) {
            Date()
        }
    }

    private fun dayDiff(start: Date, end: Date): Long {
        val diff = end.time - start.time
        return diff / (1000 * 60 * 60 * 24)
    }

    private fun showReportMenu(anchor: View, post: PostContents?) {
        val popup = PopupMenu(anchor.context, anchor)
        popup.menu.add("게시글 신고하기")
        popup.menu.add("사용자 신고하기")

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.title) {
                "게시글 신고하기" -> {
                    post?.postId?.let { postId ->
                        Log.d("PostReport", "Starting post report dialog for postId: $postId")
                        val reportDialog = ReportCategoryDialog(requireContext()) { selectedReason ->
                            Log.d("PostReport", "Post report - postId: $postId, reason: $selectedReason")
                            val request = PostReportRequest(reason = selectedReason)

                            // 신고 요청 먼저 처리
                            lifecycleScope.launch {
                                try {
                                    Log.d("PostReport", "Calling reportPost API for postId: $postId")
                                    viewModel.reportPost(postId, request)

                                    // 신고 완료 후 삭제 시도
                                    Log.d("PostReport", "Report completed, attempting deletion for postId: $postId")
                                    deletePost(postId)

                                    Toast.makeText(requireContext(), "게시글 신고 완료", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Log.e("PostReport", "Report failed for postId: $postId, error: ${e.message}")
                                    Toast.makeText(requireContext(), "신고 처리 중 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        reportDialog.show()
                    }
                    true
                }
                "사용자 신고하기" -> {
                    Log.d("UserReport", "Starting user report dialog")
                    val reportDialog = ReportCategoryDialog(requireContext()) { selectedReason ->
                        Log.d("UserReport", "User report - reason: $selectedReason")
                        val request = PostReportRequest(reason = selectedReason)
                        Log.d("ReportUser", "Reporting user with request: $request")

                        lifecycleScope.launch {
                            try {
                                Log.d("UserReport", "Calling reportUser API")
                                viewModel.reportUser(1, request)

                                // 사용자 신고 완료 후 게시글 삭제 시도
                                post?.postId?.let { postId ->
                                    Log.d("UserReport", "User report completed, attempting post deletion for postId: $postId")
                                    deletePost(postId)
                                }

                                Toast.makeText(requireContext(), "사용자 신고 완료", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Log.e("UserReport", "User report failed, error: ${e.message}")
                                Toast.makeText(requireContext(), "사용자 신고 처리 중 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    reportDialog.show()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun deletePost(postId: Int) {
        Log.d("PostDelete", "Starting post deletion for postId: $postId")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("PostDelete", "Calling API to delete post: $postId")
                val response = communityApiService.postDelete(postId)
                CoroutineScope(Dispatchers.Main).launch {
                    Log.d("PostDelete", "Post deletion successful for postId: $postId")
                    Toast.makeText(context, "게시글이 삭제되었습니다.", Toast.LENGTH_SHORT).show()
                    if (isAdded) {
                        Log.d("PostDelete", "Navigating back after post deletion")
                        requireActivity().supportFragmentManager.popBackStack()
                    }
                }
            } catch (e: HttpException) {

            } catch (e: Exception) {
            }
        }
    }

    private fun postComment(postId: Int, providerId: String, content: String) {
        val request = PostCommentRequest(content)

        lifecycleScope.launch {
            try {
                val response = communityApiService.postComment(postId, providerId, request)
                if (response.isSuccessful) {
                    val newComment = response.body()
                    newComment?.let {
                        val addedComment = Comment(
                            commentId = it.commentId,
                            content = it.content,
                            postId = it.postId,
                            createdAt = it.createdAt.substring(0, 19), // ✅ 밀리초 제거 (필요하면)
                            updatedAt = it.updatedAt,
                            nickname = it.nickname,
                            profileImage = it.profileImage
                        )

                        val updatedList = adapter.currentList().toMutableList().apply {
                            add(addedComment)
                        }.sortedBy { comment -> comment.createdAt } // ✅ 새로운 댓글 추가 후 정렬

                        adapter.updateComments(updatedList) // ✅ 정렬 후 UI 갱신
                        binding.etComment.text.clear()
                        Toast.makeText(requireContext(), "댓글이 등록되었습니다.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.e("postComment", "댓글 등록 실패: ${response.code()}")
                    Toast.makeText(requireContext(), "댓글 등록에 실패했습니다.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("postComment", "댓글 등록 에러: ${e.message}")
                Toast.makeText(requireContext(), "댓글 등록 중 오류가 발생했습니다.", Toast.LENGTH_SHORT).show()
            }
        }
    }


    companion object {
        private const val ARG_POST = "arg_post"

        fun newInstance(post: PostContents): CommunityPostFragment {
            val fragment = CommunityPostFragment()
            val bundle = Bundle().apply {
                putSerializable(ARG_POST, post)
            }
            fragment.arguments = bundle
            return fragment
        }
    }
}