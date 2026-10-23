package com.example.disneycharactersapp

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

data class BackupInfo(
    val name: String,
    val size: Long,
    val createdAt: Long
)

data class BackupStatus(
    val publicFile: BackupInfo?,
    val internalCopyExists: Boolean
)

object BackupStorage {
    private const val PUBLIC_URI = "public_file_uri"
    private const val SAVED_NAME = "saved_file_name"

    private fun preferences(context: Context) =
        context.getSharedPreferences("backup_file", Context.MODE_PRIVATE)

    private fun internalFile(context: Context) = File(context.filesDir, "disney_backup.txt")

    private fun publicUri(context: Context): Uri? =
        preferences(context).getString(PUBLIC_URI, null)?.let(Uri::parse)

    private fun createPublicFile(context: Context, name: String): Uri {
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            return context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("Could not create file in Downloads")
        }

        val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!directory.exists()) directory.mkdirs()
        return Uri.fromFile(File(directory, name))
    }

    private fun openInput(context: Context, uri: Uri) =
        if (uri.scheme == "file") File(uri.path!!).inputStream()
        else context.contentResolver.openInputStream(uri)
            ?: throw IOException("Could not open file")

    private fun openOutput(context: Context, uri: Uri) =
        if (uri.scheme == "file") File(uri.path!!).outputStream()
        else context.contentResolver.openOutputStream(uri, "w")
            ?: throw IOException("Could not write file")

    private fun deletePublicFile(context: Context, uri: Uri) {
        val deleted = if (uri.scheme == "file") File(uri.path!!).delete()
        else context.contentResolver.delete(uri, null, null) > 0
        if (!deleted) throw IOException("Could not delete file")
    }

    suspend fun create(context: Context, fileName: String, characters: List<DisneyCharacter>) =
        withContext(Dispatchers.IO) {
            if (characters.isEmpty()) throw IOException("Load characters before creating a file")
            val baseName = fileName.trim().removeSuffix(".txt")
            if (baseName.isBlank() || baseName.contains('/') || baseName.contains('\\')) {
                throw IOException("Enter a valid file name")
            }

            val name = "$baseName.txt"
            val oldUri = publicUri(context)
            val newUri = createPublicFile(context, name)
            try {
                openOutput(context, newUri).bufferedWriter().use { writer ->
                    writer.write(GsonBuilder().setPrettyPrinting().create().toJson(characters))
                }
            } catch (e: Exception) {
                if (newUri != oldUri) deletePublicFile(context, newUri)
                throw e
            }

            if (oldUri != null && oldUri != newUri) deletePublicFile(context, oldUri)
            preferences(context).edit()
                .putString(PUBLIC_URI, newUri.toString())
                .putString(SAVED_NAME, name)
                .apply()
            internalFile(context).delete()
        }

    suspend fun delete(context: Context) = withContext(Dispatchers.IO) {
        val uri = publicUri(context) ?: throw IOException("No file in Downloads")
        openInput(context, uri).use { input ->
            internalFile(context).outputStream().use { output -> input.copyTo(output) }
        }
        deletePublicFile(context, uri)
        preferences(context).edit().remove(PUBLIC_URI).apply()
    }

    suspend fun restore(context: Context) = withContext(Dispatchers.IO) {
        val backup = internalFile(context)
        if (!backup.exists()) throw IOException("No internal copy")
        val name = preferences(context).getString(SAVED_NAME, null)
            ?: throw IOException("File name is missing")
        val uri = createPublicFile(context, name)
        try {
            backup.inputStream().use { input ->
                openOutput(context, uri).use { output -> input.copyTo(output) }
            }
        } catch (e: Exception) {
            deletePublicFile(context, uri)
            throw e
        }
        preferences(context).edit().putString(PUBLIC_URI, uri.toString()).apply()
        backup.delete()
    }

    suspend fun status(context: Context): BackupStatus = withContext(Dispatchers.IO) {
        val uri = publicUri(context)
        val info = try {
            when {
                uri == null -> null
                uri.scheme == "file" -> {
                    val file = File(uri.path!!)
                    if (file.exists()) BackupInfo(file.name, file.length(), file.lastModified()) else null
                }
                else -> {
                    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                        if (!cursor.moveToFirst()) return@use null
                        val nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeColumn = cursor.getColumnIndex(OpenableColumns.SIZE)
                        val dateColumn = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_ADDED)
                        BackupInfo(
                            name = if (nameColumn >= 0) cursor.getString(nameColumn) else "disney.txt",
                            size = if (sizeColumn >= 0) cursor.getLong(sizeColumn) else 0L,
                            createdAt = if (dateColumn >= 0) cursor.getLong(dateColumn) * 1000
                                else 0L
                        )
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
        BackupStatus(info, internalFile(context).exists())
    }

    suspend fun readCharacters(context: Context): List<DisneyCharacter> = withContext(Dispatchers.IO) {
        try {
            val uri = publicUri(context)
            val json = when {
                uri != null -> openInput(context, uri).bufferedReader().use { it.readText() }
                internalFile(context).exists() -> internalFile(context).readText()
                else -> return@withContext emptyList()
            }
            Gson().fromJson(json, Array<DisneyCharacter>::class.java)?.toList().orEmpty()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
