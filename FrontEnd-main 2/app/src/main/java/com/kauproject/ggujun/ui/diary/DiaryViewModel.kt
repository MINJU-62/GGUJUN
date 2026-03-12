package com.kauproject.ggujun.ui.diary

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kauproject.ggujun.data.repository.DiaryRepository
import com.kauproject.ggujun.data.response.GetDiaryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiaryViewModel @Inject constructor(
    private val diaryRepository: DiaryRepository
) : ViewModel() {

    private val _diary = MutableLiveData<GetDiaryResponse?>()
    val diary: LiveData<GetDiaryResponse?> = _diary

    fun fetchDiary(date: String) {
        viewModelScope.launch {
            try {
                val response = diaryRepository.getDiaryByDate(date)
                _diary.value = response
            } catch (e: Exception) {
                _diary.value = null
            }
        }
    }
}
