package com.example.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.models.PdfPageData
import java.io.File
import java.io.FileOutputStream

object FileExporter {

    /**
     * Compiles the PDF Page Canvas containing text and captured image blocks into a real PDF.
     */
    fun generatePdf(context: Context, pageData: PdfPageData, name: String): File {
        val pdfDocument = PdfDocument()
        
        // A4 page size in PostScript points: 595 x 842
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // 1. Draw page background color based on selected filter
        val bgPaint = Paint().apply {
            color = when (pageData.filterType) {
                "B&W" -> Color.WHITE
                "GRAYSCALE" -> Color.rgb(230, 230, 230)
                "BOOST" -> Color.rgb(248, 250, 252)
                else -> Color.rgb(250, 250, 250)
            }
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        // Coordinates scale factor (Compose UI canvas is now standardized at 360x540 bounds to prevent layout distortion)
        val scaleX = 595f / 360f
        val scaleY = 842f / 540f

        // 2. Draw Captured / Positioned Image blocks
        pageData.imageBlocks.forEach { block ->
            if (!block.imagePath.isNullOrEmpty()) {
                val file = File(block.imagePath!!)
                if (file.exists()) {
                    try {
                        var bmp = BitmapFactory.decodeFile(block.imagePath)
                        if (bmp != null) {
                            // Apply image-specific scanning filters
                            bmp = ImageProcessor.applyFilter(bmp, block.filterType)

                            val destRect = RectF(
                                block.x * scaleX,
                                block.y * scaleY,
                                (block.x + block.width) * scaleX,
                                (block.y + block.height) * scaleY
                            )
                            canvas.drawBitmap(bmp, null, destRect, null)
                            bmp.recycle()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }

        // 3. Draw Text blocks
        pageData.textBlocks.forEach { block ->
            val textPaint = Paint().apply {
                color = try {
                    Color.parseColor(block.colorHex)
                } catch (e: Exception) {
                    Color.BLACK
                }
                textSize = block.fontSize * 1.15f
                isFakeBoldText = block.isBold
                isAntiAlias = true
            }
            
            // Offset y slightly to align baseline properly
            canvas.drawText(
                block.text,
                block.x * scaleX,
                (block.y * scaleY) + (block.fontSize * 1.15f),
                textPaint
            )
        }

        pdfDocument.finishPage(page)

        // Save PDF to app cache directory
        val cacheFile = File(context.cacheDir, name)
        FileOutputStream(cacheFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        return cacheFile
    }

    /**
     * Exports a Bitmap (such as an upscaled image or background cutout) to the public system downloads directory.
     */
    fun exportBitmapToPublicDownloads(context: Context, bitmap: android.graphics.Bitmap, displayName: String, mimeType: String): Uri? {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/DocuSmart")
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        val format = if (mimeType.contains("png")) android.graphics.Bitmap.CompressFormat.PNG else android.graphics.Bitmap.CompressFormat.JPEG
                        bitmap.compress(format, 100, out)
                    }
                    return uri
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            // Android 9 and below
            val publicDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "DocuSmart")
            if (!publicDir.exists()) {
                publicDir.mkdirs()
            }
            val destFile = File(publicDir, displayName)
            try {
                destFile.outputStream().use { out ->
                    val format = if (mimeType.contains("png")) android.graphics.Bitmap.CompressFormat.PNG else android.graphics.Bitmap.CompressFormat.JPEG
                    bitmap.compress(format, 100, out)
                }
                return Uri.fromFile(destFile)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return null
    }

    /**
     * Exports a file (such as a compiled PDF or scaled image) to the public system downloads directory.
     */
    fun exportFileToPublicDownloads(context: Context, sourceFile: File, displayName: String, mimeType: String): Uri? {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/DocuSmart")
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        sourceFile.inputStream().use { input ->
                            input.copyTo(out)
                        }
                    }
                    return uri
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            // Android 9 and below
            val publicDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "DocuSmart")
            if (!publicDir.exists()) {
                publicDir.mkdirs()
            }
            val destFile = File(publicDir, displayName)
            try {
                sourceFile.inputStream().use { input ->
                    destFile.outputStream().use { out ->
                        input.copyTo(out)
                    }
                }
                return Uri.fromFile(destFile)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return null
    }

    /**
     * Triggers the social system sharing intent for any local file.
     */
    fun shareFile(context: Context, file: File, mimeType: String) {
        try {
            val uri = FileProvider.getUriForFile(context, "com.example.provider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Sharing: ${file.name}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share Document via")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
