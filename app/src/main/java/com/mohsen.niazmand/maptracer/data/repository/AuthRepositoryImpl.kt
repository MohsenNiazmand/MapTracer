package com.mohsen.niazmand.maptracer.data.repository

import com.mohsen.niazmand.maptracer.data.dao.UserDao
import com.mohsen.niazmand.maptracer.data.model.CommonResponse
import com.mohsen.niazmand.maptracer.data.model.ConfirmationCodeRequest
import com.mohsen.niazmand.maptracer.data.model.ConfirmationCodeResponse
import com.mohsen.niazmand.maptracer.data.model.ForgotPasswordRequest
import com.mohsen.niazmand.maptracer.data.model.ForgotPasswordResponse
import com.mohsen.niazmand.maptracer.data.model.LoginResponse
import com.mohsen.niazmand.maptracer.data.model.AppVersion
import com.mohsen.niazmand.maptracer.data.model.ResetPasswordRequest
import com.mohsen.niazmand.maptracer.data.model.ResetPasswordResponse
import com.mohsen.niazmand.maptracer.data.model.SignInRequest
import com.mohsen.niazmand.maptracer.data.model.SignUpRequest
import com.mohsen.niazmand.maptracer.data.model.User
import com.mohsen.niazmand.maptracer.data.remote.ApiService
import com.mohsen.niazmand.maptracer.domain.repository.AuthRepository
import com.mohsen.niazmand.maptracer.util.ErrorHandler
import com.mohsen.niazmand.maptracer.util.ResultBody
import com.mohsen.niazmand.maptracer.util.SecureStorage
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val secureStorage: SecureStorage,
    private val userDao: UserDao

) : AuthRepository {
    override suspend fun insertUser(user: User) {
        userDao.insert(user)
    }

    private fun saveToken(token: String, refreshToken: String) {
        secureStorage.saveToken(token)
        secureStorage.saveRefreshToken(refreshToken)
    }

    override suspend fun getToken(): String? {
        return secureStorage.getToken()
    }

    override suspend fun getRefreshToken(): String? {
        return secureStorage.getRefreshToken()
    }

    override suspend fun removeTokens() {
        return secureStorage.removeTokens()
    }

    override suspend fun deleteAccount(): ResultBody<CommonResponse> {
        return try {
            val response = apiService.deleteAccount()
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun signUp(
        email: String,
        password: String,
        username: String,
        code: String
    ): ResultBody<LoginResponse> {
        return try {
            val response = apiService.signUp(SignUpRequest(email, password, username, code))
            response.body()?.let {
                saveToken(it.accessToken, response.body()!!.refreshToken)
                insertUser(it.user)
            }

            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun login(identifier: String, password: String): ResultBody<LoginResponse> {
        return try {
            val response = apiService.login(SignInRequest(identifier, password))
            if (response.body()?.user?.role != "admin") {
                response.body()?.let {
                    saveToken(it.accessToken, response.body()!!.refreshToken)
                    insertUser(it.user)
                }
            }
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun logout(): ResultBody<CommonResponse> {
        return try {
            val response = apiService.logout()
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun sendConfirmationCode(email: String): ResultBody<ConfirmationCodeResponse> {
        return try {
            val response = apiService.sendConfirmationCode(ConfirmationCodeRequest(email))
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun resetPassword(
        email: String,
        confirmationCode: String,
        password: String,
    ): ResultBody<ResetPasswordResponse> {
        return try {
            val response =
                apiService.resetPassword(ResetPasswordRequest(email, confirmationCode, password))
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun forgotPassword(email: String): ResultBody<ForgotPasswordResponse> {
        return try {
            val response = apiService.forgotPassword(ForgotPasswordRequest(email))
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun checkVersion(): ResultBody<AppVersion> {
        return try {
            val response = apiService.checkVersion()
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }
}