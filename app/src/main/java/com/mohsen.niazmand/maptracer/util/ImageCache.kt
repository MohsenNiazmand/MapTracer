package com.mohsen.niazmand.maptracer.util

import android.content.Context
import android.graphics.Bitmap
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.transform.CircleCropTransformation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImageCache private constructor(private val context: Context) {
    private val memoryCache: LruCache<String, Bitmap>
    private val imageLoader: ImageLoader

    init {
        val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
        val cacheSize = maxMemory / 8
        memoryCache = object : LruCache<String, Bitmap>(cacheSize) {
            override fun sizeOf(key: String, bitmap: Bitmap): Int {
                return bitmap.byteCount / 1024
            }
        }
        imageLoader = ImageLoader.Builder(context)
            .crossfade(true)
            .build()
    }

    companion object {
        @Volatile
        private var instance: ImageCache? = null

        fun getInstance(context: Context): ImageCache {
            return instance ?: synchronized(this) {
                instance ?: ImageCache(context.applicationContext).also { instance = it }
            }
        }
    }

    suspend fun getBitmap(url: String?, size: Int): Bitmap? = withContext(Dispatchers.IO) {
        if (url.isNullOrEmpty()) return@withContext null

        // Check memory cache first
        memoryCache.get(url)?.let { return@withContext it }

        try {
            val request = ImageRequest.Builder(context)
                .data(url)
                .size(size)
                .transformations(CircleCropTransformation())
                .build()

            val result = imageLoader.execute(request) as? SuccessResult
            result?.drawable?.toBitmap()?.also { bitmap ->
                // Cache the bitmap
                memoryCache.put(url, bitmap)
            }
        } catch (e: Exception) {
            null
        }
    }

    fun clearCache() {
        memoryCache.evictAll()
    }
} 