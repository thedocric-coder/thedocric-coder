package com.platform.generated.bluetooth

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.platform.generated.data.AppDatabase
import com.platform.generated.engine.AutomationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ScanWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val context = applicationContext
            val database = AppDatabase.getDatabase(context)
            val dao = database.automationDao()
            val engine = AutomationEngine(context, dao)

            val bluetoothManagerService = BluetoothManagerService(context, engine)
            bluetoothManagerService.startBackgroundScan()

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}