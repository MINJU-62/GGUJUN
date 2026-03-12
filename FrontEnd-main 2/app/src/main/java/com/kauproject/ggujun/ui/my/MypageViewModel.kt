package com.kauproject.ggujun.ui.my

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kauproject.ggujun.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.kauproject.ggujun.data.response.LatestDiagnosis
import com.kauproject.ggujun.data.response.Subscription
import com.kauproject.ggujun.data.service.AuthApiService
import com.kauproject.ggujun.data.service.UserApiService

@HiltViewModel
class MypageViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authApiService: AuthApiService
) : ViewModel() {

    private val _userNickname = MutableLiveData<String>("---")
    val userNickname: LiveData<String> get() = _userNickname

    private val _profileImage = MutableLiveData<String>("")
    val profileImage: LiveData<String> get() = _profileImage

    private val _latestDiagnosis = MutableLiveData<LatestDiagnosis?>()
    val latestDiagnosis: LiveData<LatestDiagnosis?> get() = _latestDiagnosis

    private val _subscription = MutableLiveData<Subscription?>()
    val subscription: LiveData<Subscription?> get() = _subscription

    fun loadUserData(providerId: String) {
        viewModelScope.launch {
            val localUser = userRepository.getUserByProviderId(providerId)
            localUser?.let {
                _userNickname.postValue(it.nickname ?: "---")
                _profileImage.postValue(it.profileImage ?: "")
            }
        }
    }

    fun fetchSub() {
        viewModelScope.launch {
            try {
                val response = authApiService.getMypage()
                if (response.isSuccessful) {
                    val data = response.body()?.data
                    _subscription.postValue(data?.subscription)
                } else {
                    Log.e("MypageViewModel", "Failed to get mypage data: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("MypageViewModel", "Exception in fetchLatestDiagnosis", e)
            }
        }
    }

    fun fetchLatestDiagnosis() {
        viewModelScope.launch {
            try {
                val response = authApiService.getMypage()
                if (response.isSuccessful) {
                    val data = response.body()?.data
                    _latestDiagnosis.postValue(data?.latestDiagnosis)
                    Log.d("MypageViewModel", "LatestDiagnosis: ${data?.latestDiagnosis}")
                } else {
                    Log.e("MypageViewModel", "Failed to get mypage data: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("MypageViewModel", "Exception in fetchLatestDiagnosis", e)
            }
        }
    }
}
