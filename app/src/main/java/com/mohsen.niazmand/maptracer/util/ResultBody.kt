package com.mohsen.niazmand.maptracer.util

sealed class ResultBody<out T> {
    data class Success<out T>(val data: T) : ResultBody<T>()
    data class Error(val exception: Throwable, val message: String, val errorCode: Int) : ResultBody<Nothing>()
    object Loading : ResultBody<Nothing>()
}