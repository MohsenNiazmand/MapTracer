package com.mohsen.niazmand.maptracer.data.model

data class SignInRequest(val identifier: String, val password: String)
data class LoginResponse(val accessToken: String,val refreshToken: String,val user: User)

data class ConfirmationCodeRequest(val email: String)
data class ConfirmationCodeResponse(val message: String)

data class SignUpRequest(val email: String, val password: String, val username: String, val code: String)
//data class SignUpResponse(val message: String)

data class ResetPasswordRequest(val email: String,val code: String,val newPassword: String,)
data class ResetPasswordResponse(val message: String)

data class ForgotPasswordRequest(val email: String)
data class ForgotPasswordResponse(val message: String)

