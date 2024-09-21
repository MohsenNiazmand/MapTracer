package com.example.eaglemap.domain.usecase

import com.example.eaglemap.data.model.CommonResponse
import com.example.eaglemap.data.model.ConfirmationCodeResponse
import com.example.eaglemap.data.model.ForgotPasswordResponse
import com.example.eaglemap.data.model.LoginResponse
import com.example.eaglemap.data.model.ResetPasswordResponse
import com.example.eaglemap.data.model.SignUpResponse
import com.example.eaglemap.domain.repository.AuthRepository
import com.example.eaglemap.util.ResultBody
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): ResultBody<LoginResponse> {
        return repository.login(email, password)
    }
}

class LogoutUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(): ResultBody<CommonResponse> {
        return repository.logout()
    }
}

class SendConfirmationCodeUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): ResultBody<ConfirmationCodeResponse> {
        return repository.sendConfirmationCode(email)
    }
}

class SignUpUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String, name: String,code:String): ResultBody<SignUpResponse> {
        return repository.signUp(email, password, name,code)
    }
}

class ResetPasswordUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(token: String, password: String): ResultBody<ResetPasswordResponse> {
        return repository.resetPassword(token, password)
    }
}

class ForgotPasswordUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): ResultBody<ForgotPasswordResponse> {
        return repository.forgotPassword(email)
    }
}

class GetTokenUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(): String? {
        return repository.getToken()
    }
}

class GetRefreshTokenUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(): String? {
        return repository.getRefreshToken()
    }
}

class RemoveTokensUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke() {
        return repository.removeTokens()
    }
}

class DeleteAccountUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(): ResultBody<CommonResponse> {
        return repository.deleteAccount()
    }
}
