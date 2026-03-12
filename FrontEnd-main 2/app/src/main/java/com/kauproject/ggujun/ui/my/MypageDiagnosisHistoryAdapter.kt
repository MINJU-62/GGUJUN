package com.kauproject.ggujun.ui.my

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kauproject.ggujun.databinding.ItemDiagnosisListBinding
import com.kauproject.ggujun.domain.model.DiagnosisHistory

class MypageDiagnosisHistoryAdapter(
    private var diagnosisList: MutableList<DiagnosisHistory>,
) : RecyclerView.Adapter<MypageDiagnosisHistoryAdapter.DiagnosisListViewHolder>() {

    inner class DiagnosisListViewHolder(private val binding: ItemDiagnosisListBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(diagnosis: DiagnosisHistory) {
            binding.tvDiagnosisDate.text = diagnosis.date
            binding.tvDiagnosisAge.text = diagnosis.age
            binding.tvDiagnosisScore.text = diagnosis.score
            binding.tvDiagnosisResult.text = diagnosis.result
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiagnosisListViewHolder {
        val binding = ItemDiagnosisListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DiagnosisListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DiagnosisListViewHolder, position: Int) {
        holder.bind(diagnosisList[position])
    }

    override fun getItemCount(): Int = diagnosisList.size
}
