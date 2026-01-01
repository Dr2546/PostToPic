package com.example.posttopic

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import okhttp3.OkHttpClient
import okhttp3.Request

object ImageDownloader {

    private val client = OkHttpClient()

    fun downloadBitmap(url: String): Bitmap? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "PostToPic/1.0")
                .header("Accept", "image/*")
                .build()

            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                println("IMAGE ERROR = HTTP ${response.code}")
                return null
            }

            val bytes = response.body?.bytes()
            if (bytes == null) {
                println("IMAGE ERROR = empty body")
                return null
            }

            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

        } catch (e: Exception) {
            println("IMAGE ERROR = ${e::class.simpleName}")
            null
        }
    }

}
