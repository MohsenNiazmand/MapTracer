package com.example.eaglemap.domain.repository

import com.example.eaglemap.data.model.CommonResponse
import com.example.eaglemap.data.model.UploadProfileResponse
import com.example.eaglemap.data.model.User
import com.example.eaglemap.data.model.UserState
import com.example.eaglemap.util.ResultBody
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody

interface UserRepository {
    suspend fun fetchUser() : ResultBody<User>?
    suspend fun fetchUserState(): ResultBody<UserState>?
    suspend fun uploadUserProfile(id:Int, profile: MultipartBody.Part): ResultBody<UploadProfileResponse>?
    suspend fun deleteUserProfile(): ResultBody<CommonResponse>?
    suspend fun insertUser(user: User)
    suspend fun updateUser(user: User)
    suspend fun deleteUser(user: User)
    suspend fun getUser(): Flow<User>?
}