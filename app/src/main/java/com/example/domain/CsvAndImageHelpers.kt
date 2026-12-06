package com.example.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.local.ActivityLogEntity
import com.example.data.local.PlantEntity
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CsvExporter {
    fun buildCsvContent(logs: List<ActivityLogEntity>, plants: List<PlantEntity>): String {
        val plantMap = plants.associateBy { it.id }
        val header = "Tanggal,Nama Tanaman,Komoditas,Penanggung Jawab,Aktivitas / Status,Hama,Gulma,Penyakit,Status Penanganan"
        val rows = logs.map { log ->
            val p = plantMap[log.plantId]
            listOf(
                escapeCsv(log.date),
                escapeCsv(log.plantName),
                escapeCsv(p?.commodity ?: "-"),
                escapeCsv(log.userName),
                escapeCsv(log.action),
                escapeCsv(p?.pestLevel ?: "Tidak ada"),
                escapeCsv(p?.weedLevel ?: "Tidak ada"),
                escapeCsv(p?.diseaseLevel ?: "Tidak ada"),
                escapeCsv(p?.healthStatus ?: "-")
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return "\"$clean\""
    }
}

object ImageStorageHelper {
    suspend fun saveCompressedPhoto(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val input = context.contentResolver.openInputStream(sourceUri) ?: return@withContext null
            val original = BitmapFactory.decodeStream(input)
            input.close()
            if (original == null) return@withContext null

            val maxWidth = 600
            val scaled = if (original.width > maxWidth) {
                val ratio = maxWidth.toFloat() / original.width.toFloat()
                val targetHeight = (original.height * ratio).toInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(original, maxWidth, targetHeight, true)
            } else {
                original
            }

            val dir = File(context.filesDir, "plant_photos").apply { mkdirs() }
            val outFile = File(dir, "photo_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 75, fos)
            }
            if (scaled !== original) original.recycle()
            scaled.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
