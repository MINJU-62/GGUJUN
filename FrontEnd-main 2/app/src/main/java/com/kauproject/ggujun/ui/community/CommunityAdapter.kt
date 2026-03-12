package com.kauproject.ggujun.ui.community

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.service.CommunityApiService
import com.kauproject.ggujun.databinding.ItemPostBinding
import com.kauproject.ggujun.domain.model.PostContents
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.text.SimpleDateFormat
import java.util.*

class CommunityAdapter(
    private val postList: MutableList<PostContents>,
    private val communityApiService: CommunityApiService,
    private val onClickPost: (PostContents) -> Unit,
    private val onPostDeleted: (() -> Unit)? = null  // 삭제 후 리스트 갱신 콜백(optional)
) : RecyclerView.Adapter<CommunityAdapter.ViewHolder>() {

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(viewGroup.context), viewGroup, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val post = postList[position]
        holder.bind(post)
    }

    override fun getItemCount(): Int = postList.size

    inner class ViewHolder(private val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(post: PostContents) = with(binding) {
            tvWriterNickname.text = post.writerNick
            tvPostTitle.text = post.title
            tvPostSubtitle.text = post.subTitle
            tvLike.text = post.likes.toString()
            tvComment.text = post.reviewCount.toString()
            tvWriteTime.text = post.createdAt?.let { dayDifference(it) } ?: ""

            ivLike.setImageResource(
                if (post.isLike == true) R.drawable.ic_heart_filled
                else R.drawable.ic_heart_empty
            )

            ivLike.setOnClickListener {
                // 좋아요 토글 등 필요 시 구현
            }

            root.setOnClickListener {
                onClickPost(post)
            }
        }
    }

//    pr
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

    fun updatePosts(newPosts: List<PostContents>) {
        postList.clear()
        postList.addAll(newPosts)
        notifyDataSetChanged()
    }
}
