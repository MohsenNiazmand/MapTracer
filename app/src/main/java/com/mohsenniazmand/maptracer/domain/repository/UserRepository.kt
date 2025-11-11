package com.mohsenniazmand.maptracer.domain.repository

import com.mohsenniazmand.maptracer.data.model.CommonResponse
import com.mohsenniazmand.maptracer.data.model.UploadProfileImageResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.util.ResultBody
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody

interface UserRepository {
    suspend fun fetchUser() : ResultBody<User>?
    suspend fun uploadUserProfile(id:Int, profile: MultipartBody.Part): ResultBody<UploadProfileImageResponse>?
    suspend fun deleteUserProfile(): ResultBody<CommonResponse>?
    suspend fun insertUser(user: User)
    suspend fun updateUser(user: User)
    suspend fun deleteUser(userId: Int)
    suspend fun getUser(): Flow<User?>?
}