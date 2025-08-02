package com.mohsen.niazmand.maptracer.domain.usecase

import com.mohsen.niazmand.maptracer.data.model.AppVersion
import com.mohsen.niazmand.maptracer.data.model.CommonResponse
import com.mohsen.niazmand.maptracer.data.model.ConfirmationCodeResponse
import com.mohsen.niazmand.maptracer.data.model.ForgotPasswordResponse
import com.mohsen.niazmand.maptracer.data.model.LoginResponse
import com.mohsen.niazmand.maptracer.data.model.ResetPasswordResponse
import com.mohsen.niazmand.maptracer.domain.repository.AuthRepository
import com.mohsen.niazmand.maptracer.util.ResultBody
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
    suspend operator fun invoke(email: String, password: String, name: String,code:String): ResultBody<LoginResponse> {
        return repository.signUp(email, password, name,code)
    }
}

class ResetPasswordUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String,confirmationCode: String, password: String): ResultBody<ResetPasswordResponse> {
        return repository.resetPassword(email,confirmationCode, password)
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

class CheckVersionUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(): ResultBody<AppVersion> {
        return repository.checkVersion()
    }
}
