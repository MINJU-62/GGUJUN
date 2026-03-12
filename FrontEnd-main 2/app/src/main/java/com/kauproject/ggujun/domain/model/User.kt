package com.kauproject.ggujun.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_table")
data class User(
    @PrimaryKey(autoGenerate = true) // DB가 자동 생성하는 id
    val id: Int = 0,

    val nickname: String,

    val profileImage: String?,

    val providerId: String,

    val lastLoginTimestamp: Long = System.currentTimeMillis()
)

