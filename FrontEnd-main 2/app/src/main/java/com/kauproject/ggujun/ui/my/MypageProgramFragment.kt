package com.kauproject.ggujun.ui.my

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import com.kauproject.ggujun.databinding.FragmentMypagePayBinding
import com.kauproject.ggujun.databinding.FragmentMypageProgramBinding
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity

class MypageProgramFragment : BaseFragment<FragmentMypageProgramBinding>(
    FragmentMypageProgramBinding::inflate
) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            showTitle("지원 프로그램", isBackBtn = true)
            hideBottomBar()
        }

        binding.ibtnProgram1.setOnClickListener{
            val url = "https://sbifc.org/bbs/board.php?bo_table=B10"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }

        binding.ibtnProgram2.setOnClickListener{
            val url = "https://withharang2023.modoo.at/"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }

        binding.ibtnProgram3.setOnClickListener{
            val url = "https://www.goyang.go.kr/edu/M000046/S001/conts.do"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }
    }
}