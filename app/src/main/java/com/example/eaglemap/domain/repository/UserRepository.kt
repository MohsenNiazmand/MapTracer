package com.example.eaglemap.domain.repository

import com.example.eaglemap.data.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun insertUser(user: User)
    suspend fun updateUser(user: User)
    suspend fun deleteUser(user: User)
    suspend fun getUser(): Flow<User?>
}