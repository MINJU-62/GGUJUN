package com.kauproject.ggujun.data.service

import com.kauproject.ggujun.data.response.DictionaryResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface StdictAPIService{
    @GET("api/search.do")
    suspend fun searchDictionary(
        @Query("key") key: String,                   // 인증 키 (필수)
        @Query("q") query: String,                   // 검색어 (필수)
        @Query("req_type") reqType: String = "json", // 요청 타입
        @Query("start") start: Int = 1,              // 검색 시작 번호 (기본값: 1)
        @Query("num") num: Int = 10,                 // 결과 출력 건수 (기본값: 10)
        @Query("advanced") advanced: String = "n"    // 자세히 찾기 여부 (기본값: n)
    ):Response<DictionaryResponse>
}
