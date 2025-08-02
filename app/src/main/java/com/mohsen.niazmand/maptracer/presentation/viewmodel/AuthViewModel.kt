package com.mohsen.niazmand.maptracer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohsen.niazmand.maptracer.data.model.AppVersion
import com.mohsen.niazmand.maptracer.data.model.CommonResponse
import com.mohsen.niazmand.maptracer.data.model.ConfirmationCodeResponse
import com.mohsen.niazmand.maptracer.data.model.ForgotPasswordResponse
import com.mohsen.niazmand.maptracer.data.model.LoginResponse
import com.mohsen.niazmand.maptracer.data.model.ResetPasswordResponse
import com.mohsen.niazmand.maptracer.domain.usecase.CheckVersionUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.DeleteAccountUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.ForgotPasswordUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.GetRefreshTokenUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.GetTokenUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.LoginUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.LogoutUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.RemoveTokensUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.ResetPasswordUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.SendConfirmationCodeUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.SignUpUseCase
import com.mohsen.niazmand.maptracer.util.ResultBody
import com.mohsen.niazmand.maptracer.util.SecureStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val sendConfirmationCodeUseCase: SendConfirmationCodeUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
    private val getToken: GetTokenUseCase,
    private val getRefreshTokenUseCase: GetRefreshTokenUseCase,
    private val removeTokensUseCase: RemoveTokensUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val checkVersionUseCase: CheckVersionUseCase,
    private val secureStorage: SecureStorage,



) : ViewModel() {

    private val _loginState = MutableStateFlow<ResultBody<LoginResponse>?>(null)
    val loginState: StateFlow<ResultBody<LoginResponse>?> get() = _loginState

    private val _logoutState = MutableStateFlow<ResultBody<CommonResponse>?>(null)
    val logoutState: StateFlow<ResultBody<CommonResponse>?> get() = _logoutState

    private val _deleteAccountState = MutableStateFlow<ResultBody<CommonResponse>?>(null)
    val deleteAccountState: StateFlow<ResultBody<CommonResponse>?> get() = _deleteAccountState


    private val _sendConfirmationCodeState =
        MutableStateFlow<ResultBody<ConfirmationCodeResponse>?>(null)
    val sendConfirmationCodeState: StateFlow<ResultBody<ConfirmationCodeResponse>?> get() = _sendConfirmationCodeState

    private val _signUpState = MutableStateFlow<ResultBody<LoginResponse>?>(null)
    val signUpState: StateFlow<ResultBody<LoginResponse>?> get() = _signUpState

    private val _forgotPasswordState = MutableStateFlow<ResultBody<ForgotPasswordResponse>?>(null)
    val forgotPasswordState: StateFlow<ResultBody<ForgotPasswordResponse>?> get() = _forgotPasswordState

    private val _resetPasswordState = MutableStateFlow<ResultBody<ResetPasswordResponse>?>(null)
    val resetPasswordState: StateFlow<ResultBody<ResetPasswordResponse>?> get() = _resetPasswordState

    private val _checkVersionState = MutableStateFlow<ResultBody<AppVersion>?>(null)
    val checkVersionState: StateFlow<ResultBody<AppVersion>?> get() = _checkVersionState

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token


    private val _resetEmail = MutableStateFlow<String?>(null)
    val resetEmail: StateFlow<String?> get() = _resetEmail

    fun setResetEmail(email: String) {
        _resetEmail.value = email
    }


    init {
        viewModelScope.launch {
            _token.value = getToken.invoke()
        }
    }


    fun login(identifier: String, password: String, adminBlockMessage: String) {
        viewModelScope.launch {
            _loginState.value = ResultBody.Loading
            val result = loginUseCase(identifier, password)

            if (result is ResultBody.Success && result.data.user.role == "admin") {
                _loginState.value = ResultBody.Error(Throwable(), adminBlockMessage, 400)
            } else {
                _loginState.value = result
                if (result is ResultBody.Success) {
                    secureStorage.saveUserId(result.data.user.id)
                    secureStorage.saveSpaceId(result.data.user.spaceId ?: -1)
                }
            }
        }
    }


    fun sendConfirmationCode(email: String) {
        viewModelScope.launch {
            _sendConfirmationCodeState.value = ResultBody.Loading
            _sendConfirmationCodeState.value = sendConfirmationCodeUseCase(email)
        }
    }

    fun signUp(email: String, password: String, name: String, code: String) {
        viewModelScope.launch {
            _signUpState.value = ResultBody.Loading
            val result = signUpUseCase(email, password, name, code)
            _signUpState.value = result
            if (result is ResultBody.Success) {
                secureStorage.saveUserId(result.data.user.id)
            }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _forgotPasswordState.value = ResultBody.Loading
            _forgotPasswordState.value = forgotPasswordUseCase(email)
        }
    }

    fun resetPassword(confirmationCode: String, password: String) {
        viewModelScope.launch {
            _resetPasswordState.value = ResultBody.Loading
            if (resetEmail.value != null) {
                _resetPasswordState.value =
                    resetPasswordUseCase((resetEmail.value ?: ""), confirmationCode, password)

            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _logoutState.value = ResultBody.Loading
            _logoutState.value = logoutUseCase()
            removeTokensUseCase.invoke()
            secureStorage.saveSpaceId(-1)
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            _deleteAccountState.value = ResultBody.Loading
            _deleteAccountState.value = deleteAccountUseCase()
            removeTokensUseCase.invoke()
            secureStorage.saveSpaceId(-1)

        }
    }

    fun checkVersion() {
        viewModelScope.launch {
            _checkVersionState.value = ResultBody.Loading
            _checkVersionState.value = checkVersionUseCase()
        }
    }

    fun clearStates() {
        _loginState.value = null
        _logoutState.value = null
        _deleteAccountState.value = null
        _sendConfirmationCodeState.value = null
        _signUpState.value = null
        _forgotPasswordState.value = null
        _resetPasswordState.value = null
        _checkVersionState.value = null
    }
}