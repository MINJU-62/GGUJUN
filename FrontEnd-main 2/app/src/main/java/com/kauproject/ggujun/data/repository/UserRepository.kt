package com.kauproject.ggujun.data.repository

import android.util.Log
import com.kauproject.ggujun.data.dao.UserDao
import com.kauproject.ggujun.data.service.AuthApiService
import com.kauproject.ggujun.data.service.UserApiService
import com.kauproject.ggujun.domain.model.User
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val authApiService: AuthApiService
) {

    suspend fun fetchAndSaveUserInfo(): Boolean {
        Log.d("UserRepository", "fetchAndSaveUserInfo() 호출됨")
        val response = authApiService.getMypage()
        Log.d("UserRepository", "authApiService.getMypage() 호출 완료")
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null && body.success) {
                val userData = body.data
                val user = User(
                    nickname = userData.nickname,
                    profileImage = userData.profileImage,
                    providerId = userData.providerId,
                    lastLoginTimestamp = System.currentTimeMillis()
                )

                Log.d("UserRepository", "Room에 저장할 유저: $user")
                userDao.insertUser(user)
                Log.d("UserRepository", "응답 성공: ${response.body()}")

                return true
            } else {
                throw Exception("API 응답 실패 또는 body null")
                Log.e("UserRepository", "응답 실패: ${response.code()}")
            }
        } else {
            throw Exception("API 호출 실패: ${response.code()}")
        }
    }


    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun getUserByProviderId(providerId: String): User? {
        return userDao.getUserByProviderId(providerId)
    }

    suspend fun getLastLoggedInUser(): User? {
        return userDao.getLastUser()  // suspend 함수
    }

    suspend fun deleteUserByProviderId(providerId: String) {
        userDao.deleteUserByProviderId(providerId)
    }
}
