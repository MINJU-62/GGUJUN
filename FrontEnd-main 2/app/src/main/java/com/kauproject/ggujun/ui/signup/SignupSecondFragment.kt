package com.kauproject.ggujun.ui.signup

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.service.AuthApiService
import com.kauproject.ggujun.databinding.FragmentSignupSecondBinding
import com.kauproject.ggujun.ui.login.LoginActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class SignupSecondFragment : BaseFragment<FragmentSignupSecondBinding>(FragmentSignupSecondBinding::inflate) {

    private val defaultProfileImage = R.drawable.ic_profile
    private var selectedImageUri: Uri? = null

    @Inject
    lateinit var authApiService: AuthApiService

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etNickname = binding.etSignupNickname
        val etBirth = binding.etSignupBirth
        val btnComplete = binding.btnSignupComplete

        binding.ivProfile.setOnClickListener {
            showImagePickerDialog()
        }

        etBirth.setOnClickListener {
            showDatePickerDialog()
        }

        val textWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                checkInputsAndEnableButton(etNickname, etBirth, btnComplete)
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        etNickname.addTextChangedListener(textWatcher)
        etBirth.addTextChangedListener(textWatcher)

        btnComplete.setOnClickListener {
            val username = arguments?.getString("username") ?: ""
            val password = arguments?.getString("password") ?: ""
            val passwordConfirm = arguments?.getString("passwordConfirm") ?: ""
            val name = arguments?.getString("name") ?: ""
            val nickname = etNickname.text.toString().trim()
            val birthDate = etBirth.text.toString().trim()

            if (nickname.isNotEmpty() && birthDate.isNotEmpty()) {
                signup(username, password, passwordConfirm, name, nickname, birthDate)
            } else {
                Toast.makeText(requireContext(), "모든 정보를 입력하세요!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showImagePickerDialog() {
        val options = arrayOf("기본 이미지", "갤러리")
        AlertDialog.Builder(requireContext())
            .setTitle("프로필 이미지 선택")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        setDefaultProfileImage()
                        selectedImageUri = null
                    }
                    1 -> openGallery()
                }
            }
            .setNegativeButton("취소") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun setDefaultProfileImage() {
        binding.ivProfile.setImageResource(defaultProfileImage)
    }

    private val selectImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            val imageStream = requireActivity().contentResolver.openInputStream(it)
            val selectedImage = BitmapFactory.decodeStream(imageStream)
            binding.ivProfile.setImageBitmap(selectedImage)
        }
    }

    private fun openGallery() {
        selectImage.launch("image/*")
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            android.R.style.Theme_Holo_Light_Dialog_MinWidth,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = "$selectedYear.${(selectedMonth + 1).toString().padStart(2, '0')}.${selectedDay.toString().padStart(2, '0')}"
                binding.etSignupBirth.setText(formattedDate)
            },
            year, month, day
        )

        datePickerDialog.datePicker.calendarViewShown = false
        datePickerDialog.datePicker.spinnersShown = true
        datePickerDialog.show()
    }

    private fun checkInputsAndEnableButton(nicknameEditText: EditText, birthEditText: EditText, completeButton: Button) {
        val nickname = nicknameEditText.text.toString().trim()
        val birth = birthEditText.text.toString().trim()

        if (nickname.isNotEmpty() && birth.isNotEmpty()) {
            completeButton.setBackgroundColor(resources.getColor(R.color.Primary_Green_1))
        } else {
            completeButton.setBackgroundColor(resources.getColor(R.color.Gray3))
        }
    }

    private fun signup(username: String, password: String, passwordConfirm: String, name: String, nickname: String, birthDate: String) {
        lifecycleScope.launch {
            try {
                val response = if (selectedImageUri != null) {
                    // 이미지 선택됨 - multipart 전송
                    val inputStream = requireContext().contentResolver.openInputStream(selectedImageUri!!)
                    val imageBytes = inputStream?.readBytes()

                    val requestFile = imageBytes?.let {
                        RequestBody.create("image/*".toMediaTypeOrNull(), it)
                    }

                    val imagePart = requestFile?.let {
                        MultipartBody.Part.createFormData("profileImage", "profile.jpg", it)
                    }

                    authApiService.signupWithImage(
                        username = username,
                        password = password,
                        passwordConfirm = passwordConfirm,
                        name = name,
                        nickname = nickname,
                        birthDate = birthDate,
                        profileImage = imagePart!!
                    )
                } else {
                    // 이미지 선택 안 됨 - 기본 이미지 처리
                    authApiService.signup(username, password, passwordConfirm, name, nickname, birthDate)
                }

                if (response.isSuccessful) {
                    Log.d("Signup", "회원가입 성공!")
                    Toast.makeText(requireContext(), "회원가입에 성공하셨습니다. \n 로그인을 진행해주세요!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                    activity?.finish()
                } else {
                    Log.e("Signup", "회원가입 실패: ${response.code()} - ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("Signup", "서버 연결 실패: ${e.message}")
            }
        }
    }
}
