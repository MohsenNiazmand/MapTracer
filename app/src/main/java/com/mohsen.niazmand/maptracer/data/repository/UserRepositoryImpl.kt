package com.mohsen.niazmand.maptracer.data.repository

import com.mohsen.niazmand.maptracer.data.dao.UserDao
import com.mohsen.niazmand.maptracer.data.model.CommonResponse
import com.mohsen.niazmand.maptracer.data.model.UploadProfileResponse
import com.mohsen.niazmand.maptracer.data.model.User
import com.mohsen.niazmand.maptracer.data.remote.ApiService
import com.mohsen.niazmand.maptracer.domain.repository.UserRepository
import com.mohsen.niazmand.maptracer.util.ErrorHandler
import com.mohsen.niazmand.maptracer.util.ResultBody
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

    override suspend fun deleteUser(userId: Int) {
        try {
            userDao.delete(userId)
        }catch (e:Throwable){
            // Log error silently in production
        }
    }

    override suspend fun getUser(): Flow<User?>? {
        return userDao.getUser()
    }
}