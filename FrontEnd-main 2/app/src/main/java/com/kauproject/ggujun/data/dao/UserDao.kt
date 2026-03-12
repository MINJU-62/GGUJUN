package com.kauproject.ggujun.data.dao

import android.util.Log
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kauproject.ggujun.domain.model.User

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM user_table WHERE providerId = :providerId")
    suspend fun getUserByProviderId(providerId: String): User?

    @Query("DELETE FROM user_table WHERE providerId = :providerId")
    suspend fun deleteUserByProviderId(providerId: String)

    @Query("SELECT * FROM user_table ORDER BY lastLoginTimestamp DESC LIMIT 1")
    suspend fun getLastUser(): User?

    @Query("DELETE FROM user_table")
    suspend fun clearAllUsers()

}
