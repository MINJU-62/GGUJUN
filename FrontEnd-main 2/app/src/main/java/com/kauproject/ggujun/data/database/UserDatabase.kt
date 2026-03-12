package com.kauproject.ggujun.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kauproject.ggujun.data.dao.UserDao
import com.kauproject.ggujun.domain.model.User

@Database(entities = [User::class], version = 1, exportSchema = false)
abstract class UserDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
