package com.example.eaglemap.util

import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

object ErrorHandler {
    fun <T> handle(response: Response<T>): ResultBody<T> {
        return if (response.isSuccessful) {
            ResultBody.Success(response.body()!!)
        } else {
            ResultBody.Error(HttpException(response))
        }
    }

    fun handle(exception: Throwable): ResultBody.Error {
        return when (exception) {
            is IOException -> ResultBody.Error(exception)
            is HttpException -> ResultBody.Error(exception)
            else -> ResultBody.Error(Exception("Unknown Error"))
        }
    }
}