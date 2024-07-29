package com.example.eaglemap.util

import com.example.eaglemap.domain.repository.AuthRepository
import com.example.eaglemap.presentation.viewmodel.SessionViewModel
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class TokenInterceptor(
    private val secureStorage: SecureStorage,
    private val authRepository: AuthRepository,
    private val sessionViewModel: SessionViewModel

) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {

        val originalRequest = chain.request()
        val token = secureStorage.getToken()

        // First, proceed with the original request with the existing token
        val response = if (token != null) {
            val newRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
            chain.proceed(newRequest)
        } else {
            chain.proceed(originalRequest)
        }

        // If the response is 401, it means the token might be expired
        return if (response.code == 401) {
            response.close()  // It's important to close the response before retrying

            // Attempt to refresh the token
            val refreshToken = secureStorage.getRefreshToken()
            if (refreshToken != null) {
                val result = runBlocking {
                    authRepository.refreshToken(refreshToken)
                }

                when (result) {
                    is ResultBody.Loading -> {}
                    is ResultBody.Success -> {
                        val newAccessToken = result.data.accessToken
                        val newRefreshToken = result.data.refreshToken

                        // Save the new tokens
                        if (newAccessToken != null) {
                            secureStorage.saveToken(newAccessToken)
                        }
                        if (newRefreshToken != null) {
                            secureStorage.saveRefreshToken(newRefreshToken)

                        }

                        // Retry the original request with the new token
                        val newRequest = originalRequest.newBuilder()
                            .header("Authorization", "Bearer $newAccessToken")
                            .build()
                        return chain.proceed(newRequest)
                    }

                    is ResultBody.Error -> {
                        // Handle error based on error code
                        "SignUp Failed: ${(result as ResultBody.Error).exception.message}"
                        if (result.errorCode == 403) {
                            // Clear stored tokens and prompt user to re-authenticate
                            secureStorage.removeTokens()
                            sessionViewModel.triggerLogout()

                        }
                    }
                }
            }

            // If token refresh fails, proceed with the original response (401)
            response
        } else {
            response
        }
    }
}