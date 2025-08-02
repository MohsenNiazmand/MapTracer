package com.mohsen.niazmand.maptracer.util

sealed class ServiceError {
    data class LocationError(val message: String, val cause: Throwable? = null) : ServiceError()
    data class NetworkError(val message: String, val cause: Throwable? = null) : ServiceError()
    data class SocketError(val message: String, val cause: Throwable? = null) : ServiceError()
    data class PermissionError(val message: String, val cause: Throwable? = null) : ServiceError()
    data class WakeLockError(val message: String, val cause: Throwable? = null) : ServiceError()
    data class UnknownError(val message: String, val cause: Throwable? = null) : ServiceError()
}

fun ServiceError.logError() {
    when (this) {
        is ServiceError.LocationError -> {
            Logger.error(message = "Location Error: $message", throwable = cause)
        }
        is ServiceError.NetworkError -> {
            Logger.error(message = "Network Error: $message", throwable = cause)
        }
        is ServiceError.SocketError -> {
            Logger.error(message = "Socket Error: $message", throwable = cause)
        }
        is ServiceError.PermissionError -> {
            Logger.error(message = "Permission Error: $message", throwable = cause)
        }
        is ServiceError.WakeLockError -> {
            Logger.error(message = "WakeLock Error: $message", throwable = cause)
        }
        is ServiceError.UnknownError -> {
            Logger.error(message = "Unknown Error: $message", throwable = cause)
        }
    }
} 