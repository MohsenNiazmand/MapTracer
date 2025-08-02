package com.mohsen.niazmand.maptracer.util

import android.util.Log
import com.mohsen.niazmand.maptracer.data.TAG

sealed class LogLevel {
    object DEBUG : LogLevel()
    object INFO : LogLevel()
    object WARNING : LogLevel()
    object ERROR : LogLevel()
}

object Logger {
    private const val MAX_TAG_LENGTH = 23

    fun log(
        level: LogLevel,
        tag: String = TAG,
        message: String,
        throwable: Throwable? = null
    ) {
        val finalTag = if (tag.length > MAX_TAG_LENGTH) tag.substring(0, MAX_TAG_LENGTH) else tag

        when (level) {
            is LogLevel.DEBUG -> {
                if (throwable != null) {
                    Log.d(finalTag, message, throwable)
                } else {
                    Log.d(finalTag, message)
                }
            }
            is LogLevel.INFO -> {
                if (throwable != null) {
                    Log.i(finalTag, message, throwable)
                } else {
                    Log.i(finalTag, message)
                }
            }
            is LogLevel.WARNING -> {
                if (throwable != null) {
                    Log.w(finalTag, message, throwable)
                } else {
                    Log.w(finalTag, message)
                }
            }
            is LogLevel.ERROR -> {
                if (throwable != null) {
                    Log.e(finalTag, message, throwable)
                } else {
                    Log.e(finalTag, message)
                }
            }
        }
    }

    fun debug(tag: String = TAG, message: String, throwable: Throwable? = null) {
        log(LogLevel.DEBUG, tag, message, throwable)
    }

    fun info(tag: String = TAG, message: String, throwable: Throwable? = null) {
        log(LogLevel.INFO, tag, message, throwable)
    }

    fun warning(tag: String = TAG, message: String, throwable: Throwable? = null) {
        log(LogLevel.WARNING, tag, message, throwable)
    }

    fun error(tag: String = TAG, message: String, throwable: Throwable? = null) {
        log(LogLevel.ERROR, tag, message, throwable)
    }
} 