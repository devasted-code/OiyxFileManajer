package com.oiyx.filemanager.model

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FileItem(
    val file: File,
    val name: String = file.name,
    val isDirectory: Boolean = file.isDirectory,
    val size: Long = if (file.isFile) file.length() else 0L,
    val lastModified: Long = file.lastModified()
) {
    val displaySize: String
        get() = when {
            isDirectory -> "Folder"
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> String.format("%.1f KB", size / 1024.0)
            size < 1024 * 1024 * 1024 -> String.format("%.1f MB", size / (1024.0 * 1024))
            else -> String.format("%.2f GB", size / (1024.0 * 1024 * 1024))
        }

    val displayDate: String
        get() {
            val sdf = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault())
            return sdf.format(Date(lastModified))
        }

    val info: String
        get() = "$displaySize • $displayDate"
}
