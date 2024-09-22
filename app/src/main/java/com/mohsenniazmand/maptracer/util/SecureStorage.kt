package com.mohsenniazmand.maptracer.util

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class SecureStorage @Inject constructor(
    private val encryptedSharedPreferences: SharedPreferences
) {

    companion object {
        private const val TOKEN_KEY = "token_key"
        private const val REFRESH_TOKEN_KEY = "refresh_token_key"
        private const val USER_ID_KEY = "user_id_key"

    }

    fun saveToken(token: String) {
        encryptedSharedPreferences.edit().putString(TOKEN_KEY, token).apply()
    }

    fun saveRefreshToken(refreshToken: String) {
        encryptedSharedPreferences.edit().putString(REFRESH_TOKEN_KEY, refreshToken).apply()
    }

    fun getToken(): String? {
        return encryptedSharedPreferences.getString(TOKEN_KEY, null)
    }

    fun getRefreshToken(): String? {
        return encryptedSharedPreferences.getString(REFRESH_TOKEN_KEY, null)
    }

    fun removeTokens(){
        encryptedSharedPreferences.edit().remove(TOKEN_KEY).apply()
        encryptedSharedPreferences.edit().remove(REFRESH_TOKEN_KEY).apply()    }


    private val _authState = MutableStateFlow<AuthState>(AuthState.LoggedIn)
    val authState: StateFlow<AuthState> = _authState

    fun logoutUser() {
        removeTokens()
        _authState.value = AuthState.LoggedOut
    }

    fun saveUserId(userId: Int) {
        encryptedSharedPreferences.edit().putInt(USER_ID_KEY, userId).apply()
    }

    fun getUserId(): Int {
        return encryptedSharedPreferences.getInt(USER_ID_KEY, 0)
    }
}


sealed class AuthState {
    object LoggedIn : AuthState()
    object LoggedOut : AuthState()
}