package com.mnz.maptracer.domain.repository

import com.mnz.maptracer.data.model.CommonResponse
import com.mnz.maptracer.data.model.UploadProfileResponse
import com.mnz.maptracer.data.model.User
import com.mnz.maptracer.util.ResultBody
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody

interface UserRepository {
    suspend fun fetchUser() : ResultBody<User>?
    suspend fun uploadUserProfile(id:Int, profile: MultipartBody.Part): ResultBody<UploadProfileResponse>?
    suspend fun deleteUserProfile(): ResultBody<CommonResponse>?
    suspend fun insertUser(user: User)
    suspend fun updateUser(user: User)
    suspend fun deleteUser(userId: Int)
    suspend fun getUser(): Flow<User?>?
}