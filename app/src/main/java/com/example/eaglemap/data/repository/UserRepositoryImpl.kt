package com.example.eaglemap.data.repository

import com.example.eaglemap.data.dao.UserDao
import com.example.eaglemap.data.model.CommonResponse
import com.example.eaglemap.data.model.UploadProfileResponse
import com.example.eaglemap.data.model.User
import com.example.eaglemap.data.model.UserState
import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.domain.repository.UserRepository
import com.example.eaglemap.util.ErrorHandler
import com.example.eaglemap.util.ResultBody
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val userDao: UserDao

) : UserRepository {
    override suspend fun fetchUser(): ResultBody<User>? {
        return try {
            val response = apiService.getProfile()
            if (response.isSuccessful && response.body() != null) {
                insertUser(response.body()!!)
                ResultBody.Success(response.body()!!)
            } else {
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun fetchUserState(): ResultBody<UserState>? {
        return try {
            val response = apiService.getState()
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }


    override suspend fun uploadUserProfile(
        id: Int,
        profile: MultipartBody.Part
    ): ResultBody<UploadProfileResponse>? {
        return try {
            val response = apiService.uploadPicture(id, profile)
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun deleteUserProfile(): ResultBody<CommonResponse>? {
        return try {
            val response = apiService.deleteProfilePicture()
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun insertUser(user: User) {
        userDao.insert(user)
    }

    override suspend fun updateUser(user: User) {
        userDao.update(user)
    }

    override suspend fun deleteUser(user: User) {
        userDao.delete(user)
    }

    override suspend fun getUser(): Flow<User>? {
        return userDao.getUser()
    }
}