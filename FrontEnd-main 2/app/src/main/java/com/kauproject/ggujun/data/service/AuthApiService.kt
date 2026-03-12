package com.kauproject.ggujun.data.service

import com.kauproject.ggujun.data.request.PostKakaoRequest
import com.kauproject.ggujun.data.request.PostSignupImageRequest
import com.kauproject.ggujun.data.response.DeleteSocialResponse
import com.kauproject.ggujun.data.response.GetMypageResponse
import com.kauproject.ggujun.data.response.PostKakaoResponse
import com.kauproject.ggujun.data.response.PostLoginResponse
import com.kauproject.ggujun.data.response.PostSignupResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface AuthApiService {
    @POST("api/auth/login")
    suspend fun login(
        @Query("username") username: String,
        @Query("password") password: String
    ): Response<PostLoginResponse>

    @POST("api/auth/register")
    suspend fun signup(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("passwordConfirm") passwordConfirm: String,
        @Query("name") name: String,
        @Query("nickname") nickname: String,
        @Query("birthDate") birthDate: String
    ): Response<PostSignupResponse>

    @Multipart
    @POST("api/auth/register-with-image")
    suspend fun signupWithImage(
        @Query("username") username: String,
        @Query("password") password: String,
        @Query("passwordConfirm") passwordConfirm: String,
        @Query("name") name: String,
        @Query("nickname") nickname: String,
        @Query("birthDate") birthDate: String,
        @Part profileImage: MultipartBody.Part
    ): Response<PostSignupResponse>

    @POST("auth/kakao")
    suspend fun postKakao(
        @Body postKakaoRequest: PostKakaoRequest
    ): Response<PostKakaoResponse>

    @GET("api/mypage")
    suspend fun getMypage(
    ): Response<GetMypageResponse>

    @DELETE("api/auth/withdraw/social")
    suspend fun deleteSocial(
    ): Response<DeleteSocialResponse>

    @DELETE("api/auth/withdraw")
    suspend fun deleteLocal(
        @Query("password") password: String
    ): Response<DeleteSocialResponse>

}
