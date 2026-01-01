package com.example.posttopic.data.network

import android.graphics.*
import androidx.core.graphics.withSave

object BitmapComposer {

    /**
     * Compose a single bitmap with:
     * - Original image
     * - Title
     * - Author / Subreddit
     */
    fun composePostImage(
        postBitmap: Bitmap,
        title: String,
        author: String,
        subreddit: String,
        subredditIcon: Bitmap? = null
    ): Bitmap {
        val margin = 30
        val width = postBitmap.width + margin * 2
        val bottomMargin = 30

        val resultHeight = postBitmap.height + margin * 2 + bottomMargin + 200 // extra for text
        val result = Bitmap.createBitmap(width, resultHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        canvas.drawColor(Color.BLACK)

        // Paints
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 50f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.LTGRAY
            textSize = 60f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // Function to auto scale text to fit width
        fun fitTextToWidth(paint: Paint, text: String, maxWidth: Int) {
            var size = paint.textSize
            while (paint.measureText(text) > maxWidth && size > 10f) {
                size -= 2f
                paint.textSize = size
            }
        }

        // Draw header text dynamically scaled
        val headerText = "r/$subreddit • u/$author"
        val maxTextWidth = (width - margin * 2 - (subredditIcon?.width?.plus(10) ?: 0)).toInt()
        fitTextToWidth(headerPaint, headerText, maxTextWidth)

        var textStartX = margin.toFloat()
        // Draw subreddit icon
        subredditIcon?.let { icon ->
            val iconSize = 50
            val scaledIcon = Bitmap.createScaledBitmap(icon, iconSize, iconSize, true)
            val iconY = margin.toFloat() + headerPaint.textSize / 2f - iconSize / 2f
            canvas.drawBitmap(scaledIcon, textStartX, iconY, null)
            textStartX += iconSize + 10f
        }

        // Draw header
        canvas.withSave {
            translate(
                textStartX,
                margin.toFloat() + headerPaint.textSize
            )
            drawText(headerText, 0f, 0f, headerPaint)
        }

        // Draw caption text dynamically scaled
        val captionMaxWidth = (width - margin * 2).toInt()
        fitTextToWidth(captionPaint, title, captionMaxWidth)
        canvas.withSave {
            translate(
                margin.toFloat(),
                margin.toFloat() + headerPaint.textSize + 20 + captionPaint.textSize
            )
            drawText(title, 0f, 0f, captionPaint)
        }

        // Draw image
        val imageTop = margin.toFloat() + headerPaint.textSize + 20 + captionPaint.textSize + 20
        val scaledImage = Bitmap.createScaledBitmap(postBitmap, width - margin * 2, postBitmap.height, true)
        canvas.drawBitmap(scaledImage, margin.toFloat(), imageTop, null)

        return result
    }


}
