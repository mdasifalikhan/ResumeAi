package resume.ai.backup

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val backupRepository: BackupRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val result = backupRepository.syncResumes()
        
        if (result.isSuccess) {
            Result.success()
        } else {
            // Check if it's a transient network error or an auth error
            if (result.exceptionOrNull()?.message?.contains("User not authenticated") == true) {
                Result.failure()
            } else {
                Result.retry()
            }
        }
    }
}
