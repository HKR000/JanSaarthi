package com.example.data.repository

import com.example.data.local.User
import com.example.data.local.UserDao
import kotlinx.coroutines.flow.Flow

class UserRepository(private val userDao: UserDao) {
    val user: Flow<User?> = userDao.getUser()

    suspend fun saveUser(user: User) {
        userDao.insertUser(user)
    }
}
