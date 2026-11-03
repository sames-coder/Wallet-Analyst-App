package dev.samandar.walletapp.feature.backupsync.backup.presentation

/**
 * UI-ning holatini ifodalovchi klass.
 * @param isLoading Backup jarayoni ketayotganini bildiradi.
 * @param lastBackupDate Oxirgi muvaffaqiyatli backup vaqti.
 * @param errorMessage Xatolik yuz berganda foydalanuvchiga ko'rsatiladigan xabar.
 * @param successMessage Muvaffaqiyatli yakunlangandagi xabar.
 */
data class BackupUiState(
    val isLoading: Boolean = false,
    val progress: Float = 0f,
    val lastBackupDate: String? = null,
    val lastRestoreDate: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)
