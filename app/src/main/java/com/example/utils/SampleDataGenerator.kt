package com.example.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

object SampleDataGenerator {

    /**
     * Programmatically generates a low-resolution, pixelated retro sun-and-mountain landscape.
     * Perfect for testing local 4K upscaling and details sharpening.
     */
    fun createSampleLowResPhoto(): Bitmap {
        val size = 256
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()

        // Sky gradient simulation
        for (y in 0 until size) {
            val ratio = y.toFloat() / size
            val r = (0xFC * (1f - ratio) + 0x3A * ratio).toInt()
            val g = (0x8C * (1f - ratio) + 0x1B * ratio).toInt()
            val b = (0x54 * (1f - ratio) + 0x4C * ratio).toInt()
            paint.color = Color.rgb(r, g, b)
            canvas.drawRect(0f, y.toFloat(), size.toFloat(), y + 1f, paint)
        }

        // Draw a bright low-res sun
        paint.color = Color.rgb(0xFF, 0xEE, 0x33)
        paint.isAntiAlias = false
        canvas.drawCircle(size * 0.5f, size * 0.4f, 40f, paint)

        // Draw pixelated geometric mountains
        paint.color = Color.rgb(0x1B, 0x1F, 0x3B)
        val path1 = Path().apply {
            moveTo(0f, size.toFloat())
            lineTo(size * 0.4f, size * 0.6f)
            lineTo(size * 0.7f, size.toFloat())
            close()
        }
        canvas.drawPath(path1, paint)

        paint.color = Color.rgb(0x2E, 0x1A, 0x47)
        val path2 = Path().apply {
            moveTo(size * 0.3f, size.toFloat())
            lineTo(size * 0.75f, size * 0.5f)
            lineTo(size.toFloat(), size.toFloat())
            close()
        }
        canvas.drawPath(path2, paint)

        // Add some noise lines to test restoration
        paint.color = Color.rgb(0xFA, 0xFA, 0xFA)
        paint.strokeWidth = 2f
        canvas.drawLine(10f, size * 0.1f, 30f, size * 0.12f, paint)
        canvas.drawLine(size * 0.8f, size * 0.15f, size * 0.85f, size * 0.13f, paint)

        return bitmap
    }

    /**
     * Programmatically generates a solid high-contrast graphic star logo.
     * Users can tap the solid yellow background to remove it, testing local chroma-key background removal.
     */
    fun createSampleBgRemovalLogo(): Bitmap {
        val size = 512
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Fill background with a flat bright yellow color
        canvas.drawColor(Color.rgb(255, 235, 59))

        // Draw a dark cobalt circular emblem
        paint.color = Color.rgb(26, 35, 126)
        canvas.drawCircle(size / 2f, size / 2f, 200f, paint)

        // Draw a sharp white star in the center
        paint.color = Color.WHITE
        val cx = size / 2f
        val cy = size / 2f
        val spikes = 5
        val outerRadius = 120f
        val innerRadius = 50f
        
        val path = Path()
        var rot = Math.PI / 2 * 3
        val step = Math.PI / spikes

        path.moveTo(cx, cy - outerRadius)
        for (i in 0 until spikes) {
            val x1 = cx + Math.cos(rot).toFloat() * outerRadius
            val y1 = cy + Math.sin(rot).toFloat() * outerRadius
            path.lineTo(x1, y1)
            rot += step

            val x2 = cx + Math.cos(rot).toFloat() * innerRadius
            val y2 = cy + Math.sin(rot).toFloat() * innerRadius
            path.lineTo(x2, y2)
            rot += step
        }
        path.close()
        canvas.drawPath(path, paint)

        // Add some crisp text details below the star
        paint.textSize = 28f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("OMNI LABS", cx, cy + 140f, paint)

        return bitmap
    }

    /**
     * Programmatically generates a realistic Invoice text document.
     * Perfect for testing offline OCR word segmentation and box overlays.
     */
    fun createSampleInvoice(): Bitmap {
        val width = 800
        val height = 1000
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // White paper background
        canvas.drawColor(Color.WHITE)

        // Draw header branding
        paint.color = Color.rgb(33, 33, 33)
        paint.textSize = 44f
        paint.isFakeBoldText = true
        canvas.drawText("INVOICE", 50f, 100f, paint)

        paint.color = Color.rgb(117, 117, 117)
        paint.textSize = 24f
        paint.isFakeBoldText = false
        canvas.drawText("Date: July 12, 2026", 520f, 100f, paint)

        // Company Name
        paint.color = Color.rgb(26, 35, 126)
        paint.textSize = 32f
        paint.isFakeBoldText = true
        canvas.drawText("OmniLocal Tech Group", 50f, 180f, paint)

        // Table borders and grid
        paint.color = Color.rgb(224, 224, 224)
        paint.strokeWidth = 3f
        canvas.drawLine(50f, 260f, 750f, 260f, paint)
        canvas.drawLine(50f, 340f, 750f, 340f, paint)
        canvas.drawLine(50f, 440f, 750f, 440f, paint)
        canvas.drawLine(50f, 540f, 750f, 540f, paint)

        // Table header text
        paint.color = Color.rgb(33, 33, 33)
        paint.textSize = 26f
        paint.isFakeBoldText = true
        canvas.drawText("Item Details", 60f, 310f, paint)
        canvas.drawText("Amount", 600f, 310f, paint)

        // Item row 1
        paint.isFakeBoldText = false
        canvas.drawText("Item 1: 4K Processing Engine", 60f, 400f, paint)
        canvas.drawText("$ 1,200.00", 600f, 400f, paint)

        // Item row 2
        canvas.drawText("Item 2: Local OCR SDK license", 60f, 500f, paint)
        canvas.drawText("$ 850.00", 600f, 500f, paint)

        // Summary total
        paint.color = Color.rgb(26, 35, 126)
        paint.isFakeBoldText = true
        paint.textSize = 30f
        canvas.drawText("TOTAL DUE: $ 2,050.00", 420f, 680f, paint)

        // Invoice status
        paint.color = Color.rgb(46, 125, 50)
        paint.textSize = 34f
        canvas.drawText("STATUS: PAID IN FULL", 50f, 850f, paint)

        // Decorative background watermarks to check scanning robust capability
        paint.style = Paint.Style.STROKE
        paint.color = Color.rgb(245, 245, 245)
        paint.strokeWidth = 8f
        canvas.drawRect(RectF(300f, 150f, 500f, 350f), paint)
        paint.style = Paint.Style.FILL

        return bitmap
    }
}
