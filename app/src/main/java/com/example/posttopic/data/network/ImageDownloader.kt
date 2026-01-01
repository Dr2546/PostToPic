package com.example.posttopic.data.network

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

object ImageDownloader {

    suspend fun downloadBitmap(url: String): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                BitmapFactory.decodeStream(URL(url).openStream())
            }.getOrNull()
        }
}
