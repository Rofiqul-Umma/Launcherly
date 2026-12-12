package com.rofiq.launcherly.features.background_settings.utils

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import java.io.File
import java.io.FileOutputStream

object LocalFileUtils {
    private const val TAG = "LocalFileUtils"

    /**
     * Copies a file from a content URI to the app's internal storage
     * @param context Application context
     * @param uri Content URI of the file to copy
     * @return Path to the copied file in internal storage, or null if failed
     */
    fun copyFileToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            val contentResolver: ContentResolver = context.contentResolver
            val rawName = getFileName(contentResolver, uri) ?: "background_file"
            val sanitizedName = File(rawName).name.ifBlank { "background_file" }

            // Create directory for background files if it doesn't exist
            val backgroundDir = File(context.filesDir, "backgrounds")
            if (!backgroundDir.exists()) {
                backgroundDir.mkdirs()
            } else {
                // Clean up previously copied local backgrounds to avoid exhausting low TV storage
                backgroundDir.listFiles()?.forEach { existing ->
                    runCatching { existing.delete() }
                }
            }

            // Create destination file
            val destFile = File(backgroundDir, sanitizedName)

            val inputStream = contentResolver.openInputStream(uri) ?: return null
            inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }

            destFile.absolutePath
        } catch (e: Exception) {
            Log.e(TAG, "Error copying file to internal storage", e)
            null
        }
    }

    /**
     * Gets the file name from a content URI
     */
    private fun getFileName(contentResolver: ContentResolver, uri: Uri): String? {
        return try {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    cursor.getString(nameIndex)
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting file name", e)
            null
        }
    }

    /**
     * Converts a raw local file path into a properly encoded file:// Uri.
     */
    fun toFileUri(path: String): Uri = Uri.fromFile(File(path))
    
    /**
     * Checks if a file path is a local file (not a URL)
     */
    fun isLocalFile(path: String): Boolean {
        return !path.startsWith("http://") && !path.startsWith("https://")
    }
    
    /**
     * Checks if a file path is an Android resource
     */
    fun isAndroidResource(path: String): Boolean {
        return path.startsWith("android.resource://")
    }
}