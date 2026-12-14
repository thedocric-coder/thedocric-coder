package com.platform.app425.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WhatsAppSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val database = AppDatabase.getDatabase(applicationContext)
            val dao = database.messageDao()

            val simulatedIncomingMessages = listOf(
                MessageEntity(
                    sender = "+55 11 99999-1111",
                    message = "Hello from automated background sync!",
                    timestamp = System.currentTimeMillis(),
                    isIncoming = true
                ),
                MessageEntity(
                    sender = "+55 11 98888-2222",
                    message = "Periodic worker is operational.",
                    timestamp = System.currentTimeMillis(),
                    isIncoming = true
                )
            )

            for (msg in simulatedIncomingMessages) {
                dao.insertMessage(msg)
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}