package com.mohsen.niazmand.maptracer.util

import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

object ErrorHandler {
    private val gson = Gson()

    fun <T> handle(response: Response<T>): ResultBody<T> {
        return if (response.isSuccessful) {
            ResultBody.Success(response.body()!!)
        } else {
            val errorResponse = response.errorBody()?.string()
            val errorMessage = parseErrorMessage(errorResponse)
            ResultBody.Error(HttpException(response), errorMessage,response.code())
        }
    }

    fun handle(exception: Throwable): ResultBody.Error {
        return when (exception) {
            is IOException -> ResultBody.Error(exception, exception.message ?: "Network error",-1)
            is HttpException -> {
                val errorResponse = exception.response()?.errorBody()?.string()
                val errorMessage = parseErrorMessage(errorResponse)
                ResultBody.Error(exception, errorMessage,exception.code())
            }
            else -> ResultBody.Error(Exception("Unknown Error"), "Unknown Error",-1)
        }
    }

    private fun parseErrorMessage(errorResponse: String?): String {
        return try {
            val jsonObject = gson.fromJson(errorResponse, JsonObject::class.java)
            jsonObject.get("message")?.asString ?: "Unknown error"
        } catch (e: Exception) {
            "Unknown error"
        }
    }
}