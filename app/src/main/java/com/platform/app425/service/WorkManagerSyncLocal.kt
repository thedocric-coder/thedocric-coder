package com.platform.app425.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.platform.app425.data.MetaGraphApiBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WorkManagerSyncLocal(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        return@withContext try {
            val apiBridge = MetaGraphApiBridge.getInstance(applicationContext)
            apiBridge.syncPendingMessages()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }
}