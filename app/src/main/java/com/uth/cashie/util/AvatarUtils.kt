package com.uth.cashie.util

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.min

/**
 * Tiện ích nén ảnh đại diện thành chuỗi Base64 (nhỏ gọn ~15-30KB) để lưu trong Firestore
 * và giải mã ngược lại thành Bitmap để hiển thị.
 */
object AvatarUtils {

    private const val MAX_DIMENSION = 256
    private const val JPEG_QUALITY  = 75

    fun uriToBase64(contentResolver: ContentResolver, uri: Uri): String? {
        return runCatching {
            val rawBitmap = contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val scaled = scaleDown(rawBitmap, MAX_DIMENSION)
            val output = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
            if (scaled !== rawBitmap) scaled.recycle()
            rawBitmap.recycle()

            Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    fun base64ToBitmap(base64: String?): Bitmap? {
        if (base64.isNullOrBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    private fun scaleDown(src: Bitmap, maxSize: Int): Bitmap {
        val width = src.width
        val height = src.height
        if (width <= maxSize && height <= maxSize) return src
        val ratio = min(maxSize.toFloat() / width, maxSize.toFloat() / height)
        val newW = (width * ratio).toInt().coerceAtLeast(1)
        val newH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }
}
