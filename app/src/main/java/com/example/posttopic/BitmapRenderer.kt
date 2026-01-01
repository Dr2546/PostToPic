package com.example.posttopic

import android.graphics.*

object BitmapRenderer {

    fun render(
        image: Bitmap,
        subreddit: String,
        author: String,
        title: String
    ): Bitmap {

        val padding = 40
        val textHeight = 220

        val finalWidth = image.width
        val finalHeight = image.height + textHeight + padding * 2

        val output = Bitmap.createBitmap(
            finalWidth,
            finalHeight,
            Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(output)
        canvas.drawColor(Color.WHITE)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 44f
            typeface = Typeface.DEFAULT_BOLD
        }

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 32f
        }

        var y = padding + 40
        canvas.drawText("r/$subreddit", padding.toFloat(), y.toFloat(), metaPaint)

        y += 40
        canvas.drawText("u/$author", padding.toFloat(), y.toFloat(), metaPaint)

        y += 60
        val maxWidth = finalWidth - padding * 2
        val words = title.split(" ")
        var line = ""

        for (word in words) {
            val test = "$line$word "
            if (titlePaint.measureText(test) > maxWidth) {
                canvas.drawText(line, padding.toFloat(), y.toFloat(), titlePaint)
                y += 52
                line = "$word "
            } else {
                line = test
            }
        }
        canvas.drawText(line, padding.toFloat(), y.toFloat(), titlePaint)

        val imageTop = textHeight + padding
        canvas.drawBitmap(image, 0f, imageTop.toFloat(), null)

        return output
    }
}
