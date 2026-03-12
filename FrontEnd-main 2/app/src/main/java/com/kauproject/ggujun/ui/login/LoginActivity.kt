package com.kauproject.ggujun.ui.login

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.kakao.sdk.user.UserApiClient
import com.kauproject.ggujun.R
import com.kauproject.ggujun.data.repository.UserRepository
import com.kauproject.ggujun.data.request.PostKakaoRequest
import com.kauproject.ggujun.databinding.ActivityLoginBinding
import com.kauproject.ggujun.ui.diagnosis.DiagnosisActivity
import com.kauproject.ggujun.ui.signup.SignupActivity
import com.kauproject.ggujun.utils.BaseActivity
import com.kauproject.ggujun.utils.MainActivity
import com.kauproject.ggujun.data.service.AuthApiService
import com.kauproject.ggujun.domain.model.User
import com.kauproject.ggujun.utils.TokenManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : BaseActivity<ActivityLoginBinding>(R.layout.activity_login) {

    private var isPasswordVisible = false

    @Inject
    lateinit var authApiService: AuthApiService

    @Inject
    lateinit var userRepository: UserRepository

    @Inject
    lateinit var tokenManager: TokenManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding.etId.addTextChangedListener(loginTextWatcher)
        binding.etPassword.addTextChangedListener(loginTextWatcher)
        binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()

        // 회원가입 버튼 클릭
        binding.tvSignup.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }

        // 로그인 버튼 클릭
        binding.btnLogin.setOnClickListener {
            if (binding.btnLogin.isEnabled) {
                performLogin()
            }
        }

        // 비밀번호 보기/숨기기
        binding.ivPasswordVisibility.setOnClickListener {
            togglePasswordVisibility()
        }

        // 초기 버튼 상태
        binding.btnLogin.isEnabled = false
        binding.btnLogin.setBackgroundColor(ContextCompat.getColor(this, R.color.Gray3))

        binding.ibtnKakaoLogin.setOnClickListener {
            loginWithKakaoAccount()
        }
    }

    private fun performLogin() {
        val username = binding.etId.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        lifecycleScope.launch {
            try {
                Log.d("LoginActivity", "로그인 시도: username=$username")
                val response = authApiService.login(username, password)
                Log.d("LoginActivity", "로그인 응답: 성공=${response.isSuccessful}, 코드=${response.code()}")

                if (response.isSuccessful) {
                    val body = response.body()
                    Log.d("LoginActivity", "응답 body: $body")

                    if (body != null && body.success && body.data != null) {
                        tokenManager.saveAccessToken(body.data.accessToken)
                        tokenManager.saveRefreshToken(body.data.refreshToken)

                        Log.d("LoginActivity", "토큰 저장 완료, 사용자 정보 DB 저장 시도")
                        val userInfoSaved = userRepository.fetchAndSaveUserInfo()
                        Log.d("LoginActivity", "fetchAndSaveUserInfo 결과: $userInfoSaved")

                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Log.d("LoginActivity", "로그인 실패 메시지: ${body?.message ?: "알 수 없는 오류"}")
                        Toast.makeText(this@LoginActivity, body?.message ?: "로그인 실패", Toast.LENGTH_SHORT).show()
                    }

                } else {
                    Log.e("LoginActivity", "서버 오류 코드: ${response.code()}")
                    Toast.makeText(this@LoginActivity, "서버 오류: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("LoginActivity", "네트워크 오류: ${e.message}", e)
            }
        }
    }


    private val loginTextWatcher = object : TextWatcher {
        override fun afterTextChanged(s: Editable?) {
            checkFieldsAndEnableLogin()
        }
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
    }

    private fun checkFieldsAndEnableLogin() {
        val email = binding.etId.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (email.isNotEmpty() && password.isNotEmpty()) {
            binding.btnLogin.apply {
                setBackgroundColor(ContextCompat.getColor(context, R.color.Primary_Green_1))
                isEnabled = true
            }
        } else {
            binding.btnLogin.apply {
                setBackgroundColor(ContextCompat.getColor(context, R.color.Gray3))
                isEnabled = false
            }
        }
    }

    private fun togglePasswordVisibility() {
        if (isPasswordVisible) {
            binding.etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
            binding.ivPasswordVisibility.setImageResource(R.drawable.ic_eye_close)
        } else {
            binding.etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            binding.ivPasswordVisibility.setImageResource(R.drawable.ic_eye_open)
        }
        isPasswordVisible = !isPasswordVisible
        binding.etPassword.text?.let { binding.etPassword.setSelection(it.length) }
    }

    private fun loginWithKakaoAccount() {
        Log.d("KakaoLogin", "🚀 loginWithKakaoAccount() 시작")

        UserApiClient.instance.loginWithKakaoAccount(this) { token, error ->
            if (error == null && token != null) {
                Log.d("KakaoLogin", "카카오 로그인 성공, Access Token: ${token.accessToken}")

                exchangeKakaoTokenForJwt(token.accessToken)

                UserApiClient.instance.me { user, error ->
                    if (error != null) {
                        Log.e("KakaoLogin", "유저 정보 요청 실패: ${error.message}")
                    } else {
                        user?.let {
                            val nickname = it.kakaoAccount?.profile?.nickname ?: "---"
                            val profileImage = it.kakaoAccount?.profile?.thumbnailImageUrl ?: "기본 이미지 URL"
                            val providerId = it.id.toString()

                            Log.d("KakaoLogin", "유저 정보: nickname=$nickname, providerId=$providerId")

                            lifecycleScope.launch {
                                saveUserToLocalDatabase(nickname, profileImage, providerId)
                                Log.d("KakaoLogin", "사용자 저장 후 Main으로 이동")
                                moveToMain(providerId)
                            }
                        }
                    }
                }

            } else {
                Log.e("KakaoLogin", "로그인 실패: ${error?.message}")
            }
        }
    }

    private fun exchangeKakaoTokenForJwt(kakaoAccessToken: String) {
        lifecycleScope.launch {
            Log.d("Auth", "JWT 토큰 요청 시작")
            val requestBody = PostKakaoRequest(kakaoAccessToken)

            val response = authApiService.postKakao(requestBody)
            Log.d("Auth", "JWT 토큰 요청 응답: 성공=${response.isSuccessful}, 코드=${response.code()}")

            if (response.isSuccessful) {
                val body = response.body()
                val jwtAccessToken = body?.data?.accessToken ?: ""
                val jwtRefreshToken = body?.data?.refreshToken ?: ""

                if (jwtAccessToken.isNotEmpty()) {
                    tokenManager.saveAccessToken(jwtAccessToken)
                    tokenManager.saveRefreshToken(jwtRefreshToken)
                    Log.d("Auth", "JWT 토큰 저장 완료: accessToken=$jwtAccessToken")

                    val userInfoSaved = userRepository.fetchAndSaveUserInfo()
                    Log.d("Auth", "유저 정보 저장 완료 여부: $userInfoSaved")
                } else {
                    Log.e("Auth", "JWT 토큰이 응답에 없음")
                }
            } else {
                Log.e("Auth", "JWT 토큰 요청 실패: 코드 ${response.code()}")
            }
        }
    }


    private fun saveUserToLocalDatabase(nickname: String, profileImage: String, providerId: String) {
        lifecycleScope.launch {
            Log.d("LoginActivity", "로컬 DB에 사용자 저장 시도: nickname=$nickname, providerId=$providerId")
            val user = User(nickname = nickname, profileImage = profileImage, providerId = providerId)
            userRepository.insertUser(user)
            Log.d("LoginActivity", "로컬 DB에 사용자 저장 완료")
        }
    }

    private fun moveToMain(providerId: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("providerId", providerId)
        }
        startActivity(intent)
        finish()
    }

    override fun setLayout() {}
}
