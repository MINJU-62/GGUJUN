package com.kauproject.ggujun.ui.community

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.request.PostReportRequest
import com.kauproject.ggujun.data.service.CommunityApiService
import com.kauproject.ggujun.databinding.ItemCommentBinding
import com.kauproject.ggujun.domain.model.Comment
import com.kauproject.ggujun.domain.model.PostContents
import com.kauproject.ggujun.utils.dialog.ReportCategoryDialog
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

class CommunityCommentAdapter(
    private val communityApiService: CommunityApiService,
    private var commentList: List<Comment>,
    private val onClickComment: (Int) -> Unit,
    private val onReportComment: ((Int, PostReportRequest) -> Unit)? = null, // ✅ 신고 콜백 추가
    private val onCommentDeleted: (() -> Unit)? = null // ✅ 삭제 완료 콜백 추가
) : RecyclerView.Adapter<CommunityCommentAdapter.ViewHolder>() {


    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemCommentBinding.inflate(LayoutInflater.from(viewGroup.context), viewGroup, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val comment = commentList[position]
        holder.bind(comment)
    }

    override fun getItemCount(): Int = commentList.size

    inner class ViewHolder(private val binding: ItemCommentBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(comment: Comment) = with(binding) {
            tvCommentNickname.text = comment.nickname
            tvComment.text = comment.content
            tvCommentTime.text = comment.createdAt?.let { dayDifference(it.substring(0, 10)) } ?: ""
            val imageUrl = comment.profileImage
            Glide.with(ciCommentProfile.context)
                .load(imageUrl.takeIf { !it.isNullOrBlank() } ?: R.drawable.ic_profile)
                .into(ciCommentProfile)
            root.setOnClickListener {
                onClickComment(adapterPosition)
            }

            ibtnDots.setOnClickListener { showReportMenu(it, comment) }
        }
    }

    private fun showReportMenu(anchor: View, comment: Comment) {
        val popup = PopupMenu(anchor.context, anchor)
        popup.menu.add("댓글 신고하기")
        popup.menu.add("댓글 삭제하기")

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.title) {
                "댓글 신고하기" -> {
                    comment.commentId?.let { commentId ->
                        val reportDialog = ReportCategoryDialog(anchor.context) { selectedReason ->
                            val request = PostReportRequest(reason = selectedReason)
                            onReportComment?.invoke(commentId, request)
                            Toast.makeText(anchor.context, "신고 완료", Toast.LENGTH_SHORT).show()
                        }
                        reportDialog.show()
                    }
                    true
                }
                "댓글 삭제하기" -> {
                    comment.commentId?.let { commentId ->
                        deleteComment(anchor.context, commentId)
                    }
                    true
                }
                else -> false
            }
        }
        popup.show()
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

    private fun deleteComment(context: Context, commentId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                communityApiService.deleteComment(commentId)

                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "댓글이 삭제되었습니다.", Toast.LENGTH_SHORT).show()
                    onCommentDeleted?.invoke()
                }
            } catch (e: HttpException) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "댓글 삭제에 실패했습니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun dayDiff(start: Date, end: Date): Long {
        val diff = end.time - start.time
        return diff / (1000 * 60 * 60 * 24)
    }

    fun updateComments(newList: List<Comment>) {
        commentList = newList
        notifyDataSetChanged()
    }

    fun currentList(): List<Comment> = commentList
}