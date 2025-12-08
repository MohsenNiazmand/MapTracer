package com.mohsenniazmand.maptracer.util

import android.content.Context
import android.content.Intent
import com.mohsenniazmand.maptracer.data.model.RefreshTokenResponse
import com.mohsenniazmand.maptracer.data.remote.ApiService
import com.mohsenniazmand.maptracer.data.remote.SocketManager
import com.mohsenniazmand.maptracer.presentation.MainActivity
import com.mohsenniazmand.maptracer.service.ForegroundService
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val secureStorage: SecureStorage,
    private val apiService: Provider<ApiService>,
    private val applicationContext: Context,
    private val socketManager: Provider<SocketManager>,
    private val errorHandler: ErrorHandler
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        synchronized(this) {
            val currentAccessToken = secureStorage.getToken()
            println("Current Token : $currentAccessToken")
            val responseAccessToken =
                response.request.header("Authorization")?.substringAfter("Bearer ")

            if (currentAccessToken != null && currentAccessToken != responseAccessToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = secureStorage.getRefreshToken() ?: return null

            return runBlocking {
                try {
                    val retrofitResponse = apiService.get().refreshToken(refreshToken)
                    when (val result = errorHandler.handle(retrofitResponse)) {
                        is ResultBody.Success<RefreshTokenResponse> -> {
                            // Save new tokens
                            result.data.accessToken?.let { secureStorage.saveToken(it) }
                            result.data.refreshToken?.let { secureStorage.saveRefreshToken(it) }

                            // Properly handle socket reinitialization
                            socketManager.get().apply {
                                disconnectSocket()
                                clearSocketData()
                                initializeSocket()
                                connectSocket()
                            }

                            // Return new request with updated token
                            response.request.newBuilder()
                                .header("Authorization", "Bearer ${result.data.accessToken}")
                                .build()
                        }

                        is ResultBody.Error -> {
                            // Handle authentication failure
                            secureStorage.removeTokens()

                            // Clean up socket completely
                            socketManager.get().apply {
                                disconnectSocket()
                                clearSocketData()
                            }

                            applicationContext.deleteDatabase("app_database")


                            // Navigate to login screen
                            val intent =
                                Intent(applicationContext, MainActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                }
                            applicationContext.startActivity(intent)

                            // Stop foreground service
                            ForegroundService.stopService(applicationContext)

                            null
                        }

                        else -> null
                    }
                } catch (e: Exception) {
                    Logger.error(message = "Token Authenticator error", throwable = e)
                    null
                }
            }
        }
    }
}