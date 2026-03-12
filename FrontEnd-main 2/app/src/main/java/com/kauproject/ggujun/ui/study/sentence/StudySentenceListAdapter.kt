package com.kauproject.ggujun.ui.study.sentence

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kauproject.ggujun.databinding.ItemArticleBinding
import com.kauproject.ggujun.domain.model.Article

class StudySentenceListAdapter(
    private var articleList: List<Article>,
    private val onItemClick: (Int) -> Unit // 클릭 이벤트 추가
) : RecyclerView.Adapter<StudySentenceListAdapter.ViewHolder>() {

    class ViewHolder(private val binding: ItemArticleBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(article: Article, onItemClick: (Int) -> Unit) {
            binding.tvArticleTitle.text = article.title
            binding.root.setOnClickListener {
                article.articleId?.let { it1 -> onItemClick(it1) } // articleId만 전달
            }
        }
    }

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemArticleBinding.inflate(LayoutInflater.from(viewGroup.context), viewGroup, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(articleList[position], onItemClick)
    }

    override fun getItemCount(): Int = articleList.size

    fun updateData(newList: List<Article>) {
        articleList = newList
        notifyDataSetChanged()
    }
}
