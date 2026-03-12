package com.kauproject.ggujun.ui.my

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.repository.UserRepository
import com.kauproject.ggujun.data.response.Subscription
import com.kauproject.ggujun.data.service.AuthApiService
import com.kauproject.ggujun.databinding.FragmentMypageBinding
import com.kauproject.ggujun.domain.model.DiagnosisHistory
import com.kauproject.ggujun.ui.login.LoginActivity
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import com.kauproject.ggujun.utils.dialog.ConfirmDialog
import com.kauproject.ggujun.utils.dialog.ConfirmDialogInterface
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MypageFragment : BaseFragment<FragmentMypageBinding>(FragmentMypageBinding::inflate),
    ConfirmDialogInterface {

    private val viewModel: MypageViewModel by viewModels()
    private lateinit var subscriptionList: MutableList<Subscription>

    @Inject
    lateinit var userRepository: UserRepository

    @Inject
    lateinit var authApiService: AuthApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            hideTitle()
            showBottomBar()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val user = userRepository.getLastLoggedInUser()
            user?.let {
                it.providerId?.let { providerId ->
                    viewModel.loadUserData(providerId)

                    if (providerId.startsWith("local_")) {
                        binding.llWithdraw.setOnClickListener { quit() }
                    } else if (providerId.matches(Regex("^\\d+$"))) {
                        binding.llWithdraw.setOnClickListener { quitSocial() }
                    }
                }
            }
        }

        viewModel.userNickname.observe(viewLifecycleOwner) { nickname ->
            binding.tvUserNickname.text = nickname
        }

        viewModel.profileImage.observe(viewLifecycleOwner) { profileUrl ->
            Glide.with(this)
                .load(profileUrl.ifEmpty { "기본 이미지 URL" })
                .placeholder(R.drawable.ic_my_profile)
                .into(binding.civMyProfile)
        }

        settingListClickEvent()

        binding.llMembership.setOnClickListener { navigateToPay() }
        binding.btnChatbot.setOnClickListener { navigateToChatbot() }
        binding.llDiagnosis.setOnClickListener { navigateToDiagnosisHistory() }
        binding.llProgram.setOnClickListener { navigateToProgram() }

        viewModel.fetchSub()

        viewModel.subscription.observe(viewLifecycleOwner) { subscription ->
            binding.tvSub.text = if (subscription?.planName == "무료") {
                getString(R.string.my_user_membership_free)
            } else {
                getString(R.string.my_user_membership_premium)
            }
        }
    }

    private fun settingListClickEvent() {
        binding.llLogout.setOnClickListener { logout() }
    }

    private fun logout() {
        val dialog = ConfirmDialog(this, getString(R.string.my_logout_content), null, null, "확인", 0)
        dialog.isCancelable = false
        activity?.let { dialog.show(it.supportFragmentManager, "ConfirmDialog") }
    }

    private fun quit() {
        val dialog = ConfirmDialog(
            this,
            getString(R.string.my_withdraw_content_main),
            getString(R.string.my_withdraw_content_sub),
            "탈퇴할 계정의 비밀번호를 입력해주세요",
            "확인",
            1
        )
        dialog.isCancelable = false
        activity?.let { dialog.show(it.supportFragmentManager, "ConfirmDialog") }
    }

    private fun quitSocial() {
        val dialog = ConfirmDialog(
            this,
            getString(R.string.my_withdraw_content_main),
            getString(R.string.my_withdraw_content_sub),
            null,
            "확인",
            2
        )
        dialog.isCancelable = false
        activity?.let { dialog.show(it.supportFragmentManager, "ConfirmDialog") }
    }

    override fun onClickConfirmButton(id: Int, inputText: String?) {
        when (id) {
            0 -> logoutAndNavigateToLogin()
            1 -> {
                // deleteLocal
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response =  authApiService.deleteLocal(inputText ?: "")
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "회원 탈퇴 완료", Toast.LENGTH_SHORT).show()
                            logoutAndNavigateToLogin()
                        } else {
                            Toast.makeText(requireContext(), "비밀번호가 틀렸습니다", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "오류 발생: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            2 -> {
                // deleteSocial
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = authApiService.deleteSocial()
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "회원 탈퇴 완료", Toast.LENGTH_SHORT).show()
                            logoutAndNavigateToLogin()
                        } else {
                            Toast.makeText(requireContext(), "탈퇴 실패", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "오류 발생: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun logoutAndNavigateToLogin() {
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun navigateToPay() {
        (activity as? MainActivity)?.navigateTo(MypagePayFragment())
    }

    private fun navigateToChatbot() {
        (activity as? MainActivity)?.navigateTo(MypageChatbotFragment())
    }

    private fun navigateToDiagnosisHistory() {
        (activity as? MainActivity)?.navigateTo(MypageDiagnosisHistoryFragment())
    }

    private fun navigateToProgram() {
        (activity as? MainActivity)?.navigateTo(MypageProgramFragment())
    }
}
