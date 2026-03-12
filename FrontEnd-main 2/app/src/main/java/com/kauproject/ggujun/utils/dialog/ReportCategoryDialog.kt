package com.kauproject.ggujun.utils.dialog

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import com.kauproject.ggujun.databinding.DialogReportCategoryBinding

class ReportCategoryDialog(
    private val context: Context,
    private val onCategorySelected: (String) -> Unit
) {

    private var dialog: AlertDialog? = null

    fun show() {
        val binding = DialogReportCategoryBinding.inflate(LayoutInflater.from(context))

        dialog = AlertDialog.Builder(context)
            .setView(binding.root)
            .create()

        // 각 신고 사유 클릭 리스너 설정
        binding.reason1.setOnClickListener {
            onCategorySelected("욕설 / 비하 / 혐오")
            dismiss()
        }

        binding.reason2.setOnClickListener {
            onCategorySelected("상업적 광고 / 도배")
            dismiss()
        }

        binding.reason3.setOnClickListener {
            onCategorySelected("음란물 / 불법촬영물")
            dismiss()
        }

        binding.reason4.setOnClickListener {
            onCategorySelected("사기 / 사칭")
            dismiss()
        }

        binding.reason5.setOnClickListener {
            onCategorySelected("부적절한 게시물")
            dismiss()
        }

        dialog?.show()
    }

    private fun dismiss() {
        dialog?.dismiss()
        dialog = null
    }
}