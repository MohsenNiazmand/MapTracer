package com.mohsenniazmand.maptracer.util

import android.content.Context
import android.content.Intent
import com.mohsenniazmand.maptracer.data.remote.ApiService
import com.mohsenniazmand.maptracer.presentation.MainActivity
import com.mohsenniazmand.maptracer.service.ForegroundService
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Provider

class TokenInterceptor @Inject constructor(private val secureStorage: SecureStorage,
                                           private val apiServiceProvider: Provider<ApiService>, // Use Provider for ApiService
                                           private val errorHandler: ErrorHandler,
                                           private val applicationContext: Context

) : Interceptor {
//    override fun intercept(chain: Interceptor.Chain): Response {
//        val originalRequest = chain.request()
//        val token = secureStorage.getToken()
//
//        return if (token != null) {
//            val newRequest = originalRequest.newBuilder()
//                .header("Authorization", "Bearer $token")
//                .build()
//            chain.proceed(newRequest)
//        } else {
//            chain.proceed(originalRequest)
//        }
//    }
//}

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val accessToken = secureStorage.getToken()
        println("TOKEN : $accessToken")
        val newRequest = request.newBuilder()
            .addHeader("Authorization", "Bearer $accessToken")
            .build()

        val response = chain.proceed(newRequest)

        if (response.code == 401) {
            synchronized(this) {
                val newAccessToken = secureStorage.getToken()
                if (accessToken == newAccessToken) {
                    val refreshToken = secureStorage.getRefreshToken()
                    val tokenResponse = runBlocking {
                        apiServiceProvider.get().refreshToken((refreshToken?:""))
                    }
                    return when (val result = errorHandler.handle(tokenResponse)) {
                        is ResultBody.Success -> {
                            val newTokens = result.data
                            newTokens.accessToken?.let { secureStorage.saveToken(it) }
                            newTokens.refreshToken?.let { secureStorage.saveRefreshToken(it) }
                            val retryRequest = request.newBuilder()
                                .removeHeader("Authorization")
                                .addHeader("Authorization", "Bearer ${newTokens.accessToken}")
                                .build()
                            chain.proceed(retryRequest)
                        }
                        is ResultBody.Error -> {
//                            if (result.errorCode == 403) {
                                secureStorage.logoutUser()
                            val intent = Intent(applicationContext, MainActivity::class.java)
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            secureStorage.removeTokens()
                            applicationContext.startActivity(intent)
                            ForegroundService.stopService(applicationContext)
//                            }
                            response
                            // Navigate to Splash Screen

                        }
                        else -> response
                    }
                }
            }
        }

        return response
    }
}