package com.kauproject.ggujun.data.module

import com.google.gson.GsonBuilder
import com.kauproject.ggujun.data.service.AuthApiService
import com.kauproject.ggujun.data.service.ChatbotApiService
import com.kauproject.ggujun.data.service.CommunityApiService
import com.kauproject.ggujun.data.service.DiagnosisApiService
import com.kauproject.ggujun.data.service.DiaryApiService
import com.kauproject.ggujun.data.service.StdictAPIService
import com.kauproject.ggujun.data.service.StudyApiService
import com.kauproject.ggujun.data.service.UserApiService
import com.kauproject.ggujun.utils.AccessTokenInterceptor
import com.kauproject.ggujun.utils.TokenManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    private const val BASE_URL = "http://greensnail-dev.eba-yjar5ija.ap-northeast-2.elasticbeanstalk.com/"
    private const val STD_URL = "https://stdict.korean.go.kr/"

    @Singleton
    @Provides
    fun provideAccessTokenInterceptor(tokenManager: TokenManager): AccessTokenInterceptor {
        return AccessTokenInterceptor(tokenManager)
    }

    @Singleton
    @Provides
    fun provideOkHttpClient(
        accessTokenInterceptor: AccessTokenInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(accessTokenInterceptor)
            .connectTimeout(40, TimeUnit.SECONDS)
            .readTimeout(40, TimeUnit.SECONDS)
            .writeTimeout(40, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @Named("baseRetrofit")  // Naming the Retrofit instance for general use
    fun provideBaseRetrofit(
        okHttpClient: OkHttpClient
    ): Retrofit {
        val gson = GsonBuilder()
            .setLenient()
            .create()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    @Named("stdictRetrofit")  // Naming the Retrofit instance for the dictionary API
    fun provideStdictRetrofit(
        okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(STD_URL)  // Using the stdict API base URL
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApi(
        @Named("baseRetrofit") retrofit: Retrofit
    ): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideDiagnosisApi(
        @Named("baseRetrofit") retrofit: Retrofit
    ): DiagnosisApiService {
        return retrofit.create(DiagnosisApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideDiaryApi(
        @Named("baseRetrofit") retrofit: Retrofit
    ): DiaryApiService {
        return retrofit.create(DiaryApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideStudyApi(
        @Named("baseRetrofit") retrofit: Retrofit
    ): StudyApiService {
        return retrofit.create(StudyApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUserApi(
        @Named("baseRetrofit") retrofit: Retrofit
    ): UserApiService {
        return retrofit.create(UserApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideCommunityApi(
        @Named("baseRetrofit") retrofit: Retrofit
    ): CommunityApiService {
        return retrofit.create(CommunityApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideStdictApi(
        @Named("stdictRetrofit") retrofit: Retrofit
    ): StdictAPIService {
        return retrofit.create(StdictAPIService::class.java)
    }

    @Provides
    @Singleton
    fun provideChatbotyApi(
        @Named("baseRetrofit") retrofit: Retrofit
    ): ChatbotApiService {
        return retrofit.create(ChatbotApiService::class.java)
    }

}
