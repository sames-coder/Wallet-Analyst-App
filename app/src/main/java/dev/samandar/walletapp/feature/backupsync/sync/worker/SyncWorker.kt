package dev.samandar.walletapp.feature.backupsync.sync.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dev.samandar.walletapp.feature.backupsync.sync.domain.repository.SyncRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: SyncRepository,
    private val auth: FirebaseAuth
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        // 1. Foydalanuvchi login qilganini tekshiramiz
        val userId = auth.currentUser?.uid ?: return@withContext Result.failure()

        try {
            // 🔥 TARTIB JUDA MUHIM:

            // A. Avval o'chirilganlarni Firestore'dan tozalaymiz (Pending Deletes)
            val deleteResult = repository.syncDeletedEntities(userId)
            if (deleteResult.isFailure) return@withContext Result.retry()

            // B. Keyin yangi va tahrirlanganlarni yuklaymiz (Accounts keyin Transactions)
            val uploadResult = repository.syncAllToCloud(userId)
            if (uploadResult.isFailure) return@withContext Result.retry()

            // C. Serverdan yangi ma'lumotlarni tortamiz (Agar boshqa qurilmada o'zgargan bo'lsa)
            val downloadResult = repository.downloadAndOverlay(userId)
            if (downloadResult.isFailure) return@withContext Result.retry()

            // Agar hamma bosqich muvaffaqiyatli bo'lsa
            Result.success()

        } catch (e: Exception) {
            // Agar jiddiy xato bo'lsa (masalan, internet uzildi)
            // runAttemptCount - WorkManager'ning ichki sanagichi, 3 marta urinib ko'radi
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}