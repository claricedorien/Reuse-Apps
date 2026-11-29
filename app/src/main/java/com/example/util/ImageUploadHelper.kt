package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.model.UploadedProductImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageUploadHelper {

    private const val MAX_IMAGE_DIMENSION = 1280
    private const val MAX_FILE_SIZE_BYTES = 20 * 1024 * 1024L // 20 MB

    sealed class ImageValidationResult {
        data class Success(val uploadedImage: UploadedProductImage, val bitmap: Bitmap) : ImageValidationResult()
        data class Error(val message: String) : ImageValidationResult()
    }

    /**
     * Imports an image from a Content URI (from Photo Picker / Gallery)
     * Validates type, size, decodes safely, and saves to app cache.
     */
    suspend fun processUriImage(
        context: Context,
        uri: Uri,
        angleLabel: String = "Foto Utama",
        isPrimary: Boolean = false
    ): ImageValidationResult = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"

            val validMimes = listOf("image/jpeg", "image/jpg", "image/png", "image/webp")
            if (!validMimes.any { mimeType.contains(it.substringAfter('/'), ignoreCase = true) } && !mimeType.startsWith("image/")) {
                return@withContext ImageValidationResult.Error("Format file tidak didukung ($mimeType). Harap gunakan JPG, PNG, atau WEBP.")
            }

            // Check stream and size
            val inputStream = contentResolver.openInputStream(uri)
                ?: return@withContext ImageValidationResult.Error("Tidak dapat membaca file foto.")

            val bytes = inputStream.use { it.readBytes() }
            if (bytes.isEmpty()) {
                return@withContext ImageValidationResult.Error("File foto kosong atau rusak.")
            }
            if (bytes.size > MAX_FILE_SIZE_BYTES) {
                return@withContext ImageValidationResult.Error("Ukuran foto terlalu besar (maksimal 20MB).")
            }

            // Decode dimensions
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            if (options.outWidth <= 0 || options.outHeight <= 0) {
                return@withContext ImageValidationResult.Error("File gambar tidak dapat dibaca.")
            }

            // Calculate sample size
            var sampleSize = 1
            while (options.outWidth / sampleSize > MAX_IMAGE_DIMENSION || options.outHeight / sampleSize > MAX_IMAGE_DIMENSION) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            val decodedBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
                ?: return@withContext ImageValidationResult.Error("Gagal memproses gambar foto.")

            // Persist to local cache file
            val fileName = "reuse_img_${UUID.randomUUID().toString().take(8)}.jpg"
            val targetFile = File(context.cacheDir, fileName)
            FileOutputStream(targetFile).use { out ->
                decodedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }

            val uploaded = UploadedProductImage(
                id = UUID.randomUUID().toString(),
                uriString = Uri.fromFile(targetFile).toString(),
                fileName = fileName,
                fileSizeBytes = targetFile.length(),
                isPrimary = isPrimary,
                angleLabel = angleLabel
            )

            ImageValidationResult.Success(uploaded, decodedBitmap)
        } catch (e: Exception) {
            ImageValidationResult.Error("Gagal mengunggah foto: ${e.localizedMessage ?: "Terjadi kesalahan"}")
        }
    }

    /**
     * Imports an image directly from a Camera capture (Bitmap)
     */
    suspend fun processCameraBitmap(
        context: Context,
        bitmap: Bitmap,
        angleLabel: String = "Foto Utama",
        isPrimary: Boolean = false
    ): ImageValidationResult = withContext(Dispatchers.IO) {
        try {
            val fileName = "reuse_cam_${UUID.randomUUID().toString().take(8)}.jpg"
            val targetFile = File(context.cacheDir, fileName)
            FileOutputStream(targetFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }

            val uploaded = UploadedProductImage(
                id = UUID.randomUUID().toString(),
                uriString = Uri.fromFile(targetFile).toString(),
                fileName = fileName,
                fileSizeBytes = targetFile.length(),
                isPrimary = isPrimary,
                angleLabel = angleLabel
            )
            ImageValidationResult.Success(uploaded, bitmap)
        } catch (e: Exception) {
            ImageValidationResult.Error("Gagal menyimpan hasil foto kamera: ${e.localizedMessage ?: "Terjadi kesalahan"}")
        }
    }

    /**
     * Imports a drawable resource as a real test image (very useful in emulator environments)
     */
    suspend fun processDrawableSample(
        context: Context,
        drawableResId: Int,
        label: String = "Foto Utama",
        isPrimary: Boolean = false
    ): ImageValidationResult = withContext(Dispatchers.IO) {
        try {
            val bitmap = BitmapFactory.decodeResource(context.resources, drawableResId)
                ?: return@withContext ImageValidationResult.Error("Gagal membaca sampel foto.")

            val fileName = "reuse_sample_${UUID.randomUUID().toString().take(8)}.jpg"
            val targetFile = File(context.cacheDir, fileName)
            FileOutputStream(targetFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }

            val uploaded = UploadedProductImage(
                id = UUID.randomUUID().toString(),
                uriString = Uri.fromFile(targetFile).toString(),
                fileName = fileName,
                fileSizeBytes = targetFile.length(),
                isPrimary = isPrimary,
                angleLabel = label
            )
            ImageValidationResult.Success(uploaded, bitmap)
        } catch (e: Exception) {
            ImageValidationResult.Error("Gagal menyiapkan sampel foto: ${e.localizedMessage ?: "Terjadi kesalahan"}")
        }
    }

    /**
     * Converts a Bitmap to compressed base64 JPEG for Gemini Vision API inlineData
     */
    fun bitmapToBase64(bitmap: Bitmap, quality: Int = 80): String {
        val outputStream = ByteArrayOutputStream()
        // Resize down if too big
        val scaledBitmap = if (bitmap.width > 1024 || bitmap.height > 1024) {
            val factor = 1024f / maxOf(bitmap.width, bitmap.height)
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * factor).toInt(),
                (bitmap.height * factor).toInt(),
                true
            )
        } else {
            bitmap
        }

        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    /**
     * Loads a Bitmap from file URI safely
     */
    fun loadBitmapFromUri(context: Context, uriString: String): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            if (uri.scheme == "file") {
                BitmapFactory.decodeFile(uri.path)
            } else {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
