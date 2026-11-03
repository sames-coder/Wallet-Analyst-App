package dev.samandar.walletapp.feature.backupsync.sync.domain.repository


interface SyncRepository {
    // Hammasini (Account + Transaction) serverga yuklash
    suspend fun syncAllToCloud(userId: String): Result<Unit>

    // O'chirilganlarni serverdan ham yo'qotish
    suspend fun syncDeletedEntities(userId: String): Result<Unit>

    // Serverdagilarni telefonga tortish (Restore)
    suspend fun downloadAndOverlay(userId: String): Result<Unit>
}