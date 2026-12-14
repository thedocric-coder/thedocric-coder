package com.platform.app973

import android.app.Application
import androidx.room.Room
import com.platform.app973.core.CoreAiEngine
import com.platform.app973.data.MedSyncDatabase

class MedSyncApp : Application() {

    lateinit var database: MedSyncDatabase
        private set

    lateinit var aiEngine: CoreAiEngine
        private set

    override fun onCreate() {
        super.onCreate()
        
        // Initialize local Room database
        database = Room.databaseBuilder(
            applicationContext,
            MedSyncDatabase::class.java,
            "medsync_pro_db"
        ).fallbackToDestructiveMigration().build()

        // Initialize local AI Engine
        aiEngine = CoreAiEngine()
    }
}