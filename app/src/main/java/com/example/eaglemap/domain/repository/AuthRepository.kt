package com.example.eaglemap.domain.repository

import com.example.eaglemap.data.model.CommonResponse
import com.example.eaglemap.data.model.ConfirmationCodeResponse
import com.example.eaglemap.data.model.ForgotPasswordResponse
import com.example.eaglemap.data.model.LoginResponse
import com.example.eaglemap.data.model.ResetPasswordResponse
import com.example.eaglemap.data.model.SignUpResponse
import com.example.eaglemap.util.ResultBody


interface AuthRepository {
    suspend fun login(identifier: String, password: String): ResultBody<LoginResponse>
    suspend fun logout(): ResultBody<CommonResponse>
    suspend fun sendConfirmationCode(email: String): ResultBody<ConfirmationCodeResponse>
    suspend fun signUp(email: String, password: String, username: String, code: String): ResultBody<SignUpResponse>
    suspend fun resetPassword(token: String, password: String): ResultBody<ResetPasswordResponse>
    suspend fun forgotPassword(email: String): ResultBody<ForgotPasswordResponse>
    suspend fun getToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun removeTokens()
    suspend fun deleteAccount(): ResultBody<CommonResponse>
}
