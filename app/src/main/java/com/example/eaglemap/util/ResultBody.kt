package com.example.eaglemap.util

sealed class ResultBody<out T> {
    data class Success<out T>(val data: T) : ResultBody<T>()
    data class Error(val exception: Throwable, val message: String) : ResultBody<Nothing>()
    object Loading : ResultBody<Nothing>()
}