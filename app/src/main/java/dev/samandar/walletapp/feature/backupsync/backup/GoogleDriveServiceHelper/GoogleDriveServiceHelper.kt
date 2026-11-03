package dev.samandar.walletapp.feature.backupsync.backup.GoogleDriveServiceHelper

import com.google.api.client.googleapis.extensions.android.gms.auth.UserRecoverableAuthIOException
import com.google.api.client.http.ByteArrayContent
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Collections
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleDriveServiceHelper @Inject constructor(
    private val driveServiceProvider: DriveServiceProvider
) {
    private val BACKUP_MIME_TYPE = "application/json"

    suspend fun uploadBackupFile(
        jsonData: String,
        fileName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val drive = driveServiceProvider.getDrive()
                ?: return@withContext Result.failure(Exception("Google Drive ulanmagan."))

            val existingFileId = findExistingBackup(drive, fileName)
            val contentStream = ByteArrayContent.fromString(BACKUP_MIME_TYPE, jsonData)

            val googleFile = if (existingFileId != null) {
                // ✅ Update qismida metadata (File()) bo'sh bo'lsa ham uzatish yaxshi amaliyot
                drive.files().update(existingFileId, File(), contentStream)
                    .setFields("id")
                    .execute()
            } else {
                // ✅ Yangi fayl yaratish
                val fileMetadata = File().apply {
                    name = fileName
                    mimeType = BACKUP_MIME_TYPE
                    parents = Collections.singletonList("root")
                }
                drive.files().create(fileMetadata, contentStream)
                    .setFields("id")
                    .execute()
            }

            Result.success(googleFile.id ?: "")
        } catch (authError: UserRecoverableAuthIOException) {
            Result.failure(authError)
        } catch (e: Exception) {
            Result.failure(Exception("Upload xatosi: ${e.message}", e))
        }
    }

    suspend fun downloadBackupFile(fileName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val drive = driveServiceProvider.getDrive()
                ?: return@withContext Result.failure(Exception("Google Drive ulanmagan."))

            val fileId = findExistingBackup(drive, fileName)
                ?: return@withContext Result.failure(Exception("Backup fayli topilmadi."))

            val outputStream = java.io.ByteArrayOutputStream()
            drive.files().get(fileId)
                .executeMediaAndDownloadTo(outputStream)

            val content = outputStream.toString("UTF-8")
            if (content.isBlank()) {
                return@withContext Result.failure(Exception("Backup fayli bo'sh"))
            }

            Result.success(content)
        } catch (authError: UserRecoverableAuthIOException) {
            Result.failure(authError)
        } catch (e: Exception) {
            Result.failure(Exception("Download xatosi: ${e.message}", e))
        }
    }

    private fun findExistingBackup(drive: Drive, fileName: String): String? {
        return try {
            // ✅ Query'da maxsus belgilarni (masalan ') to'g'ri handling qilish
            val escapedName = fileName.replace("'", "\\'")
            val result = drive.files().list()
                .setSpaces("drive")
                .setQ("name = '$escapedName' and trashed = false")
                .setFields("files(id, modifiedTime)")
                .execute()

            result.files
                ?.maxByOrNull { it.modifiedTime?.value ?: 0L }
                ?.id
        } catch (e: Exception) {
            null
        }
    }
}