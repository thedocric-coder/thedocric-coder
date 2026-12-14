package com.platform.generated.storage

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "devices")
data class BluetoothDeviceEntity(
    @PrimaryKey val address: String,
    val name: String,
    val rssi: Int,
    val isConnected: Boolean,
    val lastSeen: Long
)

@Entity(tableName = "rules")
data class AutomationRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceAddress: String,
    val conditionType: String, // e.g., "RSSI_LESS_THAN", "CONNECT", "DISCONNECT"
    val thresholdValue: Int,
    val actionType: String, // e.g., "NOTIFICATION", "LOG"
    val isEnabled: Boolean
)

@Entity(tableName = "logs")
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val message: String
)

@Dao
interface AutomationDao {
    @Query("SELECT * FROM devices")
    fun getAllDevices(): Flow<List<BluetoothDeviceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevice(device: BluetoothDeviceEntity)

    @Query("SELECT * FROM rules")
    fun getAllRules(): Flow<List<AutomationRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: AutomationRuleEntity)

    @Query("DELETE FROM rules WHERE id = :ruleId")
    suspend fun deleteRule(ruleId: Long)

    @Query("SELECT * FROM logs ORDER BY timestamp DESC LIMIT 100")
    fun getLogs(): Flow<List<LogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: LogEntity)
}

@Database(entities = [BluetoothDeviceEntity::class, AutomationRuleEntity::class, LogEntity::class], version = 1, exportSchema = false)
abstract class AutomationDatabase : RoomDatabase() {
    abstract fun automationDao(): AutomationDao

    companion object {
        @Volatile
        private var INSTANCE: AutomationDatabase? = null

        fun getDatabase(context: Context): AutomationDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AutomationDatabase::class.java,
                    "automation_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}