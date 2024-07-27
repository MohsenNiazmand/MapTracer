package com.example.eaglemap.data.model

data class LoginRequest(val identifier: String, val password: String)
data class LoginResponse(val accessToken: String,val refreshToken: String)

data class ConfirmationCodeRequest(val email: String)
data class ConfirmationCodeResponse(val message: String)

data class SignUpRequest(val email: String, val password: String, val username: String, val code: String)
data class SignUpResponse(val message: String)

data class ResetPasswordRequest(val password: String)
data class ResetPasswordResponse(val message: String)

data class ForgotPasswordRequest(val email: String)
data class ForgotPasswordResponse(val message: String)

data class User(val id: Int, val username: String, val email: String,val profilePicture: String)
