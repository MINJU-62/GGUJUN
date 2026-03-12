package com.kauproject.ggujun.ui

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kauproject.ggujun.data.repository.UserRepository
import com.kauproject.ggujun.data.service.StudyApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.text.SimpleDateFormat
import java.util.*

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val apiService: StudyApiService,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userNickname = MutableLiveData<String>("---")
    val userNickname: LiveData<String> get() = _userNickname

    private val _isLoading = MutableLiveData<Boolean>(true)
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _calendarData = MutableLiveData<String>()
    val calendarData: LiveData<String> get() = _calendarData

    fun loadUserNickname(providerId: String) {
        Log.d("HomeViewModel", "loadUserNickname called with providerId=$providerId")
        viewModelScope.launch {
            val user = userRepository.getUserByProviderId(providerId)
            Log.d("HomeViewModel", "User from DB: $user")
            _userNickname.value = user?.nickname ?: ""
        }
    }

    fun fetchAndSaveUserInfo() {
        Log.d("HomeViewModel", "fetchAndSaveUserInfo called")
        viewModelScope.launch {
            try {
                val result = userRepository.fetchAndSaveUserInfo()
                Log.d("HomeViewModel", "fetchAndSaveUserInfo result: $result")
            } catch (e: Exception) {
                Log.e("HomeViewModel", "fetchAndSaveUserInfo error", e)
            }
        }
    }



    fun fetchCalendar(year: Int, month: Int, day: Int) {
        viewModelScope.launch {
            try {
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val calendar = Calendar.getInstance()
                calendar.set(year, month - 1, day)
                val dateString = dateFormat.format(calendar.time)

                Log.d("HomeViewModel", "Fetching calendar for: $dateString")

                val response = apiService.getCalendar(dateString)
                if (response.isSuccessful && response.body() != null) {
                    val progressResponse = response.body()!!
                    val calendarString = progressResponse.data // 직접 String 접근
                    _calendarData.postValue(calendarString)
                    Log.d("HomeViewModel", "Calendar data received: $calendarString")
                } else {
                    Log.e("HomeViewModel", "Failed to fetch calendar: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error fetching calendar", e)
            }
        }
    }
}