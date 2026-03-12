package com.kauproject.ggujun.data.repository

import com.kauproject.ggujun.data.response.GetDiaryResponse
import com.kauproject.ggujun.data.service.DiaryApiService
import javax.inject.Inject

class DiaryRepository @Inject constructor(
    private val diaryApi: DiaryApiService
) {
    suspend fun getDiaryByDate(date: String): GetDiaryResponse? {
        val response = diaryApi.getDiary(date)
        return if (response.isSuccessful) {
            response.body()
        } else {
            null
        }
    }
}
