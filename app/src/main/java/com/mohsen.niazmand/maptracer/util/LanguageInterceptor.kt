package com.mohsen.niazmand.maptracer.util

import android.content.Context
import android.content.SharedPreferences
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class LanguageInterceptor @Inject constructor(private val context: Context) : Interceptor {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)

    override fun intercept(chain: Interceptor.Chain): Response {
        val language = sharedPreferences.getString("selected_language", "en") ?: "en"

        val originalRequest = chain.request()
        val newRequest = originalRequest.newBuilder()
            .addHeader("Accept-Language", language)
            .build()
        return chain.proceed(newRequest)
    }
}