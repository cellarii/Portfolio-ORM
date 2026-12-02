package com.example.portfolio
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.util.UUID
import androidx.documentfile.provider.DocumentFile

class AttachmentStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("storage", Context.MODE_PRIVATE)
    fun hasSharedFolder(): Boolean{
        val saved = prefs.getString("shared_tree_uri", null) ?: return false
        val uri = Uri.parse(saved)
        val permissions = context.contentResolver.persistedUriPermissions
        return permissions.any { it.uri == uri && it.isWritePermission }
    }

    fun setSharedFolder(uri: Uri){
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
        prefs.edit().putString("shared_tree_uri", uri.toString()).apply()
    }

    private fun copy(source: Uri, target: Uri){
        val resolver = context.contentResolver

        val input = resolver.openInputStream(source) ?: throw IOException("Не удалось открыть исходный файл")
        input.use { i ->
            val output = resolver.openOutputStream(target) ?: throw IOException("Не удалось открыть файл для записи")
            output.use { o ->
                i.copyTo(o)
            }
        }
    }

    private fun saveToAppSpecific(source: Uri, name: String): String{
        val dir = File(context.filesDir, "pdf")
        dir.mkdirs()

        val file = File(dir, "${UUID.randomUUID()}_$name")
        try {
            copy(source, Uri.fromFile(file))
        } catch (e: Exception) {
            file.delete()
            throw e
        }
        return file.absolutePath
    }

    private fun saveToShared(source: Uri, name: String, mime: String, subDir: String): String{
        val uri = prefs.getString("shared_tree_uri", null)?.let {Uri.parse(it)}
            ?: throw IOException("Папка не выбрана")

        val root = DocumentFile.fromTreeUri(context, uri) ?: throw IOException("Не удалось открыть выбранную папку")

        val dir = root.findFile(subDir)?.takeIf { it.isDirectory }
            ?: root.createDirectory(subDir)
            ?: throw IOException("Не удалось создать подпапку $subDir")
        val file = dir.createFile(mime, name) ?: throw IOException("Не удалось создать файл")

        try {
            copy(source, file.uri)
        } catch (e: Exception) {
            file.delete()
            throw e
        }
        return file.uri.toString()
    }

    fun save(source: Uri, name: String, type: AttachmentType): Attachment{
        val saveUri = when(type){
            AttachmentType.TXT -> saveToShared(source, name, "text/plain", "TXT")
            AttachmentType.XLS -> saveToShared(source, name, "application/vnd.ms-excel", "XLS")
            AttachmentType.PDF -> saveToAppSpecific(source, name)
        }
        return Attachment(name, type, saveUri)
    }

    fun mimeType(attachment: Attachment): String {
        if (attachment.type == AttachmentType.TXT) {
            return "text/plain"
        }
        if (attachment.type == AttachmentType.XLS) {
            return "application/vnd.ms-excel"
        }
        return "application/pdf"
    }

    fun uriForOpening(attachment: Attachment): Uri{
        if (attachment.type == AttachmentType.PDF){
            return FileProvider.getUriForFile(context, "fileprovider", File(attachment.uri))
        }

        return Uri.parse((attachment.uri))
    }

    fun delete(attachment: Attachment): Boolean{
        if (attachment.type == AttachmentType.PDF){
            return File(attachment.uri).delete()
        }

        val file = DocumentFile.fromSingleUri(context, Uri.parse(attachment.uri))
        return file?.delete() ?: false
    }
}