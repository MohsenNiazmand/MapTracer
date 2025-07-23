package com.mnz.maptracer.domain.repository

import com.mnz.maptracer.data.model.AppVersion
import com.mnz.maptracer.data.model.CommonResponse
import com.mnz.maptracer.data.model.ConfirmationCodeResponse
import com.mnz.maptracer.data.model.ForgotPasswordResponse
import com.mnz.maptracer.data.model.LoginResponse
import com.mnz.maptracer.data.model.ResetPasswordResponse
import com.mnz.maptracer.data.model.User
import com.mnz.maptracer.util.ResultBody


interface AuthRepository {
    suspend fun login(identifier: String, password: String): ResultBody<LoginResponse>
    suspend fun logout(): ResultBody<CommonResponse>
    suspend fun sendConfirmationCode(email: String): ResultBody<ConfirmationCodeResponse>
    suspend fun signUp(
        email: String,
        password: String,
        username: String,
        code: String
    ): ResultBody<LoginResponse>

    suspend fun resetPassword(
        email: String,
        confirmationCode: String,
        password: String,
    ): ResultBody<ResetPasswordResponse>

    suspend fun forgotPassword(email: String): ResultBody<ForgotPasswordResponse>
    suspend fun getToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun removeTokens()
    suspend fun deleteAccount(): ResultBody<CommonResponse>
    suspend fun insertUser(user: User)
    suspend fun checkVersion(): ResultBody<AppVersion>
}
