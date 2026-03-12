package com.kauproject.ggujun.utils.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.kauproject.ggujun.databinding.DialogConfirmBinding
import com.kauproject.ggujun.ui.my.MypageFragment

interface ConfirmDialogInterface {
    fun onClickConfirmButton(id: Int, inputText: String?)
}

class ConfirmDialog(
    private val confirmDialogInterface: ConfirmDialogInterface,
    private val title: String,
    private val content: String?,
    private val etHint: String?, // hint로 수정하면 더 명확
    private val buttonText: String,
    private val id: Int
) : DialogFragment() {

    private var _binding: DialogConfirmBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogConfirmBinding.inflate(inflater, container, false)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        binding.tvDialogTitle.text = title

        // 내용 설정
        if (content.isNullOrEmpty()) {
            binding.tvDialogSubTitle.visibility = View.GONE
        } else {
            binding.tvDialogSubTitle.text = content
        }

        // EditText 설정
        if (etHint == null) {
            binding.etDialog.visibility = View.GONE
        } else {
            binding.etDialog.visibility = View.VISIBLE
            binding.etDialog.hint = etHint
        }

        // 확인 버튼 텍스트
        binding.tvDialogConfirm.text = buttonText

        // 취소 버튼 가시성 설정
        if (id == -1) {
            binding.tvDialogCancel.visibility = View.GONE
        }

        // 취소 버튼
        binding.tvDialogCancel.setOnClickListener { dismiss() }

        // 확인 버튼
        binding.tvDialogConfirm.setOnClickListener {
            val input = binding.etDialog.text?.toString()
            this.confirmDialogInterface?.onClickConfirmButton(id!!, input)
            dismiss()
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
