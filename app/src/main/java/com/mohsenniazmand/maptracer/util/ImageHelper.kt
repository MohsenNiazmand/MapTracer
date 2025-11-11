package com.mohsenniazmand.maptracer.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for image processing operations
 * 
 * This class provides reusable functions for:
 * - Creating image URIs
 * - Creating temporary files
 * - Compressing images
 * - Creating crop intents
 * 
 * All functions are stateless and can be used across different parts of the application.
 */
@Singleton
class ImageHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val MAX_IMAGE_SIZE = 1024 // Maximum width/height in pixels
        private const val COMPRESSION_QUALITY = 85 // JPEG compression quality (0-100)
        private const val MAX_FILE_SIZE_MB = 5 // Maximum file size in MB
    }

    /**
     * Creates a URI for a new image file in the Pictures directory
     * 
     * @return Uri for the new image file
     */
    fun createImageUri(): Uri {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    /**
     * Creates a temporary file in the cache directory
     * 
     * @return File object for the temporary file
     */
    fun createTempFile(): File {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = context.cacheDir
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    /**
     * Compresses an image from URI to a temporary file
     * 
     * The image is resized to a maximum of MAX_IMAGE_SIZE pixels (width or height)
     * while maintaining aspect ratio, then compressed with JPEG quality of COMPRESSION_QUALITY.
     * 
     * @param uri Uri of the image to compress
     * @return Compressed File object, or null if compression fails
     */
    fun compressImage(uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (originalBitmap == null) {
                Logger.error(
                    message = "Failed to decode bitmap from URI",
                    throwable = null
                )
                return null
            }

            val ratio = Math.min(
                MAX_IMAGE_SIZE.toFloat() / originalBitmap.width,
                MAX_IMAGE_SIZE.toFloat() / originalBitmap.height
            )

            val newWidth = (originalBitmap.width * ratio).toInt()
            val newHeight = (originalBitmap.height * ratio).toInt()

            val resizedBitmap = Bitmap.createScaledBitmap(
                originalBitmap,
                newWidth,
                newHeight,
                true
            )

            val compressedFile = createTempFile()
            val outputStream = FileOutputStream(compressedFile)
            resizedBitmap.compress(
                Bitmap.CompressFormat.JPEG,
                COMPRESSION_QUALITY,
                outputStream
            )
            outputStream.close()

            originalBitmap.recycle()
            resizedBitmap.recycle()

            compressedFile
        } catch (e: Exception) {
            Logger.error(
                message = "Error compressing image",
                throwable = e
            )
            null
        }
    }

    /**
     * Validates if the compressed file size is within acceptable limits
     * 
     * @param file File to validate
     * @return true if file size is acceptable, false otherwise
     */
    fun validateFileSize(file: File): Boolean {
        val fileSizeInMB = file.length() / (1024 * 1024)
        return fileSizeInMB <= MAX_FILE_SIZE_MB
    }

    /**
     * Creates a UCrop Intent for cropping an image
     * 
     * @param sourceUri Uri of the source image
     * @param activity Activity context for creating the intent
     * @return Intent for UCrop activity
     */
    fun createCropIntent(sourceUri: Uri, activity: Activity): Intent {
        val options = UCrop.Options().apply {
            setCompressionQuality(COMPRESSION_QUALITY)
            withAspectRatio(1f, 1f)
            setFreeStyleCropEnabled(false)
            setHideBottomControls(false)
            setShowCropGrid(true)
            setShowCropFrame(true)
        }

        val destinationUri = Uri.fromFile(createTempFile())
        return UCrop.of(sourceUri, destinationUri)
            .withOptions(options)
            .getIntent(activity)
    }

    /**
     * Creates a UCrop Intent with custom aspect ratio
     * 
     * @param sourceUri Uri of the source image
     * @param activity Activity context for creating the intent
     * @param aspectRatioX Horizontal aspect ratio
     * @param aspectRatioY Vertical aspect ratio
     * @return Intent for UCrop activity
     */
    fun createCropIntentWithAspectRatio(
        sourceUri: Uri,
        activity: Activity,
        aspectRatioX: Float,
        aspectRatioY: Float
    ): Intent {
        val options = UCrop.Options().apply {
            setCompressionQuality(COMPRESSION_QUALITY)
            withAspectRatio(aspectRatioX, aspectRatioY)
            setFreeStyleCropEnabled(false)
            setHideBottomControls(false)
            setShowCropGrid(true)
            setShowCropFrame(true)
        }

        val destinationUri = Uri.fromFile(createTempFile())
        return UCrop.of(sourceUri, destinationUri)
            .withOptions(options)
            .getIntent(activity)
    }

    /**
     * Gets the file size in MB
     * 
     * @param file File to get size for
     * @return File size in MB
     */
    fun getFileSizeInMB(file: File): Double {
        return file.length() / (1024.0 * 1024.0)
    }
}
